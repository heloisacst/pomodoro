package com.app.pomodoro.config;

import com.app.pomodoro.common.NotFoundException;
import com.app.pomodoro.user.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConfigService {

    private final UserConfigRepository repository;
    private final CurrentUserProvider currentUser;

    @Transactional(readOnly = true)
    public ConfigResponse get() {
        return ConfigResponse.from(load());
    }

    @Transactional
    public ConfigResponse update(ConfigUpdateRequest request) {
        UserConfig config = load();
        config.setDefaultFocusMin(request.defaultFocusMin());
        config.setDefaultShortBreakMin(request.defaultShortBreakMin());
        config.setDefaultLongBreakMin(request.defaultLongBreakMin());
        config.setDefaultCyclesUntilLongBreak(request.defaultCyclesUntilLongBreak());
        config.setOvertimeEnabled(request.overtimeEnabled());
        return ConfigResponse.from(config);
    }

    @Transactional(readOnly = true)
    public UserConfig current() {
        return load();
    }

    private UserConfig load() {
        long userId = currentUser.userId();
        return repository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Config not found for user " + userId));
    }
}
