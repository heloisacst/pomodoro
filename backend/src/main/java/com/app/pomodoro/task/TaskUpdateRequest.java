package com.app.pomodoro.task;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TaskUpdateRequest(
        @NotBlank @Size(max = 250) String name,
        @NotNull @Positive @Max(600) Integer focusMin,
        @NotNull @Positive @Max(600) Integer shortBreakMin,
        @NotNull @Positive @Max(600) Integer longBreakMin,
        @NotNull @Positive @Max(50) Integer cyclesUntilLongBreak) {
}
