package org.ivione93.secretsanta.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import org.ivione93.secretsanta.entity.SecretSanta;

@ApplicationScoped
public class SecretSantaRepository
    implements PanacheRepositoryBase<SecretSanta, SecretSanta.IdClass> {}
