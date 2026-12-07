package com.smartrescue;

import com.smartrescue.exception.DataPersistenceException;
import com.smartrescue.model.*;
import com.smartrescue.service.*;
import com.smartrescue.exception.DuplicateResourceException;
import java.util.List;

public class WorkflowDemo {

    public static void main(String[] args) throws Exception {

        System.out.println("======================================");
        System.out.println("   SMART CITY EMERGENCY RESPONSE");
        System.out.println("======================================");

        try {

            // 1. Initialize services
            EmergencyManagementService emergencyService =
                    new EmergencyManagementService();

            AmbulanceDispatchService dispatchService =
                    new AmbulanceDispatchService();

            HospitalAttendanceService hospitalService =
                    new HospitalAttendanceService();

            PatientTransferService transferService =
                    new PatientTransferService();

            // 2. Create reporter
            Reporter reporter = new Reporter(
                    "REP-001",
                    "Ahmed Mohamed",
                    "01012345678"
            );

            // 3. Create incident location
            Location location = new Location(
                    "LOC-001",
                    "Tahrir Square",
                    "Cairo",
                    30.0444,
                    31.2357
            );

            // 4. Create emergency incident
            EmergencyIncident incident = new EmergencyIncident(
                    "INC-0001",
                    "Road accident involving multiple patients",
                    IncidentType.ROAD_ACCIDENT,
                    Severity.HIGH,
                    2,
                    reporter,
                    location
            );

            reporter.submitEmergency(incident);
            emergencyService.registerIncident(incident);

            System.out.println("\n[1] Incident registered: "
                    + incident.getIncidentId());

            // 5. Verify incident
            emergencyService.verifyIncident(incident.getIncidentId());

            System.out.println("[2] Incident verified: "
                    + incident.getStatus());

            // 6. Create ambulance team
            AmbulanceTeam team = new AmbulanceTeam(
                    "TEAM-001",
                    "Mohamed Ali",
                    "01112345678"
            );

            // 7. Create and register ambulance
            Ambulance ambulance = new Ambulance(
                    "AMB-001",
                    "CAI-1234",
                    AmbulanceStatus.AVAILABLE,
                    true
            );

            ambulance.setTeam(team);
            dispatchService.addAmbulance(ambulance);

            // 8. Assign ambulance
            Ambulance availableAmbulance =
                    dispatchService.findAvailableAmbulance();

            dispatchService.assignAmbulance(
                    incident,
                    availableAmbulance
            );

            System.out.println("[3] Ambulance assigned: "
                    + ambulance.getAmbulanceId());

            // 9. Record arrival
            dispatchService.recordArrival(incident);

            System.out.println("[4] Team arrived at location: "
                    + incident.getStatus());

            // 10. Team provides assistance
            team.provideAssistance();

            // 11. Register a suitable hospital
            Hospital hospital = new Hospital(
                    "HOS-001",
                    "Cairo Emergency Hospital",
                    "Cairo, Egypt",
                    20,
                    10,
                    List.of("Trauma", "Emergency", "Cardiology")
            );

            hospitalService.addHospital(hospital);

            // 12. Find suitable hospital
            Hospital selectedHospital =
                    hospitalService.findSuitableHospital(
                            incident.getNumberOfPatients(),
                            "Trauma"
                    );

            System.out.println("[5] Selected hospital: "
                    + selectedHospital.getName());

            // 13. Record patient transfer
            PatientTransfer transfer =
                    transferService.recordTransfer(
                            incident,
                            selectedHospital,
                            2,
                            "Two patients transferred after road accident"
                    );

            System.out.println("[6] Transfer recorded: "
                    + transfer.getTransferId());

            // 14. Confirm transfer
            boolean transferConfirmed =
                    transferService.confirmTransfer(transfer);

            System.out.println("[7] Transfer confirmed: "
                    + transferConfirmed);

            // 15. Resolve incident after all patients are transferred
            if (transferService.allPatientsTransferred(incident)) {

                emergencyService.resolveIncident(
                        incident.getIncidentId()
                );

                System.out.println("[8] Incident resolved: "
                        + incident.getStatus());

            } else {
                System.out.println(
                        "Incident cannot be resolved: "
                                + "not all patients were transferred."
                );
            }

            // 16. Close incident
            emergencyService.closeIncident(
                    incident.getIncidentId()
            );

            

            System.out.println("[9] Incident closed: "
                    + incident.getStatus());

            // 17. Phase 4: Data persistence
            SCERSPersistenceService persistenceService =
                    new SCERSPersistenceService();

            try {
                persistenceService.saveAll(
                        emergencyService.getAllIncidents(),
                        dispatchService.getAllAmbulances(),
                        hospitalService.getAllHospitals()
                );

                System.out.println("[10] Data persistence completed.");

            } catch (DataPersistenceException e) {
                System.err.println("Persistence error: " + e.getMessage());
                e.printStackTrace();
            }

            // 18. Final summary
            System.out.println("\n========== FINAL SUMMARY ==========");

            System.out.println("Incident ID: "
                    + incident.getIncidentId());

            System.out.println("Incident Status: "
                    + incident.getStatus());

            System.out.println("Ambulance Available: "
                    + ambulance.isAvailable());

            System.out.println("Hospital: "
                    + selectedHospital.getName());

            System.out.println("Remaining Hospital Beds: "
                    + selectedHospital.getAvailableBeds());

            System.out.println("Transferred Patients: "
                    + transferService.getTransferredPatientCount(incident));

            System.out.println("Total Registered Incidents: "
                    + emergencyService.getIncidentCount());

            System.out.println("======================================");
            System.out.println("   WORKFLOW COMPLETED SUCCESSFULLY");
            System.out.println("======================================");

        } catch (Exception e) {

            System.err.println("\nWORKFLOW ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}