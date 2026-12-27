package org.ivione93.secretsanta.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RegisterForReflection
public class SecretSantaRequest {

  @NotNull public Raffle raffle;
  @NotEmpty public List<Participant> participants;
  public List<ExceptionPair> exceptions;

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

    @NotNull
    @Size(max = 100)
    public String name;

    @NotNull @FutureOrPresent public LocalDate date;

    @NotNull
    @Size(max = 100)
    public String place;

    @Positive @NotNull public BigDecimal maxAmount;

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

    @NotNull
    @Size(max = 100)
    public String name;

    @NotNull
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
    @NotNull public Integer first;
    @NotNull public Integer second;

    @Override
    public String toString() {
      return "ExceptionPair{" + "first=" + first + ", second=" + second + '}';
    }
  }
}
