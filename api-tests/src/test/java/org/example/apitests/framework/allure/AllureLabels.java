package org.example.apitests.framework.allure;

/**
 * Compile time constants for Allure annotations - keeps report grouping consistent.
 */
public final class AllureLabels {

    public static final String EPIC_BOOKS = "Books API";
    public static final String EPIC_REQUESTS = "Building requests";
    public static final String EPIC_RESPONSES = "Validating responses";
    public static final String EPIC_SECURITY = "Security";
    public static final String EPIC_LIBRARY = "REST Assured features";

    public static final String OWNER = "qa-team";

    private AllureLabels() {
    }
}
