package com.app.pomodoro.config;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "config")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserConfig {

    @Id
    private Long userId;

    private int defaultFocusMin;

    private int defaultShortBreakMin;

    private int defaultLongBreakMin;

    private int defaultCyclesUntilLongBreak;

    private boolean overtimeEnabled;
}
