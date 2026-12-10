package com.app.pomodoro.config;

import com.app.pomodoro.common.NotFoundException;
import com.app.pomodoro.user.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigServiceTest {

    private static final long USER_ID = 7L;

    @Mock
    private UserConfigRepository repository;

    @Mock
    private CurrentUserProvider currentUser;

    private ConfigService service;

    @BeforeEach
    void setUp() {
        when(currentUser.userId()).thenReturn(USER_ID);
        service = new ConfigService(repository, currentUser);
    }

    @Test
    void getReturnsConfigOfCurrentUser() {
        when(repository.findById(USER_ID)).thenReturn(Optional.of(config(25, 5, 15, 4, true)));

        ConfigResponse response = service.get();

        assertThat(response).isEqualTo(new ConfigResponse(25, 5, 15, 4, true));
    }

    @Test
    void updateReplacesAllFields() {
        UserConfig existing = config(25, 5, 15, 4, true);
        when(repository.findById(USER_ID)).thenReturn(Optional.of(existing));

        ConfigResponse response = service.update(new ConfigUpdateRequest(50, 10, 30, 2, false));

        assertThat(response).isEqualTo(new ConfigResponse(50, 10, 30, 2, false));
        assertThat(existing.isOvertimeEnabled()).isFalse();
        assertThat(existing.getDefaultFocusMin()).isEqualTo(50);
    }

    @Test
    void missingConfigIsNotFound() {
        when(repository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get()).isInstanceOf(NotFoundException.class);
    }

    private static UserConfig config(int focus, int shortBreak, int longBreak, int cycles, boolean overtime) {
        UserConfig config = new UserConfig();
        config.setUserId(USER_ID);
        config.setDefaultFocusMin(focus);
        config.setDefaultShortBreakMin(shortBreak);
        config.setDefaultLongBreakMin(longBreak);
        config.setDefaultCyclesUntilLongBreak(cycles);
        config.setOvertimeEnabled(overtime);
        return config;
    }
}
