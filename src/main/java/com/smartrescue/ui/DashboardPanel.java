package com.smartrescue.ui;

import com.smartrescue.model.*;
import com.smartrescue.service.SCERSPersistenceService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final SCERSPersistenceService persistenceService;

    private final JLabel incidentsLabel = new JLabel("0");
    private final JLabel activeIncidentsLabel = new JLabel("0");
    private final JLabel ambulancesLabel = new JLabel("0");
    private final JLabel hospitalsLabel = new JLabel("0");
    private final JLabel transfersLabel = new JLabel("0");
    private final JLabel criticalLabel = new JLabel("0");

    public DashboardPanel() {

        persistenceService = new SCERSPersistenceService();

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel(
                "Emergency Response Dashboard",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 3, 15, 15));

        cards.add(createCard("Total Incidents", incidentsLabel));
        cards.add(createCard("Active Incidents", activeIncidentsLabel));
        cards.add(createCard("Available Ambulances", ambulancesLabel));
        cards.add(createCard("Registered Hospitals", hospitalsLabel));
        cards.add(createCard("Patient Transfers", transfersLabel));
        cards.add(createCard("Critical Incidents", criticalLabel));

        add(cards, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Dashboard");

        refreshButton.addActionListener(e -> refreshDashboard());

        JPanel bottom = new JPanel();
        bottom.add(refreshButton);

        add(bottom, BorderLayout.SOUTH);

        refreshDashboard();
    }

    private JPanel createCard(String title, JLabel value) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));

        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setFont(new Font("Arial", Font.BOLD, 28));

        card.add(titleLabel);
        card.add(value);

        return card;
    }

    public void refreshDashboard() {

        try {

            List<EmergencyIncident> incidents =
                    persistenceService.loadIncidents();

            List<Ambulance> ambulances =
                    persistenceService.loadAmbulances();

            List<Hospital> hospitals =
                    persistenceService.loadHospitals();

            List<PatientTransfer> transfers =
                    persistenceService.loadTransfers(hospitals, incidents);

            long activeIncidents = incidents.stream()
                    .filter(i -> i.getStatus() != IncidentStatus.CLOSED)
                    .count();

            long availableAmbulances = ambulances.stream()
                    .filter(Ambulance::isAvailable)
                    .count();

            long criticalIncidents = incidents.stream()
                    .filter(i -> i.getSeverity() == Severity.CRITICAL)
                    .count();

            incidentsLabel.setText(String.valueOf(incidents.size()));
            activeIncidentsLabel.setText(String.valueOf(activeIncidents));
            ambulancesLabel.setText(String.valueOf(availableAmbulances));
            hospitalsLabel.setText(String.valueOf(hospitals.size()));
            transfersLabel.setText(String.valueOf(transfers.size()));
            criticalLabel.setText(String.valueOf(criticalIncidents));

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load dashboard data:\n" + e.getMessage(),
                    "Dashboard Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}