package org.example.demoapi.files;

public record StoredFile(String id, String fileName, String contentType, byte[] content, String sha256,
                         String description) {

    public StoredFileView view() {
        return new StoredFileView(id, fileName, contentType, content.length, sha256, description);
    }

    public record StoredFileView(String id, String fileName, String contentType, long size, String sha256,
                                 String description) {
    }
}
