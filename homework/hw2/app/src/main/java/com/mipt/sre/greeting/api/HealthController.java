package com.mipt.sre.greeting.api;

import com.mipt.sre.greeting.service.ReadinessState;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final ReadinessState readiness;

    public HealthController(ReadinessState readiness) {
        this.readiness = readiness;
    }

    @GetMapping("/live")
    public ResponseEntity<String> liveness() {
        return ResponseEntity.ok("alive");
    }

    @GetMapping("/ready")
    public ResponseEntity<String> readiness() {
        if (readiness.isReady()) {
            return ResponseEntity.ok("ready");
        }
        return ResponseEntity.status(503).body("not ready");
    }

    @PostMapping("/unready")
    public ResponseEntity<String> stopReceivingTraffic() {
        readiness.markUnready();
        return ResponseEntity.ok("flag=false");
    }

    @PostMapping("/ready-on")
    public ResponseEntity<String> resumeReceivingTraffic() {
        readiness.markReady();
        return ResponseEntity.ok("flag=true");
    }
}
