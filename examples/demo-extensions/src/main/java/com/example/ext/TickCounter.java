package com.example.ext;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.concurrent.atomic.AtomicInteger;

@ApplicationScoped
public class TickCounter {

    private final AtomicInteger ticks = new AtomicInteger();

    @Scheduled(every = "1s")
    void tick() {
        ticks.incrementAndGet();
    }

    public int get() {
        return ticks.get();
    }
}
