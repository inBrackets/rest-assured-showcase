package org.example.apitests.framework.extension;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Makes sure the API under test is available before the first test of a class runs.
 */
public final class DemoApiExtension implements BeforeAllCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(DemoApiExtension.class);

    @Override
    public void beforeAll(ExtensionContext context) {
        // Root store + getOrComputeIfAbsent = started exactly once, thread-safe under parallel execution
        context.getRoot().getStore(NAMESPACE)
                .getOrComputeIfAbsent(ApiServer.class, key -> ApiServer.start(), ApiServer.class);
    }
}
