package com.app.pomodoro.session;

import com.app.pomodoro.common.LowercaseEnumConverter;
import jakarta.persistence.Converter;

public enum SessionType {
    FOCUS, SHORT_BREAK, LONG_BREAK;

    @Converter(autoApply = true)
    public static class JpaConverter extends LowercaseEnumConverter<SessionType> {

        public JpaConverter() {
            super(SessionType.class);
        }
    }
}
