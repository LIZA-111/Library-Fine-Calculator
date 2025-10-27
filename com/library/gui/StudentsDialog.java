package com.library.gui;

import com.library.data.DatabaseService;
import com.library.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.io.IOException;
import java.util.Map;


 //JDialog window 

public class StudentsDialog extends JDialog {

    private JTable studentsTable;
    private DefaultTableModel tableModel;
    private DatabaseService dbService;

    public StudentsDialog(JFrame parent, DatabaseService dbService) {
        super(parent, "All Students", true); 
        this.dbService = dbService;

        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // 
        String[] columnNames = {"Student ID", "Student Name"};

        // 
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentsTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(studentsTable);
        add(scrollPane, BorderLayout.CENTER);

        loadStudentData();
    }

    // Fetches info
    private void loadStudentData() {
        try {
            Map<String, Student> students = dbService.getAllStudents();
            
            tableModel.setRowCount(0); 

            for (Student student : students.values()) {
                tableModel.addRow(new Object[]{student.getId(), student.getName()});
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading student data: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
