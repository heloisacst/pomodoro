package com.app.pomodoro.session;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {

    Optional<Session> findByIdAndUserId(Long id, Long userId);

    Optional<Session> findByUserIdAndStateIn(Long userId, Collection<SessionState> states);
}
