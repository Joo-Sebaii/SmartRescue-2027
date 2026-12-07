package com.smartrescue.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {

        setTitle("Smart City Emergency Response System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        SCERSAppContext context = new SCERSAppContext();

        // Header
        JLabel title = new JLabel(
                "SMART CITY EMERGENCY RESPONSE SYSTEM",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        add(title, BorderLayout.NORTH);

        // Navigation Tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Dashboard", new DashboardPanel());
        tabs.addTab("Incidents", new IncidentPanel(context));

tabs.addTab("Ambulances", new AmbulancePanel(context));

tabs.addTab("Hospitals", new HospitalPanel(context));

tabs.addTab("Patient Transfers", new PatientTransferPanel(context));

        add(tabs, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel(
                "SCERS | Emergency Management System",
                SwingConstants.CENTER
        );

        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createPanel(String message) {

        JPanel panel = new JPanel(new GridBagLayout());

        JLabel label = new JLabel(message);
        label.setFont(new Font("Arial", Font.BOLD, 24));

        panel.add(label);

        return panel;
    }
}