package com.smartrescue.service;

import com.smartrescue.exception.DataPersistenceException;
import com.smartrescue.model.*;
import com.smartrescue.repository.*;

import java.util.List;

public class SCERSPersistenceService {

    private final EmergencyRepository emergencyRepository;
    private final AmbulanceRepository ambulanceRepository;
    private final HospitalRepository hospitalRepository;
    private final PatientTransferRepository transferRepository;

    public SCERSPersistenceService() {
        this.emergencyRepository = new EmergencyRepository();
        this.ambulanceRepository = new AmbulanceRepository();
        this.hospitalRepository = new HospitalRepository();
        this.transferRepository = new PatientTransferRepository();
    }

    // Save all system data
    public void saveAll(
            List<EmergencyIncident> incidents,
            List<Ambulance> ambulances,
            List<Hospital> hospitals)
            throws DataPersistenceException {

        try {
            emergencyRepository.saveAll(incidents);
            ambulanceRepository.saveAll(ambulances);
            hospitalRepository.saveAll(hospitals);
            transferRepository.saveAllForIncidents(incidents);

            System.out.println("All system data saved successfully.");

        } catch (DataPersistenceException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to save system data.", e);
        }
    }

    // Load incidents
    public List<EmergencyIncident> loadIncidents()
            throws DataPersistenceException {
        return emergencyRepository.loadAll();
    }

    // Load ambulances
    public List<Ambulance> loadAmbulances()
            throws DataPersistenceException {
        return ambulanceRepository.loadAll();
    }

    // Load hospitals
    public List<Hospital> loadHospitals()
            throws DataPersistenceException {
        return hospitalRepository.loadAll();
    }

    // Load transfers (without restoring the incident relationship)
    public List<PatientTransfer> loadTransfers(List<Hospital> hospitals)
            throws DataPersistenceException {
        return transferRepository.loadAll(hospitals);
    }

    // Load transfers and attach each one to its incident
    public List<PatientTransfer> loadTransfers(
            List<Hospital> hospitals,
            List<EmergencyIncident> incidents)
            throws DataPersistenceException {
        return transferRepository.loadAll(hospitals, incidents);
    }
}