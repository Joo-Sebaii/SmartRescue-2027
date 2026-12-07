package com.smartrescue;

import com.smartrescue.exception.DuplicateResourceException;
import com.smartrescue.model.Ambulance;
import com.smartrescue.model.AmbulanceStatus;
import com.smartrescue.model.Hospital;
import com.smartrescue.service.AmbulanceDispatchService;
import com.smartrescue.service.HospitalAttendanceService;

import java.util.List;

public class DuplicateResourceCheckDemo {

    public static void main(String[] args) throws Exception {

        System.out.println("DUPLICATE RESOURCE TESTS");

        // Test 1: Duplicate Ambulance ID
        AmbulanceDispatchService ambulanceService =
                new AmbulanceDispatchService();

        ambulanceService.addAmbulance(
                new Ambulance("AMB-001", "REG-001",
                        AmbulanceStatus.AVAILABLE, true)
        );

        try {
            ambulanceService.addAmbulance(
                    new Ambulance("AMB-001", "REG-002",
                            AmbulanceStatus.AVAILABLE, true)
            );
            System.out.println("FAILED: Duplicate Ambulance ID accepted.");
        } catch (DuplicateResourceException e) {
            System.out.println("PASSED: Duplicate Ambulance ID rejected.");
        }

        // Test 2: Duplicate Registration Number
        try {
            ambulanceService.addAmbulance(
                    new Ambulance("AMB-002", "REG-001",
                            AmbulanceStatus.AVAILABLE, true)
            );
            System.out.println("FAILED: Duplicate Registration Number accepted.");
        } catch (DuplicateResourceException e) {
            System.out.println("PASSED: Duplicate Registration Number rejected.");
        }

        // Test 3: Duplicate Hospital ID
        HospitalAttendanceService hospitalService =
                new HospitalAttendanceService();

        hospitalService.addHospital(
                new Hospital("HOS-001", "Test Hospital",
                        "Cairo", 20, 10, List.of("Trauma"))
        );

        try {
            hospitalService.addHospital(
                    new Hospital("HOS-001", "Another Hospital",
                            "Giza", 15, 8, List.of("Cardiology"))
            );
            System.out.println("FAILED: Duplicate Hospital ID accepted.");
        } catch (DuplicateResourceException e) {
            System.out.println("PASSED: Duplicate Hospital ID rejected.");
        }

        System.out.println("--------------------------------");
        System.out.println("DUPLICATE TESTS COMPLETED");
    }
}