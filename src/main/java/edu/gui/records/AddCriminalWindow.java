
package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;

import javax.swing.*;
import java.awt.*;

public class AddCriminalWindow extends JFrame {

    private final CriminalRecordService service;

    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;

    public AddCriminalWindow() {
        service = new CriminalRecordService();

        setTitle("CRMS - Add Criminal Record");
        setSize(500, 430);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Name:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        nameField = new JTextField(15);
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("Crime:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        crimeField = new JTextField(15);
        panel.add(crimeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        panel.add(new JLabel("Sentence (Years):"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        sentenceField = new JTextField(15);
        panel.add(sentenceField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        panel.add(new JLabel("Gender:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        genderComboBox = new JComboBox<>(
                new String[]{"Male", "Female", "Other", "Unknown"}
        );
        panel.add(genderComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        panel.add(new JLabel("Nationality:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        nationalityField = new JTextField(15);
        panel.add(nationalityField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0;
        panel.add(new JLabel("Bail Status:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.weightx = 1.0;
        bailStatusField = new JTextField(15);
        panel.add(bailStatusField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0;
        panel.add(new JLabel("Jail Term:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.weightx = 1.0;
        jailTermField = new JTextField(15);
        panel.add(jailTermField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 0)
        );

        JButton addButton = new JButton("Add Record");
        JButton clearButton = new JButton("Clear");
        JButton exitButton = new JButton("Exit");

        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        panel.add(buttonPanel, gbc);

        add(panel, BorderLayout.CENTER);

        addButton.addActionListener(e -> addRecord());
        clearButton.addActionListener(e -> clearForm());
        exitButton.addActionListener(e -> dispose());
    }

    private void addRecord() {
        String name = nameField.getText().trim();
        String crime = crimeField.getText().trim();
        String sentenceStr = sentenceField.getText().trim();
        String gender = genderComboBox.getSelectedItem().toString();
        String nationality = nationalityField.getText().trim();
        String bailStatus = bailStatusField.getText().trim();
        String jailTerm = jailTermField.getText().trim();

        if (name.isEmpty() || crime.isEmpty() ||
                sentenceStr.isEmpty() || nationality.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Name, Crime, Sentence and Nationality are required.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int sentenceYears;

        try {
            sentenceYears = Integer.parseInt(sentenceStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Sentence (Years) must be a valid number.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        CriminalRecord newRecord = new CriminalRecord(
                null, name, crime, sentenceYears,
                gender, nationality, bailStatus, jailTerm
        );

        CriminalRecord addedRecord = service.addRecord(newRecord);

        JOptionPane.showMessageDialog(this,
                "Record added successfully!\nRecord ID: "
                        + addedRecord.getRecordId(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE);

        clearForm();
    }

    private void clearForm() {
        nameField.setText("");
        crimeField.setText("");
        sentenceField.setText("");
        genderComboBox.setSelectedIndex(0);
        nationalityField.setText("");
        bailStatusField.setText("");
        jailTermField.setText("");
    }
}
