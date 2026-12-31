package org.ivione93.secretsanta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.ivione93.secretsanta.dto.SecretSantaResponse;
import org.ivione93.secretsanta.dto.SecretSantaRequest;
import org.ivione93.secretsanta.dto.SecretSantaRequest.ExceptionPair;
import org.ivione93.secretsanta.dto.SecretSantaRequest.Participant;
import org.ivione93.secretsanta.entity.SecretSanta;
import org.ivione93.secretsanta.exception.ImpossibleDrawException;
import org.junit.jupiter.api.Test;

class SecretSantaServiceTest {

  private static final String NO_VALID_ASSIGNMENT =
      "no valid assignment can be made with the given exceptions";
  private static final int ITERATIONS = 200;

  private final SecretSantaService service = new SecretSantaService();

  @Test
  void mapsRaffleFromRequest() {
    SecretSantaRequest request = request(List.of(1L, 2L, 3L, 4L), List.of(pair(1L, 2L)));
    request.raffle.name = "Amigo invisible familia García";
    request.raffle.date = LocalDate.of(2026, 1, 6);
    request.raffle.place = "Residencial América";
    request.raffle.maxAmount = new BigDecimal("60.00");

    Instant before = Instant.now();
    SecretSantaResponse draw = service.generate(request);
    Instant after = Instant.now();

    assertNull(draw.raffle().raffleId, "the raffle is not persisted yet");
    assertEquals("Amigo invisible familia García", draw.raffle().name);
    assertEquals(LocalDate.of(2026, 1, 6), draw.raffle().raffleDate);
    assertEquals("Residencial América", draw.raffle().place);
    assertEquals(new BigDecimal("60.00"), draw.raffle().maxAmount);
    assertNotNull(draw.raffle().creationDate);
    assertFalse(
        draw.raffle().creationDate.isBefore(before), "creationDate must not be in the past");
    assertFalse(
        draw.raffle().creationDate.isAfter(after), "creationDate must not be in the future");
  }

  @Test
  void mapsParticipantsInOrder() {
    List<Long> ids = List.of(1L, 2L, 3L, 4L);
    SecretSantaRequest request = request(ids, List.of(pair(1L, 2L), pair(2L, 1L)));

    SecretSantaResponse draw = service.generate(request);

    assertEquals(request.participants.size(), draw.assignments().size());
    for (int i = 0; i < request.participants.size(); i++) {
      Participant source = request.participants.get(i);
      SecretSanta target = draw.assignments().get(i);
      assertNull(target.raffleId, "assignments are not persisted yet");
      assertEquals(source.id, target.personId);
      assertEquals(source.name, target.name);
      assertEquals(source.email, target.email);
      assertNotNull(target.friendId);
    }
  }

  @Test
  void producesBijectiveDerangementHonouringExceptions() {
    SecretSantaRequest request =
        request(
            List.of(1L, 2L, 3L, 4L),
            List.of(pair(1L, 2L), pair(2L, 1L), pair(3L, 4L), pair(4L, 3L)));

    for (int i = 0; i < ITERATIONS; i++) {
      assertValidDraw(request, service.generate(request));
    }
  }

  @Test
  void findsSolutionInRestrictedPossibleCase() {
    SecretSantaRequest request =
        request(List.of(1L, 2L, 3L, 4L), List.of(pair(1L, 2L), pair(2L, 1L)));

    for (int i = 0; i < ITERATIONS; i++) {
      assertValidDraw(request, service.generate(request));
    }
  }

  @Test
  void findsSoleSolutionWithOneDirectionalException() {
    // With 3 participants and only [1,2] forbidden, the unique valid draw is 1->3, 2->1, 3->2.
    // It also proves exceptions are directional: [1,2] does not forbid 2->1.
    SecretSantaRequest request = request(List.of(1L, 2L, 3L), List.of(pair(1L, 2L)));

    for (int i = 0; i < ITERATIONS; i++) {
      SecretSantaResponse draw = service.generate(request);
      assertValidDraw(request, draw);
      Map<Long, Long> friendByPerson = friendByPerson(draw);
      assertEquals(Long.valueOf(3L), friendByPerson.get(1L));
      assertEquals(Long.valueOf(1L), friendByPerson.get(2L));
      assertEquals(Long.valueOf(2L), friendByPerson.get(3L));
    }
  }

  @Test
  void sameSeedProducesSameAssignment() {
    SecretSantaRequest request =
        request(
            List.of(1L, 2L, 3L, 4L),
            List.of(pair(1L, 2L), pair(2L, 1L), pair(3L, 4L), pair(4L, 3L)));

    SecretSantaResponse first = service.generate(request, new Random(42L));
    SecretSantaResponse second = service.generate(request, new Random(42L));

    assertEquals(friendByPerson(first), friendByPerson(second));
    assertValidDraw(request, first);
    assertValidDraw(request, second);
  }

  @Test
  void throwsImpossibleDrawForTwoParticipants() {
    SecretSantaRequest request = request(List.of(1L, 2L), List.of(pair(1L, 2L), pair(2L, 1L)));

    ImpossibleDrawException exception =
        assertThrows(ImpossibleDrawException.class, () -> service.generate(request));
    assertEquals(NO_VALID_ASSIGNMENT, exception.getMessage());
  }

  @Test
  void throwsImpossibleDrawForThreeParticipants() {
    SecretSantaRequest request = request(List.of(1L, 2L, 3L), List.of(pair(1L, 2L), pair(2L, 1L)));

    ImpossibleDrawException exception =
        assertThrows(ImpossibleDrawException.class, () -> service.generate(request));
    assertEquals(NO_VALID_ASSIGNMENT, exception.getMessage());
  }

  @Test
  void generatesValidDrawWithNullExceptions() {
    SecretSantaRequest request = request(List.of(1L, 2L, 3L, 4L), null);

    for (int i = 0; i < ITERATIONS; i++) {
      assertValidDraw(request, service.generate(request));
    }
  }

  @Test
  void generatesValidDrawWithEmptyExceptions() {
    SecretSantaRequest request = request(List.of(1L, 2L, 3L, 4L), List.of());

    for (int i = 0; i < ITERATIONS; i++) {
      assertValidDraw(request, service.generate(request));
    }
  }

  @Test
  void ignoresExceptionReferencingUnknownParticipant() {
    // Unknown ids are rejected by the request validation; the service skips them defensively,
    // so [1,99] must add no real restriction: with participants {1,2,3} participant 1 must still
    // be able to gift both 2 and 3. Seeds are swept in pairs (s, s ^ 2^47): java.util.Random
    // mixes that bit into the first nextInt(2) of the candidate shuffle, so each pair explores
    // opposite candidate orders for participant 1 and both possible friends are observed. Fixed
    // seeds make the result deterministic, so the test can never fail intermittently.
    SecretSantaRequest request =
        request(List.of(1L, 2L, 3L), List.of(pair(1L, 99L), pair(99L, 1L)));

    Set<Long> friendsOfOne = new HashSet<>();
    for (long i = 0; i < ITERATIONS / 2; i++) {
      long seed = i * 1_000_000_000_000L;
      for (long pairedSeed : new long[] {seed, seed ^ (1L << 47)}) {
        SecretSantaResponse draw = service.generate(request, new Random(pairedSeed));
        assertValidDraw(request, draw);
        friendsOfOne.add(friendByPerson(draw).get(1L));
      }
    }

    assertEquals(
        Set.of(2L, 3L),
        friendsOfOne,
        "the unknown id 99 must not restrict who participant 1 can gift");
  }

  private static void assertValidDraw(SecretSantaRequest request, SecretSantaResponse draw) {
    List<SecretSanta> assignments = draw.assignments();
    assertEquals(request.participants.size(), assignments.size());

    List<Long> personIds = request.participants.stream().map(p -> p.id).sorted().toList();
    List<Long> friendIds = assignments.stream().map(a -> a.friendId).sorted().toList();
    assertEquals(personIds, friendIds, "every participant must be assigned exactly once");

    Map<Long, Long> friendByPerson = friendByPerson(draw);
    for (SecretSanta assignment : assignments) {
      assertNull(assignment.raffleId, "assignments are not persisted yet");
      assertNotEquals(assignment.personId, assignment.friendId, "nobody may gift themselves");
    }

    if (request.exceptions != null) {
      for (ExceptionPair exception : request.exceptions) {
        Long friend = friendByPerson.get(exception.first);
        if (friend != null) {
          assertNotEquals(
              exception.second,
              friend,
              "exception [" + exception.first + ", " + exception.second + "] must be honoured");
        }
      }
    }
  }

  private static Map<Long, Long> friendByPerson(SecretSantaResponse draw) {
    Map<Long, Long> friendByPerson = new HashMap<>();
    for (SecretSanta assignment : draw.assignments()) {
      friendByPerson.put(assignment.personId, assignment.friendId);
    }
    return friendByPerson;
  }

  private static SecretSantaRequest request(
      List<Long> participantIds, List<ExceptionPair> exceptions) {
    SecretSantaRequest request = new SecretSantaRequest();
    request.raffle = new SecretSantaRequest.Raffle();
    request.raffle.name = "Amigo invisible familia García";
    request.raffle.date = LocalDate.now().plusDays(7);
    request.raffle.place = "Residencial América";
    request.raffle.maxAmount = new BigDecimal("60.00");

    List<Participant> participants = new ArrayList<>();
    for (Long id : participantIds) {
      participants.add(participant(id, "Participant " + id, "participant" + id + "@email.es"));
    }
    request.participants = participants;
    request.exceptions = exceptions;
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
