package org.ivione93.secretsanta.service;

import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

import org.ivione93.secretsanta.dto.SecretSantaResponse;
import org.ivione93.secretsanta.dto.SecretSantaRequest;
import org.ivione93.secretsanta.entity.Raffle;
import org.ivione93.secretsanta.entity.SecretSanta;
import org.ivione93.secretsanta.exception.ImpossibleDrawException;

/**
 * Prepares the entities of a raffle with a random secret santa assignment (derangement) honouring
 * the directional exceptions of the request. Persistence is not done here yet.
 */
@ApplicationScoped
public class SecretSantaService {

  private static final String NO_VALID_ASSIGNMENT =
      "no valid assignment can be made with the given exceptions";

  public SecretSantaResponse generate(SecretSantaRequest request) {
    return generate(request, ThreadLocalRandom.current());
  }

  public SecretSantaResponse generate(SecretSantaRequest request, RandomGenerator random) {
    Raffle raffle = mapRaffle(request.raffle);
    List<SecretSantaRequest.Participant> participants = request.participants;
    List<SecretSanta> assignments = mapParticipants(participants);
    int[] friendIndexes = assignFriends(participants, request.exceptions, random);
    for (int i = 0; i < assignments.size(); i++) {
      assignments.get(i).friendId = participants.get(friendIndexes[i]).id;
    }
    return new SecretSantaResponse(raffle, assignments);
  }

  private Raffle mapRaffle(SecretSantaRequest.Raffle source) {
    Raffle raffle = new Raffle();
    raffle.raffleId = null;
    raffle.name = source.name;
    raffle.raffleDate = source.date;
    raffle.creationDate = Instant.now();
    raffle.place = source.place;
    raffle.maxAmount = source.maxAmount;
    return raffle;
  }

  private List<SecretSanta> mapParticipants(List<SecretSantaRequest.Participant> participants) {
    List<SecretSanta> assignments = new ArrayList<>(participants.size());
    for (SecretSantaRequest.Participant participant : participants) {
      SecretSanta secretSanta = new SecretSanta();
      secretSanta.raffleId = null;
      secretSanta.personId = participant.id;
      secretSanta.name = participant.name;
      secretSanta.email = participant.email;
      assignments.add(secretSanta);
    }
    return assignments;
  }

  /**
   * Returns, for each participant (by index), the index of the participant they must gift to.
   *
   * <p>Randomised backtracking: for every participant the candidate destinations (everyone but
   * themselves, minus the forbidden exceptions) are shuffled and then tried one by one, marking
   * used destinations. Because every permutation of allowed destinations is eventually explored,
   * the search is exhaustive: if a valid derangement exists it will be found, otherwise an {@link
   * ImpossibleDrawException} is raised.
   */
  private int[] assignFriends(
      List<SecretSantaRequest.Participant> participants,
      List<SecretSantaRequest.ExceptionPair> exceptions,
      RandomGenerator random) {
    int size = participants.size();
    Map<Long, Set<Long>> forbidden = forbiddenDestinations(participants, exceptions);
    List<List<Integer>> candidates = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      List<Integer> allowed = new ArrayList<>(size);
      for (int j = 0; j < size; j++) {
        if (i == j) {
          continue;
        }
        if (forbidden
            .getOrDefault(participants.get(i).id, Collections.emptySet())
            .contains(participants.get(j).id)) {
          continue;
        }
        allowed.add(j);
      }
      shuffle(allowed, random);
      candidates.add(allowed);
    }

    int[] friendIndexes = new int[size];
    boolean[] used = new boolean[size];
    if (!backtrack(0, used, candidates, friendIndexes)) {
      throw new ImpossibleDrawException(NO_VALID_ASSIGNMENT);
    }
    return friendIndexes;
  }

  private boolean backtrack(
      int index, boolean[] used, List<List<Integer>> candidates, int[] friendIndexes) {
    if (index == candidates.size()) {
      return true;
    }
    for (int candidate : candidates.get(index)) {
      if (used[candidate]) {
        continue;
      }
      used[candidate] = true;
      friendIndexes[index] = candidate;
      if (backtrack(index + 1, used, candidates, friendIndexes)) {
        return true;
      }
      used[candidate] = false;
    }
    return false;
  }

  private <T> void shuffle(List<T> list, RandomGenerator random) {
    for (int i = list.size() - 1; i > 0; i--) {
      int j = random.nextInt(i + 1);
      T tmp = list.get(i);
      list.set(i, list.get(j));
      list.set(j, tmp);
    }
  }

  private Map<Long, Set<Long>> forbiddenDestinations(
      List<SecretSantaRequest.Participant> participants,
      List<SecretSantaRequest.ExceptionPair> exceptions) {
    Map<Long, Set<Long>> forbidden = new HashMap<>();
    if (exceptions == null) {
      return forbidden;
    }
    Set<Long> participantIds = new HashSet<>();
    for (SecretSantaRequest.Participant participant : participants) {
      participantIds.add(participant.id);
    }
    for (SecretSantaRequest.ExceptionPair pair : exceptions) {
      // Exceptions are directional and reference existing participants (already validated).
      if (participantIds.contains(pair.first) && participantIds.contains(pair.second)) {
        forbidden.computeIfAbsent(pair.first, id -> new HashSet<>()).add(pair.second);
      }
    }
    return forbidden;
  }
}
