package com.app.pomodoro.session;

import com.app.pomodoro.common.LowercaseEnumConverter;
import jakarta.persistence.Converter;

public enum SessionState {
    RUNNING, PAUSED, FINISHED;

    @Converter(autoApply = true)
    public static class JpaConverter extends LowercaseEnumConverter<SessionState> {

        public JpaConverter() {
            super(SessionState.class);
        }
    }
}
