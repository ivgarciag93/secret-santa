package org.ivione93.secretsanta.validation;

import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.HashSet;
import java.util.Set;
import org.ivione93.secretsanta.dto.SecretSantaRequest;
import org.ivione93.secretsanta.dto.SecretSantaRequest.ExceptionPair;
import org.ivione93.secretsanta.dto.SecretSantaRequest.Participant;

@RegisterForReflection
public class SecretSantaRequestValidator
    implements ConstraintValidator<ValidSecretSantaRequest, SecretSantaRequest> {

  @Override
  public boolean isValid(SecretSantaRequest request, ConstraintValidatorContext context) {
    if (request == null) {
      return true;
    }
    context.disableDefaultConstraintViolation();
    boolean valid = checkNullElements(request, context);
    valid &= checkDuplicatedParticipantIds(request, context);
    return checkExceptions(request, context) && valid;
  }

  private boolean checkNullElements(
      SecretSantaRequest request, ConstraintValidatorContext context) {
    boolean valid = true;
    if (request.participants != null) {
      for (int i = 0; i < request.participants.size(); i++) {
        if (request.participants.get(i) == null) {
          addIndexedViolation(context, "participants", i);
          valid = false;
        }
      }
    }
    if (request.exceptions != null) {
      for (int i = 0; i < request.exceptions.size(); i++) {
        if (request.exceptions.get(i) == null) {
          addIndexedViolation(context, "exceptions", i);
          valid = false;
        }
      }
    }
    return valid;
  }

  private static void addIndexedViolation(
      ConstraintValidatorContext context, String property, int index) {
    context
        .buildConstraintViolationWithTemplate("{jakarta.validation.constraints.NotNull.message}")
        .addPropertyNode(property)
        .addBeanNode()
        .inIterable()
        .atIndex(index)
        .addConstraintViolation();
  }

  private boolean checkDuplicatedParticipantIds(
      SecretSantaRequest request, ConstraintValidatorContext context) {
    if (request.participants == null) {
      return true;
    }
    boolean valid = true;
    Set<Long> participantIds = new HashSet<>();
    for (Participant participant : request.participants) {
      if (participant == null || participant.id == null) {
        continue;
      }
      if (!participantIds.add(participant.id)) {
        addViolation(
            context, "participants", "participant id %d is duplicated".formatted(participant.id));
        valid = false;
      }
    }
    return valid;
  }

  private boolean checkExceptions(SecretSantaRequest request, ConstraintValidatorContext context) {
    if (request.exceptions == null) {
      return true;
    }
    Set<Long> participantIds = participantIds(request);
    boolean valid = true;
    for (ExceptionPair pair : request.exceptions) {
      if (pair == null || pair.first == null || pair.second == null) {
        continue;
      }
      if (pair.first.equals(pair.second)) {
        addViolation(
            context,
            "exceptions",
            "participant %d cannot be excluded from themselves".formatted(pair.first));
        valid = false;
      } else if (!participantIds.isEmpty()
          && (!participantIds.contains(pair.first) || !participantIds.contains(pair.second))) {
        addViolation(
            context,
            "exceptions",
            "exception [%d, %d] references a participant that does not exist"
                .formatted(pair.first, pair.second));
        valid = false;
      }
    }
    return valid;
  }

  private static Set<Long> participantIds(SecretSantaRequest request) {
    Set<Long> participantIds = new HashSet<>();
    if (request.participants == null) {
      return participantIds;
    }
    for (Participant participant : request.participants) {
      if (participant != null && participant.id != null) {
        participantIds.add(participant.id);
      }
    }
    return participantIds;
  }

  private static void addViolation(
      ConstraintValidatorContext context, String property, String message) {
    context
        .buildConstraintViolationWithTemplate(message)
        .addPropertyNode(property)
        .addConstraintViolation();
  }
}
