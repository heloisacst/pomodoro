package com.app.pomodoro.day;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Day {

    @EmbeddedId
    private DayId id;

    private boolean closed;

    public Day(DayId id) {
        this.id = id;
    }
}
