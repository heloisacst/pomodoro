package com.app.pomodoro.day;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;

@Embeddable
public record DayId(Long userId, LocalDate date) implements Serializable {
}
