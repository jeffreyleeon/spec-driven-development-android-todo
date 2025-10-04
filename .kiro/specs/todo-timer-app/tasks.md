# Implementation Plan

- [x] 1. Set up project dependencies and configuration
  - Add Room, KSP, and ViewModel dependencies to build.gradle.kts
  - Add KSP plugin configuration
  - _Requirements: 6.1, 6.2_

- [x] 2. Create basic data models and database layer
  - [x] 2.1 Create Task entity with Room annotations
    - Define Task data class with id, title, emoji, timerDuration, and createdAt fields
    - Add Room @Entity, @PrimaryKey annotations
    - _Requirements: 1.1, 1.3, 2.4, 6.1_
  
  - [x] 2.2 Implement TodoDao interface
    - Create getAllTasks() query returning Flow<List<Task>>
    - Implement insertTask, deleteTask, updateTask methods
    - _Requirements: 1.1, 1.3, 1.5, 6.1, 6.2_
  
  - [x] 2.3 Create TodoDatabase class
    - Define Room database with Task entity
    - Implement singleton pattern for database instance
    - _Requirements: 6.1, 6.2_

- [x] 3. Implement repository layer
  - Create TodoRepository class with TodoDao dependency
  - Expose allTasks Flow from DAO
  - Implement suspend functions for addTask, deleteTask, updateTask
  - _Requirements: 1.1, 1.3, 1.5, 6.1, 6.2_

- [x] 4. Create TodoViewModel for task management
  - [x] 4.1 Implement TodoViewModel with repository dependency
    - Create StateFlow for tasks from repository
    - Initialize ViewModel with proper coroutine scope
    - _Requirements: 1.1_
  
  - [x] 4.2 Implement task management functions
    - Create addTask function that inserts task via repository
    - Implement deleteTask function
    - Add updateTaskDuration function to modify timer duration
    - _Requirements: 1.3, 1.4, 1.5, 2.1, 2.4, 6.1, 6.2, 6.3_

- [x] 5. Build basic UI components with Jetpack Compose
  - [x] 5.1 Create basic TaskItem composable
    - Display task title with emoji support
    - Show timer button with current duration (static for now)
    - _Requirements: 1.1, 2.3, 7.1_
  
  - [x] 5.2 Implement swipe-to-delete gesture for TaskItem
    - Add swipe-to-delete gesture (swipe left)
    - Add visual feedback during swipe
    - Reset swipe position after action
    - _Requirements: 1.4_
  
  - [x] 5.3 Create TimerDurationPicker composable
    - Display duration options (5, 10, 15 minutes) horizontally
    - Highlight selected duration
    - Handle duration selection and update task
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_
  
  - [x] 5.4 Build TodoScreen main composable
    - Create app bar with "NowDoist" title using gradient/styled text
    - Implement LazyColumn for task list
    - Add task input field at bottom with keyboard handling
    - Handle empty state when no tasks exist
    - Integrate TaskItem and TimerDurationPicker components
    - _Requirements: 1.1, 1.2, 1.3, 7.1, 7.3, 7.4, 7.5, 7.6_

- [x] 6. Integrate ViewModel with UI
  - Connect TodoViewModel to TodoScreen
  - Collect tasks StateFlow and display in LazyColumn
  - Wire up task creation and deletion
  - Wire up timer duration selection
  - _Requirements: 1.1, 1.2, 1.3, 1.4_

- [x] 7. Update MainActivity with basic todo functionality
  - Initialize TodoDatabase, TodoRepository, and TodoViewModel
  - Set up Compose content with TodoScreen
  - _Requirements: 1.1_

- [x] 8. Add timer functionality - data layer
  - [x] 8.1 Create TimerStatus enum and TimerState data class
    - Define TimerStatus enum with IDLE, RUNNING, PAUSED, COMPLETED states
    - Create TimerState data class with taskId, startTime, durationMillis, remainingMillis, status
    - _Requirements: 3.1, 3.2, 3.3, 4.1, 4.5_
  
  - [x] 8.2 Create TimerManager for timer state management
    - Implement TimerManager class with StateFlow for timer state
    - Create MutableStateFlow<TimerState?> for timer state
    - Implement startTimer, pauseTimer, resumeTimer, stopTimer methods
    - _Requirements: 3.1, 3.5, 3.6_
  
  - [x] 8.3 Implement countdown logic with coroutines
    - Create coroutine-based countdown timer that updates every second
    - Calculate remaining time and update StateFlow
    - Handle timer completion and state transitions
    - _Requirements: 3.2, 4.1, 4.2, 5.1, 5.3_

- [ ] 9. Add timer functionality - UI layer
  - [x] 9.1 Update TodoViewModel with timer controls
    - Add TimerManager dependency to ViewModel
    - Create StateFlow for timer state from TimerManager
    - Implement timer control functions (startTimer, pauseTimer, resumeTimer)
    - Add logic to prevent multiple timers running simultaneously
    - _Requirements: 3.1, 3.4, 3.5, 3.6, 4.1_
  
  - [x] 9.2 Update TaskItem with timer display
    - Display countdown timer when active with MM:SS format
    - Add visual indicator (colored border) for active timer
    - Add play/pause button functionality
    - _Requirements: 3.2, 3.3, 3.5, 3.6, 7.2_
  
  - [x] 9.3 Implement swipe-to-start-timer gesture
    - Add swipe-to-start-timer gesture (swipe right) to TaskItem
    - Add visual feedback during swipe
    - Wire up to ViewModel timer controls
    - _Requirements: 3.1, 3.4_
  
  - [x] 9.4 Integrate timer state with TodoScreen
    - Collect timer state in TodoScreen
    - Pass timer state to active TaskItem
    - Handle timer completion UI updates
    - _Requirements: 3.2, 4.2, 5.3_

- [x] 10. Add background timer execution
  - [x] 10.1 Add foreground service permissions
    - Add FOREGROUND_SERVICE and POST_NOTIFICATIONS permissions to AndroidManifest.xml
    - Request notification permission at runtime (Android 13+)
    - _Requirements: 4.3, 6.3, 6.4, 6.5_
  
  - [x] 10.2 Create TimerService as Foreground Service
    - Extend Service class and implement onStartCommand
    - Create notification channel for timer notifications
    - Display persistent foreground notification with timer progress
    - _Requirements: 4.1, 4.2, 4.3, 4.4_
  
  - [x] 10.3 Integrate TimerManager with TimerService
    - Observe TimerManager's StateFlow in service
    - Update notification with remaining time
    - Handle timer completion with notification and sound/vibration
    - Stop foreground service when timer completes
    - _Requirements: 4.1, 4.2, 4.3, 5.1, 5.2, 5.3, 5.4_
  
  - [x] 10.4 Implement timer state persistence
    - Add timer state persistence using SharedPreferences
    - Save timer state to SharedPreferences on state changes
    - Restore timer state when service restarts
    - Handle device restart scenario with timer state recovery
    - _Requirements: 4.4, 4.5, 6.4_
  
  - [x] 10.5 Update MainActivity to initialize TimerService
    - Connect ViewModel to TimerService
    - Handle service lifecycle properly
    - _Requirements: 4.1, 4.3_

- [ ] 11. Handle edge cases and polish
  - [ ] 11.1 Implement timer state recovery on app restart
    - Check for active timer state in SharedPreferences on app launch
    - Restore timer UI state if timer was running
    - Reconnect to TimerService if it's still running
    - _Requirements: 4.4, 4.5, 6.6_
  
  - [ ] 11.2 Add error handling and user feedback
    - Wrap database operations in try-catch with SnackBar messages
    - Handle service binding failures gracefully
    - Add loading states where appropriate
    - _Requirements: 1.5, 6.1, 6.2_
  
  - [ ] 11.3 Polish UI animations and transitions
    - Add smooth animations for swipe gestures
    - Animate timer countdown updates
    - Add fade in/out for task creation and deletion
    - Ensure keyboard doesn't overlap input field
    - _Requirements: 7.2, 7.5_
