package com.smartrescue.service;

import com.smartrescue.model.Ambulance;
import com.smartrescue.model.EmergencyIncident;
import com.smartrescue.model.Hospital;
import com.smartrescue.model.PatientTransfer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class PatientTransferService {

    private final AtomicInteger transferCounter;

    public PatientTransferService() {
        this.transferCounter = new AtomicInteger(1);
    }

    // Record a patient transfer to a hospital
    public PatientTransfer recordTransfer(
            EmergencyIncident incident,
            Hospital hospital,
            int numberOfPatients,
            String notes) {

        if (incident == null || hospital == null) {
            throw new IllegalArgumentException(
                "Incident and hospital are required."
            );
        }

        if (numberOfPatients <= 0) {
            throw new IllegalArgumentException(
                "Number of patients must be positive."
            );
        }

        int alreadyTransferred = getTransferredPatientCount(incident);

        if (alreadyTransferred + numberOfPatients
                > incident.getNumberOfPatients()) {

            throw new IllegalArgumentException(
                "Transfer exceeds the incident patient count."
            );
        }

        if (!hospital.checkCapacity(numberOfPatients)) {
            throw new IllegalArgumentException(
                "Hospital does not have enough capacity."
            );
        }

        String transferId = String.format(
            "TRF-%04d",
            transferCounter.getAndIncrement()
        );

        PatientTransfer transfer = new PatientTransfer(
            transferId,
            LocalDateTime.now(),
            numberOfPatients,
            notes,
            hospital
        );

        // Update hospital capacity
        hospital.updateAvailableBeds(numberOfPatients);

        // Attach transfer to the incident
        incident.addPatientTransfer(transfer);

        transfer.recordTransfer();

        Ambulance ambulance = incident.getAmbulance();

        if (ambulance != null && ambulance.getTeam() != null) {
            ambulance.getTeam().transferPatients();
        }

        return transfer;
    }

    // Confirm a transfer
    public boolean confirmTransfer(PatientTransfer transfer) {

        if (transfer == null) {
            return false;
        }

        return transfer.confirmTransfer();
    }

    // Count all transferred patients for an incident
    public int getTransferredPatientCount(
            EmergencyIncident incident) {

        if (incident == null) {
            throw new IllegalArgumentException(
                "Incident cannot be null."
            );
        }

        int total = 0;

        List<PatientTransfer> transfers =
            incident.getPatientTransfers();

        for (PatientTransfer transfer : transfers) {
            total += transfer.getNumberOfPatients();
        }

        return total;
    }

    // Check whether all patients have been transferred
    public boolean allPatientsTransferred(
            EmergencyIncident incident) {

        return getTransferredPatientCount(incident)
                >= incident.getNumberOfPatients();
    }
}