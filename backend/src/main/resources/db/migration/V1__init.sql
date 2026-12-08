-- V1: initial schema.

create table app_user (
    id   bigserial primary key,
    name text      not null
);

create table config (
    user_id                         bigint  primary key references app_user (id),
    default_focus_min               int     not null default 25 check (default_focus_min > 0),
    default_short_break_min         int     not null default 5  check (default_short_break_min > 0),
    default_long_break_min          int     not null default 15 check (default_long_break_min > 0),
    default_cycles_until_long_break int     not null default 4  check (default_cycles_until_long_break > 0),
    overtime_enabled                boolean not null default true
);

create table task (
    id                      bigserial primary key,
    user_id                 bigint  not null references app_user (id),
    name                    text    not null,
    focus_min               int     not null check (focus_min > 0),
    short_break_min         int     not null check (short_break_min > 0),
    long_break_min          int     not null check (long_break_min > 0),
    cycles_until_long_break int     not null check (cycles_until_long_break > 0),
    completed_cycles        int     not null default 0 check (completed_cycles >= 0),
    archived                boolean not null default false
);

create index ix_task_user on task (user_id);

create table session (
    id                  bigserial primary key,
    user_id             bigint      not null references app_user (id),
    task_id             bigint      not null references task (id),
    date                date        not null,
    type                text        not null check (type in ('focus', 'short_break', 'long_break')),
    state               text        not null check (state in ('running', 'paused', 'finished')),
    accumulated_seconds int         not null default 0 check (accumulated_seconds >= 0),
    last_start_ts       timestamptz,
    start_ts            timestamptz,
    end_ts              timestamptz,
    duration_seconds    int         check (duration_seconds >= 0),
    counted_minutes     int         check (counted_minutes >= 0),
    source              text        not null check (source in ('timer', 'manual')),

    constraint ck_session_running_has_start check (state <> 'running' or last_start_ts is not null),
    constraint ck_session_finished_has_duration check (state <> 'finished' or duration_seconds is not null),
    constraint ck_session_break_not_counted check (type = 'focus' or counted_minutes is null),
    constraint ck_session_manual_is_finished check (source <> 'manual' or state = 'finished'),
    constraint ck_session_end_after_start check (end_ts is null or start_ts is null or end_ts >= start_ts)
);

create index ix_session_user_date on session (user_id, date);
create index ix_session_task on session (task_id);
-- At most one active (running or paused) timer per user.
create unique index ux_session_active_per_user on session (user_id) where state in ('running', 'paused');

-- RF11: one justification per (user, task, date).
create table justification (
    id      bigserial primary key,
    user_id bigint not null references app_user (id),
    task_id bigint not null references task (id),
    date    date   not null,
    text    text   not null,
    constraint uq_justification_user_task_date unique (user_id, task_id, date)
);

-- RF08: open/closed status of a day.
create table day (
    user_id bigint  not null references app_user (id),
    date    date    not null,
    closed  boolean not null default false,
    primary key (user_id, date)
);
