package com.smartrescue.ui;

import com.smartrescue.model.Ambulance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AmbulancePanel extends JPanel {

    private final SCERSAppContext context;
    private final DefaultTableModel model;

    public AmbulancePanel(SCERSAppContext context) {

        this.context = context;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Ambulance Management", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Ambulance ID", "Registration", "Status",
                        "Available", "Team ID", "Team Leader"}, 0) {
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

        for (Ambulance ambulance : context.getAmbulances()) {

            String teamId = "N/A";
            String leader = "N/A";

            if (ambulance.getTeam() != null) {
                teamId = ambulance.getTeam().getTeamId();
                leader = ambulance.getTeam().getTeamLeaderName();
            }

            model.addRow(new Object[]{
                    ambulance.getAmbulanceId(),
                    ambulance.getRegistrationNumber(),
                    ambulance.getStatus(),
                    ambulance.isAvailable(),
                    teamId,
                    leader
            });
        }
    }
}