package com.smartrescue.repository;

import com.smartrescue.exception.DataPersistenceException;
import com.smartrescue.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class PatientTransferRepository {

    private final Path filePath;

    public PatientTransferRepository() {
        this("data/transfers.csv");
    }

    public PatientTransferRepository(String filePath) {
        this.filePath = Path.of(filePath);
    }

    // Save transfers without incident association
    public void saveAll(List<PatientTransfer> transfers)
            throws DataPersistenceException {

        List<String[]> records = new ArrayList<>();

        for (PatientTransfer transfer : transfers) {
            records.add(createRecord(transfer, ""));
        }

        writeRecords(records);
    }

    // Save transfers with their incident IDs
    public void saveAllForIncidents(List<EmergencyIncident> incidents)
            throws DataPersistenceException {

        List<String[]> records = new ArrayList<>();

        for (EmergencyIncident incident : incidents) {
            for (PatientTransfer transfer :
                    incident.getPatientTransfers()) {

                records.add(createRecord(
                        transfer, incident.getIncidentId()));
            }
        }

        writeRecords(records);
    }

    private String[] createRecord(
            PatientTransfer transfer, String incidentId) {

        String hospitalId = transfer.getHospital() == null
                ? ""
                : encode(transfer.getHospital().getHospitalId());

        return new String[]{
                encode(transfer.getTransferId()),
                transfer.getTransferDateTime().toString(),
                String.valueOf(transfer.getNumberOfPatients()),
                encode(transfer.getNotes()),
                hospitalId,
                incidentId.isEmpty() ? "" : encode(incidentId)
        };
    }

    private void writeRecords(List<String[]> records)
            throws DataPersistenceException {

        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer =
                         Files.newBufferedWriter(filePath)) {

                writer.write(
                    "transferId,transferDateTime,numberOfPatients,"
                    + "notes,hospitalId,incidentId"
                );

                writer.newLine();

                for (String[] record : records) {
                    writer.write(String.join(",", record));
                    writer.newLine();
                }
            }

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to save transfers.", e);
        }
    }

    // Load transfers and restore hospital references
    public List<PatientTransfer> loadAll(List<Hospital> hospitals)
            throws DataPersistenceException {

        return loadRecords(hospitals, null);
    }

    // Load transfers and restore hospital + incident references
    public List<PatientTransfer> loadAll(
            List<Hospital> hospitals,
            List<EmergencyIncident> incidents)
            throws DataPersistenceException {

        return loadRecords(hospitals, incidents);
    }

    private List<PatientTransfer> loadRecords(
            List<Hospital> hospitals,
            List<EmergencyIncident> incidents)
            throws DataPersistenceException {

        List<PatientTransfer> transfers = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return transfers;
        }

        Map<String, Hospital> hospitalMap = new HashMap<>();

        for (Hospital hospital : hospitals) {
            hospitalMap.put(hospital.getHospitalId(), hospital);
        }

        Map<String, EmergencyIncident> incidentMap = new HashMap<>();

        if (incidents != null) {
            for (EmergencyIncident incident : incidents) {
                incidentMap.put(
                        incident.getIncidentId(), incident);
            }
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(filePath)) {

            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null) {

                String[] fields = line.split(",", -1);

                if (fields.length != 6) {
                    throw new IOException(
                            "Invalid transfer record: " + line);
                }

                String transferId = decode(fields[0]);
                String hospitalId = decode(fields[4]);

                Hospital hospital = hospitalMap.get(hospitalId);

                if (hospital == null) {
                    throw new IOException(
                            "Hospital not found: " + hospitalId);
                }

                PatientTransfer transfer = new PatientTransfer(
                        transferId,
                        java.time.LocalDateTime.parse(fields[1]),
                        Integer.parseInt(fields[2]),
                        decode(fields[3]),
                        hospital
                );

                transfers.add(transfer);

                // Restore composition relationship
                if (incidents != null && !fields[5].isEmpty()) {

                    String incidentId = decode(fields[5]);

                    EmergencyIncident incident =
                            incidentMap.get(incidentId);

                    if (incident == null) {
                        throw new IOException(
                                "Incident not found: " + incidentId);
                    }

                    incident.addPatientTransfer(transfer);
                }
            }

            return transfers;

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to load transfers.", e);
        }
    }

    public Optional<PatientTransfer> findById(
            String transferId, List<Hospital> hospitals)
            throws DataPersistenceException {

        return loadAll(hospitals).stream()
                .filter(t -> t.getTransferId().equals(transferId))
                .findFirst();
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                java.nio.charset.StandardCharsets.UTF_8);
    }
}