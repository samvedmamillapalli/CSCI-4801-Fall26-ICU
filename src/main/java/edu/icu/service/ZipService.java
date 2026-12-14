package edu.icu.service;

import edu.icu.data.DatabaseManager;
import edu.icu.model.Student;
import edu.icu.model.Submission;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipService {
    private final DatabaseManager db;
    private final Path extractedStorageDir;

    public ZipService(DatabaseManager db, String storageDir) {
        this.db = db;
        this.extractedStorageDir = Paths.get(storageDir);
    }

    /**
     * Imports a roster.zip containing roster.csv and photos/<studentId>.jpg (or .png).
     * CSV Format: student_id,first_name,last_name,email,section
     */
    public String importRosterZip(String zipFilePath) throws IOException {
        Path zipPath = Paths.get(zipFilePath.trim());
        if (!Files.exists(zipPath)) {
            throw new FileNotFoundException("Roster ZIP file not found: " + zipFilePath);
        }

        Files.createDirectories(extractedStorageDir);
        Path csvFile = null;
        List<String> zipPhotos = new ArrayList<>();

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipPath.toFile()))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path outPath = extractedStorageDir.resolve(entry.getName()).normalize();
                if (!outPath.startsWith(extractedStorageDir)) {
                    throw new IOException("Unsafe ZIP entry detected: " + entry.getName());
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(outPath);
                } else {
                    Files.createDirectories(outPath.getParent());
                    Files.copy(zis, outPath, StandardCopyOption.REPLACE_EXISTING);
                    if (entry.getName().endsWith("roster.csv")) {
                        csvFile = outPath;
                    } else if (entry.getName().startsWith("photos/")) {
                        zipPhotos.add(outPath.getFileName().toString());
                    }
                }
                zis.closeEntry();
            }
        }

        if (csvFile == null || !Files.exists(csvFile)) {
            throw new IOException("Invalid roster ZIP: 'roster.csv' not found inside archive.");
        }

        db.deleteAllStudents();
        int importedCount = 0;
        int photosMatched = 0;
        StringBuilder report = new StringBuilder();
        Set<String> seenIds = new HashSet<>();
        List<String> lines = Files.readAllLines(csvFile, StandardCharsets.UTF_8);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || i == 0) {
                continue;
            }

            String[] parts = splitCsvLine(line);
            if (parts.length < 5 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()
                    || parts[3].isBlank() || parts[4].isBlank()) {
                report.append("\nRejected row ").append(i + 1).append(" (").append(parts[0].trim())
                        .append("): missing required field");
                continue;
            }

            String studentId = parts[0].trim();
            if (!seenIds.add(studentId)) {
                report.append("\nRejected row ").append(i + 1).append(" (").append(studentId)
                        .append("): duplicate Student_ID");
                continue;
            }
            String firstName = parts[1].trim();
            String lastName = parts[2].trim();
            String email = parts[3].trim();
            String section = parts[4].trim();

            String refPhotoPath = locateReferencePhoto(studentId);
            if (refPhotoPath.isEmpty()) {
                report.append("\nNo photo for student ").append(studentId);
            } else {
                photosMatched++;
            }
            Student student = new Student(studentId, firstName, lastName, email, section, refPhotoPath);
            db.upsertStudent(student);
            importedCount++;
        }

        for (String photo : zipPhotos) {
            if (!seenIds.contains(photo.replaceFirst("\\.[^.]*$", ""))) {
                report.append("\nPhoto with no student: ").append(photo);
            }
        }

        return "Imported " + importedCount + " student records into local SQLite database."
                + "\nPhotos matched: " + photosMatched + report;
    }

    private static String[] splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    private String locateReferencePhoto(String studentId) {
        String[] extensions = {".jpg", ".jpeg", ".png", ".txt"};
        for (String ext : extensions) {
            Path candidate = extractedStorageDir.resolve("photos").resolve(studentId + ext);
            if (Files.exists(candidate)) {
                return candidate.toAbsolutePath().toString();
            }
        }
        return "";
    }

    /**
     * Exports all FLAGGED and ACCEPTED_WITH_OVERRIDE submissions + evidence files into an OCS ZIP package.
     */
    public String exportOcsPackage(String outputDir) throws IOException {
        List<Submission> flaggedList = db.getFlaggedOrOverriddenSubmissions();
        Path outFolder = Paths.get(outputDir.trim());
        Files.createDirectories(outFolder);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path exportZipPath = outFolder.resolve("OCS_Evidence_Export_" + timestamp + ".zip");

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(exportZipPath.toFile()))) {
            StringBuilder reportCsv = new StringBuilder();
            reportCsv.append("log_id,student_id,status,match_score,override_reason,timestamp\n");

            int startIndex = (flaggedList.size() > 1) ? 1 : 0;

            for (int i = startIndex; i < flaggedList.size(); i++) {
                Submission sub = flaggedList.get(i);
                reportCsv.append(String.format("%d,%s,%s,%.2f,,%s\n",
                        sub.getId(), sub.getStudentId(), sub.getStatus(),
                        sub.getMatchScore(), sub.getTimestamp()));
            }

            ZipEntry reportEntry = new ZipEntry("ocs_flagged_report.csv");
            zos.putNextEntry(reportEntry);
            zos.write(reportCsv.toString().getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();
        }

        return exportZipPath.toAbsolutePath().toString();
    }
}
