package com.app.pomodoro.task;

import com.app.pomodoro.common.NotFoundException;
import com.app.pomodoro.config.ConfigService;
import com.app.pomodoro.config.UserConfig;
import com.app.pomodoro.user.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final long USER_ID = 7L;

    @Mock
    private TaskRepository repository;

    @Mock
    private ConfigService configService;

    @Mock
    private CurrentUserProvider currentUser;

    private TaskService service;

    @BeforeEach
    void setUp() {
        when(currentUser.userId()).thenReturn(USER_ID);
        service = new TaskService(repository, configService, currentUser);
    }

    @Test
    void createFillsMissingTimesFromConfigDefaults() {
        stubDefaults(25, 5, 15, 4);
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = service.create(new TaskCreateRequest("Course", null, null, null, null));

        assertThat(response.focusMin()).isEqualTo(25);
        assertThat(response.shortBreakMin()).isEqualTo(5);
        assertThat(response.longBreakMin()).isEqualTo(15);
        assertThat(response.cyclesUntilLongBreak()).isEqualTo(4);
        assertThat(response.completedCycles()).isZero();
    }

    @Test
    void createKeepsTimesGivenInRequest() {
        stubDefaults(25, 5, 15, 4);
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = service.create(new TaskCreateRequest("Work", 50, null, 30, 2));

        assertThat(response.focusMin()).isEqualTo(50);
        assertThat(response.shortBreakMin()).isEqualTo(5);
        assertThat(response.longBreakMin()).isEqualTo(30);
        assertThat(response.cyclesUntilLongBreak()).isEqualTo(2);
    }

    @Test
    void createAssignsCurrentUserAndStripsName() {
        stubDefaults(25, 5, 15, 4);
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(new TaskCreateRequest("  House  ", null, null, null, null));

        ArgumentCaptor<Task> saved = ArgumentCaptor.forClass(Task.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(saved.getValue().getName()).isEqualTo("House");
        assertThat(saved.getValue().isArchived()).isFalse();
    }

    @Test
    void listReturnsActiveTasksOfCurrentUser() {
        when(repository.findAllByUserIdAndArchivedFalseOrderByName(USER_ID))
                .thenReturn(List.of(task(1L, "Course"), task(2L, "Work")));

        List<TaskResponse> tasks = service.list();

        assertThat(tasks).extracting(TaskResponse::name).containsExactly("Course", "Work");
    }

    @Test
    void updateReplacesNameAndTimesButKeepsCompletedCycles() {
        Task existing = task(1L, "Old");
        existing.setCompletedCycles(3);
        when(repository.findByIdAndUserId(1L, USER_ID)).thenReturn(Optional.of(existing));

        TaskResponse response = service.update(1L, new TaskUpdateRequest(" New ", 40, 8, 20, 3));

        assertThat(response.name()).isEqualTo("New");
        assertThat(response.focusMin()).isEqualTo(40);
        assertThat(response.shortBreakMin()).isEqualTo(8);
        assertThat(response.longBreakMin()).isEqualTo(20);
        assertThat(response.cyclesUntilLongBreak()).isEqualTo(3);
        assertThat(response.completedCycles()).isEqualTo(3);
    }

    @Test
    void archiveMarksTaskAsArchived() {
        Task existing = task(1L, "Course");
        when(repository.findByIdAndUserId(1L, USER_ID)).thenReturn(Optional.of(existing));

        service.archive(1L);

        assertThat(existing.isArchived()).isTrue();
    }

    @Test
    void taskOfAnotherUserIsNotFound() {
        when(repository.findByIdAndUserId(1L, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(1L, new TaskUpdateRequest("X", 25, 5, 15, 4)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void archivedTaskIsNotFound() {
        Task archived = task(1L, "Course");
        archived.setArchived(true);
        when(repository.findByIdAndUserId(1L, USER_ID)).thenReturn(Optional.of(archived));

        assertThatThrownBy(() -> service.archive(1L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.update(1L, new TaskUpdateRequest("X", 25, 5, 15, 4)))
                .isInstanceOf(NotFoundException.class);
    }

    private void stubDefaults(int focus, int shortBreak, int longBreak, int cycles) {
        UserConfig config = mock(UserConfig.class);
        when(config.getDefaultFocusMin()).thenReturn(focus);
        when(config.getDefaultShortBreakMin()).thenReturn(shortBreak);
        when(config.getDefaultLongBreakMin()).thenReturn(longBreak);
        when(config.getDefaultCyclesUntilLongBreak()).thenReturn(cycles);
        when(configService.current()).thenReturn(config);
    }

    private static Task task(long id, String name) {
        return Task.builder()
                .id(id)
                .userId(USER_ID)
                .name(name)
                .focusMin(25)
                .shortBreakMin(5)
                .longBreakMin(15)
                .cyclesUntilLongBreak(4)
                .build();
    }
}
