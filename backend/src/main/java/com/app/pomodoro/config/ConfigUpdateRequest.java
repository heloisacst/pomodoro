package com.app.pomodoro.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ConfigUpdateRequest(
        @NotNull @Positive @Max(600) Integer defaultFocusMin,
        @NotNull @Positive @Max(600) Integer defaultShortBreakMin,
        @NotNull @Positive @Max(600) Integer defaultLongBreakMin,
        @NotNull @Positive @Max(50) Integer defaultCyclesUntilLongBreak,
        @NotNull Boolean overtimeEnabled) {
}
