package com.mipt.sre.greeting.api;

import com.mipt.sre.greeting.config.RuntimeIdentity;
import com.mipt.sre.greeting.service.GreetingFeature;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
public class FeatureAdminController {
    private final GreetingFeature feature;
    private final RuntimeIdentity identity;

    public FeatureAdminController(GreetingFeature feature, RuntimeIdentity identity) {
        this.feature = feature;
        this.identity = identity;
    }

    @GetMapping("/admin/feature")
    public Map<String, Object> featureStatus(
            @RequestParam(name = "enabled", required = false) String requestedState) {

        if (requestedState != null) {
            if ("true".equals(requestedState)) {
                feature.change(true);
            } else if ("false".equals(requestedState)) {
                feature.change(false);
            } else {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "enabled must be 'true' or 'false'"
                );
            }
        }

        return Map.of(
                "feature", "new-greeting",
                "enabled", feature.isActive(),
                "pod", identity.podName()
        );
    }
}
