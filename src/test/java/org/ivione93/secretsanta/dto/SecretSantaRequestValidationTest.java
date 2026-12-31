package org.ivione93.secretsanta.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.ivione93.secretsanta.dto.SecretSantaRequest.ExceptionPair;
import org.ivione93.secretsanta.dto.SecretSantaRequest.Participant;
import org.ivione93.secretsanta.dto.SecretSantaRequest.Raffle;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SecretSantaRequestValidationTest {

  private static Validator validator;

  @BeforeAll
  static void beforeAll() {
    validator = Validation.buildDefaultValidatorFactory().getValidator();
  }

  @Test
  void acceptsValidRequest() {
    assertTrue(validator.validate(validRequest()).isEmpty());
  }

  @Test
  void rejectsMissingRaffle() {
    SecretSantaRequest request = validRequest();
    request.raffle = null;
    assertPaths(request, "raffle");
  }

  @Test
  void rejectsBlankRaffleNameAndPlace() {
    SecretSantaRequest request = validRequest();
    request.raffle.name = " ";
    request.raffle.place = "";
    assertPaths(request, "raffle.name", "raffle.place");
  }

  @Test
  void rejectsDateInThePast() {
    SecretSantaRequest request = validRequest();
    request.raffle.date = LocalDate.now().minusDays(1);
    assertPaths(request, "raffle.date");
  }

  @Test
  void rejectsNotPositiveMaxAmount() {
    SecretSantaRequest request = validRequest();
    request.raffle.maxAmount = BigDecimal.ZERO;
    assertPaths(request, "raffle.maxAmount");
  }

  @Test
  void rejectsMaxAmountOverDatabasePrecision() {
    SecretSantaRequest request = validRequest();
    request.raffle.maxAmount = new BigDecimal("12345.00");
    assertPaths(request, "raffle.maxAmount");
  }

  @Test
  void rejectsMissingParticipants() {
    SecretSantaRequest request = validRequest();
    request.participants = null;
    assertPaths(request, "participants");
  }

  @Test
  void rejectsLessThanTwoParticipants() {
    SecretSantaRequest request = validRequest();
    request.participants = List.of(participant(1L, "Iván", "ivan@email.es"));
    request.exceptions = null;
    assertPaths(request, "participants");
  }

  @Test
  void rejectsBlankParticipantNameAndInvalidEmail() {
    SecretSantaRequest request = validRequest();
    request.participants.get(0).name = " ";
    request.participants.get(1).email = "not-an-email";
    assertPaths(request, "participants[0].name", "participants[1].email");
  }

  @Test
  void rejectsDuplicatedParticipantIds() {
    SecretSantaRequest request = validRequest();
    request.participants.get(2).id = 1L;
    assertMessages(request, "participant id 1 is duplicated");
  }

  @Test
  void rejectsMissingExceptionParticipants() {
    SecretSantaRequest request = validRequest();
    ExceptionPair pair = new ExceptionPair();
    pair.first = 1L;
    request.exceptions = List.of(pair);
    assertPaths(request, "exceptions[0].second");
  }

  @Test
  void rejectsExceptionExcludingParticipantFromThemselves() {
    SecretSantaRequest request = validRequest();
    request.exceptions = List.of(pair(2L, 2L));
    assertMessages(request, "participant 2 cannot be excluded from themselves");
  }

  @Test
  void rejectsExceptionWithUnknownParticipant() {
    SecretSantaRequest request = validRequest();
    request.exceptions = List.of(pair(1L, 99L));
    assertMessages(request, "exception [1, 99] references a participant that does not exist");
  }

  @Test
  void rejectsNullParticipantElement() {
    SecretSantaRequest request = validRequest();
    request.participants = Arrays.asList(null, participant(4L, "Javi", "javi@email.es"));
    request.exceptions = List.of();
    assertPaths(request, "participants[0]");
  }

  @Test
  void rejectsNullParticipantElementAtSecondPosition() {
    SecretSantaRequest request = validRequest();
    request.participants = Arrays.asList(participant(1L, "Iván", "ivan@email.es"), null);
    request.exceptions = List.of();
    assertPaths(request, "participants[1]");
  }

  @Test
  void rejectsNullParticipantElementAccumulatingWithMinParticipantsViolation() {
    SecretSantaRequest request = validRequest();
    request.participants = Arrays.asList((Participant) null);
    request.exceptions = List.of();
    assertPaths(request, "participants[0]", "participants");
  }

  @Test
  void rejectsNullExceptionElement() {
    SecretSantaRequest request = validRequest();
    request.exceptions = Arrays.asList(null, pair(1L, 2L));
    assertPaths(request, "exceptions[0]");
  }

  @Test
  void rejectsNullExceptionElementAtSecondPosition() {
    SecretSantaRequest request = validRequest();
    request.exceptions = Arrays.asList(pair(1L, 2L), null);
    assertPaths(request, "exceptions[1]");
  }

  private static void assertPaths(SecretSantaRequest request, String... expectedPaths) {
    Set<String> paths =
        validator.validate(request).stream()
            .map(violation -> violation.getPropertyPath().toString())
            .collect(Collectors.toSet());
    for (String path : expectedPaths) {
      assertTrue(paths.contains(path), "expected a violation on " + path + " but got " + paths);
    }
  }

  private static void assertMessages(SecretSantaRequest request, String... expectedMessages) {
    Set<String> messages =
        validator.validate(request).stream()
            .map(violation -> violation.getMessage())
            .collect(Collectors.toSet());
    for (String message : expectedMessages) {
      assertTrue(messages.contains(message), "expected violation '" + message + "' but got " + messages);
    }
  }

  private static SecretSantaRequest validRequest() {
    SecretSantaRequest request = new SecretSantaRequest();
    request.raffle = new Raffle();
    request.raffle.name = "Amigo invisible familia García";
    request.raffle.date = LocalDate.now().plusDays(7);
    request.raffle.place = "Residencial América";
    request.raffle.maxAmount = new BigDecimal("60.00");
    request.participants =
        List.of(
            participant(1L, "Iván", "ivan@email.es"),
            participant(2L, "Lourdes", "lourdes@email.es"),
            participant(3L, "Mario", "mario@email.es"));
    request.exceptions = List.of(pair(1L, 2L), pair(2L, 1L));
    return request;
  }

  private static Participant participant(Long id, String name, String email) {
    Participant participant = new Participant();
    participant.id = id;
    participant.name = name;
    participant.email = email;
    return participant;
  }

  private static ExceptionPair pair(Long first, Long second) {
    ExceptionPair pair = new ExceptionPair();
    pair.first = first;
    pair.second = second;
    return pair;
  }
}
