package MiniProject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class Main extends JFrame {

    // Subject names
    private final String[] subjects = {
        "Java", "Data Structures", "COA", "Maths", "Python"
    };

    // Input fields
    private JTextField nameField;
    private JTextField rollField;
    private JTextField[] markFields;

    // Table and student storage
    private DefaultTableModel tableModel;
    private JTable resultTable;
    private final List<Student> students = new ArrayList<>();

    // Constructor
    public Main() {
        setTitle("Student Result Processing System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
            "STUDENT RESULT PROCESSING SYSTEM",
            SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(25, 70, 130));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        add(heading, BorderLayout.NORTH);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        inputPanel.setBorder(
            BorderFactory.createTitledBorder("Enter Student Details")
        );

        nameField = new JTextField();
        rollField = new JTextField();
        markFields = new JTextField[subjects.length];

        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Roll Number:"));
        inputPanel.add(rollField);

        for (int i = 0; i < subjects.length; i++) {
            inputPanel.add(new JLabel(subjects[i] + " Marks (Out of 100):"));
            markFields[i] = new JTextField();
            inputPanel.add(markFields[i]);
        }

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add Student");
        JButton saveButton = new JButton("Save Report Cards");
        JButton clearButton = new JButton("Clear Fields");

        addButton.setBackground(new Color(50, 150, 90));
        addButton.setForeground(Color.WHITE);

        saveButton.setBackground(new Color(40, 100, 180));
        saveButton.setForeground(Color.WHITE);

        clearButton.setBackground(new Color(180, 70, 70));
        clearButton.setForeground(Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Result table
        String[] columns = {
            "Rank", "Name", "Roll No.",
            "Total", "Percentage", "Grade", "CGPA"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable = new JTable(tableModel);
        resultTable.setRowHeight(25);
        resultTable.setFont(new Font("Arial", Font.PLAIN, 13));
        resultTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(resultTable);
        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Student Results and Rankings")
        );

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addStudent());
        saveButton.addActionListener(e -> saveReportCards());
        clearButton.addActionListener(e -> clearFields());

        setVisible(true);
    }

    // Add student and calculate result
    private void addStudent() {

        String name = nameField.getText().trim();
        String roll = rollField.getText().trim();

        if (name.isEmpty() || roll.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter student name and roll number."
            );
            return;
        }

        // Check duplicate roll number
        for (Student s : students) {
            if (s.roll.equalsIgnoreCase(roll)) {
                JOptionPane.showMessageDialog(
                    this,
                    "This roll number already exists!"
                );
                return;
            }
        }

        int[] marks = new int[subjects.length];

        try {
            for (int i = 0; i < subjects.length; i++) {

                String value = markFields[i].getText().trim();

                if (value.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Enter marks for " + subjects[i]
                    );
                }

                marks[i] = Integer.parseInt(value);

                if (marks[i] < 0 || marks[i] > 100) {
                    throw new IllegalArgumentException(
                        subjects[i] + " marks must be between 0 and 100."
                    );
                }
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter valid integer marks."
            );
            return;

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );
            return;
        }

        // Calculate total
        int total = 0;

        for (int mark : marks) {
            total += mark;
        }

        double percentage = total / 5.0;

        // Calculate grade and CGPA
        String grade;
        double cgpa;

        if (percentage >= 90) {
            grade = "O";
            cgpa = 10.0;
        } else if (percentage >= 80) {
            grade = "A+";
            cgpa = 9.0;
        } else if (percentage >= 70) {
            grade = "A";
            cgpa = 8.0;
        } else if (percentage >= 60) {
            grade = "B+";
            cgpa = 7.0;
        } else if (percentage >= 50) {
            grade = "B";
            cgpa = 6.0;
        } else if (percentage >= 40) {
            grade = "C";
            cgpa = 5.0;
        } else {
            grade = "F";
            cgpa = 0.0;
        }

        // Create student object
        Student student = new Student(
            name, roll, marks, total, percentage, grade, cgpa
        );

        students.add(student);

        // Update rankings and table
        updateRankings();

        JOptionPane.showMessageDialog(
            this,
            "Student added successfully!\n\n" +
            "Name: " + name +
            "\nTotal: " + total + "/500" +
            "\nPercentage: " + String.format("%.2f", percentage) + "%" +
            "\nGrade: " + grade +
            "\nCGPA: " + cgpa
        );

        clearFields();
    }

    // Calculate ranks among classmates
    private void updateRankings() {

        List<Student> sortedStudents = new ArrayList<>(students);

        sortedStudents.sort(
            Comparator.comparingInt((Student s) -> s.total).reversed()
        );

        tableModel.setRowCount(0);

        int rank = 0;
        int previousTotal = -1;

        for (int i = 0; i < sortedStudents.size(); i++) {

            Student s = sortedStudents.get(i);

            // Students with equal marks get equal ranks
            if (s.total != previousTotal) {
                rank = i + 1;
            }

            s.rank = rank;
            previousTotal = s.total;

            tableModel.addRow(new Object[]{
                s.rank,
                s.name,
                s.roll,
                s.total + "/500",
                String.format("%.2f%%", s.percentage),
                s.grade,
                String.format("%.1f", s.cgpa)
            });
        }
    }

    // Save all report cards into a file
    private void saveReportCards() {

        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No student records available to save!"
            );
            return;
        }

        File directory = new File("MiniProject/reports");

        if (!directory.exists() && !directory.mkdirs()) {
            JOptionPane.showMessageDialog(
                this,
                "Could not create reports folder!"
            );
            return;
        }

        File file = new File(directory, "report_cards.txt");

        try (
            BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                    new FileOutputStream(file), "UTF-8"
                )
            )
        ) {

            for (Student s : students) {

                writer.write("====================================");
                writer.newLine();
                writer.write("       STUDENT REPORT CARD");
                writer.newLine();
                writer.write("====================================");
                writer.newLine();

                writer.write("Student Name : " + s.name);
                writer.newLine();

                writer.write("Roll Number  : " + s.roll);
                writer.newLine();

                writer.write("------------------------------------");
                writer.newLine();

                for (int i = 0; i < subjects.length; i++) {
                    writer.write(
                        subjects[i] + " : " + s.marks[i] + "/100"
                    );
                    writer.newLine();
                }

                writer.write("------------------------------------");
                writer.newLine();

                writer.write("Total Marks  : " + s.total + "/500");
                writer.newLine();

                writer.write(
                    "Percentage   : " +
                    String.format("%.2f", s.percentage) + "%"
                );
                writer.newLine();

                writer.write("Grade        : " + s.grade);
                writer.newLine();

                writer.write("CGPA         : " + s.cgpa);
                writer.newLine();

                writer.write("Class Rank   : " + s.rank);
                writer.newLine();

                writer.write("====================================");
                writer.newLine();
                writer.newLine();
            }

            JOptionPane.showMessageDialog(
                this,
                "Report cards saved successfully!\n\nLocation: " +
                file.getAbsolutePath()
            );

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Error saving report cards: " + ex.getMessage()
            );
        }
    }

    // Clear input fields
    private void clearFields() {

        nameField.setText("");
        rollField.setText("");

        for (JTextField field : markFields) {
            field.setText("");
        }

        nameField.requestFocus();
    }

    // Student class
    static class Student {

        String name;
        String roll;
        int[] marks;
        int total;
        double percentage;
        String grade;
        double cgpa;
        int rank;

        Student(
            String name,
            String roll,
            int[] marks,
            int total,
            double percentage,
            String grade,
            double cgpa
        ) {
            this.name = name;
            this.roll = roll;
            this.marks = marks.clone();
            this.total = total;
            this.percentage = percentage;
            this.grade = grade;
            this.cgpa = cgpa;
        }
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Main();
        });
    }
}
