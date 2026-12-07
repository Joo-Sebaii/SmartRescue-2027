package com.smartrescue.service;

import com.smartrescue.model.Ambulance;
import com.smartrescue.model.AmbulanceStatus;
import com.smartrescue.model.EmergencyIncident;
import com.smartrescue.model.IncidentStatus;
import com.smartrescue.exception.AmbulanceNotAvailableException;
import com.smartrescue.exception.InvalidStatusTransitionException;
import com.smartrescue.exception.DuplicateResourceException;
import java.util.ArrayList;
import java.util.List;

public class AmbulanceDispatchService {

    private final List<Ambulance> ambulances;

    public AmbulanceDispatchService() {
        this.ambulances = new ArrayList<>();
    }

    // Register an ambulance
    public void addAmbulance(Ambulance ambulance)
        throws DuplicateResourceException {

    if (ambulance == null) {
        throw new IllegalArgumentException(
                "Ambulance cannot be null.");
    }

    boolean duplicate = ambulances.stream().anyMatch(existing ->
            existing.getAmbulanceId().equals(ambulance.getAmbulanceId())
            || existing.getRegistrationNumber()
                    .equalsIgnoreCase(ambulance.getRegistrationNumber())
    );

    if (duplicate) {
        throw new DuplicateResourceException(
                "Ambulance ID or registration number already exists.");
    }

    ambulances.add(ambulance);
}

    // Find the first available ambulance
    public Ambulance findAvailableAmbulance() {

        for (Ambulance ambulance : ambulances) {

            if (ambulance.isAvailable()
                    && ambulance.getStatus() == AmbulanceStatus.AVAILABLE) {

                return ambulance;
            }
        }

        return null;
    }

    // Assign an ambulance to an incident
    public void assignAmbulance(
            EmergencyIncident incident,
            Ambulance ambulance)
            throws AmbulanceNotAvailableException,
                   InvalidStatusTransitionException {

        if (incident == null || ambulance == null) {
            throw new IllegalArgumentException(
                "Incident and ambulance are required."
            );
        }

        if (incident.getStatus() != IncidentStatus.VERIFIED) {
            throw new InvalidStatusTransitionException(
                "Incident must be VERIFIED before ambulance assignment."
            );
        }

        if (!ambulance.isAvailable()
                || ambulance.getStatus() != AmbulanceStatus.AVAILABLE) {

            throw new AmbulanceNotAvailableException(
                "Ambulance is not available."
            );
        }

        // Update incident and ambulance
        incident.updateStatus(IncidentStatus.RESPONDING);

        ambulance.markUnavailable();
        incident.setAmbulance(ambulance);

        // Notify the assigned team
        if (ambulance.getTeam() != null) {
            ambulance.getTeam().receiveAssignment();
        }
    }

    // Record the team's arrival at the incident location
    public void recordArrival(EmergencyIncident incident)
            throws InvalidStatusTransitionException {

        if (incident == null) {
            throw new IllegalArgumentException(
                "Incident cannot be null."
            );
        }

        incident.updateStatus(IncidentStatus.ON_SCENE);

        Ambulance ambulance = incident.getAmbulance();

        if (ambulance != null && ambulance.getTeam() != null) {
            ambulance.getTeam().recordArrival();
        }
    }

    public List<Ambulance> getAllAmbulances() {
        return new ArrayList<>(ambulances);
    }

    public int getAvailableAmbulanceCount() {

        int count = 0;

        for (Ambulance ambulance : ambulances) {
            if (ambulance.isAvailable()
                    && ambulance.getStatus() == AmbulanceStatus.AVAILABLE) {
                count++;
            }
        }

        return count;
    }
}