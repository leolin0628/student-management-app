# Student Management App

An Android app, written in Kotlin with a local SQLite database, that helps a private tutor organize students, class times, and homework tasks in one place instead of across many WeChat group chats.

Built as my **IB Computer Science Internal Assessment** (2024–2025) for a real client: a private Chinese tutor who teaches students from middle school through IB. The app's interface is in Simplified Chinese because that is the client's working language.

---

## The problem

The client managed more than 20 students through separate WeChat groups. She sent homework after each class as chat messages. Those messages got buried under conversations with parents and mixed in with her personal chats, and no existing app combined everything she needed: student profiles, class schedules, and homework to-do lists.

| Before | After |
|---|---|
| ![Current system flowchart](docs/design/01-current-system-flowchart.png) | ![Proposed system flowchart](docs/design/02-proposed-system-flowchart.png) |
| A WeChat message per student, per class | A central app with a profile for each student |

## Features

- **Student catalog.** The home screen lists every student with their grade level.
- **Add student.** Enter a name and grade, then pick the class date and time with native date and time pickers.
- **Search.** Live, case-insensitive search by full or partial name.
- **Student profiles.** Each profile shows the student's to-do lists, grouped by date.
- **To-do lists.** Add several homework tasks at once, view past lists by date, add single tasks from a dialog, and delete tasks.
- **Weekly schedule.** Pick a day from Monday to Sunday to see that day's entries.
- **Delete student.** A confirmation dialog appears first, then the student and all their tasks are removed.
- **Input validation.** Toast messages warn about empty fields or a list with no tasks.

![Wireframe](docs/design/06-wireframe.png)

## Tech stack

| | |
|---|---|
| Language | Kotlin |
| Platform | Android (Android Studio) |
| Database | SQLite via `SQLiteOpenHelper` |
| UI | `RecyclerView` + custom adapters (ViewHolder pattern), `AlertDialog`, `DatePickerDialog` / `TimePickerDialog` |
| Navigation | Explicit `Intent`s with extras |

## Project structure

```
src/com/example/studentmanagement/
├── MainActivity.kt            # Home: student catalog + navigation
├── AddStudentActivity.kt      # New student form with date/time picker
├── SearchStudentActivity.kt   # Live name search
├── StudentDetailActivity.kt   # Profile: to-do lists by date, delete student
├── AddTaskActivity.kt         # Add several tasks with dynamic input fields
├── TaskListActivity.kt        # Tasks for one date: add (dialog) / delete
├── ScheduleActivity.kt        # Monday–Sunday picker
├── DayScheduleActivity.kt     # Entries for the selected weekday
├── StudentAdapter.kt  SearchAdapter.kt  DateAdapter.kt
├── TaskAdapter.kt     ScheduleAdapter.kt
├── Student.kt  Task.kt  Schedule.kt          # Kotlin data classes
└── db/DatabaseHelper.kt       # Schema: student + task tables
```

### Database schema

```
student(id INTEGER PK AUTOINCREMENT, name TEXT, class TEXT, time TEXT, date TEXT, weekday TEXT)
task   (id INTEGER PK AUTOINCREMENT, description TEXT, date TEXT, weekday TEXT, student_name TEXT)
```

Tasks are linked to students by `student_name`.

## Building it

This repo contains the **Kotlin source files only**. The Android Studio project scaffolding (`AndroidManifest.xml`, the `res/layout` XML files, drawables, styles, and Gradle build files) wasn't part of the files I kept, so the repo won't build as-is. To run it, create a new Android Studio project (Empty Views Activity, package `com.example.studentmanagement`), copy these files into `app/src/main/java/com/example/studentmanagement/`, and recreate the layouts that the `R.layout.*` and `R.id.*` references expect.

## Documentation

- [**IA overview**](docs/IA_OVERVIEW.md): success criteria, test plan, development techniques, evaluation, and client feedback.
- [**Design diagrams**](docs/design/): flowcharts, wireframe, UML class diagram, ER diagram, and feature roadmap.

## Results

The client tested the app across five interviews. **10 of 12 success criteria were met.** She confirmed that profiles, to-do lists, search, and deletion all worked and were "definitely clearer than WeChat."

Known limitations from the final evaluation:

1. **The schedule doesn't show class times.** `DayScheduleActivity` reads dates from the `task` table instead of the class time stored on each student, so classes entered on a profile don't appear on the schedule page.
2. **Tasks can't be edited.** A task can only be deleted and re-added.

Ideas for future work: fix the schedule (sorted chronologically), edit tasks, filter students by grade level, color-coded task tags (for example "urgent" or "long-term"), manual class reminders, use parameterized `insert()` calls everywhere, and link tasks to students by ID instead of name.

## Acknowledgements

Patterns for `SQLiteOpenHelper`, CRUD operations, and RecyclerView adapters were learned from the Android Developers documentation and from tutorials by GeeksforGeeks, DigitalOcean, Java Guides, Coders Arts, IT Source Code, Project Worlds, and [kasunmadhumal/Student-Management-System---MobileApp-1](https://github.com/kasunmadhumal/Student-Management-System---MobileApp-1). These sources are cited in the IA.
