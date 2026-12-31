package org.ivione93.secretsanta.boundary;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.ivione93.secretsanta.dto.SecretSantaRequest;
import org.ivione93.secretsanta.dto.SecretSantaResponse;
import org.ivione93.secretsanta.service.SecretSantaService;

@ApplicationScoped
@Path("/v1/secret-santa")
public class SecretSantaApi {

  @Inject SecretSantaService service;

  @POST
  public SecretSantaResponse create(@Valid SecretSantaRequest request) {
    Log.infof("Call to create new Secret Santa with %s", request);
    return service.generate(request);
  }
}
