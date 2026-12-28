
package edu.gui.crimes;

import edu.model.Crime;
import edu.model.CrimeType;
import edu.service.CrimeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.logging.Logger;

public class CrimeWindow extends JFrame {

    private static final Logger LOGGER =
            Logger.getLogger(CrimeWindow.class.getName());

    private final CrimeService crimeService;
    private final String userRole;

    private JTable crimeTable;
    private DefaultTableModel tableModel;
    private List<Crime> crimes;

    private JTextField crimeIdField;
    private JTextField titleField;
    private JComboBox<CrimeType> typeComboBox;
    private JTextField locationField;
    private JTextField dateField;
    private JComboBox<String> statusComboBox;
    private JTextField xCoordField;
    private JTextField yCoordField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;

    public CrimeWindow(String userRole) {
        this.userRole = userRole;
        crimeService = new CrimeService();

        setTitle("Crime Records");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadCrimes();
        applyRolePermissions();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Crime Details"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Crime ID:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        crimeIdField = new JTextField(20);
        inputPanel.add(crimeIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        inputPanel.add(new JLabel("Title:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        titleField = new JTextField(20);
        inputPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        inputPanel.add(new JLabel("Type:"), gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        typeComboBox = new JComboBox<>(CrimeType.values());
        inputPanel.add(typeComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        inputPanel.add(new JLabel("Location:"), gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0;
        locationField = new JTextField(20);
        inputPanel.add(locationField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        inputPanel.add(new JLabel("Date:"), gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 1.0;
        dateField = new JTextField(20);
        inputPanel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        inputPanel.add(new JLabel("Status:"), gbc);

        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 1.0;
        statusComboBox = new JComboBox<>(new String[]{
                "Reported", "Under Investigation", "Solved",
                "Unsolved", "Closed"
        });
        inputPanel.add(statusComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0;
        inputPanel.add(new JLabel("X-Coord:"), gbc);

        gbc.gridx = 1; gbc.gridy = 6; gbc.weightx = 1.0;
        xCoordField = new JTextField(20);
        inputPanel.add(xCoordField, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0;
        inputPanel.add(new JLabel("Y-Coord:"), gbc);

        gbc.gridx = 1; gbc.gridy = 7; gbc.weightx = 1.0;
        yCoordField = new JTextField(20);
        inputPanel.add(yCoordField, gbc);

        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel actionButtonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 0)
        );

        addButton = new JButton("Add Crime");
        updateButton = new JButton("Update Selected Crime");
        deleteButton = new JButton("Delete Selected Crime");
        JButton clearButton = new JButton("Clear Fields");
        JButton exitButton = new JButton("Exit");

        actionButtonPanel.add(addButton);
        actionButtonPanel.add(updateButton);
        actionButtonPanel.add(deleteButton);
        actionButtonPanel.add(clearButton);
        actionButtonPanel.add(exitButton);

        inputPanel.add(actionButtonPanel, gbc);

        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Crime ID", "Title", "Type", "Location",
                        "Date", "Status", "X-Coord", "Y-Coord"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        crimeTable = new JTable(tableModel);
        crimeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(crimeTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addCrime());
        updateButton.addActionListener(e -> updateCrime());
        deleteButton.addActionListener(e -> deleteCrime());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> dispose());

        crimeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && crimeTable.getSelectedRow() != -1) {
                displaySelectedCrime();
            }
        });
    }

    private void loadCrimes() {
        tableModel.setRowCount(0);

        crimes = crimeService.getAllCrimes();

        for (Crime crime : crimes) {
            tableModel.addRow(new Object[]{
                    crime.getCrimeId(),
                    crime.getTitle(),
                    crime.getType(),
                    crime.getLocation(),
                    crime.getDate(),
                    crime.getStatus(),
                    crime.getXCoordinate(),
                    crime.getYCoordinate()
            });
        }

        LOGGER.info("Crimes loaded into table.");
    }

    private void displaySelectedCrime() {
        int selectedRow = crimeTable.getSelectedRow();

        if (selectedRow == -1) return;

        Crime crime = crimes.get(selectedRow);

        crimeIdField.setText(crime.getCrimeId());
        titleField.setText(crime.getTitle());
        typeComboBox.setSelectedItem(crime.getType());
        locationField.setText(crime.getLocation());
        dateField.setText(crime.getDate());
        statusComboBox.setSelectedItem(crime.getStatus());

        xCoordField.setText(crime.getXCoordinate() == null ? "" : crime.getXCoordinate().toString());

        yCoordField.setText(crime.getYCoordinate() == null ? "" : crime.getYCoordinate().toString());
    }

    private void addCrime() {
        String crimeId = crimeIdField.getText().trim();
        String title = titleField.getText().trim();
        CrimeType type = (CrimeType) typeComboBox.getSelectedItem();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();
        String status = statusComboBox.getSelectedItem().toString();

        try {
            Integer x = xCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(xCoordField.getText().trim());

            Integer y = yCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(yCoordField.getText().trim());

            Crime newCrime = new Crime(
                    crimeId, title, type, location,
                    date, status, x, y
            );

            crimeService.addCrime(newCrime);

            JOptionPane.showMessageDialog(this,
                    "Crime added successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            clearFields();
            loadCrimes();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Coordinates must be valid numbers.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCrime() {
        int selectedRow = crimeTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a crime to update.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Crime crime = crimes.get(selectedRow);

        String crimeId = crimeIdField.getText().trim();
        String title = titleField.getText().trim();
        CrimeType type = (CrimeType) typeComboBox.getSelectedItem();
        String location = locationField.getText().trim();
        String date = dateField.getText().trim();
        String status = statusComboBox.getSelectedItem().toString();

        try {
            Integer x = xCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(xCoordField.getText().trim());

            Integer y = yCoordField.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(yCoordField.getText().trim());

            crime.setCrimeId(crimeId);
            crime.setTitle(title);
            crime.setType(type);
            crime.setLocation(location);
            crime.setDate(date);
            crime.setStatus(status);
            crime.setXCoordinate(x);
            crime.setYCoordinate(y);

            if (crimeService.updateCrime(crime)) {
                JOptionPane.showMessageDialog(this,
                        "Crime updated successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                clearFields();
                loadCrimes();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to update crime.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Coordinates must be valid numbers.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCrime() {
        int selectedRow = crimeTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a crime to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Crime crime = crimes.get(selectedRow);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete crime: " + crime.getCrimeId() + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (crimeService.deleteCrime(crime.getId())) {
                JOptionPane.showMessageDialog(this,
                        "Crime deleted successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                clearFields();
                loadCrimes();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete crime.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFields() {
        crimeIdField.setText("");
        titleField.setText("");
        typeComboBox.setSelectedIndex(0);
        locationField.setText("");
        dateField.setText("");
        statusComboBox.setSelectedIndex(0);
        xCoordField.setText("");
        yCoordField.setText("");

        crimeTable.clearSelection();
    }

    private void applyRolePermissions() {
        boolean mozeMijenjati = userRole.equalsIgnoreCase("Admin")
                || userRole.equalsIgnoreCase("Detective")
                || userRole.equalsIgnoreCase("Policeman");

        addButton.setEnabled(mozeMijenjati);
        updateButton.setEnabled(mozeMijenjati);
        deleteButton.setEnabled(mozeMijenjati);
    }
}
