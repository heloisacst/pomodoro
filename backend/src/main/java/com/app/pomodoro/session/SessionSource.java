package com.app.pomodoro.session;

import com.app.pomodoro.common.LowercaseEnumConverter;
import jakarta.persistence.Converter;

public enum SessionSource {
    TIMER, MANUAL;

    @Converter(autoApply = true)
    public static class JpaConverter extends LowercaseEnumConverter<SessionSource> {

        public JpaConverter() {
            super(SessionSource.class);
        }
    }
}
