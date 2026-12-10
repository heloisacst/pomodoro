package com.app.pomodoro.config;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
class ConfigController {

    private final ConfigService service;

    @GetMapping
    ConfigResponse get() {
        return service.get();
    }

    @PutMapping
    ConfigResponse update(@Valid @RequestBody ConfigUpdateRequest request) {
        return service.update(request);
    }
}
