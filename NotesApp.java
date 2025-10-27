// NotesApp.java
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotesApp {
    private static final String NOTES_FILE = "notes.txt";
    private static final String SEPARATOR = "---NOTE_SEPARATOR---";
    private static List<Note> notes = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=".repeat(50));
        System.out.println("        WELCOME TO NOTES APP");
        System.out.println("=".repeat(50));

        // Load existing notes from file
        loadNotesFromFile();

        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    createNote();
                    break;
                case 2:
                    viewAllNotes();
                    break;
                case 3:
                    viewNoteByIndex();
                    break;
                case 4:
                    searchNotes();
                    break;
                case 5:
                    editNote();
                    break;
                case 6:
                    deleteNote();
                    break;
                case 7:
                    exportNote();
                    break;
                case 8:
                    displayStatistics();
                    break;
                case 0:
                    System.out.println("\n✓ All notes saved successfully!");
                    System.out.println("Thank you for using Notes App. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("\n✗ Invalid choice! Please try again.");
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("                NOTES MENU");
        System.out.println("=".repeat(50));
        System.out.println("1. Create New Note");
        System.out.println("2. View All Notes");
        System.out.println("3. View Specific Note");
        System.out.println("4. Search Notes");
        System.out.println("5. Edit Note");
        System.out.println("6. Delete Note");
        System.out.println("7. Export Note to File");
        System.out.println("8. Statistics");
        System.out.println("0. Exit");
        System.out.println("=".repeat(50));
        System.out.println("Total Notes: " + notes.size());
    }

    private static void createNote() {
        System.out.println("\n--- Create New Note ---");
        System.out.print("Enter note title: ");
        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("✗ Title cannot be empty!");
            return;
        }

        System.out.println("Enter note content (type 'END' on a new line to finish):");
        StringBuilder content = new StringBuilder();
        String line;

        while (!(line = scanner.nextLine()).equals("END")) {
            content.append(line).append("\n");
        }

        if (content.length() == 0) {
            System.out.println("✗ Content cannot be empty!");
            return;
        }

        Note note = new Note(title, content.toString().trim());
        notes.add(note);

        // Save to file immediately
        saveNotesToFile();

        System.out.println("\n✓ Note created successfully!");
        System.out.println("Note ID: " + (notes.size()));
    }

    private static void viewAllNotes() {
        if (notes.isEmpty()) {
            System.out.println("\n✗ No notes available!");
            return;
        }

        System.out.println("\n" + "=".repeat(50));
        System.out.println("             ALL NOTES");
        System.out.println("=".repeat(50));

        for (int i = 0; i < notes.size(); i++) {
            Note note = notes.get(i);
            System.out.println("\n[" + (i + 1) + "] " + note.getTitle());
            System.out.println("Created: " + note.getTimestamp());
            System.out.println("Preview: " + getPreview(note.getContent(), 60));
            System.out.println("-".repeat(50));
        }
    }

    private static void viewNoteByIndex() {
        if (notes.isEmpty()) {
            System.out.println("\n✗ No notes available!");
            return;
        }

        System.out.print("\nEnter note number (1-" + notes.size() + "): ");
        int index = getIntInput("") - 1;

        if (index < 0 || index >= notes.size()) {
            System.out.println("✗ Invalid note number!");
            return;
        }

        Note note = notes.get(index);
        displayFullNote(note, index + 1);
    }

    private static void searchNotes() {
        if (notes.isEmpty()) {
            System.out.println("\n✗ No notes available!");
            return;
        }

        System.out.print("\nEnter search keyword: ");
        String keyword = scanner.nextLine().trim().toLowerCase();

        if (keyword.isEmpty()) {
            System.out.println("✗ Search keyword cannot be empty!");
            return;
        }

        System.out.println("\n=== Search Results for: '" + keyword + "' ===");
        boolean found = false;

        for (int i = 0; i < notes.size(); i++) {
            Note note = notes.get(i);
            if (note.getTitle().toLowerCase().contains(keyword) ||
                    note.getContent().toLowerCase().contains(keyword)) {
                System.out.println("\n[" + (i + 1) + "] " + note.getTitle());
                System.out.println("Created: " + note.getTimestamp());
                System.out.println("Preview: " + getPreview(note.getContent(), 60));
                System.out.println("-".repeat(50));
                found = true;
            }
        }

        if (!found) {
            System.out.println("No notes found matching '" + keyword + "'");
        }
    }

    private static void editNote() {
        if (notes.isEmpty()) {
            System.out.println("\n✗ No notes available!");
            return;
        }

        System.out.print("\nEnter note number to edit (1-" + notes.size() + "): ");
        int index = getIntInput("") - 1;

        if (index < 0 || index >= notes.size()) {
            System.out.println("✗ Invalid note number!");
            return;
        }

        Note note = notes.get(index);
        displayFullNote(note, index + 1);

        System.out.println("\n--- Edit Note ---");
        System.out.println("1. Edit Title");
        System.out.println("2. Edit Content");
        System.out.println("3. Edit Both");
        System.out.print("Choose option: ");
        int choice = getIntInput("");

        switch (choice) {
            case 1:
                System.out.print("Enter new title: ");
                String newTitle = scanner.nextLine().trim();
                if (!newTitle.isEmpty()) {
                    note.setTitle(newTitle);
                    note.updateTimestamp();
                    saveNotesToFile();
                    System.out.println("✓ Title updated successfully!");
                }
                break;
            case 2:
                System.out.println("Enter new content (type 'END' on a new line to finish):");
                StringBuilder newContent = new StringBuilder();
                String line;
                while (!(line = scanner.nextLine()).equals("END")) {
                    newContent.append(line).append("\n");
                }
                if (newContent.length() > 0) {
                    note.setContent(newContent.toString().trim());
                    note.updateTimestamp();
                    saveNotesToFile();
                    System.out.println("✓ Content updated successfully!");
                }
                break;
            case 3:
                System.out.print("Enter new title: ");
                String newTitle2 = scanner.nextLine().trim();
                System.out.println("Enter new content (type 'END' on a new line to finish):");
                StringBuilder newContent2 = new StringBuilder();
                String line2;
                while (!(line2 = scanner.nextLine()).equals("END")) {
                    newContent2.append(line2).append("\n");
                }
                if (!newTitle2.isEmpty() && newContent2.length() > 0) {
                    note.setTitle(newTitle2);
                    note.setContent(newContent2.toString().trim());
                    note.updateTimestamp();
                    saveNotesToFile();
                    System.out.println("✓ Note updated successfully!");
                }
                break;
            default:
                System.out.println("✗ Invalid choice!");
        }
    }

    private static void deleteNote() {
        if (notes.isEmpty()) {
            System.out.println("\n✗ No notes available!");
            return;
        }

        System.out.print("\nEnter note number to delete (1-" + notes.size() + "): ");
        int index = getIntInput("") - 1;

        if (index < 0 || index >= notes.size()) {
            System.out.println("✗ Invalid note number!");
            return;
        }

        Note note = notes.get(index);
        System.out.println("\nAre you sure you want to delete:");
        System.out.println("'" + note.getTitle() + "'?");
        System.out.print("Type 'YES' to confirm: ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("YES")) {
            notes.remove(index);
            saveNotesToFile();
            System.out.println("✓ Note deleted successfully!");
        } else {
            System.out.println("✗ Deletion cancelled.");
        }
    }

    private static void exportNote() {
        if (notes.isEmpty()) {
            System.out.println("\n✗ No notes available!");
            return;
        }

        System.out.print("\nEnter note number to export (1-" + notes.size() + "): ");
        int index = getIntInput("") - 1;

        if (index < 0 || index >= notes.size()) {
            System.out.println("✗ Invalid note number!");
            return;
        }

        Note note = notes.get(index);
        String filename = note.getTitle().replaceAll("[^a-zA-Z0-9]", "_") + ".txt";

        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("Title: " + note.getTitle() + "\n");
            writer.write("Created: " + note.getTimestamp() + "\n");
            writer.write("=" .repeat(50) + "\n\n");
            writer.write(note.getContent());
            System.out.println("✓ Note exported to: " + filename);
        } catch (IOException e) {
            System.out.println("✗ Error exporting note: " + e.getMessage());
        }
    }

    private static void displayStatistics() {
        if (notes.isEmpty()) {
            System.out.println("\n✗ No notes available!");
            return;
        }

        int totalNotes = notes.size();
        int totalWords = 0;
        int totalChars = 0;

        for (Note note : notes) {
            totalWords += note.getContent().split("\\s+").length;
            totalChars += note.getContent().length();
        }

        System.out.println("\n=== Notes Statistics ===");
        System.out.println("Total Notes: " + totalNotes);
        System.out.println("Total Words: " + totalWords);
        System.out.println("Total Characters: " + totalChars);
        System.out.println("Average Words per Note: " + (totalWords / totalNotes));
        System.out.println("Average Characters per Note: " + (totalChars / totalNotes));
    }

    private static void displayFullNote(Note note, int number) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("[" + number + "] " + note.getTitle());
        System.out.println("Created: " + note.getTimestamp());
        System.out.println("=".repeat(50));
        System.out.println(note.getContent());
        System.out.println("=".repeat(50));
    }

    private static String getPreview(String content, int length) {
        if (content.length() <= length) {
            return content.replace("\n", " ");
        }
        return content.substring(0, length).replace("\n", " ") + "...";
    }

    // FILE I/O METHODS

    private static void saveNotesToFile() {
        try (FileWriter writer = new FileWriter(NOTES_FILE)) {
            for (Note note : notes) {
                writer.write(note.getTitle() + "\n");
                writer.write(note.getTimestamp() + "\n");
                writer.write(note.getContent() + "\n");
                writer.write(SEPARATOR + "\n");
            }
        } catch (IOException e) {
            System.out.println("✗ Error saving notes: " + e.getMessage());
        }
    }

    private static void loadNotesFromFile() {
        File file = new File(NOTES_FILE);
        if (!file.exists()) {
            System.out.println("✓ Starting fresh - no existing notes file found.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(NOTES_FILE))) {
            String line;
            String title = null;
            String timestamp = null;
            StringBuilder content = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                if (line.equals(SEPARATOR)) {
                    if (title != null && timestamp != null) {
                        Note note = new Note(title, content.toString().trim(), timestamp);
                        notes.add(note);
                    }
                    title = null;
                    timestamp = null;
                    content = new StringBuilder();
                } else if (title == null) {
                    title = line;
                } else if (timestamp == null) {
                    timestamp = line;
                } else {
                    content.append(line).append("\n");
                }
            }

            System.out.println("✓ Loaded " + notes.size() + " note(s) from file.");
        } catch (IOException e) {
            System.out.println("✗ Error loading notes: " + e.getMessage());
        }
    }

    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Invalid input. " + prompt);
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        return value;
    }
}

// Note class to represent individual notes
class Note {
    private String title;
    private String content;
    private String timestamp;

    public Note(String title, String content) {
        this.title = title;
        this.content = content;
        this.timestamp = getCurrentTimestamp();
    }

    public Note(String title, String content, String timestamp) {
        this.title = title;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void updateTimestamp() {
        this.timestamp = getCurrentTimestamp() + " (edited)";
    }

    private String getCurrentTimestamp() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return now.format(formatter);
    }
}