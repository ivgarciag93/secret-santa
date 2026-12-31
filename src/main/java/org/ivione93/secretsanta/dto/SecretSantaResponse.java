package org.ivione93.secretsanta.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.ivione93.secretsanta.entity.Raffle;
import org.ivione93.secretsanta.entity.SecretSanta;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SecretSantaResponse(Raffle raffle, List<SecretSanta> assignments) {}
