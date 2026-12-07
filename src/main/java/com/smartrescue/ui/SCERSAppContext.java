package com.smartrescue.ui;

import com.smartrescue.model.*;
import com.smartrescue.repository.*;
import com.smartrescue.service.*;

import java.util.List;

public class SCERSAppContext {

    private final EmergencyManagementService incidentService;
    private final AmbulanceDispatchService ambulanceService;
    private final HospitalAttendanceService hospitalService;
    private final PatientTransferService transferService;
    private final SCERSPersistenceService persistenceService;

    private final List<EmergencyIncident> incidents;
    private final List<Ambulance> ambulances;
    private final List<Hospital> hospitals;

    public SCERSAppContext() {

        incidentService = new EmergencyManagementService();
        ambulanceService = new AmbulanceDispatchService();
        hospitalService = new HospitalAttendanceService();
        transferService = new PatientTransferService();
        persistenceService = new SCERSPersistenceService();

        try {
            // Load existing data
            ambulances = persistenceService.loadAmbulances();
            hospitals = persistenceService.loadHospitals();

            // Restore incident relationships
            EmergencyRepository emergencyRepository =
                    new EmergencyRepository();

            incidents = emergencyRepository.loadAll(ambulances);

            // Restore patient transfers and their relationships
            PatientTransferRepository transferRepository =
                    new PatientTransferRepository();

            transferRepository.loadAll(hospitals, incidents);

            // Populate application services
            for (EmergencyIncident incident : incidents) {
                incidentService.registerIncident(incident);
            }

            for (Ambulance ambulance : ambulances) {
                ambulanceService.addAmbulance(ambulance);
            }

            for (Hospital hospital : hospitals) {
                hospitalService.addHospital(hospital);
            }

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to initialize the emergency response system.",
                    e
            );
        }
    }

    public EmergencyManagementService getIncidentService() {
        return incidentService;
    }

    public AmbulanceDispatchService getAmbulanceService() {
        return ambulanceService;
    }

    public HospitalAttendanceService getHospitalService() {
        return hospitalService;
    }

    public PatientTransferService getTransferService() {
        return transferService;
    }

    public SCERSPersistenceService getPersistenceService() {
        return persistenceService;
    }

    public List<EmergencyIncident> getIncidents() {
        return incidentService.getAllIncidents();
    }

    public List<Ambulance> getAmbulances() {
        return ambulanceService.getAllAmbulances();
    }

    public List<Hospital> getHospitals() {
        return hospitalService.getAllHospitals();
    }

    public void saveAll() throws Exception {
        persistenceService.saveAll(
                getIncidents(),
                getAmbulances(),
                getHospitals()
        );
    }
}