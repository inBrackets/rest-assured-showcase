package org.example.demoapi.files;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.example.demoapi.common.ResourceNotFoundException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
class FileStorage {

    private final Map<String, StoredFile> files = new ConcurrentHashMap<>();

    StoredFile store(String fileName, String contentType, byte[] content, String description) {
        var file = new StoredFile(
                UUID.randomUUID().toString(),
                fileName,
                contentType != null ? contentType : MediaType.APPLICATION_OCTET_STREAM_VALUE,
                content,
                sha256(content),
                description);
        files.put(file.id(), file);
        return file;
    }

    StoredFile get(String id) {
        StoredFile file = files.get(id);
        if (file == null) {
            throw new ResourceNotFoundException("File", id);
        }
        return file;
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the JDK specification", e);
        }
    }
}
