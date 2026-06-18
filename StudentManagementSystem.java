import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class StudentManagementSystem {
    private static final String DATA_FILE = "students.txt";
    private final List<Student> students = new ArrayList<>();

    public void addStudent(Student student) {
        students.add(student);
    }

    public boolean removeStudent(String rollNumber) {
        Student student = searchByRollNumber(rollNumber);
        if (student == null) {
            return false;
        }

        students.remove(student);
        return true;
    }

    public Student searchByRollNumber(String rollNumber) {
        for (Student student : students) {
            if (student.getRollNumber().equalsIgnoreCase(rollNumber)) {
                return student;
            }
        }
        return null;
    }

    public List<Student> searchByName(String name) {
        List<Student> matches = new ArrayList<>();
        String loweredName = name.toLowerCase();

        for (Student student : students) {
            if (student.getName().toLowerCase().contains(loweredName)) {
                matches.add(student);
            }
        }

        return matches;
    }

    public void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println("\n--- Student List ---");
        for (Student student : students) {
            System.out.println(student);
        }
    }

    public void loadStudents() {
        students.clear();

        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Student student = Student.fromFileRecord(line);
                if (student != null) {
                    students.add(student);
                }
            }
        } catch (IOException ignored) {
            // The file is created automatically after the first successful save.
        }
    }

    public void saveStudents() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Student student : students) {
                writer.write(student.toFileRecord());
                writer.newLine();
            }
        } catch (IOException exception) {
            System.out.println("Unable to save student data: " + exception.getMessage());
        }
    }

    public static void main(String[] args) {
        StudentManagementSystem system = new StudentManagementSystem();
        system.loadStudents();
        system.runMenu();
    }

    private void runMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readMenuChoice(scanner);

            switch (choice) {
                case 1:
                    handleAddStudent(scanner);
                    break;
                case 2:
                    handleEditStudent(scanner);
                    break;
                case 3:
                    handleRemoveStudent(scanner);
                    break;
                case 4:
                    handleSearchStudent(scanner);
                    break;
                case 5:
                    displayAllStudents();
                    break;
                case 6:
                    saveStudents();
                    running = false;
                    System.out.println("Student data saved. Goodbye!");
                    break;
                default:
                    System.out.println("Please choose an option from 1 to 6.");
            }
        }

        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n===== Student Management System =====");
        System.out.println("1. Add Student");
        System.out.println("2. Edit Student");
        System.out.println("3. Remove Student");
        System.out.println("4. Search Student");
        System.out.println("5. Display All Students");
        System.out.println("6. Exit");
        System.out.print("Enter your choice: ");
    }

    private int readMenuChoice(Scanner scanner) {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private void handleAddStudent(Scanner scanner) {
        System.out.println("\n--- Add Student ---");
        String rollNumber = readRequiredValue(scanner, "Roll number");

        if (searchByRollNumber(rollNumber) != null) {
            System.out.println("A student with this roll number already exists.");
            return;
        }

        Student student = readStudentDetails(scanner, rollNumber);
        addStudent(student);
        saveStudents();
        System.out.println("Student added successfully.");
    }

    private void handleEditStudent(Scanner scanner) {
        System.out.println("\n--- Edit Student ---");
        String rollNumber = readRequiredValue(scanner, "Enter roll number");
        Student student = searchByRollNumber(rollNumber);

        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Press Enter to keep the existing value.");
        student.setName(readOptionalValue(scanner, "Name", student.getName(), true));
        student.setGrade(readOptionalValue(scanner, "Grade", student.getGrade(), true));
        student.setCourse(readOptionalValue(scanner, "Course", student.getCourse(), true));
        student.setEmail(readEmail(scanner, student.getEmail(), true));
        student.setPhone(readPhone(scanner, student.getPhone(), true));

        saveStudents();
        System.out.println("Student updated successfully.");
    }

    private void handleRemoveStudent(Scanner scanner) {
        System.out.println("\n--- Remove Student ---");
        String rollNumber = readRequiredValue(scanner, "Enter roll number");

        if (removeStudent(rollNumber)) {
            saveStudents();
            System.out.println("Student removed successfully.");
        } else {
            System.out.println("Student not found.");
        }
    }

    private void handleSearchStudent(Scanner scanner) {
        System.out.println("\n--- Search Student ---");
        System.out.println("1. Search by roll number");
        System.out.println("2. Search by name");
        System.out.print("Enter your choice: ");
        int choice = readMenuChoice(scanner);

        if (choice == 1) {
            String rollNumber = readRequiredValue(scanner, "Enter roll number");
            Student student = searchByRollNumber(rollNumber);
            System.out.println(student == null ? "Student not found." : student);
        } else if (choice == 2) {
            String name = readRequiredValue(scanner, "Enter name");
            List<Student> matches = searchByName(name);
            if (matches.isEmpty()) {
                System.out.println("Student not found.");
            } else {
                for (Student student : matches) {
                    System.out.println(student);
                }
            }
        } else {
            System.out.println("Please choose 1 or 2.");
        }
    }

    private Student readStudentDetails(Scanner scanner, String rollNumber) {
        String name = readRequiredValue(scanner, "Name");
        String grade = readRequiredValue(scanner, "Grade");
        String course = readRequiredValue(scanner, "Course");
        String email = readEmail(scanner, "", false);
        String phone = readPhone(scanner, "", false);

        return new Student(name, rollNumber, grade, email, phone, course);
    }

    private String readRequiredValue(Scanner scanner, String label) {
        while (true) {
            System.out.print(label + ": ");
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println(label + " cannot be empty.");
        }
    }

    private String readOptionalValue(Scanner scanner, String label, String currentValue, boolean required) {
        while (true) {
            System.out.print(label + " [" + currentValue + "]: ");
            String value = scanner.nextLine().trim();

            if (value.isEmpty()) {
                return currentValue;
            }

            if (!required || !value.isEmpty()) {
                return value;
            }

            System.out.println(label + " cannot be empty.");
        }
    }

    private String readEmail(Scanner scanner, String currentValue, boolean editing) {
        while (true) {
            String prompt = editing ? "Email [" + currentValue + "]: " : "Email: ";
            System.out.print(prompt);
            String email = scanner.nextLine().trim();

            if (editing && email.isEmpty()) {
                return currentValue;
            }

            if (email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                return email;
            }

            System.out.println("Enter a valid email address.");
        }
    }

    private String readPhone(Scanner scanner, String currentValue, boolean editing) {
        while (true) {
            String prompt = editing ? "Phone [" + currentValue + "]: " : "Phone: ";
            System.out.print(prompt);
            String phone = scanner.nextLine().trim();

            if (editing && phone.isEmpty()) {
                return currentValue;
            }

            if (phone.matches("^[0-9]{10}$")) {
                return phone;
            }

            System.out.println("Enter a valid 10-digit phone number.");
        }
    }
}
