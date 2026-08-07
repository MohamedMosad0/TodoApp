# TodoAppC42

A modern, native Android task management application built with Kotlin, MVVM architecture, and Room database. Designed with Material Design standards, featuring interactive date scheduling, swipe actions with undo capability, and seamless light/dark theme customization.

## Features

- [x] **Interactive Weekly Calendar:** Filter tasks dynamically by selecting specific dates on a horizontal calendar.
- [x] **Task Creation & Editing:** Add and update tasks with title, detailed description, target date, and time via modal bottom sheets.
- [x] **Task Completion Toggle:** Mark tasks complete with visual status indicators and persistent state.
- [x] **Native Swipe-to-Delete:** Swipe task items to reveal a custom canvas delete action built with `ItemTouchHelper`.
- [x] **Undo Task Deletion:** Instant Material Snackbar allowing users to restore swiped tasks before permanent deletion.
- [x] **Empty State Handling:** Clean visual indicators when no tasks exist for a selected date.
- [x] **Dark / Light Theme:** Persistent theme preferences supporting System Default, Light, and Dark modes.
- [x] **Adaptive Launcher Icon:** High-contrast Material Design adaptive launcher icon suitable for Google Play.
- [x] **Splash Screen:** Branded splash screen experience on cold app launch.

## Screenshots

| Task List View | Add Task | Edit Task |
| :---: | :---: | :---: |
| ![Home](screenshots/home.jpg) | ![Add Task](screenshots/add-task.jpg) | ![Edit Task](screenshots/edit-task.jpg) |

| Dark Theme | Empty State |
| :---: | :---: |
| ![Dark Theme](screenshots/dark-theme.jpg) | ![Empty State](screenshots/empty-state.jpg) |

## Tech Stack

- **Kotlin:** Primary language for Android development.
- **MVVM Architecture:** Clean separation of concerns between UI components and database operations.
- **Room Database:** SQLite abstraction layer for persistent local data storage.
- **ViewBinding:** Leak-safe layout interaction avoiding runtime reflection.
- **Material Components:** Modern UI elements adhering to Material Design guidelines.
- **RecyclerView & ItemTouchHelper:** High-performance list rendering with swipe interactions.
- **Navigation Component:** Structured fragment management and screen navigation.
- **Kotlin Coroutines:** Asynchronous database dispatching off the UI thread (`Dispatchers.IO`).

## Project Structure

```
com.mohamedmosad.todoapp/
├── database/
│   ├── daos/
│   │   └── TodoDao.kt
│   └── MyDatabase.kt
├── ui/
│   ├── model/
│   │   └── Todo.kt
│   ├── screens/
│   │   ├── add_todo/
│   │   │   └── AddTodoBottomSheet.kt
│   │   ├── main/
│   │   │   ├── fragments/
│   │   │   │   ├── settings/
│   │   │   │   │   └── SettingsFragment.kt
│   │   │   │   └── todo_list/
│   │   │   │       ├── DayViewHolder.kt
│   │   │   │       ├── EditTodoBottomSheet.kt
│   │   │   │       ├── SwipeToDeleteCallback.kt
│   │   │   │       ├── TodoListFragment.kt
│   │   │   │       ├── TodosAdapter.kt
│   │   │   │       └── WeekViewHolder.kt
│   │   │   └── MainActivity.kt
│   │   └── splash/
│   │       └── SplashActivity.kt
│   └── utils/
│       ├── CalendarExtensions.kt
│       └── ThemeManager.kt
└── MyApplication.kt
```

## Getting Started

1. **Clone the Repository:**
   ```bash
   git clone https://github.com/MohamedMosad0/TodoApp.git
   ```
2. **Open in Android Studio:**
   Launch Android Studio and open the cloned project directory.
3. **Sync Gradle:**
   Allow Gradle to download dependencies and sync the project files.
4. **Run Application:**
   Select the `app` run configuration and click **Run** on an emulator or physical device (API 26+).

## Requirements

- **Android Studio:** Ladybug / Koala or newer recommended.
- **JDK:** 17
- **Android SDK:** Min SDK 26 (Android 8.0), Target SDK 36 (Android 15 / 16 Preview).

## Author

- **Developer:** Mohamed Mosad
- **GitHub:** [MohamedMosad0](https://github.com/MohamedMosad0)
