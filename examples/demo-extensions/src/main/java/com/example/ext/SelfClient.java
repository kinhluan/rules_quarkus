package com.example.ext;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/** Points at this application itself (quarkus.rest-client.self.url). */
@RegisterRestClient(configKey = "self")
public interface SelfClient {

    @GET
    @Path("/hello")
    String hello();
}
