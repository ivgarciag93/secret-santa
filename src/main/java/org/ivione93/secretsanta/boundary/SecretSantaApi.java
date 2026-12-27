package org.ivione93.secretsanta.boundary;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.ivione93.secretsanta.dto.SecretSantaRequest;

@ApplicationScoped
@Path("/v1/secret-santa")
public class SecretSantaApi {

  @POST
  public Response create(@Valid SecretSantaRequest request) {
    Log.infof("Create new Secret Santa with %s", request);
    return Response.accepted().build();
  }
}
