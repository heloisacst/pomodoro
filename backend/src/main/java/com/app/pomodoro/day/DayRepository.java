package com.app.pomodoro.day;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DayRepository extends JpaRepository<Day, DayId> {
}
