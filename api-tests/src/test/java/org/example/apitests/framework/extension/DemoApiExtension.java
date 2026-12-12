package org.example.apitests.framework.extension;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestInstanceFactoryContext;
import org.junit.jupiter.api.extension.TestInstancePreConstructCallback;

/**
 * Makes sure the API under test is available before anything in a test class can use it.
 * <p>
 * {@link TestInstancePreConstructCallback} covers {@code PER_CLASS} instances, which JUnit creates
 * before {@code @BeforeAll} callbacks run, so field initializers may build specifications/clients.
 */
public final class DemoApiExtension implements TestInstancePreConstructCallback, BeforeAllCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(DemoApiExtension.class);

    @Override
    public void preConstructTestInstance(TestInstanceFactoryContext factoryContext, ExtensionContext context) {
        ensureStarted(context);
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        ensureStarted(context);
    }

    private static void ensureStarted(ExtensionContext context) {
        // Root store + getOrComputeIfAbsent = started exactly once, thread-safe under parallel execution
        context.getRoot().getStore(NAMESPACE)
                .getOrComputeIfAbsent(ApiServer.class, key -> ApiServer.start(), ApiServer.class);
    }
}
