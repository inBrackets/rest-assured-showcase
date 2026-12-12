package org.example.apitests.framework.model;

import java.util.List;

/**
 * RFC 9457 problem details.
 */
public record Problem(String type, String title, int status, String detail, String instance,
                      List<FieldViolation> errors) {

    public record FieldViolation(String field, String message) {
    }
}
