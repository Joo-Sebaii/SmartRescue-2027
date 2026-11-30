package com.smartrescue;

import com.smartrescue.model.*;
import com.smartrescue.repository.*;
import com.smartrescue.service.SCERSPersistenceService;

import java.util.List;
import java.util.Optional;

public class PersistenceCheckDemo {

    public static void main(String[] args) {

        SCERSPersistenceService persistence =
                new SCERSPersistenceService();

        try {
            // 1. Load all saved data
            List<Ambulance> ambulances =
                    persistence.loadAmbulances();

            EmergencyRepository emergencyRepository =
                    new EmergencyRepository();

            List<EmergencyIncident> incidents =
                    emergencyRepository.loadAll(ambulances);

            List<Hospital> hospitals =
                    persistence.loadHospitals();

            List<PatientTransfer> transfers =
                    persistence.loadTransfers(hospitals, incidents);

            System.out.println("===== PERSISTENCE TEST =====");

            System.out.println("Incidents loaded: " + incidents.size());
            System.out.println("Ambulances loaded: " + ambulances.size());
            System.out.println("Hospitals loaded: " + hospitals.size());
            System.out.println("Transfers loaded: " + transfers.size());

            // Relationship test
            System.out.println("\n===== RELATIONSHIP TEST =====");

            for (EmergencyIncident loadedIncident : incidents) {

                System.out.println("Incident: "
                        + loadedIncident.getIncidentId());

                System.out.println("Ambulance restored: "
                        + (loadedIncident.getAmbulance() != null));

                if (loadedIncident.getAmbulance() != null) {
                    System.out.println("Ambulance ID: "
                            + loadedIncident.getAmbulance().getAmbulanceId());

                    if (loadedIncident.getAmbulance().getTeam() != null) {
                        System.out.println("Team ID: "
                                + loadedIncident.getAmbulance()
                                        .getTeam().getTeamId());
                    } else {
                        System.out.println("Team ID: not restored");
                    }
                }
            }

            // Transfer relationship test
            System.out.println("\n===== TRANSFER RELATIONSHIP TEST =====");

            for (EmergencyIncident loadedIncident : incidents) {

                System.out.println("Incident: "
                        + loadedIncident.getIncidentId());

                System.out.println("Number of transfers: "
                        + loadedIncident.getPatientTransfers().size());

                for (PatientTransfer loadedTransfer :
                        loadedIncident.getPatientTransfers()) {

                    System.out.println("Transfer ID: "
                            + loadedTransfer.getTransferId());

                    if (loadedTransfer.getHospital() != null) {
                        System.out.println("Hospital: "
                                + loadedTransfer.getHospital().getName());
                    } else {
                        System.out.println("Hospital: not restored");
                    }
                }
            }

            // 2. Search incident by ID
            Optional<EmergencyIncident> incident =
                    emergencyRepository.findById("INC-0001");

            System.out.println("\n===== SEARCH TEST =====");

            if (incident.isPresent()) {
                System.out.println("Incident found: "
                        + incident.get().getIncidentId());

                System.out.println("Status: "
                        + incident.get().getStatus());
            } else {
                System.out.println("Incident not found.");
            }

            // 3. Search by status
            List<EmergencyIncident> closedIncidents =
                    emergencyRepository.searchByStatus(
                            IncidentStatus.CLOSED);

            System.out.println("Closed incidents: "
                    + closedIncidents.size());

            // 4. Search ambulance
            AmbulanceRepository ambulanceRepository =
                    new AmbulanceRepository();

            Ambulance ambulance =
                    ambulanceRepository.findById("AMB-001");

            System.out.println("\nAmbulance found: "
                    + (ambulance != null));

            if (ambulance != null) {
                System.out.println("Team restored: "
                        + (ambulance.getTeam() != null));

                if (ambulance.getTeam() != null) {
                    System.out.println("Team ID: "
                            + ambulance.getTeam().getTeamId());
                }
            }

            // 5. Search hospital
            HospitalRepository hospitalRepository =
                    new HospitalRepository();

            Hospital hospital =
                    hospitalRepository.findById("HOS-001");

            System.out.println("Hospital found: "
                    + (hospital != null));

            // 6. Search transfer
            PatientTransferRepository transferRepository =
                    new PatientTransferRepository();

            Optional<PatientTransfer> transfer =
                    transferRepository.findById("TRF-0001", hospitals);

            System.out.println("Transfer found: "
                    + transfer.isPresent());

            System.out.println("\nPersistence and search tests completed.");

        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}