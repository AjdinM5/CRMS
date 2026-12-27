
package edu.gui.records;

import edu.model.CriminalRecord;
import edu.service.CriminalRecordService;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class EditRecordsWindow extends JFrame {

    private final CriminalRecordService service;

    private JTextField recordIdField;
    private JTextField nameField;
    private JTextField crimeField;
    private JTextField sentenceField;
    private JComboBox<String> genderComboBox;
    private JTextField nationalityField;
    private JTextField bailStatusField;
    private JTextField jailTermField;

    private CriminalRecord currentRecord;

    public EditRecordsWindow() {
        service = new CriminalRecordService();

        setTitle("CRMS - Edit Criminal Records");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 5)
        );

        recordIdField = new JTextField(20);
        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Record ID:"));
        searchPanel.add(recordIdField);
        searchPanel.add(searchButton);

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

        JButton updateButton = new JButton("Update Record");
        JButton deleteButton = new JButton("Delete Record");
        JButton clearButton = new JButton("Clear Form");
        JButton exitButton = new JButton("Exit");

        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        panel.add(buttonPanel, gbc);

        add(searchPanel, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchRecord());
        updateButton.addActionListener(e -> updateRecord());
        deleteButton.addActionListener(e -> deleteRecord());
        clearButton.addActionListener(e -> clearForm());
        exitButton.addActionListener(e -> dispose());
    }

    private void searchRecord() {
        String recordId = recordIdField.getText().trim();

        Optional<CriminalRecord> recordOptional =
                service.findRecordByAppId(recordId);

        if (recordOptional.isPresent()) {
            currentRecord = recordOptional.get();

            nameField.setText(currentRecord.getName());
            crimeField.setText(currentRecord.getCrime());
            sentenceField.setText(
                    String.valueOf(currentRecord.getSentenceYears())
            );
            genderComboBox.setSelectedItem(currentRecord.getGender());
            nationalityField.setText(currentRecord.getNationality());
            bailStatusField.setText(currentRecord.getBailStatus());
            jailTermField.setText(currentRecord.getJailTerm());

        } else {
            clearForm();

            JOptionPane.showMessageDialog(this,
                    "Record not found.",
                    "Search Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRecord() {
        if (currentRecord == null) {
            JOptionPane.showMessageDialog(this,
                    "Please search for a record first.",
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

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

        currentRecord.setName(name);
        currentRecord.setCrime(crime);
        currentRecord.setSentenceYears(sentenceYears);
        currentRecord.setGender(gender);
        currentRecord.setNationality(nationality);
        currentRecord.setBailStatus(bailStatus);
        currentRecord.setJailTerm(jailTerm);

        if (service.updateRecord(currentRecord)) {
            JOptionPane.showMessageDialog(this,
                    "Record updated successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update record.",
                    "Update Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRecord() {
        if (currentRecord == null) {
            JOptionPane.showMessageDialog(this,
                    "Please search for a record first.",
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this record?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            if (service.deleteRecord(currentRecord.getId())) {

                JOptionPane.showMessageDialog(this,
                        "Record deleted successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

                clearForm();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete record.",
                        "Delete Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        recordIdField.setText("");
        nameField.setText("");
        crimeField.setText("");
        sentenceField.setText("");
        genderComboBox.setSelectedIndex(0);
        nationalityField.setText("");
        bailStatusField.setText("");
        jailTermField.setText("");

        currentRecord = null;
    }
}
