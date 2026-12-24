package org.zendesk.client.v2;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.zendesk.client.v2.model.DeletedTicket;

import java.util.ArrayList;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.anyRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * {@code next_page} comes from a response body and is requested with the credentials of the client, so it may only
 * point to the host the iteration started on.
 */
public class NextPageOriginTest extends BaseWiremockTest {

    private static final String PATH = "/api/v2/deleted_tickets.json";

    private final WireMockServer elsewhere = new WireMockServer(options().dynamicPort());

    @Before
    public void startOtherServer() {
        elsewhere.start();
        elsewhere.stubFor(get(anyUrl()).willReturn(aResponse().withStatus(200).withBody("{\"deleted_tickets\":[{\"id\":99}]}")));
    }

    @After
    public void stopOtherServer() {
        elsewhere.stop();
    }

    private static String page(long id, String nextPage) {
        return "{\"deleted_tickets\":[{\"id\":" + id + "}],\"next_page\":" + (nextPage == null ? "null" : "\"" + nextPage + "\"") + "}";
    }

    private List<DeletedTicket> drain() {
        List<DeletedTicket> all = new ArrayList<>();
        client.getDeletedTickets().forEach(all::add);
        return all;
    }

    @Test
    public void followsNextPageOnTheSameHost() {
        zendeskApiMock.stubFor(get(urlPathEqualTo(PATH)).atPriority(2)
                .willReturn(aResponse().withBody(page(1, "http://localhost:" + zendeskApiMock.port() + PATH + "?page=2"))));
        zendeskApiMock.stubFor(get(urlPathEqualTo(PATH)).atPriority(1)
                .withQueryParam("page", com.github.tomakehurst.wiremock.client.WireMock.equalTo("2"))
                .willReturn(aResponse().withBody(page(2, null))));

        assertThat(drain()).extracting(DeletedTicket::getId).containsExactly(1L, 2L);
    }

    @Test
    public void doesNotFollowNextPageOnAnotherHostAndSendsNoCredentialsThere() {
        // 127.0.0.1 and localhost are different hosts, and so are the ports
        zendeskApiMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withBody(page(1, "http://127.0.0.1:" + elsewhere.port() + PATH))));

        assertThatThrownBy(this::drain)
                .isInstanceOf(ZendeskException.class)
                .hasMessageNotContaining("127.0.0.1");

        elsewhere.verify(0, anyRequestedFor(anyUrl()));
    }

    @Test
    public void doesNotFollowNextPageOnAnotherPortOfTheSameHost() {
        zendeskApiMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withBody(page(1, "http://localhost:" + elsewhere.port() + PATH))));

        assertThatThrownBy(this::drain).isInstanceOf(ZendeskException.class);

        elsewhere.verify(0, anyRequestedFor(anyUrl()));
    }

    @Test
    public void doesNotFollowNextPageToAnInternalAddress() {
        zendeskApiMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withBody(page(1, "http://169.254.169.254/latest/meta-data/"))));

        assertThatThrownBy(this::drain).isInstanceOf(ZendeskException.class);
    }

    @Test
    public void sameOriginComparison() {
        String base = "https://shop.zendesk.com/api/v2/users.json";

        assertThat(Zendesk.isSameOrigin(base, "https://shop.zendesk.com/api/v2/users.json?page=2")).isTrue();
        assertThat(Zendesk.isSameOrigin(base, "https://SHOP.Zendesk.com:443/api/v2/users.json?page=2")).isTrue();
        assertThat(Zendesk.isSameOrigin(base, "https://shop.zendesk.com/other/path?cursor=abc")).isTrue();

        assertThat(Zendesk.isSameOrigin(base, "http://shop.zendesk.com/api/v2/users.json")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "https://other.zendesk.com/api/v2/users.json")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "https://shop.zendesk.com.evil.example/api/v2/users.json")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "https://shop.zendesk.com@evil.example/api/v2/users.json")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "https://user:pass@shop.zendesk.com/api/v2/users.json")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "https://shop.zendesk.com:8443/api/v2/users.json")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "//evil.example/api/v2/users.json")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "/api/v2/users.json?page=2")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "")).isFalse();
        assertThat(Zendesk.isSameOrigin(base, "not a url")).isFalse();
    }
}
