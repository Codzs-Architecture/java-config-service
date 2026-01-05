package com.codzs.context;

public class FilterContext {
    
    private static final ThreadLocal<String> filterThreadLocal = new ThreadLocal<>();
    
    public static void setFilter(String filter) {
        filterThreadLocal.set(filter);
    }
    
    public static String getFilter() {
        return filterThreadLocal.get();
    }
    
    public static void clearFilter() {
        filterThreadLocal.remove();
    }
    
    public static boolean hasFilter() {
        return filterThreadLocal.get() != null && !filterThreadLocal.get().trim().isEmpty();
    }
}