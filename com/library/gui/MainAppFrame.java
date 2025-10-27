package com.library.gui;

import com.library.core.FineCalculator;
import com.library.data.DatabaseService;
import com.library.model.Book;
import com.library.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException; 

public class MainAppFrame extends JFrame {

    // GUI Components
    private JTextField txtStudentId;
    private JLabel lblStudentName;
    private JTextField txtBookId;
    private JLabel lblBookName; // Will show book name + price
    private JTextField txtIssueDate;
    private JTextField txtReturnDate;
    private JCheckBox chkBookLost;
    private JButton btnCalculate;
    private JButton btnReset;
    private JButton btnFindStudent;
    private JButton btnViewAllStudents;

    // Services
    private final DatabaseService dbService;
    private final FineCalculator fineCalculator;

    public MainAppFrame() {
        this.dbService = new DatabaseService();
        this.fineCalculator = new FineCalculator();

        // Frame Setup
        setTitle("Library Fine Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 580); 
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout());

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        add(mainPanel, BorderLayout.CENTER);

        // 1. Student Details Panel
        JPanel studentPanel = new JPanel(new GridBagLayout());
        studentPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Student Details", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14), new Color(50, 50, 100)));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Student ID
        gbc.gridx = 0; gbc.gridy = 0;
        studentPanel.add(new JLabel("Student ID:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtStudentId = new JTextField(15);
        studentPanel.add(txtStudentId, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        btnFindStudent = new JButton("Find");
        studentPanel.add(btnFindStudent, gbc);
        
        // Student Name
        gbc.gridx = 0; gbc.gridy = 1;
        studentPanel.add(new JLabel("Student Name:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 2;
        lblStudentName = new JLabel("---");
        lblStudentName.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblStudentName.setForeground(new Color(0, 100, 0));
        studentPanel.add(lblStudentName, gbc);

        mainPanel.add(studentPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // 2. Book & Fine Details Panel
        JPanel bookPanel = new JPanel(new GridBagLayout());
        bookPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Book & Fine Details", TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14), new Color(50, 50, 100)));
        
        gbc = new GridBagConstraints(); // Reset constraints
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Book ID
        gbc.gridx = 0; gbc.gridy = 0;
        bookPanel.add(new JLabel("Book ID:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        txtBookId = new JTextField(15);
        bookPanel.add(txtBookId, gbc);

        // Book Name
        gbc.gridx = 0; gbc.gridy = 1;
        bookPanel.add(new JLabel("Book Name:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        lblBookName = new JLabel("---");
        lblBookName.setFont(new Font("SansSerif", Font.ITALIC, 12));
        bookPanel.add(lblBookName, gbc);

        // Issue Date
        gbc.gridx = 0; gbc.gridy = 2;
        bookPanel.add(new JLabel("Issue Date (dd-MM-yyyy):"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        txtIssueDate = new JTextField();
        bookPanel.add(txtIssueDate, gbc);

        // Return Date
        gbc.gridx = 0; gbc.gridy = 3;
        bookPanel.add(new JLabel("Return Date (dd-MM-yyyy):"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        txtReturnDate = new JTextField();
        txtReturnDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(new Date())); // Default to today
        bookPanel.add(txtReturnDate, gbc);

        // Checkboxes
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        chkBookLost = new JCheckBox("Book Lost?");
        bookPanel.add(chkBookLost, gbc);

        mainPanel.add(bookPanel);
        mainPanel.add(Box.createVerticalGlue()); // Pushes buttons to bottom

        // 3. Actions Panel
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnCalculate = new JButton("Calculate Fine");
        btnCalculate.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnCalculate.setBackground(new Color(28, 184, 65));
        btnCalculate.setForeground(Color.BLACK); // Set text to black

        btnReset = new JButton("Reset Form");
        btnViewAllStudents = new JButton("View All Students");
        
        actionsPanel.add(btnCalculate);
        actionsPanel.add(btnReset);
        actionsPanel.add(btnViewAllStudents);
        
        mainPanel.add(actionsPanel);

        // Event Listeners
        btnFindStudent.addActionListener(new FindStudentListener());
        btnCalculate.addActionListener(new CalculateListener());
        btnReset.addActionListener(e -> resetForm());
        btnViewAllStudents.addActionListener(new ViewAllStudentsListener());

        resetForm(); // Call resetForm on startup
    }

    // Resets form to default state
    private void resetForm() {
        txtStudentId.setText("");
        lblStudentName.setText("---");
        txtBookId.setText("");
        lblBookName.setText("---");
        txtIssueDate.setText("");
        txtReturnDate.setText(new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
        chkBookLost.setSelected(false);
        
        // Disable book fields
        txtBookId.setEnabled(false);
        txtIssueDate.setEnabled(false);
        txtReturnDate.setEnabled(false);
        chkBookLost.setEnabled(false);
        btnCalculate.setEnabled(false);
    }

    // Listener for "Find Student" button
    private class FindStudentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String studentId = txtStudentId.getText().trim();
            if (studentId.isEmpty()) {
                JOptionPane.showMessageDialog(MainAppFrame.this, 
                    "Please enter a Student ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Student student = dbService.findStudentById(studentId);

            if (student != null) {
                lblStudentName.setText(student.getName());
                // Enable book fields
                txtBookId.setEnabled(true);
                txtIssueDate.setEnabled(true);
                txtReturnDate.setEnabled(true);
                chkBookLost.setEnabled(true);
                btnCalculate.setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(MainAppFrame.this, 
                    "Student ID not found: " + studentId, "Not Found", JOptionPane.WARNING_MESSAGE);
                resetForm(); // Reset if student not found
            }
        }
    }
    
    // Listener for "View All Students" button
    private class ViewAllStudentsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            StudentsDialog dialog = new StudentsDialog(MainAppFrame.this, dbService);
            dialog.setVisible(true);
        }
    }

    // Listener for "Calculate Fine" button
    private class CalculateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String studentId = txtStudentId.getText().trim();
            String bookId = txtBookId.getText().trim();
            String issueDateStr = txtIssueDate.getText().trim();
            String returnDateStr = txtReturnDate.getText().trim();
            boolean isBookLost = chkBookLost.isSelected();

            if (bookId.isEmpty() || issueDateStr.isEmpty() || returnDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(MainAppFrame.this, 
                    "Please fill in all Book fields:\n- Book ID\n- Issue Date\n- Return Date", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Book book = dbService.findBookById(bookId);
            if (book == null) {
                JOptionPane.showMessageDialog(MainAppFrame.this, 
                    "Book ID not found: " + bookId, "Not Found", JOptionPane.WARNING_MESSAGE);
                lblBookName.setText("Book Not Found!");
                return;
            }
            lblBookName.setText(String.format("%s (Price: Rs.%.2f)", book.getName(), book.getPrice()));

            try {
                FineCalculator.FineResult result = fineCalculator.calculate(
                    issueDateStr, returnDateStr, isBookLost, book
                );

                // Format and Display Result
                String title = "Fine Calculation Report";
                JTextArea textArea = new JTextArea(String.format(
                    "Due Date: %s%n%s%n" // result.getMessage() contains all details
                    + "--------------------------------------------------------%n"
                    + "TOTAL FINE: Rs.%.2f",
                    result.getDueDate(),
                    result.getMessage(),
                    result.getTotalFine()
                ));
                textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
                textArea.setEditable(false);
                textArea.setOpaque(false);
                
                JOptionPane.showMessageDialog(MainAppFrame.this, textArea, title, JOptionPane.INFORMATION_MESSAGE);

                // Log Transaction
                logTransaction(studentId, book, result, issueDateStr, returnDateStr);

            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(MainAppFrame.this, 
                    "Invalid date format. Please use 'dd-MM-yyyy'.\nError: " + ex.getMessage(), 
                    "Date Format Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MainAppFrame.this, 
                    "An unexpected error occurred: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    // Logs transaction to fines_log.txt
    private void logTransaction(String studentId, Book book, FineCalculator.FineResult result, 
                                String issueDate, String returnDate) {
        // Use try-with-resources
        try (FileWriter fw = new FileWriter("fines_log.txt", true); 
             PrintWriter pw = new PrintWriter(fw)) {

            String log = String.format(
                "[%s] - Student: %s, Book: %s (%s), Issued: %s, Returned: %s, Due: %s, Days Overdue: %d, Overdue Fine: Rs.%.2f, Lost: %b, Lost Fee: Rs.%.2f, Total Fine: Rs.%.2f",
                new Date(), // Timestamp
                studentId,
                book.getId(),
                book.getName(),
                issueDate,
                returnDate,
                result.getDueDate(),
                result.getDaysOverdue(),
                result.getOverdueFine(),
                result.isBookLost(),
                result.getBookLostFee(),
                result.getTotalFine()
            );
            pw.println(log);

        } catch (IOException e) {
            System.err.println("Error: Failed to write to log file 'fines_log.txt'");
            e.printStackTrace();
        }
    }
}
