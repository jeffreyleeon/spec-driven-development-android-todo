# Design Document

## Overview

This design document outlines the architecture and implementation approach for a todo application with integrated timer functionality for Android. The app will be built using Jetpack Compose for the UI, Room for data persistence, and a Foreground Service for background timer execution. The architecture follows MVVM (Model-View-ViewModel) pattern with a repository layer for data access.

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────┐
│                     Presentation Layer                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │  MainActivity │  │  TodoScreen  │  │  TaskItem    │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│         │                  │                  │          │
│         └──────────────────┴──────────────────┘          │
│                          │                               │
│                   ┌──────▼──────┐                        │
│                   │  TodoViewModel│                       │
│                   └──────┬──────┘                        │
└──────────────────────────┼───────────────────────────────┘
                           │
┌──────────────────────────▼───────────────────────────────┐
│                     Domain Layer                         │
│  ┌──────────────┐  ┌──────────────┐                     │
│  │TodoRepository│  │TimerManager  │                     │
│  └──────┬───────┘  └──────┬───────┘                     │
└─────────┼──────────────────┼───────────────────────────┘
          │                  │
┌─────────▼──────────────────▼───────────────────────────┐
│                     Data Layer                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐ │
│  │  Room DB     │  │TimerService  │  │SharedPrefs   │ │
│  │  (TodoDao)   │  │(Foreground)  │  │              │ │
│  └──────────────┘  └──────────────┘  └──────────────┘ │
└─────────────────────────────────────────────────────────┘
```

### Technology Stack

- **UI Framework**: Jetpack Compose with Material3
- **Architecture**: MVVM with Repository pattern
- **Database**: Room for local data persistence
- **Background Processing**: Foreground Service with WorkManager fallback
- **State Management**: StateFlow and Compose State
- **Dependency Injection**: Manual DI (keeping it simple)
- **Coroutines**: For asynchronous operations

## Components and Interfaces

### 1. Data Models

#### Task Entity
```kotlin
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val emoji: String = "📝",
    val timerDuration: Int = 5, // in minutes
    val createdAt: Long = System.currentTimeMillis()
)
```

#### Timer State
```kotlin
enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
    COMPLETED
}

data class TimerState(
    val taskId: Long,
    val startTime: Long,
    val durationMillis: Long,
    val remainingMillis: Long,
    val status: TimerStatus
)
```

### 2. Database Layer

#### TodoDao
```kotlin
@Dao
interface TodoDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<Task>>
    
    @Insert
    suspend fun insertTask(task: Task): Long
    
    @Delete
    suspend fun deleteTask(task: Task)
    
    @Update
    suspend fun updateTask(task: Task)
    
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: Long): Task?
}
```

#### TodoDatabase
```kotlin
@Database(entities = [Task::class], version = 1)
abstract class TodoDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao
}
```

### 3. Repository Layer

#### TodoRepository
```kotlin
class TodoRepository(private val todoDao: TodoDao) {
    val allTasks: Flow<List<Task>> = todoDao.getAllTasks()
    
    suspend fun addTask(task: Task): Long
    suspend fun deleteTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun getTaskById(taskId: Long): Task?
}
```

### 4. Timer Management

#### TimerService (Foreground Service)
```kotlin
class TimerService : Service() {
    // Manages background timer execution
    // Posts notifications for timer progress
    // Handles timer completion
    // Persists timer state
}
```

#### TimerManager
```kotlin
class TimerManager(private val context: Context) {
    private val _timerState = MutableStateFlow<TimerState?>(null)
    val timerState: StateFlow<TimerState?> = _timerState.asStateFlow()
    
    fun startTimer(taskId: Long, durationMinutes: Int)
    fun pauseTimer()
    fun resumeTimer()
    fun stopTimer()
    fun getTimerState(): TimerState?
}
```

### 5. ViewModel Layer

#### TodoViewModel
```kotlin
class TodoViewModel(
    private val repository: TodoRepository,
    private val timerManager: TimerManager
) : ViewModel() {
    val tasks: StateFlow<List<Task>>
    val timerState: StateFlow<TimerState?>
    
    fun addTask(title: String, emoji: String)
    fun deleteTask(task: Task)
    fun updateTaskDuration(task: Task, duration: Int)
    fun startTimer(task: Task)
    fun pauseTimer()
    fun resumeTimer()
}
```

### 6. UI Components

#### TodoScreen (Main Composable)
- Displays task list
- Handles swipe gestures
- Shows timer state
- Manages input field

#### TaskItem (Composable)
- Displays individual task
- Shows timer button and duration options
- Displays countdown when timer is active
- Handles swipe-to-delete and swipe-to-start gestures

#### TimerDurationPicker (Composable)
- Shows duration options (5, 10, 15 minutes)
- Handles duration selection

## Data Models

### Task Data Flow

```mermaid
graph LR
    A[User Input] --> B[TodoViewModel]
    B --> C[TodoRepository]
    C --> D[Room Database]
    D --> E[Flow<List<Task>>]
    E --> B
    B --> F[UI State]
    F --> G[TodoScreen]
```

### Timer State Flow

```mermaid
graph LR
    A[User Swipe Right] --> B[TodoViewModel]
    B --> C[TimerManager]
    C --> D[TimerService]
    D --> E[Notification]
    D --> F[StateFlow Update]
    F --> B
    B --> G[UI Update]
```

### Data Persistence Strategy

1. **Tasks**: Stored in Room database, observed via Flow
2. **Timer State**: Persisted in SharedPreferences for recovery after app restart
3. **Active Timer**: Managed by Foreground Service to survive app backgrounding

## Error Handling

### Database Errors
- Wrap database operations in try-catch blocks
- Show user-friendly error messages via SnackBar
- Log errors for debugging

### Timer Service Errors
- Handle service binding failures gracefully
- Persist timer state before service stops
- Recover timer state on service restart

### Permission Errors
- Request notification permission (Android 13+)
- Request foreground service permission
- Provide fallback UI if permissions denied

### Edge Cases
- Handle app process death during active timer
- Handle device restart during active timer
- Prevent multiple timers running simultaneously
- Handle rapid swipe gestures

## Testing Strategy

### Manual Testing Focus
Since unit tests are skipped for speed, focus on comprehensive manual testing:

1. **Task Management Testing**
   - Create tasks with various emojis and text
   - Delete tasks via swipe left
   - Verify persistence after app restart

2. **Timer Functionality Testing**
   - Select different timer durations (5, 10, 15 minutes)
   - Start timer via swipe right
   - Verify countdown accuracy
   - Test pause/resume functionality
   - Verify timer completion notification

3. **Background Execution Testing**
   - Start timer and background the app
   - Verify timer continues in background
   - Return to app and verify accurate time remaining
   - Test timer completion while app is backgrounded

4. **Edge Case Testing**
   - Force stop app during active timer
   - Restart device during active timer
   - Test with multiple tasks
   - Test rapid swipe gestures
   - Test with empty task list

5. **UI/UX Testing**
   - Verify visual indicators for active timer
   - Test keyboard behavior with input field
   - Verify swipe gesture responsiveness
   - Test on different screen sizes

### Integration Testing Approach
- Test complete user flows end-to-end
- Verify data persistence across app restarts
- Test service lifecycle management
- Verify notification behavior

## Implementation Notes

### Swipe Gesture Implementation
Use Compose's `Modifier.swipeable` or custom gesture detection:
- Swipe right threshold: 50% of screen width
- Swipe left threshold: 30% of screen width
- Animate swipe feedback
- Reset position after action

### Timer Accuracy
- Use `CountDownTimer` or coroutine-based timer
- Update UI every second
- Account for system time changes
- Handle timer drift correction

### Notification Design
- Show persistent notification during timer
- Display remaining time in notification
- Provide pause/stop actions in notification
- Use high priority for completion notification

### Performance Considerations
- Use LazyColumn for task list
- Minimize recomposition with remember and derivedStateOf
- Offload database operations to IO dispatcher
- Use efficient state updates in ViewModel

### Accessibility
- Provide content descriptions for all interactive elements
- Ensure sufficient touch target sizes (48dp minimum)
- Support TalkBack for screen readers
- Use semantic properties in Compose

## Dependencies Required

Add to `app/build.gradle.kts`:
```kotlin
// Room
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// ViewModel
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")

// WorkManager (optional fallback)
implementation("androidx.work:work-runtime-ktx:2.9.0")

// KSP Plugin
id("com.google.devtools.ksp") version "2.0.21-1.0.25"
```

## File Structure

```
app/src/main/java/com/example/todo_copy/
├── data/
│   ├── local/
│   │   ├── TodoDatabase.kt
│   │   ├── TodoDao.kt
│   │   └── entity/
│   │       └── Task.kt
│   └── repository/
│       └── TodoRepository.kt
├── domain/
│   ├── model/
│   │   └── TimerState.kt
│   └── manager/
│       └── TimerManager.kt
├── service/
│   └── TimerService.kt
├── ui/
│   ├── screen/
│   │   └── TodoScreen.kt
│   ├── components/
│   │   ├── TaskItem.kt
│   │   └── TimerDurationPicker.kt
│   └── viewmodel/
│       └── TodoViewModel.kt
└── MainActivity.kt
```
