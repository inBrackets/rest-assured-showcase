package org.example.apitests.framework.filter;

import java.util.UUID;

import io.restassured.filter.FilterContext;
import io.restassured.filter.OrderedFilter;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * Adds a unique {@value #HEADER} to every request so server logs can be matched with test reports.
 */
public final class CorrelationIdFilter implements OrderedFilter {

    public static final String HEADER = "X-Correlation-Id";

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification response,
                           FilterContext context) {
        if (!request.getHeaders().hasHeaderWithName(HEADER)) {
            request.header(HEADER, UUID.randomUUID().toString());
        }
        return context.next(request, response);
    }

    @Override
    public int getOrder() {
        // run before the Allure filter so the header shows up in the report attachment
        return OrderedFilter.HIGHEST_PRECEDENCE;
    }
}
