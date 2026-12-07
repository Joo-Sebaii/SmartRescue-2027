package com.smartrescue;

import com.smartrescue.model.*;
import com.smartrescue.service.EmergencyManagementService;
import com.smartrescue.exception.InvalidStatusTransitionException;

import java.time.LocalDateTime;
import java.util.List;

public class ResolveIncidentCheckDemo {

    public static void main(String[] args) throws Exception {

        EmergencyManagementService service =
                new EmergencyManagementService();

        Reporter reporter = new Reporter(
                "REP-001", "Test Reporter", "01000000000"
        );

        Location location = new Location(
                "LOC-001", "Test Street", "Cairo", 30.0444, 31.2357
        );

        EmergencyIncident incident = new EmergencyIncident(
                "INC-TEST-001",
                "Test medical emergency",
                IncidentType.MEDICAL_EMERGENCY,
                Severity.HIGH,
                2,
                reporter,
                location
        );

        service.registerIncident(incident);

        // Test 1: Attempt to resolve before transferring patients
        try {
            service.resolveIncident("INC-TEST-001");
            System.out.println("FAILED: Incident resolved before patient transfer.");
        } catch (InvalidStatusTransitionException e) {
            System.out.println("PASSED: Premature incident resolution rejected.");
        }
        // Test: Prevent closing an unresolved incident
try {
    incident.closeIncident();
    System.out.println("FAILED: Unresolved incident was closed.");
} catch (InvalidStatusTransitionException e) {
    System.out.println("PASSED: Premature incident closure rejected.");
}

        // Simulate the incident reaching the ON_SCENE stage
        incident.setStatus(IncidentStatus.ON_SCENE);

        Hospital hospital = new Hospital(
                "HOS-TEST-001",
                "Test Hospital",
                "Cairo",
                20,
                10,
                List.of("Emergency")
        );

        // Transfer all 2 patients
        PatientTransfer transfer = new PatientTransfer(
                "TRF-TEST-001",
                LocalDateTime.now(),
                2,
                "Test patient transfer",
                hospital
        );

        incident.addPatientTransfer(transfer);

        // Test 2: Resolve after all patients are transferred
        service.resolveIncident("INC-TEST-001");

        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            System.out.println("PASSED: Incident resolved after all patients were transferred.");
        } else {
            System.out.println("FAILED: Incident was not resolved.");
        }

        System.out.println("--------------------------------");
        System.out.println("RESOLUTION TESTS COMPLETED");
    }
}