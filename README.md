# REST Assured Showcase

[![API tests](https://github.com/OWNER/REPO/actions/workflows/api-tests.yml/badge.svg)](https://github.com/OWNER/REPO/actions/workflows/api-tests.yml)

Allure report: https://OWNER.github.io/REPO/

A test suite that exercises the REST Assured library feature by feature, with **JUnit 5** as the runner and **Allure** reports published to GitHub Pages by **GitHub Actions**.

## Modules

| Module      | Purpose |
|-------------|---------|
| `demo-api`  | Spring Boot 3 app that is the system under test. Each endpoint exists to exercise a specific REST Assured feature. |
| `api-tests` | REST Assured + JUnit 5 + Allure test suite. |

### Why a local Spring Boot app as the system under test?

* **Deterministic.** There's no shared public data (unlike Petstore) and no network flakiness in CI.
* **Covers every feature.** It has Basic and bearer auth, cookies and sessions, multipart, XML, HTML, redirects, delays and arbitrary status codes. Public demo APIs rarely have all of these.
* **Real HTTP.** Mockito mocks Java objects, not HTTP. WireMock would only test stubs you wrote yourself.
* **Can also run remotely.** Tests start the app in-process on a random port. Pass `-Papi.baseUri=...` to target a running instance instead.

## Running

```bash
./gradlew test                                   # everything (API starts in-process on a random port)
./gradlew :api-tests:test -PincludeTags=smoke    # only smoke tests
./gradlew :api-tests:test -PexcludeTags=slow     # skip slow tests

./gradlew :demo-api:bootRun                      # start the API on :8080 ...
./gradlew :api-tests:test -Papi.baseUri=http://localhost:8080   # ... and test it externally
```

Credentials for an external instance can be overridden with `-Papi.admin.username`, `-Papi.admin.password`, `-Papi.user.username` and `-Papi.user.password`, or the `API_*` environment variables.

### Allure report locally

Requires the [Allure CLI](https://allurereport.org/docs/install/):

```bash
allure serve api-tests/build/allure-results
```

## REST Assured features covered

| Area | Test class | Features |
|------|------------|----------|
| CRUD | `books/BookCrudTest` | POST/GET/PUT/PATCH/DELETE, `Location` header, `extract().as()`, AssertJ recursive comparison, Allure lambda steps |
| Validation | `books/BookValidationTest` | `@ParameterizedTest` + `@MethodSource`/`@CsvSource`, problem+json (400/404/405/415) |
| Search & GPath | `books/BookSearchTest` | query params, pagination, `rootPath`, `find`/`findAll`/`collect`/`sum`/`max`/`unique`, `TypeRef`, `jsonPath().getList()` |
| Request building | `request/RequestSpecificationTest` | path/query/form params, headers, cookies, bodies (Map/File/String), all HTTP methods, `urlEncodingEnabled`, spec merging, `SpecificationQuerier` |
| Response validation | `response/ResponseValidationTest` | status line, headers (multi-value), `time()`, multiple matchers per `body()`, HTML/`htmlPath()`, `extract().response()` |
| JSON schema | `response/JsonSchemaValidationTest` | `matchesJsonSchemaInClasspath`, `JsonSchemaValidatorSettings`, negative validation |
| XML | `response/XmlResponseTest` | content negotiation, XmlPath GPath, `hasXPath`, standalone `XmlPath`, XML request body |
| Object mapping | `serialization/ObjectMappingTest` | Jackson config, `ObjectMapperType`, custom `ObjectMapper`, `BIG_DECIMAL` number return type |
| Auth | `auth/AuthenticationTest` | preemptive vs challenged Basic, `auth().oauth2()`, form-based token endpoint, 401/403, `setAuth()` on spec |
| Cookies & sessions | `session/CookieAndSessionTest` | `detailedCookie()` matcher, `SessionFilter`, `sessionId()`, `SessionConfig` |
| Multipart | `files/MultipartTest` | `multiPart()` with File / bytes / InputStream, `MultiPartSpecBuilder`, binary download `asByteArray()` |
| Filters & config | `config/FiltersAndConfigTest` | custom filters, `ResponseBuilder`, log blacklisting, redirects, socket timeout, `ResponseSpecBuilder` |
| DSL styles | `syntax/SyntaxStylesTest` | given/when/then, `with()`, legacy `expect()`, `request(Method, ..)`, static API |
| MockMvc module | `mockmvc/MockMvcModuleTest` | `RestAssuredMockMvc` standalone setup, with no HTTP server |

## Design notes

* **No global RestAssured state.** Config is built per specification (`RestAssuredConfigs`, `RequestSpecs`), so test classes run in parallel safely (see `junit-platform.properties`).
* **`@ApiTest` meta-annotation.** It tags the class and registers `DemoApiExtension`, which starts the API once per run through the JUnit root store and shuts it down at the end.
* **Test-owned models.** DTOs in `framework/model` are separate from the app's classes, so the tests describe the public contract on their own.
* **Isolated data.** Every test creates its own data with a unique author (`BookData`). No test depends on seed data or on another test.
* **Allure.** The `AllureRestAssured` filter attaches every request and response. `Authorization`/`Cookie` headers are blacklisted in those attachments. `environment.properties` and `categories.json` are written to the results, and steps come from `@Step` (service objects) and `Allure.step` lambdas.

## CI (GitHub Actions)

`.github/workflows/api-tests.yml`:

1. Builds and tests on every push and PR (JDK 21, Gradle cache).
2. Publishes a JUnit check summary and uploads `allure-results` as an artifact.
3. On `main`, generates the Allure report with history and trends and deploys it to the `gh-pages` branch.

One-time setup: **Settings → Pages → Deploy from branch → `gh-pages` / root**. Replace `OWNER/REPO` in this README.
