package org.ivione93.secretsanta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "raffle")
public class Raffle {

  @Id
  @Column(name = "raffle_id")
  @NotNull
  public Long raffleId;

  @NotNull public String name;

  @Column(name = "raffle_date")
  @NotNull
  public LocalDate raffleDate;

  @Column(name = "creation_date")
  @NotNull
  public Instant creationDate;

  @NotNull
  @Column(name = "place", length = 100)
  public String place;

  @Column(name = "max_amount", precision = 6, scale = 2)
  @NotNull
  public BigDecimal maxAmount;
}
