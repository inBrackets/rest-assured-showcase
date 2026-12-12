package org.example.apitests.framework.extension;

import java.net.URI;

import io.restassured.RestAssured;
import org.example.apitests.framework.allure.AllureEnvironmentWriter;
import org.example.apitests.framework.config.ApiEnvironment;
import org.example.apitests.framework.config.TestConfig;
import org.example.demoapi.DemoApiApplication;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Lifecycle holder for the API under test. Stored in the root JUnit store so it is started once per
 * test run and closed automatically when the run ends.
 */
final class ApiServer implements ExtensionContext.Store.CloseableResource {

    private static final Logger LOG = LoggerFactory.getLogger(ApiServer.class);

    private final ConfigurableApplicationContext applicationContext;

    private ApiServer(ConfigurableApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    static ApiServer start() {
        ApiServer server;
        ApiEnvironment environment;

        var external = TestConfig.externalBaseUri();
        if (external.isPresent()) {
            server = new ApiServer(null);
            environment = new ApiEnvironment(external.get(), ApiEnvironment.Mode.EXTERNAL);
        } else {
            // Command line arguments (not builder .properties(), which are defaults) so they win over application.yml
            ConfigurableApplicationContext context = new SpringApplicationBuilder(DemoApiApplication.class)
                    .run("--server.port=0",
                            "--spring.main.banner-mode=off",
                            "--demo.seed-data=false");
            int port = ((WebServerApplicationContext) context).getWebServer().getPort();
            server = new ApiServer(context);
            environment = new ApiEnvironment(URI.create("http://localhost:" + port), ApiEnvironment.Mode.EMBEDDED);
        }

        ApiEnvironment.publish(environment);
        // Single write before any test runs: every RequestSpecBuilder / given() now defaults to the API under
        // test, so partial specifications can be merged in any order without resetting the target.
        RestAssured.baseURI = environment.baseUri().toString();
        AllureEnvironmentWriter.write(environment);
        LOG.info("API under test: {} ({})", environment.baseUri(), environment.mode());
        return server;
    }

    @Override
    public void close() {
        if (applicationContext != null) {
            applicationContext.close();
        }
    }
}
