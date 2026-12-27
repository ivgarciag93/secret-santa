package org.ivione93.secretsanta.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "secret_santa")
@IdClass(SecretSanta.IdClass.class)
public class SecretSanta {

  @Id
  @Column(name = "raffle_id")
  @NotNull
  public Long raffleId;

  @Id
  @Column(name = "person_id")
  @NotNull
  public Long personId;

  @NotNull
  @Column(name = "name", length = 100)
  public String name;

  @NotNull
  @Column(name = "email", length = 100)
  public String email;

  @Column(name = "friend_id")
  @NotNull
  public Long friendId;

  public static class IdClass implements Serializable {

    @Serial private static final long serialVersionUID = 1L;

    public Long raffleId;
    public Long personId;

    public IdClass() {}

    public IdClass(Long raffleId, Long personId) {
      this.raffleId = raffleId;
      this.personId = personId;
    }

    @Override
    public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      IdClass idClass = (IdClass) o;
      return Objects.equals(raffleId, idClass.raffleId)
          && Objects.equals(personId, idClass.personId);
    }

    @Override
    public int hashCode() {
      return Objects.hash(raffleId, personId);
    }
  }
}
