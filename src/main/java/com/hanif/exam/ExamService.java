package com.hanif.exam;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Database operations for users, exams, questions and results. */
public class ExamService {
    public record User(int id, String username, String role) { }
    public record Exam(int id, String title, String description) { }
    public record Question(int id, String text, String a, String b, String c, String d, String correct) { }
    public record Result(int score, int total) { }

    public boolean hasAdmin() throws SQLException {
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM users WHERE role='ADMIN'")) {
            try (ResultSet r = p.executeQuery()) { return r.next() && r.getInt(1) > 0; }
        }
    }

    public void registerAdmin(String username, String password) throws SQLException {
        if (hasAdmin()) throw new IllegalStateException("An administrator account already exists.");
        register(username, password, "ADMIN");
    }

    public void registerStudent(String username, String password) throws SQLException {
        register(username, password, "STUDENT");
    }

    private void register(String username, String password, String role) throws SQLException {
        String clean = username == null ? "" : username.trim();
        if (!clean.matches("[A-Za-z0-9_]{3,24}")) throw new IllegalArgumentException("Username must be 3–24 characters (letters, numbers or underscore).");
        String hash = PasswordUtil.hash(password);
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("INSERT INTO users(username,password_hash,role) VALUES(?,?,?)")) {
            p.setString(1, clean); p.setString(2, hash); p.setString(3, role); p.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("unique")) throw new IllegalArgumentException("That username is already taken.");
            throw ex;
        }
    }

    public User login(String username, String password) throws SQLException {
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("SELECT id,username,password_hash,role FROM users WHERE username=? COLLATE NOCASE")) {
            p.setString(1, username == null ? "" : username.trim());
            try (ResultSet r = p.executeQuery()) {
                if (!r.next() || !PasswordUtil.verify(password, r.getString("password_hash"))) return null;
                return new User(r.getInt("id"), r.getString("username"), r.getString("role"));
            }
        }
    }

    public int createExam(User actor, String title, String description) throws SQLException {
        requireRole(actor, "ADMIN");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Exam title is required.");
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("INSERT INTO exams(title,description,created_by) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, title.trim()); p.setString(2, description == null ? "" : description.trim()); p.setInt(3, actor.id()); p.executeUpdate();
            try (ResultSet keys = p.getGeneratedKeys()) { if (keys.next()) return keys.getInt(1); }
        }
        throw new SQLException("Could not create exam.");
    }

    public void addQuestion(User actor, int examId, String text, String a, String b, String cOption, String d, String correct) throws SQLException {
        requireRole(actor, "ADMIN");
        if (text == null || text.isBlank() || a == null || a.isBlank() || b == null || b.isBlank() || cOption == null || cOption.isBlank() || d == null || d.isBlank()) throw new IllegalArgumentException("Question and all four options are required.");
        String answer = correct == null ? "" : correct.trim().toUpperCase();
        if (!List.of("A", "B", "C", "D").contains(answer)) throw new IllegalArgumentException("Correct option must be A, B, C or D.");
        try (Connection conn = Database.connect(); PreparedStatement exists = conn.prepareStatement("SELECT 1 FROM exams WHERE id=?")) {
            exists.setInt(1, examId);
            try (ResultSet rs = exists.executeQuery()) { if (!rs.next()) throw new IllegalArgumentException("Exam not found."); }
            try (PreparedStatement p = conn.prepareStatement("INSERT INTO questions(exam_id,question_text,option_a,option_b,option_c,option_d,correct_option) VALUES(?,?,?,?,?,?,?)")) {
                p.setInt(1, examId); p.setString(2, text.trim()); p.setString(3, a.trim()); p.setString(4, b.trim()); p.setString(5, cOption.trim()); p.setString(6, d.trim()); p.setString(7, answer); p.executeUpdate();
            }
        }
    }

    public List<Exam> listExams() throws SQLException {
        List<Exam> exams = new ArrayList<>();
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("SELECT e.id,e.title,e.description,COUNT(q.id) question_count FROM exams e LEFT JOIN questions q ON q.exam_id=e.id GROUP BY e.id ORDER BY e.id DESC"); ResultSet r = p.executeQuery()) {
            while (r.next()) exams.add(new Exam(r.getInt("id"), r.getString("title"), r.getString("description") + " [" + r.getInt("question_count") + " questions]"));
        }
        return exams;
    }

    public List<Question> questionsForExam(int examId) throws SQLException {
        List<Question> questions = new ArrayList<>();
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("SELECT * FROM questions WHERE exam_id=? ORDER BY id")) {
            p.setInt(1, examId);
            try (ResultSet r = p.executeQuery()) { while (r.next()) questions.add(new Question(r.getInt("id"), r.getString("question_text"), r.getString("option_a"), r.getString("option_b"), r.getString("option_c"), r.getString("option_d"), r.getString("correct_option"))); }
        }
        return questions;
    }

    public Result saveAttempt(User actor, int examId, List<String> answers) throws SQLException {
        requireRole(actor, "STUDENT");
        List<Question> questions = questionsForExam(examId);
        if (questions.isEmpty()) throw new IllegalArgumentException("This exam has no questions yet.");
        int score = 0;
        for (int i = 0; i < questions.size(); i++) if (i < answers.size() && questions.get(i).correct().equalsIgnoreCase(answers.get(i))) score++;
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("INSERT INTO attempts(student_id,exam_id,score,total) VALUES(?,?,?,?)")) {
            p.setInt(1, actor.id()); p.setInt(2, examId); p.setInt(3, score); p.setInt(4, questions.size()); p.executeUpdate();
        }
        return new Result(score, questions.size());
    }

    public List<String> history(User actor) throws SQLException {
        requireRole(actor, "STUDENT");
        List<String> rows = new ArrayList<>();
        try (Connection c = Database.connect(); PreparedStatement p = c.prepareStatement("SELECT e.title,a.score,a.total,a.attempted_at FROM attempts a JOIN exams e ON e.id=a.exam_id WHERE a.student_id=? ORDER BY a.id DESC")) {
            p.setInt(1, actor.id());
            try (ResultSet r = p.executeQuery()) { while (r.next()) rows.add(r.getString("title") + " | " + r.getInt("score") + "/" + r.getInt("total") + " | " + r.getString("attempted_at")); }
        }
        return rows;
    }

    private static void requireRole(User actor, String role) {
        if (actor == null || !role.equals(actor.role())) throw new SecurityException("You are not authorized to perform this action.");
    }
}
