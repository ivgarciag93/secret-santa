package org.ivione93.secretsanta.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.ivione93.secretsanta.entity.Raffle;

@ApplicationScoped
public class RaffleRepository implements PanacheRepositoryBase<Raffle, Long> {}
