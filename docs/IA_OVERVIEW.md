# IA Overview

A summary of the IB Computer Science Internal Assessment behind this app, organized by criterion.

---

## Criterion A: Planning

**Client:** a private Chinese tutor whose students range from middle school to IB. Her classes cover literary analysis, past papers, and phrase practice.

**Problem:** she organized every student through WeChat groups and sent homework as chat messages after each class. With more than 20 students, and personal and parent conversations mixed in, tasks got lost. Existing apps each solved only one part of the problem, such as scheduling or homework tracking.

**Solution:** a native Android app with an individual profile for each student, dated homework to-do lists, class day and time, a searchable student catalog, and a weekly schedule.

**Why Kotlin and SQLite?** The client uses an Android phone, and Kotlin is the main language for native Android development, with first-class Android Studio support. SQLite gives the app a lightweight, serverless local database with fast, reliable reads and writes.

### Success criteria

| # | Criterion |
|---|---|
| 1 | Fully functional on Android devices |
| 2 | Create and manage student profiles (name, class day, grade level) |
| 3 | Add, view, and update a structured homework to-do list for each student |
| 4 | Built-in schedule showing all students' class times in chronological order |
| 5 | Search for a student's profile by name |
| 6 | Student catalog listing all registered students |
| 7 | Add new homework tasks to a student's to-do list |
| 8 | Access and review earlier to-do lists, sorted by date |
| 9 | Delete students along with all their tasks |
| 10 | Clicking a student opens their profile with the relevant data |
| 11 | Edit and update existing tasks |
| 12 | Notify the user when input is invalid |

---

## Criterion B: Design

| Diagram | |
|---|---|
| Current system (WeChat) | [01-current-system-flowchart.png](design/01-current-system-flowchart.png) |
| Proposed system | [02-proposed-system-flowchart.png](design/02-proposed-system-flowchart.png) |
| Add student flow | [03-add-student-flowchart.png](design/03-add-student-flowchart.png) |
| Database interaction | [04-database-interaction-flowchart.png](design/04-database-interaction-flowchart.png) |
| Task management | [05-task-management-flowchart.png](design/05-task-management-flowchart.png) |
| Wireframe | [06-wireframe.png](design/06-wireframe.png) |
| UML class diagram | [07-uml-class-diagram.png](design/07-uml-class-diagram.png) |
| Entity-relationship diagram | [08-er-diagram.png](design/08-er-diagram.png) |
| Feature roadmap | [09-feature-roadmap.png](design/09-feature-roadmap.png) |

![UML class diagram](design/07-uml-class-diagram.png)

![ER diagram](design/08-er-diagram.png)

### Data dictionary

| Field | Type | Description |
|---|---|---|
| Student ID | Integer | Identifier for each student |
| Name | Text | Full name of the student |
| Level | Text | Class level of the student |
| Time | Text | Scheduled class time |
| Date | Date | Class date |
| Day | Text | Day of class |
| Task ID | Integer | Identifier for each task |
| Description | Text | Details of the task |
| Schedule ID | Integer | Identifier for a schedule entry |

### Test plan

| Test | Method | Expected output |
|---|---|---|
| Runs on Android | Build and run on an emulator and a physical device; test navigation and responsiveness | Launches without crashes and adapts to screen sizes |
| Student profiles | Add a student (name, class day, grade), then reopen the profile | Profile saved and shown with the correct details |
| To-do lists | Add a task, edit its description, verify | Task appears and keeps the latest changes |
| Schedule order | Open the schedule and add an entry | Classes ordered by time; new entries placed correctly |
| Search | Search by full or partial name and check case sensitivity | Correct profile found regardless of case or partial input |
| Student catalog | Scroll the list and add a student | All students listed; additions and deletions reflected |
| Add tasks | Add several homework tasks | Tasks shown in order |
| Earlier to-do lists | Open past tasks | All earlier lists visible and sorted by date |
| Delete student | Remove a student | Student and all related tasks permanently removed |
| Open profile | Tap a student in the catalog or search results | Correct profile opens with accurate details |
| Edit tasks | Change a task's description or date and reopen it | Updated info shown with no duplicates |
| Validation | Leave required fields empty | Error message shown |

---

## Criterion C: Development

Techniques used:

1. **SQLite database.** `DatabaseHelper` extends `SQLiteOpenHelper`. It creates the `student` and `task` tables in `onCreate`, recreates them in `onUpgrade` when the schema changes, and keeps table and column names in companion-object constants.
2. **Object-oriented programming.**
   - Encapsulation: the `Student`, `Task`, and `Schedule` data classes.
   - Inheritance: adapters extend `RecyclerView.Adapter`.
   - Polymorphism: overridden `onCreateViewHolder` and `onBindViewHolder`.
3. **RecyclerView and adapters.** The ViewHolder pattern recycles off-screen views for smooth scrolling. Custom click callbacks are passed as lambdas.
4. **Intent-based navigation.** Explicit intents with `putExtra` pass the student's name, class, and the selected date between screens.
5. **Android lifecycle management.** `onResume` reloads data from the database so lists never show stale entries.
6. **Error handling.** Toasts for incomplete forms and empty task lists, and an `AlertDialog` to confirm before deleting.
7. **Custom UI components.** `EditText` fields are created dynamically for entering several tasks, and a custom `AlertDialog` adds a single task.
8. **Kotlin data classes** model students, tasks, and schedule entries.
9. **CRUD through `DatabaseHelper`.** Queries with `rawQuery`, inserts with `execSQL`, and deletes with `db.delete` using bound arguments.

---

## Criterion E: Evaluation

| # | Criterion | Met? | Client feedback |
|---|---|---|---|
| 1 | Works on Android | ✅ | Runs smoothly with no major crashes |
| 2 | Student profiles | ✅ | Works; she suggested categorizing students |
| 3 | To-do lists | ✅ | Add, view, and update worked as expected |
| 4 | Chronological schedule | ❌ | Class times don't appear on the schedule page |
| 5 | Search | ✅ | Finds profiles quickly |
| 6 | Student catalog | ✅ | All students listed and accessible |
| 7 | Add tasks | ✅ | Tasks added correctly |
| 8 | Earlier to-do lists | ✅ | History accessible and ordered by date |
| 9 | Delete student | ✅ | All related data removed |
| 10 | Open profile | ✅ | Shows the necessary details and is easy to navigate |
| 11 | Edit tasks | ❌ | Tasks can't be edited after they're added |
| 12 | Invalid input alerts | ✅ | Alert shown when a field is blank |

**Overall:** the client confirmed that the profile and task system organized her teaching much better than WeChat: "now I can see exactly what each student needs to do."

**Recommended improvements:**

- **Fix the schedule.** Read class times from student profiles and show them in chronological order, so the tutor doesn't have to check each student's time separately.
- **Edit tasks.** Allow tasks to be changed in place instead of deleted and re-entered.
- **Filter students** by grade level, for example to show only IB students.
- **Color-coded task tags,** assigned manually (for example "urgent" or "long-term").
- **Manual class reminders** for selected students, since some reschedule often.

---

## Works cited

- "The activity lifecycle." *Android Developers*. developer.android.com/guide/components/activities/activity-lifecycle
- "Create dynamic lists with RecyclerView." *Android Developers*. developer.android.com/develop/ui/views/layout/recyclerview
- "Dialogs." *Android Developers*. developer.android.com/develop/ui/views/components/dialogs
- "Intents and intent filters." *Android Developers*. developer.android.com/guide/components/intents-filters
- "Save data using SQLite." *Android Developers*. developer.android.com/training/data-storage/sqlite
- "Toasts overview." *Android Developers*. developer.android.com/guide/topics/ui/notifiers/toasts
- "Android Attendance System App Source Code." *Project Worlds*.
- "Android SQLite Database Example Tutorial." *DigitalOcean*, 4 Aug. 2022.
- "Android SQLite Database in Kotlin." *GeeksforGeeks*, 16 Sept. 2021.
- Fadatare, Ramesh. "Student Management System Project in Kotlin." *Java Guides*.
- kasunmadhumal. *Student-Management-System---MobileApp-1*. GitHub.
- "Integrating SQLite in Android App using Kotlin: A Step-by-Step Guide." *Coders Arts*, 28 Feb. 2023.
- Suarez, Angel Jude. "Student Management System Project in Android Source Code." *IT Source Code*, 19 Apr. 2022.
