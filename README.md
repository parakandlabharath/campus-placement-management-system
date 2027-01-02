# Campus Placement Management System

A menu-driven **Campus Placement Management System** built using **Java 21, JDBC and MySQL**. It helps a college manage student profiles, placement opportunities and job applications from a simple console interface.

## Features

### Student
- Register with name, department, six semester marks and skills.
- View personal profile, academic marks, average percentage and skills.
- Browse available jobs.
- Apply for eligible jobs based on the minimum percentage.
- Track application status: Pending, Selected or Rejected.

### Admin
- View registered students.
- Add and view company job openings.
- View all student applications.
- Approve or reject pending applications.
- View placement summary reports.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application logic |
| JDBC | Java-to-database connectivity |
| MySQL 8 | Relational database |
| MySQL Connector/J | JDBC driver |

## Project Structure

```text
campus-placement-management-system/
├── src/com/codegnan/app/cpms/Main.java
├── sql/schema.sql
├── lib/.gitkeep
├── db.properties.example
├── .gitignore
├── run.bat
└── run.sh
```

## Prerequisites

- JDK 17 or later
- MySQL Server 8.0 or later
- MySQL Connector/J

## Setup and Run

### 1. Clone the repository

```bash
git clone https://github.com/parakandlabharath/campus-placement-management-system.git
cd campus-placement-management-system
```

### 2. Create the database

Open MySQL Workbench or the MySQL command line and execute:

```sql
SOURCE sql/schema.sql;
```

This creates the `placement_db` database and required tables.

### 3. Configure the database connection

Copy `db.properties.example` to a file named `db.properties`:

**Windows**
```bat
copy db.properties.example db.properties
```

**Linux / macOS**
```bash
cp db.properties.example db.properties
```

Edit `db.properties` and enter your local MySQL username and password. Never commit this file or share your database password.

### 4. Add MySQL Connector/J

Download MySQL Connector/J from the [official MySQL website](https://dev.mysql.com/downloads/connector/j/). Place the downloaded JAR file inside the `lib` directory.

### 5. Run the application

**Windows**
```bat
run.bat
```

**Linux / macOS**
```bash
chmod +x run.sh
./run.sh
```

## Application Workflow

1. Register a student and save academic details.
2. Admin adds a company job with its minimum percentage requirement.
3. Student views jobs and applies if eligible.
4. Admin reviews applications and updates their status.
5. Student checks the latest application status.

## Database Design

| Table | Description |
|---|---|
| `students` | Student name and department |
| `student_semester_marks` | Six semester marks for each student |
| `student_skills` | Skills associated with a student |
| `jobs` | Company, job title and eligibility percentage |
| `job_applications` | Student applications and their status |

## JDBC Concepts Demonstrated

- **Connection:** Connects Java to MySQL.
- **PreparedStatement:** Executes parameterized SQL queries.
- **ResultSet:** Reads records returned by SELECT queries.
- **Generated Keys:** Retrieves auto-generated IDs after inserts.
- **Batch Processing:** Inserts multiple semester marks and skills.
- **Transactions:** Keeps student registration data consistent.
- **Constraints:** Helps prevent duplicate applications and invalid values.

## Notes

- This is an academic console-based project, not a production-ready web application.
- The admin menu has no authentication. The student menu identifies a student using only a numeric student ID; this does not verify identity or protect personal records. Use sample data only until proper authentication and authorization are implemented.
- The actual `db.properties` file and downloaded connector JAR are intentionally excluded from version control.

---
**Language:** Java | **Database:** MySQL | **Connectivity:** JDBC
