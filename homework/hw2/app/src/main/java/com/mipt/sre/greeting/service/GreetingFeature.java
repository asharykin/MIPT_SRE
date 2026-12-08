package com.mipt.sre.greeting.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class GreetingFeature {
    private final AtomicBoolean active = new AtomicBoolean(false);

    public boolean isActive() {
        return active.get();
    }

    public boolean change(boolean enabled) {
        active.set(enabled);
        return active.get();
    }

    public String textFor(boolean enabled) {
        return enabled ? "Hello! New greeting" : "hello";
    }
}
