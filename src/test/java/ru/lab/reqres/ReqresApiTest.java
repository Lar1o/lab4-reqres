package ru.lab.reqres;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.lab.reqres.model.CreatedUserResponse;
import ru.lab.reqres.model.ErrorResponse;
import ru.lab.reqres.model.ItemResponse;
import ru.lab.reqres.model.JobPatch;
import ru.lab.reqres.model.LoginResponse;
import ru.lab.reqres.model.NotFoundResponse;
import ru.lab.reqres.model.PageResponse;
import ru.lab.reqres.model.PatchedUserResponse;
import ru.lab.reqres.model.RegistrationResponse;
import ru.lab.reqres.model.ResourceData;
import ru.lab.reqres.model.UpdatedUserResponse;
import ru.lab.reqres.model.UserData;
import ru.lab.reqres.model.UserJob;

import java.time.OffsetDateTime;
import java.util.Locale;

import static io.restassured.RestAssured.given;
import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static io.restassured.config.RestAssuredConfig.config;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.emptyString;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReqresApiTest {
    private static final String USERS = "/api/users";
    private static final String RESOURCES = "/api/unknown";
    private static final String REGISTER = "/api/register";
    private static final String LOGIN = "/api/login";

    private static RequestSpecification request() {
        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri("https://reqres.in")
                .setAccept(ContentType.JSON)
                .addHeader("User-Agent", "ReqRes-API-Lab/1.0")
                .setConfig(config()
                        .objectMapperConfig(objectMapperConfig().defaultObjectMapperType(ObjectMapperType.JACKSON_2))
                        .httpClient(httpClientConfig()
                                .setParam("http.connection.timeout", 15000)
                                .setParam("http.socket.timeout", 25000)));
        String apiKey = System.getenv("REQRES_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            builder.addHeader("x-api-key", apiKey.strip());
        }
        return given().spec(builder.build());
    }

    private static RequestSpecification jsonRequest() {
        return request().contentType(ContentType.JSON);
    }

    private static ExtractableResponse<Response> expectJson(Response response, int status, String schema) {
        return response.then()
                .statusCode(status)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/" + schema + ".json"))
                .extract();
    }

    @Test
    @DisplayName("01 GET /api/users?page=2 → 200")
    void listsUsersOnSecondPage() {
        Response response = request().queryParam("page", 2).get(USERS);
        PageResponse<UserData> actual = expectJson(response, 200, "users-page")
                .as(new TypeRef<PageResponse<UserData>>() {});

        assertEquals(ClassicData.USERS_PAGE_TWO, actual);
    }

    @Test
    @DisplayName("02 GET /api/users/2 → 200")
    void getsUserById() {
        ItemResponse<UserData> actual = expectJson(request().get(USERS + "/2"), 200, "user")
                .as(new TypeRef<ItemResponse<UserData>>() {});

        assertEquals(ClassicData.JANET, actual);
    }

    @Test
    @DisplayName("03 GET /api/users/23 → 404")
    void returnsNotFoundForMissingUser() {
        assertNotFound(request().get(USERS + "/23"));
    }

    @Test
    @DisplayName("04 POST /api/users → 201")
    void createsUser() {
        UserJob expected = new UserJob("morpheus", "leader");
        Response response = jsonRequest().body(expected).post(USERS);
        CreatedUserResponse actual = expectJson(response, 201, "user-created").as(CreatedUserResponse.class);

        assertEquals(expected, actual.userJob());
        assertFalse(actual.id().isBlank());
        assertDoesNotThrow(() -> OffsetDateTime.parse(actual.createdAt()));
    }

    @Test
    @DisplayName("05 PUT /api/users/2 → 200")
    void updatesUserWithPut() {
        UserJob expected = new UserJob("morpheus", "zion resident");
        Response response = jsonRequest().body(expected).put(USERS + "/2");
        UpdatedUserResponse actual = expectJson(response, 200, "user-updated").as(UpdatedUserResponse.class);

        assertEquals(expected, actual.userJob());
        assertDoesNotThrow(() -> OffsetDateTime.parse(actual.updatedAt()));
    }

    @Test
    @DisplayName("06 PATCH /api/users/2 → 200")
    void updatesUserWithPatch() {
        JobPatch expected = new JobPatch("commander");
        Response response = jsonRequest().body(expected).patch(USERS + "/2");
        PatchedUserResponse actual = expectJson(response, 200, "user-patched").as(PatchedUserResponse.class);

        assertEquals(expected, actual.change());
        assertDoesNotThrow(() -> OffsetDateTime.parse(actual.updatedAt()));
    }

    @Test
    @DisplayName("07 DELETE /api/users/2 → 204")
    void deletesUserWithoutResponseBody() {
        request().delete(USERS + "/2").then()
                .statusCode(204)
                .body(emptyString());
    }

    @Test
    @DisplayName("08 GET /api/unknown → 200")
    void listsResources() {
        PageResponse<ResourceData> actual = expectJson(request().get(RESOURCES), 200, "resources-page")
                .as(new TypeRef<PageResponse<ResourceData>>() {});

        assertEquals(ClassicData.RESOURCES_PAGE_ONE, actual);
    }

    @Test
    @DisplayName("09 GET /api/unknown/2 → 200")
    void getsResourceById() {
        ItemResponse<ResourceData> actual = expectJson(request().get(RESOURCES + "/2"), 200, "resource")
                .as(new TypeRef<ItemResponse<ResourceData>>() {});

        assertEquals(ClassicData.RESOURCE_TWO, actual);
    }

    @Test
    @DisplayName("10 GET /api/unknown/23 → 404")
    void returnsNotFoundForMissingResource() {
        assertNotFound(request().get(RESOURCES + "/23"));
    }

    @Test
    @DisplayName("11 POST /api/register с email и паролем → 200")
    void registersDemoUser() {
        Response response = jsonRequest().body("""
                {"email":"eve.holt@reqres.in","password":"pistol"}
                """).post(REGISTER);
        RegistrationResponse actual = expectJson(response, 200, "registration").as(RegistrationResponse.class);

        assertEquals(4, actual.id());
        assertFalse(actual.token().isBlank());
    }

    @Test
    @DisplayName("12 POST /api/register без email → 400")
    void rejectsRegistrationWithoutEmail() {
        Response response = jsonRequest().body("""
                {"password":"pistol"}
                """).post(REGISTER);

        assertEquals(new ErrorResponse("Missing email or username"), errorFrom(response));
    }

    @Test
    @DisplayName("13 POST /api/register без пароля → 400")
    void rejectsRegistrationWithoutPassword() {
        Response response = jsonRequest().body("""
                {"email":"eve.holt@reqres.in"}
                """).post(REGISTER);

        assertEquals(new ErrorResponse("Missing password"), errorFrom(response));
    }

    @Test
    @DisplayName("14 POST /api/login с email и паролем → 200")
    void logsInExistingDemoUser() {
        Response response = jsonRequest().body("""
                {"email":"eve.holt@reqres.in","password":"cityslicka"}
                """).post(LOGIN);
        LoginResponse actual = expectJson(response, 200, "login").as(LoginResponse.class);

        assertFalse(actual.token().isBlank());
    }

    @Test
    @DisplayName("15 POST /api/login без пароля → 400")
    void rejectsLoginWithoutPassword() {
        Response response = jsonRequest().body("""
                {"email":"eve.holt@reqres.in"}
                """).post(LOGIN);

        assertEquals(new ErrorResponse("Missing password"), errorFrom(response));
    }

    @Test
    @DisplayName("16 POST /api/login с некорректным email → 400")
    void rejectsLoginWithInvalidEmail() {
        Response response = jsonRequest().body("""
                {"email":"not-an-email","password":"cityslicka"}
                """).post(LOGIN);

        ErrorResponse actual = errorFrom(response);
        assertEquals(new ErrorResponse("user not found"),
                new ErrorResponse(actual.error().toLowerCase(Locale.ROOT)));
    }

    private static ErrorResponse errorFrom(Response response) {
        return expectJson(response, 400, "error").as(ErrorResponse.class);
    }

    private static void assertNotFound(Response response) {
        NotFoundResponse actual = expectJson(response, 404, "not-found").as(NotFoundResponse.class);
        assertTrue(actual.metadata() == null || actual.metadata().isObject(),
                "В ответе 404 допустим только объект служебных метаданных");
    }
}
