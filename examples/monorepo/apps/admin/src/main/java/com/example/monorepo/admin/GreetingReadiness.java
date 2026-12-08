package com.example.monorepo.admin;

import com.example.monorepo.greeting.GreetingService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

/** Ready once the shared library's bean is injectable. */
@Readiness
@ApplicationScoped
public class GreetingReadiness implements HealthCheck {

    @Inject
    GreetingService greetings;

    @Override
    public HealthCheckResponse call() {
        return HealthCheckResponse.named("greeting").status(greetings != null).build();
    }
}
