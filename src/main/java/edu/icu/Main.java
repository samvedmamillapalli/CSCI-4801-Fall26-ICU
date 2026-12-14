package edu.icu;

import edu.icu.data.DatabaseManager;
import edu.icu.model.Student;
import edu.icu.model.Submission;
import edu.icu.service.ImageMatchService;
import edu.icu.service.ZipService;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final String DB_PATH = "icu.db";
    private static final String STORAGE_DIR = "icu_data";
    private static final Set<String> loggedThisSession = new HashSet<>();
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RESET = "\u001B[0m";

    public static void main(String[] args) {
        DatabaseManager db = new DatabaseManager(DB_PATH);
        ZipService zipService = new ZipService(db, STORAGE_DIR);
        ImageMatchService matchService = new ImageMatchService();
        Scanner scanner = new Scanner(System.in);

        System.out.println("====================================================");
        System.out.println("   I-C-U Offline Exam Verification Terminal (v0.5)  ");
        System.out.println("====================================================");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Select option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> handleRosterImport(scanner, zipService);
                case "2" -> handleStudentIntake(scanner, db, matchService);
                case "3" -> handleViewLogs(db);
                case "4" -> handleOcsExport(scanner, zipService);
                case "5" -> {
                    running = false;
                    System.out.println("Shutting down I-C-U terminal.");
                }
                default -> System.out.println("Invalid option. Please enter 1-5.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Import Offline Roster ZIP");
        System.out.println("2. Student Lookup & Exam Intake");
        System.out.println("3. View All Session Logs");
        System.out.println("4. Export Flagged Evidence for OCS (ZIP)");
        System.out.println("5. Exit");
    }

    private static void handleRosterImport(Scanner scanner, ZipService zipService) {
        System.out.print("Enter path to roster ZIP file (e.g., sample_usb/roster.zip): ");
        String path = scanner.nextLine();
        try {
            System.out.println("SUCCESS: " + zipService.importRosterZip(path));
        } catch (Exception e) {
            System.out.println("ERROR importing roster: " + e.getMessage());
        }
    }

    private static void handleStudentIntake(Scanner scanner, DatabaseManager db, ImageMatchService matchService) {
        System.out.print("Enter ANY single student identifier (ID, First Name, Last Name, or Email): ");
        String query = scanner.nextLine();

        List<Student> matches = db.findStudentsByIdentifier(query);
        if (matches.isEmpty()) {
            System.out.println("No matching student found for '" + query + "'.");
            return;
        }

        Student selectedStudent;
        if (matches.size() == 1) {
            selectedStudent = matches.get(0);
            System.out.println("Matched Student: " + selectedStudent);
        } else {
            System.out.println("\nMultiple students matched '" + query + "'. Please disambiguate:");
            for (int i = 0; i < matches.size(); i++) {
                System.out.printf("  [%d] %s%n", i + 1, matches.get(i));
            }
            System.out.print("Select candidate number (1-" + matches.size() + "): ");
            try {
                int selection = Integer.parseInt(scanner.nextLine().trim());
                if (selection < 1 || selection > matches.size()) {
                    System.out.println("Invalid selection. Intake cancelled.");
                    return;
                }
                selectedStudent = matches.get(selection - 1);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Intake cancelled.");
                return;
            }
        }

        System.out.println("Stored Reference Image: " +
                (selectedStudent.getRefImagePath().isEmpty() ? "[NONE]" : selectedStudent.getRefImagePath()));
        System.out.print("Enter path to live capture image file (or press Enter to skip image): ");
        String liveImagePath = scanner.nextLine().trim();

        while (!liveImagePath.isEmpty() && !Files.exists(Paths.get(liveImagePath))) {
            System.out.print("Image file not found. Would you like to retry entering the path? (y/n): ");
            String retry = scanner.nextLine().trim().toLowerCase();
            if (!retry.equals("y")) {
                return;
            }
            System.out.print("Enter path to live capture image file (or press Enter to skip image): ");
            liveImagePath = scanner.nextLine().trim();
        }

        double score = matchService.computeSimilarityScore(selectedStudent.getRefImagePath(), liveImagePath);
        if (!liveImagePath.isEmpty() && new File(liveImagePath).length() > 0) {
            System.out.printf("Computed Image Similarity Score: %.2f (Threshold: %.2f)%n",
                    score, ImageMatchService.MATCH_THRESHOLD);
        }

        boolean alreadyLogged = loggedThisSession.contains(selectedStudent.getStudentId());
        if (alreadyLogged) {
            System.out.println("Student ID already logged in this session.");
        }

        if (matchService.isMatchPassed(score) && !alreadyLogged) {
            int logId = db.logSubmission(selectedStudent.getStudentId(), selectedStudent.getSection(), "ACCEPTED", score, null, liveImagePath);
            System.out.println(GREEN + "RESULT: Match" + RESET + " -> Submission ACCEPTED (Log #" + logId + ").");
        } else {
            String reviewReason;
            if (liveImagePath.isEmpty()) {
                reviewReason = "No camera: visual check needed";
            } else if (new File(liveImagePath).length() == 0) {
                reviewReason = "Face not detected";
            } else if (selectedStudent.getRefImagePath().isEmpty()) {
                reviewReason = "No photo on file";
            } else if (!matchService.isMatchPassed(score)) {
                reviewReason = "Face does not match photo on file";
            } else {
                reviewReason = "Student ID already logged in this session";
            }
            System.out.println(YELLOW + "RESULT: Review - " + reviewReason + RESET);
            System.out.print("Do you want to perform a Manual Override? (y/n): ");
            String overrideChoice = scanner.nextLine().trim().toLowerCase();
            while (!overrideChoice.equals("y") && !overrideChoice.equals("n")) {
                System.out.print("Please answer y or n. Do you want to perform a Manual Override? (y/n): ");
                overrideChoice = scanner.nextLine().trim().toLowerCase();
            }

            if (overrideChoice.equals("y")) {
                System.out.print("Enter mandatory override justification reason: ");
                String reason = scanner.nextLine().trim();
                while (reason.isEmpty()) {
                    System.out.print("Reason cannot be blank. Enter mandatory override justification reason: ");
                    reason = scanner.nextLine().trim();
                }
                int logId = db.logSubmission(selectedStudent.getStudentId(), selectedStudent.getSection(), "ACCEPTED_WITH_OVERRIDE", score, reason, liveImagePath);
                System.out.println("OVERRIDE LOGGED -> Submission ACCEPTED_WITH_OVERRIDE (Log #" + logId + ").");
            } else {
                int logId = db.logSubmission(selectedStudent.getStudentId(), selectedStudent.getSection(), "FLAGGED", score, "Operator declined override", liveImagePath);
                System.out.println("SUBMISSION FLAGGED -> Logged for OCS review (Log #" + logId + ").");
            }
        }
        loggedThisSession.add(selectedStudent.getStudentId());
    }

    private static void handleViewLogs(DatabaseManager db) {
        List<Submission> logs = db.getAllSubmissions();
        if (logs.isEmpty()) {
            System.out.println("No submissions logged yet.");
            return;
        }
        System.out.println("\n--- SESSION AUDIT LOGS ---");
        for (Submission log : logs) {
            System.out.println(log);
        }
    }

    private static void handleOcsExport(Scanner scanner, ZipService zipService) {
        System.out.print("Enter output directory for OCS export ZIP (e.g., ocs_exports): ");
        String outDir = scanner.nextLine();
        if (outDir.isBlank()) {
            outDir = "ocs_exports";
        }
        try {
            String exportedFile = zipService.exportOcsPackage(outDir);
            System.out.println("SUCCESS: Exported OCS evidence ZIP to: " + exportedFile);
        } catch (Exception e) {
            System.out.println("ERROR exporting OCS package: " + e.getMessage());
        }
    }
}
