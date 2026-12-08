package com.mipt.sre.greeting.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ReadinessState {
    private final AtomicBoolean acceptingTraffic = new AtomicBoolean(true);

    public boolean isReady() {
        return acceptingTraffic.get();
    }

    public void markReady() {
        acceptingTraffic.set(true);
    }

    public void markUnready() {
        acceptingTraffic.set(false);
    }
}
