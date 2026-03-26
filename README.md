# TimeLance

A Java Swing desktop application for freelance project management. TimeLance connects clients who need work done with freelancers who can do it, providing tools for project posting, assignment, time tracking, and earnings calculation.

---

## Features

### For Clients
- **Sign up / Log in** as a client
- **Post projects** as either Hourly Rate or Fixed Rate
- **Browse freelancers** and send assignment requests
- **Track project status** (Pending → Assigned → Completed)

### For Freelancers
- **Sign up / Log in** as a freelancer with a skills profile
- **Browse available projects** and apply for them
- **View assignment requests** and accept or reject them
- **Track time** on in-progress projects with a built-in timer (start, pause, resume, stop)
- **Mark projects as completed**
- **View time history** and earnings per project

---

## Project Structure

```
TimeLance/
├── TimeLanceSwingApp.java       # Main application entry point and all UI screens
├── User.java                    # Abstract base class for all user types
├── Client.java                  # Client user — posts and assigns projects
├── Freelancer.java              # Freelancer user — applies for and works on projects
├── UserManager.java             # Handles signup, login, and user persistence
├── Project.java                 # Abstract base class for all project types
├── HourlyRateProject.java       # Project with per-hour billing
├── FixedRateProject.java        # Project with a flat fixed fee
├── ProjectManager.java          # Core project operations and file I/O
├── ProjectStatus.java           # Enum and persistence for project statuses
├── ProjectAssignmentRequest.java# Manages assignment request workflow
└── Timer.java                   # Time tracking with start/pause/resume/stop
```

---

## Data Files

The application uses plain text files for persistence. These are created automatically on first run.

| File | Contents |
|------|----------|
| `clients.txt` | Registered client accounts |
| `freelancers.txt` | Registered freelancer accounts |
| `projects.txt` | All projects (unified format) |
| `hourly_projects.txt` | Detailed data for hourly projects |
| `fixed_projects.txt` | Detailed data for fixed-rate projects |
| `project_status.txt` | Per-project status tracking |
| `assignment_requests.txt` | Assignment request records |
| `time_history.txt` | Per-session time logs for all projects |

---

## Requirements

- **Java 11** or higher
- **JDK** with Swing support (included in standard JDK)
- A `backgroundLogin.jpg` image in the working directory (used as the login screen background)

---

## How to Run

**1. Compile all source files:**
```bash
javac *.java
```

**2. Run the application:**
```bash
java TimeLanceSwingApp
```

Make sure `backgroundLogin.jpg` is present in the same directory, or the app will show an error on the login screen.

---

## Usage Walkthrough

### Client Workflow
1. Launch the app and click **Sign Up** → select **Client**
2. Enter a username, password, and name
3. Log in and access the **Client Dashboard**
4. Click **Post Project** → fill in project name, description, type (Hourly/Fixed), and rate
5. Navigate to **Freelancers** to browse and send an **Assignment Request** to a specific freelancer
6. Monitor project status from the dashboard

### Freelancer Workflow
1. Launch the app and click **Sign Up** → select **Freelancer**
2. Enter your details and a comma-separated list of skills
3. Log in and access the **Freelancer Dashboard**
4. Browse **Available Projects** and apply
5. Check **Assignment Requests** to accept or reject offers from clients
6. On accepted projects, use the **Timer** to track time worked
7. When work is done, **Mark as Completed** to finalize earnings
8. Review **Time History** to see session logs and earnings breakdowns

---

## Class Overview

### `User` (abstract)
Base class holding `id`, `username`, `password`, and `name`. Subclassed by `Client` and `Freelancer`.

### `Project` (abstract)
Base class for projects. Holds a `Timer`, status, client/freelancer IDs, and earnings. Subclassed by `HourlyRateProject` and `FixedRateProject`.

### `Timer`
Tracks time with `start()`, `pause()`, `resume()`, and `stop()`. Accumulates time across multiple sessions and exposes `getTotalTimeSpent()` and `getLastSessionDuration()`.

### `ProjectManager`
Central coordinator for all project operations: creating, loading, updating, assigning, and completing projects. Reads and writes `projects.txt`.

### `UserManager`
Handles user registration and login. Reads and writes `clients.txt` and `freelancers.txt`.

### `ProjectAssignmentRequest`
Represents a client's request to assign a project to a freelancer. Supports PENDING, ACCEPTED, and REJECTED states.

### `ProjectStatus`
Manages the lifecycle status (PENDING → ASSIGNED → COMPLETED) of each project, persisted in `project_status.txt`.

---

## Earnings Calculation

- **Hourly projects:** earnings accumulate each session as `hoursWorked × hourlyRate`
- **Fixed projects:** full rate is applied when the project is marked completed

The `getEarningsBreakdown()` method on any project returns a human-readable summary.
