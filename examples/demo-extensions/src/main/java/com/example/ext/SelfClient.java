package com.example.ext;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import java.util.Map;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/** Points at this application itself (quarkus.rest-client.self.url). */
@RegisterRestClient(configKey = "self")
@Path("/api/ext")
public interface SelfClient {

    /** JSON, read back into a Map by quarkus-rest-client-jackson. */
    @GET
    @Path("/config")
    Map<String, String> config();
}
