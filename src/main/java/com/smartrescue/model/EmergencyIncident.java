package com.smartrescue.model;

import com.smartrescue.exception.InvalidStatusTransitionException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EmergencyIncident {

    private String incidentId;
    private String description;
    private IncidentType incidentType;
    private Severity severity;
    private int numberOfPatients;
    private IncidentStatus status;
    private LocalDateTime reportedAt;

    private Reporter reporter;
    private Location location;
    private EmergencyOperator operator;
    private Ambulance ambulance;

    private List<PatientTransfer> patientTransfers;

    public EmergencyIncident(String incidentId, String description,
                             IncidentType incidentType, Severity severity,
                             int numberOfPatients, Reporter reporter,
                             Location location) {

        this.incidentId = incidentId;
        this.description = description;
        this.incidentType = incidentType;
        this.severity = severity;
        this.numberOfPatients = numberOfPatients;

        this.reporter = reporter;
        this.location = location;

        this.status = IncidentStatus.REPORTED;
        this.reportedAt = LocalDateTime.now();

        this.patientTransfers = new ArrayList<>();
    }

    public void updateStatus(IncidentStatus newStatus)
            throws InvalidStatusTransitionException {

        boolean validTransition = switch (status) {
            case REPORTED -> newStatus == IncidentStatus.VERIFIED;
            case VERIFIED -> newStatus == IncidentStatus.RESPONDING;
            case RESPONDING -> newStatus == IncidentStatus.ON_SCENE;
            case ON_SCENE -> newStatus == IncidentStatus.RESOLVED;
            case RESOLVED -> newStatus == IncidentStatus.CLOSED;
            case CLOSED -> false;
        };

        if (!validTransition) {
            throw new InvalidStatusTransitionException(
                    "Invalid incident status transition: "
                            + status + " -> " + newStatus
            );
        }

        this.status = newStatus;
    }

    public void verifyIncident()
            throws InvalidStatusTransitionException {
        updateStatus(IncidentStatus.VERIFIED);
    }

    public void resolveIncident()
            throws InvalidStatusTransitionException {
        updateStatus(IncidentStatus.RESOLVED);
    }

    public void closeIncident()
            throws InvalidStatusTransitionException {
        updateStatus(IncidentStatus.CLOSED);
    }

    public void addPatientTransfer(PatientTransfer transfer) {
        if (transfer == null) {
            throw new IllegalArgumentException("Transfer cannot be null.");
        }

        patientTransfers.add(transfer);
    }

    public String getIncidentId() {
        return incidentId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public IncidentType getIncidentType() {
        return incidentType;
    }

    public Severity getSeverity() {
        return severity;
    }

    public int getNumberOfPatients() {
        return numberOfPatients;
    }

    public void setNumberOfPatients(int numberOfPatients) {
        this.numberOfPatients = numberOfPatients;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public Location getLocation() {
        return location;
    }

    public EmergencyOperator getOperator() {
        return operator;
    }

    public void setOperator(EmergencyOperator operator) {
        this.operator = operator;
    }

    public Ambulance getAmbulance() {
        return ambulance;
    }

    public void setAmbulance(Ambulance ambulance) {
        this.ambulance = ambulance;
    }

    public List<PatientTransfer> getPatientTransfers() {
        return new ArrayList<>(patientTransfers);
    }

    @Override
    public String toString() {
        return "EmergencyIncident{" +
                "incidentId='" + incidentId + '\'' +
                ", incidentType=" + incidentType +
                ", severity=" + severity +
                ", numberOfPatients=" + numberOfPatients +
                ", status=" + status +
                ", reportedAt=" + reportedAt +
                '}';
    }
    public void setStatus(IncidentStatus status) {
         this.status = status;
        }

    public void setReportedAt(LocalDateTime reportedAt) {
         this.reportedAt = reportedAt;
        }
}