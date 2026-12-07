package com.smartrescue.ui;

import com.smartrescue.model.*;
import com.smartrescue.service.EmergencyManagementService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class IncidentPanel extends JPanel {

    private final SCERSAppContext context;
    private final EmergencyManagementService incidentService;

    private final DefaultTableModel tableModel;
    private final JTable incidentTable;

    public IncidentPanel(SCERSAppContext context) {

        this.context = context;
        this.incidentService = context.getIncidentService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel(
                "Incident Management",
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        add(heading, BorderLayout.NORTH);

        String[] columns = {
                "Incident ID",
                "Description",
                "Type",
                "Severity",
                "Patients",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        incidentTable = new JTable(tableModel);
        incidentTable.setRowHeight(25);

        add(new JScrollPane(incidentTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add Incident");
        JButton verifyButton = new JButton("Verify");
        JButton resolveButton = new JButton("Resolve");
        JButton closeButton = new JButton("Close");
        JButton refreshButton = new JButton("Refresh");

        buttons.add(addButton);
        buttons.add(verifyButton);
        buttons.add(resolveButton);
        buttons.add(closeButton);
        buttons.add(refreshButton);

        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addIncident());
        verifyButton.addActionListener(e -> updateIncidentStatus("VERIFY"));
        resolveButton.addActionListener(e -> updateIncidentStatus("RESOLVE"));
        closeButton.addActionListener(e -> updateIncidentStatus("CLOSE"));
        refreshButton.addActionListener(e -> refreshTable());

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (EmergencyIncident incident : incidentService.getAllIncidents()) {

            tableModel.addRow(new Object[]{
                    incident.getIncidentId(),
                    incident.getDescription(),
                    incident.getIncidentType(),
                    incident.getSeverity(),
                    incident.getNumberOfPatients(),
                    incident.getStatus()
            });
        }
    }

    private void addIncident() {

        JTextField idField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField reporterNameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField cityField = new JTextField();
        JTextField latitudeField = new JTextField("30.0444");
        JTextField longitudeField = new JTextField("31.2357");
        JTextField patientsField = new JTextField("1");

        JComboBox<IncidentType> typeBox =
                new JComboBox<>(IncidentType.values());

        JComboBox<Severity> severityBox =
                new JComboBox<>(Severity.values());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        form.add(new JLabel("Incident ID:"));
        form.add(idField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Incident Type:"));
        form.add(typeBox);

        form.add(new JLabel("Severity:"));
        form.add(severityBox);

        form.add(new JLabel("Number of Patients:"));
        form.add(patientsField);

        form.add(new JLabel("Reporter Name:"));
        form.add(reporterNameField);

        form.add(new JLabel("Reporter Phone:"));
        form.add(phoneField);

        form.add(new JLabel("Address:"));
        form.add(addressField);

        form.add(new JLabel("City:"));
        form.add(cityField);

        form.add(new JLabel("Latitude:"));
        form.add(latitudeField);

        form.add(new JLabel("Longitude:"));
        form.add(longitudeField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Register New Emergency Incident",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String id = idField.getText().trim();
            String description = descriptionField.getText().trim();
            String reporterName = reporterNameField.getText().trim();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            String city = cityField.getText().trim();

            int patients = Integer.parseInt(patientsField.getText().trim());
            double latitude = Double.parseDouble(latitudeField.getText().trim());
            double longitude = Double.parseDouble(longitudeField.getText().trim());

            if (id.isEmpty() || description.isEmpty()
                    || reporterName.isEmpty() || address.isEmpty()
                    || city.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please complete all required fields."
                );
            }

            if (patients <= 0) {
                throw new IllegalArgumentException(
                        "Number of patients must be greater than zero."
                );
            }

            Reporter reporter = new Reporter(
                    "REP-" + id,
                    reporterName,
                    phone
            );

            Location location = new Location(
                    "LOC-" + id,
                    address,
                    city,
                    latitude,
                    longitude
            );

            EmergencyIncident incident = new EmergencyIncident(
                    id,
                    description,
                    (IncidentType) typeBox.getSelectedItem(),
                    (Severity) severityBox.getSelectedItem(),
                    patients,
                    reporter,
                    location
            );

            incidentService.registerIncident(incident);

            context.saveAll();

            refreshTable();

            JOptionPane.showMessageDialog(
                    this,
                    "Incident registered successfully."
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateIncidentStatus(String action) {

        int selectedRow = incidentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an incident first."
            );
            return;
        }

        String incidentId = tableModel.getValueAt(
                selectedRow, 0
        ).toString();

        try {

            switch (action) {

                case "VERIFY" ->
                        incidentService.verifyIncident(incidentId);

                case "RESOLVE" ->
                        incidentService.resolveIncident(incidentId);

                case "CLOSE" ->
                        incidentService.closeIncident(incidentId);

                default -> throw new IllegalArgumentException(
                        "Unknown action."
                );
            }

            context.saveAll();
            refreshTable();

            JOptionPane.showMessageDialog(
                    this,
                    "Incident updated successfully."
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Status Update Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}