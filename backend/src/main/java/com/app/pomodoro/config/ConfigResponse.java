package com.app.pomodoro.config;

public record ConfigResponse(
        int defaultFocusMin,
        int defaultShortBreakMin,
        int defaultLongBreakMin,
        int defaultCyclesUntilLongBreak,
        boolean overtimeEnabled) {

    static ConfigResponse from(UserConfig config) {
        return new ConfigResponse(
                config.getDefaultFocusMin(),
                config.getDefaultShortBreakMin(),
                config.getDefaultLongBreakMin(),
                config.getDefaultCyclesUntilLongBreak(),
                config.isOvertimeEnabled());
    }
}
