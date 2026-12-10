package com.app.pomodoro.task;

import com.app.pomodoro.common.NotFoundException;
import com.app.pomodoro.config.ConfigService;
import com.app.pomodoro.config.UserConfig;
import com.app.pomodoro.user.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository repository;
    private final ConfigService configService;
    private final CurrentUserProvider currentUser;

    @Transactional(readOnly = true)
    public List<TaskResponse> list() {
        return repository.findAllByUserIdAndArchivedFalseOrderByName(currentUser.userId()).stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional
    public TaskResponse create(TaskCreateRequest request) {
        UserConfig defaults = configService.current();
        Task task = Task.builder()
                .userId(currentUser.userId())
                .name(request.name().strip())
                .focusMin(Objects.requireNonNullElse(request.focusMin(), defaults.getDefaultFocusMin()))
                .shortBreakMin(Objects.requireNonNullElse(request.shortBreakMin(), defaults.getDefaultShortBreakMin()))
                .longBreakMin(Objects.requireNonNullElse(request.longBreakMin(), defaults.getDefaultLongBreakMin()))
                .cyclesUntilLongBreak(Objects.requireNonNullElse(
                        request.cyclesUntilLongBreak(), defaults.getDefaultCyclesUntilLongBreak()))
                .build();
        return TaskResponse.from(repository.save(task));
    }

    @Transactional
    public TaskResponse update(long id, TaskUpdateRequest request) {
        Task task = findActive(id);
        task.setName(request.name().strip());
        task.setFocusMin(request.focusMin());
        task.setShortBreakMin(request.shortBreakMin());
        task.setLongBreakMin(request.longBreakMin());
        task.setCyclesUntilLongBreak(request.cyclesUntilLongBreak());
        return TaskResponse.from(task);
    }

    @Transactional
    public void archive(long id) {
        findActive(id).setArchived(true);
    }

    @Transactional(readOnly = true)
    public Task findActive(long id) {
        return repository.findByIdAndUserId(id, currentUser.userId())
                .filter(task -> !task.isArchived())
                .orElseThrow(() -> new NotFoundException("Task " + id + " not found"));
    }
}
