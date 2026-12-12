package org.example.apitests.framework.model;

public record UploadedFile(String id, String fileName, String contentType, long size, String sha256,
                           String description) {
}
