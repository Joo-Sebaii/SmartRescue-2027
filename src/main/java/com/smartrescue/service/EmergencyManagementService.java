package com.smartrescue.service;

import com.smartrescue.model.EmergencyIncident;
import com.smartrescue.exception.DuplicateIncidentException;
import com.smartrescue.exception.InvalidStatusTransitionException;
import com.smartrescue.exception.HospitalNotSuitableException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EmergencyManagementService {

    private final Map<String, EmergencyIncident> incidents;

    public EmergencyManagementService() {
        this.incidents = new LinkedHashMap<>();
    }

    // Register a new incident
    public void registerIncident(EmergencyIncident incident)
            throws DuplicateIncidentException {

        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        String incidentId = incident.getIncidentId();

        if (incidents.containsKey(incidentId)) {
            throw new DuplicateIncidentException(
                "Incident already exists: " + incidentId
            );
        }

        incidents.put(incidentId, incident);
    }

    // Search for an incident by ID
    public EmergencyIncident findIncident(String incidentId) {

        EmergencyIncident incident = incidents.get(incidentId);

        if (incident == null) {
            throw new IllegalArgumentException(
                "Incident not found: " + incidentId
            );
        }

        return incident;
    }

    // Verify an incident
    public void verifyIncident(String incidentId)
            throws InvalidStatusTransitionException {

        EmergencyIncident incident = findIncident(incidentId);
        incident.verifyIncident();
    }

    // Resolve an incident
    public void resolveIncident(String incidentId)
        throws InvalidStatusTransitionException {

    EmergencyIncident incident = findIncident(incidentId);

    int totalPatients = incident.getNumberOfPatients();

    int transferredPatients = incident.getPatientTransfers()
            .stream()
            .mapToInt(transfer -> transfer.getNumberOfPatients())
            .sum();

    if (transferredPatients < totalPatients) {
        throw new InvalidStatusTransitionException(
                "Cannot resolve incident before all patients are transferred."
        );
    }

    incident.resolveIncident();
}

    // Close an incident
    public void closeIncident(String incidentId)
            throws InvalidStatusTransitionException {

        EmergencyIncident incident = findIncident(incidentId);
        incident.closeIncident();
        if (incident.getAmbulance() != null) {
    incident.getAmbulance().markAvailable();
}
    }

    // Return all registered incidents
    public List<EmergencyIncident> getAllIncidents() {
        return new ArrayList<>(incidents.values());
    }

    // Return total number of incidents
    public int getIncidentCount() {
        return incidents.size();
    }
}