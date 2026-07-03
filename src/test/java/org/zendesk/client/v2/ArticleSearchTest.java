package org.zendesk.client.v2;

import org.junit.Test;
import org.zendesk.client.v2.model.SortOrder;
import org.zendesk.client.v2.model.Sorting;
import org.zendesk.client.v2.model.hc.Article;
import org.zendesk.client.v2.model.hc.ArticleSearchParams;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static org.assertj.core.api.Assertions.assertThat;

public class ArticleSearchTest extends BaseWiremockTest
{
    @Test
    public void shouldSearchArticlesWithAllFilters()
    {
        Instant createdAfter = Instant.parse("2023-01-01T00:00:00Z");
        Instant updatedAfter = Instant.parse("2023-06-01T00:00:00Z");

        zendeskApiMock.stubFor(get(urlPathEqualTo("/api/v2/help_center/articles/search.json"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"results\": [{\"id\": 123, \"title\": \"Test Article\"}], \"page\": 1, \"per_page\": 10, \"page_count\": 1}")));

        ArticleSearchParams params = ArticleSearchParams.builder()
                .query("test")
                .categoryId(10L)
                .sectionId(20L)
                .labelNames(Arrays.asList("faq", "help"))
                .createdAfter(createdAfter)
                .updatedAfter(updatedAfter)
                .locale("en-us")
                .page(1)
                .perPage(10)
                .sorting(new Sorting("updated_at", SortOrder.DESCENDING))
                .build();

        Iterable<Article> results = client.searchArticles(params);

        assertThat(results).hasSize(1);
        assertThat(results.iterator().next().getId()).isEqualTo(123L);

        verify(getRequestedFor(urlPathEqualTo("/api/v2/help_center/articles/search.json"))
                .withQueryParam("query", equalTo("test"))
                .withQueryParam("category", equalTo("10"))
                .withQueryParam("section", equalTo("20"))
                .withQueryParam("label_names", equalTo("faq,help"))
                .withQueryParam("created_after", equalTo("2023-01-01T00:00:00Z"))
                .withQueryParam("updated_after", equalTo("2023-06-01T00:00:00Z"))
                .withQueryParam("locale", equalTo("en-us"))
                .withQueryParam("page", equalTo("1"))
                .withQueryParam("per_page", equalTo("10"))
                .withQueryParam("sort_by", equalTo("updated_at"))
                .withQueryParam("sort_order", equalTo("desc")));
    }

    @Test
    public void shouldSearchArticlesWithOnlyRequiredFilter()
    {
        zendeskApiMock.stubFor(get(urlPathEqualTo("/api/v2/help_center/articles/search.json"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"results\": [{\"id\": 456, \"title\": \"Another Article\"}], \"page\": 1, \"per_page\": 25, \"page_count\": 1}")));

        ArticleSearchParams params = ArticleSearchParams.builder()
                .categoryId(5L)
                .page(1)
                .perPage(25)
                .build();

        Iterable<Article> results = client.searchArticles(params);

        assertThat(results).hasSize(1);

        verify(getRequestedFor(urlPathEqualTo("/api/v2/help_center/articles/search.json"))
                .withQueryParam("category", equalTo("5"))
                .withQueryParam("page", equalTo("1"))
                .withQueryParam("per_page", equalTo("25")));
    }
}
