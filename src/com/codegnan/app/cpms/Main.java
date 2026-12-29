package com.codegnan.app.cpms;

import java.io.FileInputStream;
import java.sql.*;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Properties config = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            config.load(in);
        } catch (Exception e) {
            System.out.println("Cannot read db.properties. Copy db.properties.example and configure it.");
            return;
        }

        try (Connection con = DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"))) {
            System.out.println("Connected to Placement Database.");
            mainMenu(con);
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
        }
    }

    private static void mainMenu(Connection con) throws SQLException {
        while (true) {
            System.out.println("\n===== CAMPUS PLACEMENT MANAGEMENT =====");
            System.out.println("1. Register Student");
            System.out.println("2. Admin Menu");
            System.out.println("3. Student Menu");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> registerStudent(con);
                case "2" -> adminMenu(con);
                case "3" -> studentMenu(con);
                case "0" -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerStudent(Connection con) throws SQLException {
        System.out.print("Student name: ");
        String name = sc.nextLine().trim();
        System.out.print("Department: ");
        String department = sc.nextLine().trim();
        if (name.isEmpty() || department.isEmpty()) {
            System.out.println("Name and department are required.");
            return;
        }

        int[] marks = new int[6];
        System.out.println("Enter marks for six semesters (0-100):");
        for (int i = 0; i < 6; i++) {
            marks[i] = readInt("Semester " + (i + 1) + ": ", 0, 100);
        }
        System.out.print("Enter skills separated by commas: ");
        Set<String> skills = new LinkedHashSet<>();
        for (String skill : sc.nextLine().split(",")) {
            if (!skill.trim().isEmpty()) skills.add(skill.trim().toUpperCase(Locale.ROOT));
        }

        boolean oldAutoCommit = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            int id;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO students(student_name, department) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setString(2, department);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO student_semester_marks(student_id, semester_no, percentage) VALUES (?, ?, ?)")) {
                for (int i = 0; i < 6; i++) {
                    ps.setInt(1, id);
                    ps.setInt(2, i + 1);
                    ps.setInt(3, marks[i]);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)")) {
                for (String skill : skills) {
                    ps.setInt(1, id);
                    ps.setString(2, skill);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
            System.out.println("Student registered successfully. Your ID is: " + id);
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(oldAutoCommit);
        }
    }

    private static void adminMenu(Connection con) throws SQLException {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. View Students");
            System.out.println("2. Add Job");
            System.out.println("3. View Jobs");
            System.out.println("4. View Applications");
            System.out.println("5. Update Application Status");
            System.out.println("6. Placement Report");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> viewStudents(con);
                case "2" -> addJob(con);
                case "3" -> viewJobs(con);
                case "4" -> viewApplications(con, 0);
                case "5" -> updateApplication(con);
                case "6" -> placementReport(con);
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewStudents(Connection con) throws SQLException {
        String sql = "SELECT s.student_id, s.student_name, s.department, " +
                "AVG(m.percentage) AS average_marks FROM students s " +
                "LEFT JOIN student_semester_marks m ON s.student_id=m.student_id " +
                "GROUP BY s.student_id, s.student_name, s.department ORDER BY s.student_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nID | Name | Department | Average");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f%%%n",
                        rs.getInt("student_id"), rs.getString("student_name"),
                        rs.getString("department"), rs.getDouble("average_marks"));
            }
        }
    }

    private static void addJob(Connection con) throws SQLException {
        System.out.print("Company name: ");
        String company = sc.nextLine().trim();
        System.out.print("Job title: ");
        String title = sc.nextLine().trim();
        int minimum = readInt("Minimum percentage (0-100): ", 0, 100);
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO jobs(company_name, job_title, min_percentage) VALUES (?, ?, ?)")) {
            ps.setString(1, company);
            ps.setString(2, title);
            ps.setInt(3, minimum);
            ps.executeUpdate();
            System.out.println("Job added successfully.");
        }
    }

    private static void viewJobs(Connection con) throws SQLException {
        String sql = "SELECT job_id, company_name, job_title, min_percentage FROM jobs ORDER BY job_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nID | Company | Job Title | Minimum Percentage");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %.2f%%%n",
                        rs.getInt(1), rs.getString(2), rs.getString(3), rs.getDouble(4));
            }
        }
    }

    private static void viewApplications(Connection con, int studentId) throws SQLException {
        String sql = "SELECT a.application_id, s.student_name, j.company_name, j.job_title, a.application_status " +
                "FROM job_applications a JOIN students s ON a.student_id=s.student_id " +
                "JOIN jobs j ON a.job_id=j.job_id " +
                (studentId == 0 ? "" : "WHERE a.student_id=? ") + "ORDER BY a.application_id";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (studentId != 0) ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nApplication | Student | Company | Job | Status");
                while (rs.next()) {
                    System.out.printf("%d | %s | %s | %s | %s%n",
                            rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5));
                }
            }
        }
    }

    private static void updateApplication(Connection con) throws SQLException {
        int id = readInt("Application ID: ", 1, Integer.MAX_VALUE);
        System.out.print("New status (SELECTED/REJECTED): ");
        String status = sc.nextLine().trim().toUpperCase(Locale.ROOT);
        if (!status.equals("SELECTED") && !status.equals("REJECTED")) {
            System.out.println("Invalid status.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE job_applications SET application_status=? WHERE application_id=? AND application_status='PENDING'")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            System.out.println(ps.executeUpdate() == 1 ? "Application status updated." : "Application not found or already decided.");
        }
    }

    private static void placementReport(Connection con) throws SQLException {
        String sql = "SELECT application_status, COUNT(*) AS total FROM job_applications GROUP BY application_status";
        int pending = 0, selected = 0, rejected = 0;
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                switch (rs.getString("application_status")) {
                    case "PENDING" -> pending = rs.getInt("total");
                    case "SELECTED" -> selected = rs.getInt("total");
                    case "REJECTED" -> rejected = rs.getInt("total");
                }
            }
        }
        System.out.println("\n===== PLACEMENT REPORT =====");
        System.out.println("Registered students: " + count(con, "students"));
        System.out.println("Available jobs: " + count(con, "jobs"));
        System.out.println("Total applications: " + count(con, "job_applications"));
        System.out.println("Pending: " + pending);
        System.out.println("Selected: " + selected);
        System.out.println("Rejected: " + rejected);
    }

    private static int count(Connection con, String table) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static void studentMenu(Connection con) throws SQLException {
        int id = readInt("Enter your student ID: ", 1, Integer.MAX_VALUE);
        try (PreparedStatement ps = con.prepareStatement("SELECT student_id FROM students WHERE student_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Student not found.");
                    return;
                }
            }
        }
        while (true) {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("1. View Profile");
            System.out.println("2. View Jobs");
            System.out.println("3. Apply for Job");
            System.out.println("4. View My Applications");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> viewProfile(con, id);
                case "2" -> viewJobs(con);
                case "3" -> applyForJob(con, id);
                case "4" -> viewApplications(con, id);
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewProfile(Connection con, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT student_name, department FROM students WHERE student_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Name: " + rs.getString(1));
                    System.out.println("Department: " + rs.getString(2));
                }
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT semester_no, percentage FROM student_semester_marks WHERE student_id=? ORDER BY semester_no")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                int total = 0, count = 0;
                while (rs.next()) {
                    System.out.println("Semester " + rs.getInt(1) + ": " + rs.getInt(2) + "%");
                    total += rs.getInt(2);
                    count++;
                }
                if (count > 0) System.out.printf("Average: %.2f%%%n", (double) total / count);
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT skill_name FROM student_skills WHERE student_id=? ORDER BY skill_name")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.print("Skills: ");
                while (rs.next()) System.out.print(rs.getString(1) + " ");
                System.out.println();
            }
        }
    }

    private static void applyForJob(Connection con, int studentId) throws SQLException {
        int jobId = readInt("Enter Job ID: ", 1, Integer.MAX_VALUE);
        double minimum;
        try (PreparedStatement ps = con.prepareStatement("SELECT min_percentage FROM jobs WHERE job_id=?")) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Job not found.");
                    return;
                }
                minimum = rs.getDouble(1);
            }
        }
        double average;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT AVG(percentage) FROM student_semester_marks WHERE student_id=?")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                average = rs.getDouble(1);
            }
        }
        if (average < minimum) {
            System.out.println("You are not eligible for this job.");
            return;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO job_applications(student_id, job_id) VALUES (?, ?)")) {
            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            ps.executeUpdate();
            System.out.println("Application submitted successfully.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("You have already applied for this job.");
        }
    }

    private static int readInt(String message, int min, int max) {
        while (true) {
            System.out.print(message);
            try {
                int value = Integer.parseInt(sc.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid number between " + min + " and " + max + ".");
        }
    }
}
