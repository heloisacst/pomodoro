package com.app.pomodoro.task;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TaskCreateRequest(
        @NotBlank @Size(max = 250) String name,
        @Positive @Max(600) Integer focusMin,
        @Positive @Max(600) Integer shortBreakMin,
        @Positive @Max(600) Integer longBreakMin,
        @Positive @Max(50) Integer cyclesUntilLongBreak) {
}
