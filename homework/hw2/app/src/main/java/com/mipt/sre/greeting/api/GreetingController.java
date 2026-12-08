package com.mipt.sre.greeting.api;

import com.mipt.sre.greeting.config.RuntimeIdentity;
import com.mipt.sre.greeting.service.GreetingFeature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GreetingController {
    private final GreetingFeature feature;
    private final RuntimeIdentity identity;
    private final String version;

    public GreetingController(
            GreetingFeature feature,
            RuntimeIdentity identity,
            @Value("${app.version}") String version) {
        this.feature = feature;
        this.identity = identity;
        this.version = version;
    }

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "message", "hello",
                "version", version,
                "pod", identity.podName()
        );
    }

    @GetMapping("/message")
    public Map<String, Object> message() {
        boolean enabled = feature.isActive();
        return Map.of(
                "message", feature.textFor(enabled),
                "newGreeting", enabled,
                "version", version,
                "pod", identity.podName()
        );
    }
}
