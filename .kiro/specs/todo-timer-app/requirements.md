# Requirements Document

## Introduction

This document outlines the requirements for building a todo application with integrated timer functionality for Android. The app allows users to create tasks, assign timers to them, and track time spent on tasks. The timer continues running in the background even when the app is not in the foreground, providing a seamless time-tracking experience.

## Requirements

### Requirement 1: Task Management

**User Story:** As a user, I want to create, view, and delete tasks, so that I can organize my work items.

#### Acceptance Criteria

1. WHEN the user opens the app THEN the system SHALL display a list of all existing tasks
2. WHEN the user taps the "Add a task" input field THEN the system SHALL display a keyboard for text entry
3. WHEN the user enters text and confirms THEN the system SHALL create a new task with the entered text
4. WHEN the user swipes left on a task THEN the system SHALL delete that task from the list
5. WHEN a task is deleted THEN the system SHALL remove it from persistent storage
6. WHEN the app is reopened THEN the system SHALL display all previously created tasks

### Requirement 2: Timer Duration Selection

**User Story:** As a user, I want to select a timer duration for each task, so that I can allocate specific time blocks to my work.

#### Acceptance Criteria

1. WHEN the user taps the timer button on a task THEN the system SHALL display timer duration options (5, 10, 15 minutes)
2. WHEN the user selects a duration THEN the system SHALL associate that duration with the task
3. WHEN a duration is selected THEN the system SHALL display the selected duration on the task item
4. WHEN the user changes the duration THEN the system SHALL update the task with the new duration
5. IF no duration is selected THEN the system SHALL default to 5 minutes

### Requirement 3: Timer Start and Control

**User Story:** As a user, I want to start a timer by swiping right on a task, so that I can quickly begin tracking time for that task.

#### Acceptance Criteria

1. WHEN the user swipes right on a task THEN the system SHALL start the timer for that task
2. WHEN a timer starts THEN the system SHALL display a countdown showing remaining time
3. WHEN a timer is active THEN the system SHALL display a visual indicator (colored border) around the task
4. WHEN a timer is running THEN the system SHALL prevent other timers from starting simultaneously
5. WHEN the user taps the play button on an active timer THEN the system SHALL pause the timer
6. WHEN the user taps the play button on a paused timer THEN the system SHALL resume the timer

### Requirement 4: Background Timer Execution

**User Story:** As a user, I want the timer to continue running when the app is in the background, so that I can track time accurately without keeping the app open.

#### Acceptance Criteria

1. WHEN a timer is running AND the user navigates away from the app THEN the system SHALL continue counting down in the background
2. WHEN the user returns to the app THEN the system SHALL display the current remaining time accurately
3. WHEN a timer completes in the background THEN the system SHALL send a notification to the user
4. WHEN the device is restarted AND a timer was running THEN the system SHALL restore the timer state
5. IF the app process is killed THEN the system SHALL persist timer state and restore it when the app restarts

### Requirement 5: Timer Completion

**User Story:** As a user, I want to be notified when a timer completes, so that I know when to move to the next task.

#### Acceptance Criteria

1. WHEN a timer reaches zero THEN the system SHALL display a notification
2. WHEN a timer completes THEN the system SHALL play a sound or vibration
3. WHEN a timer completes THEN the system SHALL remove the visual indicator from the task
4. WHEN a timer completes THEN the system SHALL stop the background service
5. WHEN the user dismisses the completion notification THEN the system SHALL reset the task to its default state

### Requirement 6: Data Persistence

**User Story:** As a user, I want my tasks and timer states to be saved, so that I don't lose my work when closing the app.

#### Acceptance Criteria

1. WHEN a task is created THEN the system SHALL save it to local storage
2. WHEN a task is deleted THEN the system SHALL remove it from local storage
3. WHEN a timer duration is set THEN the system SHALL save it with the task
4. WHEN a timer is started THEN the system SHALL save the start time and duration
5. WHEN the app is reopened THEN the system SHALL restore all tasks and active timer states

### Requirement 7: User Interface

**User Story:** As a user, I want an intuitive and clean interface, so that I can easily manage my tasks and timers.

#### Acceptance Criteria

1. WHEN viewing the task list THEN the system SHALL display tasks with emoji support
2. WHEN a timer is active THEN the system SHALL display the countdown in MM:SS format
3. WHEN viewing timer options THEN the system SHALL display duration choices horizontally
4. WHEN no tasks exist THEN the system SHALL display an empty state with the input field
5. WHEN the keyboard is visible THEN the system SHALL adjust the layout to keep the input field visible
6. WHEN displaying the app title THEN the system SHALL use a gradient or styled text for "NowDoist"
