package com.example.monorepo.admin;

import com.example.monorepo.greeting.GreetingService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@Path("/admin")
public class AdminResource {

    @Inject
    GreetingService greetings;

    @GET
    public String admin() {
        return greetings.greet("admin", "operator");
    }
}
