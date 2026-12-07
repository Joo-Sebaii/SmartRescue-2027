package com.smartrescue.service;

import com.smartrescue.model.Hospital;
import com.smartrescue.exception.HospitalNotSuitableException;
import com.smartrescue.exception.DuplicateResourceException;
import java.util.ArrayList;
import java.util.List;

public class HospitalAttendanceService {

    private final List<Hospital> hospitals;

    public HospitalAttendanceService() {
        this.hospitals = new ArrayList<>();
    }

    // Register a hospital
    public void addHospital(Hospital hospital)
        throws DuplicateResourceException {

    if (hospital == null) {
        throw new IllegalArgumentException(
                "Hospital cannot be null.");
    }

    boolean duplicate = hospitals.stream().anyMatch(existing ->
            existing.getHospitalId().equals(hospital.getHospitalId())
    );

    if (duplicate) {
        throw new DuplicateResourceException(
                "Hospital ID already exists.");
    }

    hospitals.add(hospital);
}

    // Check whether a hospital can receive the patients
    public boolean checkHospitalCapacity(
            Hospital hospital,
            int numberOfPatients) {

        if (hospital == null || numberOfPatients <= 0) {
            return false;
        }

        return hospital.checkCapacity(numberOfPatients);
    }

    // Find a suitable hospital
    public Hospital findSuitableHospital(
            int numberOfPatients,
            String requiredSpecialty)
            throws HospitalNotSuitableException {

        for (Hospital hospital : hospitals) {

            boolean capacityAvailable =
                checkHospitalCapacity(hospital, numberOfPatients);

            boolean specialtyAvailable =
                requiredSpecialty == null
                || requiredSpecialty.isBlank()
                || hospital.hasSpecialty(requiredSpecialty);

            if (capacityAvailable && specialtyAvailable) {
                return hospital;
            }
        }

        throw new HospitalNotSuitableException(
            "No suitable hospital found for "
            + numberOfPatients + " patients."
        );
    }

    // Get all registered hospitals
    public List<Hospital> getAllHospitals() {
        return new ArrayList<>(hospitals);
    }

    public int getHospitalCount() {
        return hospitals.size();
    }
}