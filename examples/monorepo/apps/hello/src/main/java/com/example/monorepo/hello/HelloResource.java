package com.example.monorepo.hello;

import com.example.monorepo.greeting.GreetingService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

@Path("/hello")
public class HelloResource {

    @Inject
    GreetingService greetings;

    @GET
    @Path("/{name}")
    public String hello(@PathParam("name") String name) {
        return greetings.greet("hello", name);
    }
}
