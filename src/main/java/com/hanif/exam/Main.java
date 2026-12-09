package com.hanif.exam;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Console entry point and menu navigation. */
public class Main {
    private final Scanner in = new Scanner(System.in);
    private final ExamService service = new ExamService();

    public static void main(String[] args) {
        try {
            Database.initialize();
            new Main().run();
        } catch (Exception ex) {
            System.err.println("Application could not start: " + ex.getMessage());
        }
    }

    private void run() throws SQLException {
        System.out.println("\n====================================");
        System.out.println("   JAVA ONLINE EXAMINATION SYSTEM");
        System.out.println("====================================");
        if (!service.hasAdmin()) setupAdmin();
        while (true) {
            System.out.println("\n1. Student registration\n2. Login\n0. Exit");
            String choice = ask("Choose: ");
            try {
                switch (choice) {
                    case "1" -> registerStudent();
                    case "2" -> login();
                    case "0" -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Please choose 0, 1 or 2.");
                }
            } catch (Exception ex) { System.out.println("Error: " + ex.getMessage()); }
        }
    }

    private void setupAdmin() throws SQLException {
        System.out.println("\nFirst-time setup: create the administrator account.");
        while (true) {
            try {
                String username = ask("Admin username: ");
                String password = ask("Admin password (minimum 8 characters): ");
                service.registerAdmin(username, password);
                System.out.println("Administrator created. Keep the credentials private.");
                return;
            } catch (Exception ex) { System.out.println("Error: " + ex.getMessage()); }
        }
    }

    private void registerStudent() throws SQLException {
        service.registerStudent(ask("New username: "), ask("New password (minimum 8 characters): "));
        System.out.println("Registration successful. You can now log in.");
    }

    private void login() throws SQLException {
        ExamService.User user = service.login(ask("Username: "), ask("Password: "));
        if (user == null) { System.out.println("Invalid username or password."); return; }
        System.out.println("Welcome, " + user.username() + "!");
        if ("ADMIN".equals(user.role())) adminMenu(user); else studentMenu(user);
    }

    private void adminMenu(ExamService.User user) throws SQLException {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---\n1. Create exam\n2. Add question\n3. View exams\n0. Logout");
            switch (ask("Choose: ")) {
                case "1" -> createExam(user);
                case "2" -> addQuestion(user);
                case "3" -> showExams();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void createExam(ExamService.User user) throws SQLException {
        int id = service.createExam(user, ask("Exam title: "), ask("Description: "));
        System.out.println("Exam created with ID " + id + ". Add questions using this ID.");
    }

    private void addQuestion(ExamService.User user) throws SQLException {
        int id = number("Exam ID: ");
        service.addQuestion(user, id, ask("Question: "), ask("Option A: "), ask("Option B: "), ask("Option C: "), ask("Option D: "), ask("Correct option (A/B/C/D): "));
        System.out.println("Question added.");
    }

    private void studentMenu(ExamService.User user) throws SQLException {
        while (true) {
            System.out.println("\n--- STUDENT MENU ---\n1. View exams\n2. Take exam\n3. Attempt history\n0. Logout");
            switch (ask("Choose: ")) {
                case "1" -> showExams();
                case "2" -> takeExam(user);
                case "3" -> service.history(user).forEach(System.out::println);
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void showExams() throws SQLException {
        List<ExamService.Exam> exams = service.listExams();
        if (exams.isEmpty()) System.out.println("No exams are available yet.");
        else exams.forEach(e -> System.out.println(e.id() + ". " + e.title() + " — " + e.description()));
    }

    private void takeExam(ExamService.User user) throws SQLException {
        showExams();
        int id = number("Enter exam ID: ");
        List<ExamService.Question> questions = service.questionsForExam(id);
        if (questions.isEmpty()) { System.out.println("Exam not found or it has no questions."); return; }
        List<String> answers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            ExamService.Question q = questions.get(i);
            System.out.println("\nQ" + (i + 1) + ". " + q.text());
            System.out.println("A. " + q.a() + "\nB. " + q.b() + "\nC. " + q.c() + "\nD. " + q.d());
            String answer;
            do { answer = ask("Your answer (A/B/C/D): ").toUpperCase(); } while (!List.of("A", "B", "C", "D").contains(answer));
            answers.add(answer);
        }
        ExamService.Result result = service.saveAttempt(user, id, answers);
        System.out.println("\nSubmitted! Your score: " + result.score() + "/" + result.total());
    }

    private String ask(String prompt) { System.out.print(prompt); return in.nextLine().trim(); }
    private int number(String prompt) {
        while (true) {
            try { return Integer.parseInt(ask(prompt)); }
            catch (NumberFormatException ex) { System.out.println("Enter a valid whole number."); }
        }
    }
}
