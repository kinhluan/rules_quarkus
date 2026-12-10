package com.example.ext;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.faulttolerance.Fallback;

@ApplicationScoped
public class FlakyService {

    @Fallback(fallbackMethod = "fallback")
    public String call() {
        throw new IllegalStateException("downstream unavailable");
    }

    String fallback() {
        return "fallback";
    }
}
