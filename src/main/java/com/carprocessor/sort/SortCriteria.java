package com.carprocessor.sort;

/**
 * Encapsulates sort criteria for car sorting
 */
public class SortCriteria {
    private SortField primarySortField;
    private String currency;
    private boolean ascending;

    public SortCriteria() {
        this.primarySortField = SortField.RELEASE_YEAR;
        this.ascending = false; // Default to descending (latest/highest first)
    }

    public SortCriteria(SortField primarySortField, String currency, boolean ascending) {
        this.primarySortField = primarySortField;
        this.currency = currency;
        this.ascending = ascending;
    }

    // Getters and Setters
    public SortField getPrimarySortField() {
        return primarySortField;
    }

    public void setPrimarySortField(SortField primarySortField) {
        this.primarySortField = primarySortField;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public boolean isAscending() {
        return ascending;
    }

    public void setAscending(boolean ascending) {
        this.ascending = ascending;
    }

    @Override
    public String toString() {
        return String.format("SortCriteria{field=%s, currency='%s', ascending=%s}",
                primarySortField, currency, ascending);
    }

    /**
     * Enumeration of available sort fields
     */
    public enum SortField {
        RELEASE_YEAR("release-year", "Sort by release year"),
        PRICE("price", "Sort by price"),
        TYPE_AND_CURRENCY("type-currency", "Sort by type and respective currency"),
        BRAND("brand", "Sort by brand alphabetically"),
        TYPE("type", "Sort by car type");

        private final String code;
        private final String description;

        SortField(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        /**
         * Get SortField by code string
         * 
         * @param code the sort field code
         * @return corresponding SortField, or null if not found
         */
        public static SortField fromCode(String code) {
            if (code == null) return null;
            
            for (SortField field : values()) {
                if (field.code.equalsIgnoreCase(code)) {
                    return field;
                }
            }
            return null;
        }

        /**
         * Get available sort field codes as a string
         * 
         * @return comma-separated list of available codes
         */
        public static String getAvailableCodes() {
            StringBuilder sb = new StringBuilder();
            for (SortField field : values()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(field.code);
            }
            return sb.toString();
        }
    }
}