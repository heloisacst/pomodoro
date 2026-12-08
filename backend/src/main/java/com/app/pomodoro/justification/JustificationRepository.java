package com.app.pomodoro.justification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface JustificationRepository extends JpaRepository<Justification, Long> {

    Optional<Justification> findByUserIdAndTaskIdAndDate(Long userId, Long taskId, LocalDate date);
}
