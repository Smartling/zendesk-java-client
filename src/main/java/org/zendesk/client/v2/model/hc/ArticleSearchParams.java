package org.zendesk.client.v2.model.hc;

import org.zendesk.client.v2.model.Sorting;

import java.time.Instant;
import java.util.List;

public class ArticleSearchParams
{
    private String query;
    private Long categoryId;
    private Long sectionId;
    private List<String> labelNames;
    private Instant createdAfter;
    private Instant createdBefore;
    private Instant updatedAfter;
    private Instant updatedBefore;
    private String locale;
    private int page;
    private int perPage;
    private Sorting sorting;

    private ArticleSearchParams() {}

    public String getQuery() { return query; }
    public Long getCategoryId() { return categoryId; }
    public Long getSectionId() { return sectionId; }
    public List<String> getLabelNames() { return labelNames; }
    public Instant getCreatedAfter() { return createdAfter; }
    public Instant getCreatedBefore() { return createdBefore; }
    public Instant getUpdatedAfter() { return updatedAfter; }
    public Instant getUpdatedBefore() { return updatedBefore; }
    public String getLocale() { return locale; }
    public int getPage() { return page; }
    public int getPerPage() { return perPage; }
    public Sorting getSorting() { return sorting; }

    public static Builder builder() { return new Builder(); }

    public static class Builder
    {
        private final ArticleSearchParams params = new ArticleSearchParams();

        public Builder query(String query) { params.query = query; return this; }
        public Builder categoryId(Long categoryId) { params.categoryId = categoryId; return this; }
        public Builder sectionId(Long sectionId) { params.sectionId = sectionId; return this; }
        public Builder labelNames(List<String> labelNames) { params.labelNames = labelNames; return this; }
        public Builder createdAfter(Instant createdAfter) { params.createdAfter = createdAfter; return this; }
        public Builder createdBefore(Instant createdBefore) { params.createdBefore = createdBefore; return this; }
        public Builder updatedAfter(Instant updatedAfter) { params.updatedAfter = updatedAfter; return this; }
        public Builder updatedBefore(Instant updatedBefore) { params.updatedBefore = updatedBefore; return this; }
        public Builder locale(String locale) { params.locale = locale; return this; }
        public Builder page(int page) { params.page = page; return this; }
        public Builder perPage(int perPage) { params.perPage = perPage; return this; }
        public Builder sorting(Sorting sorting) { params.sorting = sorting; return this; }

        public ArticleSearchParams build() { return params; }
    }
}
