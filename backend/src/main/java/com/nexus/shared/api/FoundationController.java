package com.nexus.shared.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class FoundationController {

    @GetMapping("/foundation")
    public Map<String, String> foundation() {
        return Map.of(
            "name", "NEXUS",
            "phase", "8",
            "status", "beta-ready",
            "modules", "identity,content,game,couple,groups,party,analytics"
        );
    }
}
