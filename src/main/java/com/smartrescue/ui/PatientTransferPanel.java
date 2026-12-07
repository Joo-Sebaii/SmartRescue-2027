package com.smartrescue.ui;

import com.smartrescue.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PatientTransferPanel extends JPanel {

    private final SCERSAppContext context;
    private final DefaultTableModel model;

    public PatientTransferPanel(SCERSAppContext context) {

        this.context = context;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Patient Transfers", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Transfer ID", "Incident ID",
                        "Date", "Patients", "Hospital", "Notes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshTable());

        JPanel bottom = new JPanel();
        bottom.add(refresh);
        add(bottom, BorderLayout.SOUTH);

        refreshTable();
    }

    private void refreshTable() {

        model.setRowCount(0);

        for (EmergencyIncident incident : context.getIncidents()) {

            for (PatientTransfer transfer : incident.getPatientTransfers()) {

                String hospitalName = "N/A";

                if (transfer.getHospital() != null) {
                    hospitalName = transfer.getHospital().getName();
                }

                model.addRow(new Object[]{
                        transfer.getTransferId(),
                        incident.getIncidentId(),
                        transfer.getTransferDateTime(),
                        transfer.getNumberOfPatients(),
                        hospitalName,
                        transfer.getNotes()
                });
            }
        }
    }
}