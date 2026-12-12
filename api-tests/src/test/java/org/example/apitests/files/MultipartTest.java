package org.example.apitests.files;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.startsWith;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.builder.MultiPartSpecBuilder;
import io.restassured.specification.MultiPartSpecification;
import org.example.apitests.framework.data.Patterns;
import org.example.apitests.framework.allure.AllureLabels;
import org.example.apitests.framework.data.TestResources;
import org.example.apitests.framework.extension.ApiTest;
import org.example.apitests.framework.model.UploadedFile;
import org.example.apitests.framework.spec.RequestSpecs;
import org.example.apitests.framework.spec.ResponseSpecs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@ApiTest
@Epic(AllureLabels.EPIC_REQUESTS)
@Feature("Multipart & binary")
@Owner(AllureLabels.OWNER)
@Severity(SeverityLevel.NORMAL)
@DisplayName("Multipart uploads and binary downloads")
class MultipartTest {

    private static final String FILES = "/api/files";
    private static final String FILE = FILES + "/{id}";

    @Test
    @Story("Upload")
    @DisplayName("Upload a File with an extra text control")
    void uploadFile() {
        File file = TestResources.file("files/sample.txt");

        UploadedFile uploaded = given(RequestSpecs.plain())
                .multiPart("file", file, "text/plain")
                .multiPart("description", "release notes")
                .when()
                .post(FILES)
                .then()
                .statusCode(201)
                .header("Location", matchesPattern(".*/api/files/" + Patterns.UUID + "$"))
                .body("fileName", equalTo("sample.txt"))
                .body("contentType", equalTo("text/plain"))
                .body("size", equalTo((int) file.length()))
                .body("description", equalTo("release notes"))
                .extract().as(UploadedFile.class);

        assertThat(uploaded.sha256()).isEqualTo(TestResources.sha256(file));
    }

    @Test
    @Story("Round trip")
    @DisplayName("Upload bytes via MultiPartSpecBuilder and download them unchanged")
    void bytesRoundTrip() {
        byte[] content = new byte[4096];
        ThreadLocalRandom.current().nextBytes(content);

        MultiPartSpecification part = new MultiPartSpecBuilder(content)
                .controlName("file")
                .fileName("payload.bin")
                .mimeType("application/octet-stream")
                .build();

        String id = given(RequestSpecs.plain())
                .multiPart(part)
                .when()
                .post(FILES)
                .then()
                .statusCode(201)
                .extract().path("id");

        byte[] downloaded = given(RequestSpecs.plain())
                .when()
                .get(FILE, id)
                .then()
                .statusCode(200)
                .contentType(startsWith("application/octet-stream"))
                .header("Content-Disposition", containsString("attachment"))
                .header("Content-Disposition", containsString("payload.bin"))
                .extract().asByteArray();

        assertThat(downloaded).isEqualTo(content);
    }

    @Test
    @Story("Upload")
    @DisplayName("Upload from an InputStream")
    void uploadInputStream() {
        byte[] json = "{\"hello\":\"world\"}".getBytes(StandardCharsets.UTF_8);

        given(RequestSpecs.plain())
                .multiPart("file", "data.json", new ByteArrayInputStream(json), "application/json")
                .when()
                .post(FILES)
                .then()
                .statusCode(201)
                .body("fileName", equalTo("data.json"))
                .body("contentType", equalTo("application/json"))
                .body("size", equalTo(json.length));
    }

    @Test
    @Story("Validation")
    @DisplayName("Missing file part returns 400")
    void missingFilePart() {
        given(RequestSpecs.plain())
                .multiPart("description", "no file attached")
                .when()
                .post(FILES)
                .then()
                .spec(ResponseSpecs.problem(400));
    }

    @Test
    @Story("Validation")
    @DisplayName("Empty file returns 400")
    void emptyFile() {
        given(RequestSpecs.plain())
                .multiPart("file", "empty.txt", new byte[0])
                .when()
                .post(FILES)
                .then()
                .spec(ResponseSpecs.problem(400))
                .body("detail", equalTo("Uploaded file must not be empty"));
    }
}
