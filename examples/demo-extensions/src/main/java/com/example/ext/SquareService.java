package com.example.ext;

import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
public class SquareService {

    private final AtomicInteger computed = new AtomicInteger();

    @CacheResult(cacheName = "squares")
    public int square(int n) {
        computed.incrementAndGet();
        return n * n;
    }

    /** How many times square() actually ran. */
    public int computed() {
        return computed.get();
    }
}
