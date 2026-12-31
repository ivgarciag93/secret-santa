package org.ivione93.secretsanta.boundary;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
class SecretSantaApiTest {

  private static final String ENDPOINT = "/v1/secret-santa";
  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

  @Test
  void acceptsValidRequest() {
    post(validBody()).then().statusCode(200);
  }

  @Test
  void rejectsMissingRaffle() {
    Map<String, Object> body = validBody();
    body.remove("raffle");
    post(body).then().statusCode(400).body(containsString("\"field\":\"create.request.raffle\""));
  }

  @Test
  void rejectsBlankRaffleName() {
    Map<String, Object> body = validBody();
    raffle(body).put("name", " ");
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.raffle.name\""));
  }

  @Test
  void rejectsDateInThePast() {
    Map<String, Object> body = validBody();
    raffle(body).put("date", LocalDate.now().minusDays(1).format(DATE_FORMAT));
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.raffle.date\""));
  }

  @Test
  void rejectsDateInIsoFormat() {
    Map<String, Object> body = validBody();
    raffle(body).put("date", LocalDate.now().plusDays(1).toString());
    post(body).then().statusCode(400);
  }

  @Test
  void rejectsLessThanTwoParticipants() {
    Map<String, Object> body = validBody();
    body.put("participants", List.of(participant(1L, "Iván", "ivan@email.es")));
    body.put("exceptions", List.of());
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.participants\""));
  }

  @Test
  void rejectsInvalidEmail() {
    Map<String, Object> body = validBody();
    participants(body).get(1).put("email", "not-an-email");
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.participants[1].email\""));
  }

  @Test
  void rejectsDuplicatedParticipantIds() {
    Map<String, Object> body = validBody();
    participants(body).get(2).put("id", 1L);
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.participants\""))
        .body(containsString("participant id 1 is duplicated"));
  }

  @Test
  void rejectsExceptionExcludingParticipantFromThemselves() {
    Map<String, Object> body = validBody();
    body.put("exceptions", List.of(List.of(2L, 2L)));
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.exceptions\""))
        .body(containsString("participant 2 cannot be excluded from themselves"));
  }

  @Test
  void rejectsExceptionWithUnknownParticipant() {
    Map<String, Object> body = validBody();
    body.put("exceptions", List.of(List.of(1L, 99L)));
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.exceptions\""))
        .body(containsString("exception [1, 99] references a participant that does not exist"));
  }

  @Test
  void rejectsNullParticipantElement() {
    Map<String, Object> body = validBody();
    body.put("participants", Arrays.asList(null, participant(2L, "Lourdes", "lourdes@email.es")));
    body.put("exceptions", List.of());
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.participants[0]\""));
  }

  @Test
  void rejectsNullParticipantElementAtSecondPosition() {
    Map<String, Object> body = validBody();
    body.put("participants", Arrays.asList(participant(1L, "Iván", "ivan@email.es"), null));
    body.put("exceptions", List.of());
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.participants[1]\""));
  }

  @Test
  void rejectsNullParticipantElementAccumulatingWithMinParticipantsViolation() {
    Map<String, Object> body = validBody();
    body.put("participants", Collections.singletonList(null));
    body.put("exceptions", List.of());
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.participants[0]\""))
        .body(containsString("\"field\":\"create.request.participants\""));
  }

  @Test
  void rejectsNullExceptionElement() {
    Map<String, Object> body = validBody();
    body.put("exceptions", Arrays.asList(null, List.of(1L, 2L)));
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.exceptions[0]\""));
  }

  @Test
  void rejectsNullExceptionElementAtSecondPosition() {
    Map<String, Object> body = validBody();
    body.put("exceptions", Arrays.asList(List.of(1L, 2L), null));
    post(body)
        .then()
        .statusCode(400)
        .body(containsString("\"field\":\"create.request.exceptions[1]\""));
  }

  @Test
  void rejectsImpossibleDraw() {
    Map<String, Object> body = validBody();
    body.put(
        "participants",
        List.of(
            participant(1L, "Iván", "ivan@email.es"),
            participant(2L, "Lourdes", "lourdes@email.es")));
    body.put("exceptions", List.of(List.of(1L, 2L), List.of(2L, 1L)));
    post(body)
        .then()
        .statusCode(500)
        .body(containsString("no valid assignment can be made with the given exceptions"));
  }

  private static Response post(Map<String, Object> body) {
    return given().contentType(ContentType.JSON).body(body).when().post(ENDPOINT);
  }

  private static Map<String, Object> validBody() {
    Map<String, Object> raffle = new LinkedHashMap<>();
    raffle.put("name", "Amigo invisible familia García");
    raffle.put("date", LocalDate.now().plusDays(1).format(DATE_FORMAT));
    raffle.put("place", "Residencial América");
    raffle.put("maxAmount", 60.0);

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("raffle", raffle);
    body.put(
        "participants",
        List.of(
            participant(1L, "Iván", "ivan@email.es"),
            participant(2L, "Lourdes", "lourdes@email.es"),
            participant(3L, "Mario", "mario@email.es"),
            participant(4L, "Javi", "javi@email.es")));
    body.put(
        "exceptions", List.of(List.of(1L, 2L), List.of(2L, 1L), List.of(3L, 4L), List.of(4L, 3L)));
    return body;
  }

  private static Map<String, Object> participant(Long id, String name, String email) {
    Map<String, Object> participant = new LinkedHashMap<>();
    participant.put("id", id);
    participant.put("name", name);
    participant.put("email", email);
    return participant;
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> raffle(Map<String, Object> body) {
    return (Map<String, Object>) body.get("raffle");
  }

  @SuppressWarnings("unchecked")
  private static List<Map<String, Object>> participants(Map<String, Object> body) {
    return (List<Map<String, Object>>) body.get("participants");
  }
}
