package com.sms.domain;

/**
 * Whitelisted sort directions for directory queries. Unknown values fall back to DESC.
 */
public enum SortDir {
    ASC("ASC"),
    DESC("DESC");

    private final String sql;

    SortDir(String sql) {
        this.sql = sql;
    }

    public String getSql() {
        return sql;
    }

    public static SortDir fromParam(String raw) {
        if (raw != null && "asc".equalsIgnoreCase(raw.trim())) {
            return ASC;
        }
        return DESC;
    }
}
