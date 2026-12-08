package com.mipt.sre.greeting.config;

import org.springframework.stereotype.Component;

import java.net.InetAddress;

@Component
public class RuntimeIdentity {
    private final String podName;

    public RuntimeIdentity() {
        this.podName = resolveHostName();
    }

    public String podName() {
        return podName;
    }

    private String resolveHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception exception) {
            return "unknown";
        }
    }
}
