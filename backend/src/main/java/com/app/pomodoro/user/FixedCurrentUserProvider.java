package com.app.pomodoro.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class FixedCurrentUserProvider implements CurrentUserProvider {

    private final long userId;

    FixedCurrentUserProvider(@Value("${app.fixed-user-id}") long userId) {
        this.userId = userId;
    }

    @Override
    public long userId() {
        return userId;
    }
}
