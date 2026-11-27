package model;

/** Optional query parameters, assembled safely with Builder. */
public final class TaskQuery {
    private final Boolean completed; private final String priority, search, sortBy, order; private final Integer page, pageSize;
    private TaskQuery(Builder b) { completed=b.completed; priority=b.priority; search=b.search; sortBy=b.sortBy; order=b.order; page=b.page; pageSize=b.pageSize; }
    public Boolean getCompleted(){return completed;} public String getPriority(){return priority;} public String getSearch(){return search;}
    public String getSortBy(){return sortBy;} public String getOrder(){return order;} public Integer getPage(){return page;} public Integer getPageSize(){return pageSize;}
    public static class Builder { private Boolean completed; private String priority,search,sortBy,order; private Integer page,pageSize;
        public Builder completed(Boolean v){completed=v;return this;} public Builder priority(String v){priority=v;return this;} public Builder search(String v){search=v;return this;}
        public Builder sortBy(String v){sortBy=v;return this;} public Builder order(String v){order=v;return this;} public Builder page(Integer v){page=v;return this;} public Builder pageSize(Integer v){pageSize=v;return this;}
        public TaskQuery build(){return new TaskQuery(this);} }
}
