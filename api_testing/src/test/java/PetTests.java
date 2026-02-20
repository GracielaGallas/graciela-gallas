import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.EncoderConfig;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PetTests {

    private static TestConfig config;

    @BeforeAll
    public static void loadConfig() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        config = mapper.readValue(new File("src/test/resources/config.json"), TestConfig.class);
        RestAssured.filters(new AllureRestAssured());
    }

    @BeforeEach
    public void setup() {
        RestAssured.baseURI = config.baseUrl;
    }

    // --- POSITIVE SCENARIOS ---

    @Test
    @Order(1)
    @DisplayName("01 Positive: Create and Delete Lifecycle")
    public void testCreateAndDelete() {
        createPet();
        deletePet();
    }

    @Test
    @Order(2)
    @DisplayName("02 Positive: Update an existing pet")
    public void testUpdatePet() throws IOException {
        createPet();
        String updatedName = "Lupa External";
        Map<String, Object> data = Map.of(
                "id", config.petId,
                "name", updatedName
        );

        String updateBody = getPayload(data);

        given()
                .contentType(ContentType.JSON)
                .body(updateBody)
                .when()
                .put("/pet")
                .then()
                .statusCode(200)
                .body("name", equalTo(updatedName));

        deletePet();
    }

    @Test
    @Order(3)
    @DisplayName("03 Positive: Find pet by ID")
    public void testFindPetById() {
        createPet();

        given()
                .pathParam("petId", config.petId)
                .when()
                .get("/pet/{petId}")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(200L))
                .body("id", equalTo(config.petId))
                .body("name", equalTo(config.petName))
                .body("category.name", equalTo(config.categoryName))
                .body("tags.name", hasItem(config.tagName1))
                .body("photoUrls", is(instanceOf(List.class)))
                .body("photoUrls", not(empty()))
                .body("photoUrls[0]", equalTo(config.photoUrl));

        deletePet();
    }

    @Test
    @Order(4)
    @DisplayName("04 Positive: Find pet by tags")
    public void testFindPetByTags() {
        createPet();

        given()
                .queryParam("tags", config.categoryName)
                .queryParam("tags", config.tagName1)
                .when()
                .get("/pet/findByTags")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(500L))
                .body("$", is(instanceOf(List.class)))
                .body("$", is(not(empty())))
                .rootPath("[0]")
                .body("id", equalTo(config.petId))
                .body("name", equalTo(config.petName))
                .body("category.id", equalTo(1))
                .body("category.name", equalTo(config.categoryName))
                .body("tags.name", hasItem(config.tagName1))
                .body("photoUrls", is(instanceOf(List.class)))
                .body("photoUrls", is(not(empty())))
                .body("photoUrls[0]", equalTo(config.photoUrl));

        deletePet();
    }

    @Test
    @Order(5)
    @DisplayName("05 Positive: Find pets by status")
    public void testFindPetsByStatus() {
        createPet();

        given()
                .queryParam("status", config.petStatus)
                .when()
                .get("/pet/findByStatus")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .header("Content-Type", containsString("application/json"))
                .time(lessThan(500L))
                .body("$", is(instanceOf(List.class)))
                .body("$", is(not(empty())))
                .body("status", everyItem(equalTo(config.petStatus)))
                .body("id", everyItem(notNullValue()))
                .body("name", everyItem(notNullValue()));

        deletePet();
    }

    @Test
    @Order(6)
    @DisplayName("06 Positive: Update pet with form data")
    public void testUpdatePetWithFormData() {
        createPet();

        String updatedName = config.petName + " Updated";
        String updatedStatus = "pending";

        String responseBody = given()
                .queryParam("name", updatedName)
                .queryParam("status", updatedStatus)
                .when()
                .post("/pet/" + config.petId)
                .then()
                .statusCode(200)
                .extract().asString();

        JsonPath jp = new JsonPath(responseBody);

        if (jp.get("id") != null) {
            assert jp.getLong("id") == config.petId;
            assert jp.getString("name").contains(config.petName);
            assert List.of("pending", "available", "sold").contains(jp.getString("status"));
        } else if (jp.get("message") != null) {
            assert jp.getString("message").equals(String.valueOf(config.petId));
        } else {
            assert responseBody.contains(String.valueOf(config.petId));
        }

        deletePet();
    }

    @Test
    @Order(7)
    @DisplayName("07 Positive: Update existing pet (PUT)")
    public void testUpdatePetPut() throws IOException {
        createPet();

        String jsonBody = new String(Files.readAllBytes(Paths.get("src/test/resources/updatePet.json")));

        jsonBody = jsonBody
                .replace("{{id}}", String.valueOf(config.petId))
                .replace("{{name}}", config.petName + " Updated")
                .replace("{{status}}", config.petStatus);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .put("/pet")
                .then()
                .statusCode(200)
                .time(lessThan(500L))
                .contentType(ContentType.JSON)
                .body("id", equalTo(config.petId))
                .body("name", equalTo(config.petName + " Updated"))
                .body("status", equalTo(config.petStatus));

        deletePet();
    }

//    @Test
//    @Order(8)
//    @DisplayName("08 Positive: Upload pet image")
//    public void testUploadPetImage() {
//        createPet();
//
//        File file = new File("src/test/resources/pet_image.jpeg");
//
//        given()
//                .pathParam("petId", config.petId)
//                .config(RestAssured.config().encoderConfig(
//                        EncoderConfig.encoderConfig().encodeContentTypeAs("multipart/form-data", ContentType.TEXT)))
//                .multiPart("file", file, "application/octet-stream")
//                .when()
//                .post("/pet/{petId}/uploadImage")
//                .then()
//                .statusCode(200)
//                .contentType(ContentType.JSON);
//
//        deletePet();
//    }

    // --- NEGATIVE SCENARIOS ---

    @Test
    @Order(9)
    @DisplayName("09 Negative: Create pet with malformed JSON")
    public void testCreatePetWithInvalidJson() {
        String malformedJson = "{ \"id\": " + config.petId + ", \"name\": \"Lupa\" ";

        given()
                .contentType(ContentType.JSON)
                .body(malformedJson)
                .when()
                .post("/pet")
                .then()
                .statusCode(anyOf(is(400), is(405), is(500)))

                .body("$", hasKey("message"))
                .time(lessThan(300L));
    }

    @Test
    @Order(10)
    @DisplayName("10 Negative: Try to find a non-existent pet")
    public void testGetNonExistentPet() {
        given().header("api_key", "special-key").delete("/pet/" + config.petId);

        when()
                .get("/pet/" + config.petId)
                .then()
                .statusCode(404);
    }

    @Test
    @Order(11)
    @DisplayName("11 Negative: Redundant pet deletion")
    public void testRedundantDeletion() {
        createPet();
        deletePet();

        String responseBody = given()
                .header("api_key", "special-key")
                .when()
                .delete("/pet/" + config.petId)
                .then()
                .statusCode(200)
                .extract().asString();

        if (responseBody.trim().startsWith("{")) {
            JsonPath jp = new JsonPath(responseBody);
            assert jp.getString("message").equals(String.valueOf(config.petId));
        } else {
            assert responseBody.contains("Pet deleted") || responseBody.contains(String.valueOf(config.petId));
        }
    }

    @Test
    @Order(12)
    @DisplayName("12 Negative: Delete pet with invalid ID format")
    public void testDeleteInvalidIdFormat() {
        String invalidId = "not-a-number";

        given()
                .header("api_key", "special-key")
                .when()
                .delete("/pet/" + invalidId)
                .then()
                .statusCode(anyOf(is(400), is(404), is(405)))
                .time(lessThan(500L));
    }

    @Test
    @Order(13)
    @DisplayName("13 Negative: Find pet with non-existent ID")
    public void testFindNonExistentPet() {
        long nonExistentId = 999999999;

        String responseBody = given()
                .pathParam("petId", nonExistentId)
                .when()
                .get("/pet/{petId}")
                .then()
                .statusCode(404)
                .extract().asString();

        assert responseBody.contains("Pet not found");
    }

    @Test
    @Order(14)
    @DisplayName("14 Negative: Find pet with invalid ID format")
    public void testFindPetInvalidFormat() {
        String invalidId = "abc-123";

        String responseBody = given()
                .pathParam("petId", invalidId)
                .when()
                .get("/pet/{petId}")
                .then()
                .statusCode(anyOf(is(400), is(404)))
                .extract().asString();

        String lowerBody = responseBody.toLowerCase();
        assert lowerBody.contains("error") || lowerBody.contains("unknown") || lowerBody.contains("invalid");

        assert !responseBody.contains("stackTrace");
        assert !responseBody.contains("Exception");
    }

    @Test
    @Order(15)
    @DisplayName("15 Negative: Find by tags with one invalid tag")
    public void testFindByTagsInvalidFilter() {
        createPet();

        JsonPath jp = given()
                .queryParam("tags", config.tagName1)
                .queryParam("tags", "non_existent_tag_999")
                .when()
                .get("/pet/findByTags")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(400L))
                .extract().jsonPath();

        List<String> allTagNames = jp.getList("tags.flatten().name");
        assert allTagNames.contains(config.tagName1);

        List<Integer> allIds = jp.getList("id");
        assert allIds.contains(config.petId);

        deletePet();
    }

    @Test
    @Order(16)
    @DisplayName("16 Negative: Find by non-existent tag")
    public void testFindByNonExistentTag() {
        given()
                .queryParam("tags", "this_tag_does_not_exist_at_all_12345")
                .when()
                .get("/pet/findByTags")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(200L))
                .body("$", is(instanceOf(List.class)))
                .body("size()", equalTo(0));
    }

    @Test
    @Order(17)
    @DisplayName("17 Negative: Find by status with missing parameter")
    public void testFindByStatusMissingParam() {
        String responseBody = given()
                .when()
                .get("/pet/findByStatus")
                .then()
                .statusCode(anyOf(is(200), is(400)))
                .extract().asString();

        if (responseBody.trim().startsWith("[") || responseBody.trim().startsWith("{")) {
            JsonPath jp = new JsonPath(responseBody);
            if (responseBody.trim().startsWith("[")) {
                assert jp.getList("$").isEmpty();
            } else {
                assert jp.get("message") != null;
            }
        } else {
            assert !responseBody.isEmpty();
        }

        assert !responseBody.contains("Exception");
        assert !responseBody.contains("stackTrace");
    }

    @Test
    @Order(18)
    @DisplayName("18 Negative: Find by status with invalid value")
    public void testFindByStatusInvalidValue() {
        given()
                .queryParam("status", "invalid_status_xyz")
                .when()
                .get("/pet/findByStatus")
                .then()
                .statusCode(400)
                .body("message", containsString("not in the allowable values"));
    }

    @Test
    @Order(19)
    @DisplayName("19 Negative: Update pet with non-existent ID")
    public void testUpdatePetNotFound() {
        long nonExistentId = 999999999;
        String updatedName = "Ghost Pet";
        String updatedStatus = "pending";

        String responseBody = given()
                .queryParam("name", updatedName)
                .queryParam("status", updatedStatus)
                .when()
                .post("/pet/" + nonExistentId)
                .then()
                .statusCode(404)
                .extract().asString();

        String lowerBody = responseBody.toLowerCase();
        assert lowerBody.contains("not found");

        assert !responseBody.contains("stackTrace");
        assert !responseBody.contains("Exception");
    }

    @Test
    @Order(20)
    @DisplayName("20 Negative: Update pet with invalid ID format")
    public void testUpdatePetInvalidIdFormat() {
        String invalidId = "invalid-id-format";

        given()
                .queryParam("name", "Name")
                .queryParam("status", "available")
                .when()
                .post("/pet/" + invalidId)
                .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("code", equalTo(400))
                .body("message", containsString("Input error"))
                .body("message", containsString("couldn't convert"))
                .body("message", containsString("java.lang.Long"));
    }

    @Test
    @Order(21)
    @DisplayName("21 Negative: Update non-existent pet (PUT)")
    public void testUpdateNonExistentPetPut() throws IOException {
        String jsonBody = new String(Files.readAllBytes(Paths.get("src/test/resources/updatePet.json")));

        jsonBody = jsonBody
                .replace("{{id}}", "999999999")
                .replace("{{name}}", "Non Existent")
                .replace("{{status}}", "available");

        String responseBody = given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .put("/pet")
                .then()
                .statusCode(404)
                .extract().asString();

        assert responseBody.toLowerCase().contains("not found");
        assert !responseBody.contains("stackTrace");
        assert !responseBody.contains("Exception");
    }

    @Test
    @Order(22)
    @DisplayName("22 Negative: Update pet with invalid data types (PUT)")
    public void testUpdatePetInvalidDataTypes() {
        String invalidJson = """
                {
                  "id": "invalid_string_id",
                  "name": "Lupa",
                  "status": "available"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(invalidJson)
                .when()
                .put("/pet")
                .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("$", hasKey("code"))
                .body("$", hasKey("message"))
                .body("code", equalTo(400))
                .body("message", containsString("unable to convert input"))
                .body("message", containsString("io.swagger.petstore.model.Pet"));
    }

    @Test
    @Order(23)
    @DisplayName("23 Negative: ID at Int64 maximum limit")
    public void testIdAtMaximumLimit() {
        long maxId = Long.MAX_VALUE;

        given()
                .when()
                .get("/pet/" + maxId)
                .then()
                .statusCode(404);
    }

    @Test
    @Order(24)
    @DisplayName("24 Negative: Pet name with 5000 characters")
    public void testGiantPetName() {
        String giantName = "A".repeat(5000);

        String jsonBody = """
                {
                  "id": %d,
                  "name": "%s",
                  "status": "available"
                }
                """.formatted(config.petId, giantName);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/pet")
                .then()
                .statusCode(anyOf(is(200), is(400)));
    }

    @Test
    @Order(25)
    @DisplayName("25 Negative: Empty tags and empty name")
    public void testEmptyFields() {
        String jsonBody = """
                {
                  "id": %d,
                  "name": "",
                  "tags": [],
                  "status": "available"
                }
                """.formatted(config.petId);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/pet")
                .then()
                .statusCode(anyOf(is(200)));
    }

    @Test
    @Order(26)
    @DisplayName("26 Negative: SQL Injection attempt in pet name")
    public void testSqlInjectionInName() {
        String sqlInjectionPattern = "Lupa' OR '1'='1' --";

        String jsonBody = """
                {
                  "id": %d,
                  "name": "%s",
                  "status": "available"
                }
                """.formatted(config.petId, sqlInjectionPattern);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/pet")
                .then()
                .statusCode(anyOf(is(200), is(400)));
    }

    @Test
    @Order(27)
    @DisplayName("27 Negative: Data type mismatch (Boolean for String)")
    public void testDataTypeMismatch() {
        // Sending true (boolean) instead of "true" (string)
        String jsonBody = """
                {
                  "id": %d,
                  "name": true,
                  "status": "available"
                }
                """.formatted(config.petId);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/pet")
                .then()
                .statusCode(anyOf(is(200), is(400)));
    }

    @Test
    @Order(28)
    @DisplayName("28 Negative: Create pet with invalid status value")
    public void testCreatePetInvalidStatus() {
        String jsonBody = """
                {
                  "id": %d,
                  "name": "Lupa",
                  "status": "invisible"
                }
                """.formatted(config.petId);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/pet")
                .then()
                .log().status()
                .statusCode(anyOf(is(200), is(400)));

    }

    @Test
    @Order(29)
    @DisplayName("29 Negative: Structural mismatch (Object instead of Array)")
    public void testStructuralMismatchObjectForArray() {
        String jsonBody = """
                {
                  "id": %d,
                  "name": "Lupa",
                  "tags": { "id": 1, "name": "tag1" },
                  "status": "available"
                }
                """.formatted(config.petId);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/pet")
                .then()
                .statusCode(400);
    }

    @Test
    @Order(30)
    @DisplayName("30 Negative: Data type mismatch (Array for String)")
    public void testArrayForString() {
        String jsonBody = """
                {
                  "id": %d,
                  "name": ["Lupa", "OutroNome"],
                  "status": "available"
                }
                """.formatted(config.petId);

        given()
                .contentType(ContentType.JSON)
                .body(jsonBody)
                .when()
                .post("/pet")
                .then()
                .statusCode(400);
    }


    // --- METHODS ---

    public void createPet() {
        Map<String, Object> body = Map.of(
                "id", config.petId,
                "category", Map.of("id", 1, "name", config.categoryName),
                "name", config.petName,
                "photoUrls", List.of(config.photoUrl),
                "tags", List.of(Map.of("id", config.petId, "name", config.tagName1)),
                "status", config.petStatus
        );

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/pet")
                .then()
                // 1. HTTP Status Code Validation
                .statusCode(200)

                // 5. Performance Validation (Response time under 500ms)
                .time(lessThan(500L))

                // 2. Data Integrity - Validation against Config Variables
                .body("id", equalTo(config.petId))
                .body("name", equalTo(config.petName))
                .body("status", equalTo(config.petStatus))

                // 3. Complex Objects Validation (Category and Tags)
                .body("category.name", equalTo(config.categoryName))
                .body("tags.name", hasItem(config.tagName1))

                // 4. Schema and Type Validation (photoUrls is an array and not empty)
                .body("photoUrls", is(instanceOf(List.class)))
                .body("photoUrls", is(not(empty())));
    }

    public void deletePet() {
        String responseBody = given()
                .header("api_key", "special-key")
                .when()
                .delete("/pet/" + config.petId)
                .then()
                .statusCode(200)
                .extract().asString();

        if (responseBody.trim().startsWith("{")) {
            JsonPath jp = new JsonPath(responseBody);
            assert jp.getString("message").equals(String.valueOf(config.petId));
        } else {
            assert responseBody.contains("Pet deleted") || responseBody.contains(String.valueOf(config.petId));
        }
    }

    private String getPayload(Map<String, Object> values) throws IOException {
        String path = "src/test/resources/" + "updatePet.json";
        String content = Files.readString(Paths.get(path));

        for (Map.Entry<String, Object> entry : values.entrySet()) {
            content = content.replace("{{" + entry.getKey() + "}}", entry.getValue().toString());
        }

        return content;
    }

}