package com.app.pomodoro.task;

public record TaskResponse(
        Long id,
        String name,
        int focusMin,
        int shortBreakMin,
        int longBreakMin,
        int cyclesUntilLongBreak,
        int completedCycles) {

    static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getName(),
                task.getFocusMin(),
                task.getShortBreakMin(),
                task.getLongBreakMin(),
                task.getCyclesUntilLongBreak(),
                task.getCompletedCycles());
    }
}
