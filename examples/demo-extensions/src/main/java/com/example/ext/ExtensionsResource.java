package com.example.ext;

import io.opentelemetry.api.trace.Span;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import java.util.Map;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * One endpoint per extension that needs no external service. CI calls each of them, so an
 * extension listed here is known to augment and work.
 */
@Path("/api/ext")
public class ExtensionsResource {

    /** Request body checked by Hibernate Validator. */
    public record Greeting(@NotBlank String name) {}

    @Inject
    TickCounter ticks;

    @Inject
    SquareService squares;

    @Inject
    FlakyService flaky;

    @Inject
    @RestClient
    SelfClient self;

    @ConfigProperty(name = "demo.source")
    String configSource;

    /** quarkus-hibernate-validator: a blank name is rejected with 400. */
    @POST
    @Path("/validate")
    public Map<String, String> validate(@Valid Greeting greeting) {
        return Map.of("hello", greeting.name());
    }

    /** quarkus-scheduler: the counter grows every second. */
    @GET
    @Path("/scheduler")
    public Map<String, Integer> scheduler() {
        return Map.of("ticks", ticks.get());
    }

    /** quarkus-cache: the second call with the same argument doesn't run the method. */
    @GET
    @Path("/cache/{n}")
    public Map<String, Integer> cache(@PathParam("n") int n) {
        int square = squares.square(n);
        return Map.of("square", square, "computed", squares.computed());
    }

    /** quarkus-smallrye-fault-tolerance: the failing call is answered by its @Fallback. */
    @GET
    @Path("/fallback")
    public Map<String, String> fallback() {
        return Map.of("answer", flaky.call());
    }

    /** quarkus-rest-client-jackson: calls this application's own /api/ext/config over HTTP. */
    @GET
    @Path("/rest-client")
    public Map<String, String> restClient() {
        return Map.of("viaRestClient", self.config().get("source"));
    }

    /** quarkus-config-yaml: the value is only set in application.yaml. */
    @GET
    @Path("/config")
    public Map<String, String> config() {
        return Map.of("source", configSource);
    }

    /** quarkus-opentelemetry: the request runs in a valid server span. */
    @GET
    @Path("/trace")
    public Map<String, Object> trace() {
        var context = Span.current().getSpanContext();
        return Map.of("valid", context.isValid(), "traceId", context.getTraceId());
    }
}
