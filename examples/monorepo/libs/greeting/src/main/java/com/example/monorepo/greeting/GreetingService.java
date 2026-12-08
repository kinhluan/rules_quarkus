package com.example.monorepo.greeting;

import jakarta.enterprise.context.ApplicationScoped;

/** A CDI bean in a shared library, injected by more than one application. */
@ApplicationScoped
public class GreetingService {

    public String greet(String app, String name) {
        return "Hello " + name + ", from " + app + "!";
    }
}
