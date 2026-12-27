package org.ivione93.secretsanta.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.ivione93.secretsanta.validation.ValidSecretSantaRequest;

@RegisterForReflection
@ValidSecretSantaRequest
public class SecretSantaRequest {

  @NotNull @Valid public Raffle raffle;

  @NotNull
  @Size(min = 2, message = "Min 2 participants")
  public List<@Valid Participant> participants;

  public List<@Valid ExceptionPair> exceptions;

  @Override
  public String toString() {
    return "SecretSantaRequest{"
        + "raffle="
        + raffle
        + ", participants="
        + participants
        + ", exceptions="
        + exceptions
        + '}';
  }

  public static class Raffle {

    @NotBlank
    @Size(max = 100)
    public String name;

    @NotNull
    @FutureOrPresent
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy/MM/dd")
    public LocalDate date;

    @NotBlank
    @Size(max = 100)
    public String place;

    @NotNull
    @Positive
    @Digits(integer = 4, fraction = 2)
    public BigDecimal maxAmount;

    @Override
    public String toString() {
      return "Raffle{"
          + "name='"
          + name
          + '\''
          + ", date="
          + date
          + ", place='"
          + place
          + '\''
          + ", maxAmount="
          + maxAmount
          + '}';
    }
  }

  public static class Participant {

    @NotNull public Long id;

    @NotBlank
    @Size(max = 100)
    public String name;

    @NotBlank
    @Email
    @Size(max = 100)
    public String email;

    @Override
    public String toString() {
      return "Participant{"
          + "id="
          + id
          + ", name='"
          + name
          + '\''
          + ", email='"
          + email
          + '\''
          + '}';
    }
  }

  @JsonFormat(shape = JsonFormat.Shape.ARRAY)
  public static class ExceptionPair {
    @NotNull public Long first;
    @NotNull public Long second;

    @Override
    public String toString() {
      return "ExceptionPair{" + "first=" + first + ", second=" + second + '}';
    }
  }
}
