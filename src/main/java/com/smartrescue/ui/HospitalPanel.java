package com.smartrescue.ui;

import com.smartrescue.model.Hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HospitalPanel extends JPanel {

    private final SCERSAppContext context;
    private final DefaultTableModel model;

    public HospitalPanel(SCERSAppContext context) {

        this.context = context;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Hospital Management", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Hospital ID", "Name", "Address",
                        "Available Beds", "Emergency Capacity",
                        "Medical Specialties"}, 0) {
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

        for (Hospital hospital : context.getHospitals()) {

            model.addRow(new Object[]{
                    hospital.getHospitalId(),
                    hospital.getName(),
                    hospital.getAddress(),
                    hospital.getAvailableBeds(),
                    hospital.getEmergencyCapacity(),
                    hospital.getMedicalSpecialties()
            });
        }
    }
}