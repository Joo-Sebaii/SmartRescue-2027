package com.smartrescue.repository;

import com.smartrescue.exception.DataPersistenceException;
import com.smartrescue.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EmergencyRepository {

    private static final int FIELD_COUNT_WITHOUT_AMBULANCE = 15;
    private static final int FIELD_COUNT_WITH_AMBULANCE = 16;

    private final Path filePath;

    public EmergencyRepository() {
        this("data/incidents.csv");
    }

    public EmergencyRepository(String fileName) {
        this.filePath = Path.of(fileName);
    }

    // Save all incidents to CSV
    public void saveAll(List<EmergencyIncident> incidents)
            throws DataPersistenceException {

        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(
                    filePath, StandardCharsets.UTF_8)) {

                writer.write("incidentId,description,incidentType,severity,"
                        + "numberOfPatients,status,reportedAt,reporterId,"
                        + "reporterName,reporterPhone,locationId,address,"
                        + "city,latitude,longitude,ambulanceId");

                writer.newLine();

                for (EmergencyIncident incident : incidents) {

                    Reporter reporter = incident.getReporter();
                    Location location = incident.getLocation();
                    Ambulance ambulance = incident.getAmbulance();

                    String row = String.join(",",
                            encode(incident.getIncidentId()),
                            encode(incident.getDescription()),
                            incident.getIncidentType().name(),
                            incident.getSeverity().name(),
                            String.valueOf(incident.getNumberOfPatients()),
                            incident.getStatus().name(),
                            incident.getReportedAt().toString(),

                            encode(reporter.getPersonId()),
                            encode(reporter.getFullName()),
                            encode(reporter.getPhoneNumber()),

                            encode(location.getLocationId()),
                            encode(location.getAddress()),
                            encode(location.getCity()),
                            String.valueOf(location.getLatitude()),
                            String.valueOf(location.getLongitude()),

                            ambulance == null
                                    ? ""
                                    : encode(ambulance.getAmbulanceId())
                    );

                    writer.write(row);
                    writer.newLine();
                }
            }

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to save incidents.", e);
        }
    }

    // Load all incidents from CSV (without restoring relationships)
    public List<EmergencyIncident> loadAll()
            throws DataPersistenceException {

        return readIncidents(new HashMap<>());
    }

    // Load all incidents and restore the ambulance relationship
    public List<EmergencyIncident> loadAll(List<Ambulance> ambulances)
            throws DataPersistenceException {

        Map<String, String> ambulanceIdByIncidentId = new HashMap<>();
        List<EmergencyIncident> incidents =
                readIncidents(ambulanceIdByIncidentId);

        if (ambulances == null || ambulances.isEmpty()) {
            return incidents;
        }

        Map<String, Ambulance> ambulanceById = new HashMap<>();

        for (Ambulance ambulance : ambulances) {
            ambulanceById.put(ambulance.getAmbulanceId(), ambulance);
        }

        for (EmergencyIncident incident : incidents) {
            String ambulanceId =
                    ambulanceIdByIncidentId.get(incident.getIncidentId());

            if (ambulanceId != null) {
                Ambulance ambulance = ambulanceById.get(ambulanceId);

                if (ambulance != null) {
                    incident.setAmbulance(ambulance);
                }
            }
        }

        return incidents;
    }

    // Reads the CSV and fills the map with incidentId -> ambulanceId
    private List<EmergencyIncident> readIncidents(
            Map<String, String> ambulanceIdByIncidentId)
            throws DataPersistenceException {

        List<EmergencyIncident> incidents = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return incidents;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            String line = reader.readLine(); // Skip header

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                if (fields.length != FIELD_COUNT_WITHOUT_AMBULANCE
                        && fields.length != FIELD_COUNT_WITH_AMBULANCE) {
                    throw new IllegalArgumentException(
                            "Invalid incident CSV record.");
                }

                Reporter reporter = new Reporter(
                        decode(fields[7]),
                        decode(fields[8]),
                        decode(fields[9])
                );

                Location location = new Location(
                        decode(fields[10]),
                        decode(fields[11]),
                        decode(fields[12]),
                        Double.parseDouble(fields[13]),
                        Double.parseDouble(fields[14])
                );

                EmergencyIncident incident = new EmergencyIncident(
                        decode(fields[0]),
                        decode(fields[1]),
                        IncidentType.valueOf(fields[2]),
                        Severity.valueOf(fields[3]),
                        Integer.parseInt(fields[4]),
                        reporter,
                        location
                );

                incident.setStatus(IncidentStatus.valueOf(fields[5]));
                incident.setReportedAt(LocalDateTime.parse(fields[6]));

                if (fields.length == FIELD_COUNT_WITH_AMBULANCE) {
                    String ambulanceId = decode(fields[15]);

                    if (!ambulanceId.isEmpty()) {
                        ambulanceIdByIncidentId.put(
                                incident.getIncidentId(), ambulanceId);
                    }
                }

                incidents.add(incident);
            }

            return incidents;

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to load incidents. Check the CSV data.", e);
        }
    }

    // Find an incident using its unique ID
    public Optional<EmergencyIncident> findById(String incidentId)
            throws DataPersistenceException {

        if (incidentId == null || incidentId.isBlank()) {
            return Optional.empty();
        }

        return loadAll()
                .stream()
                .filter(incident ->
                        incident.getIncidentId().equalsIgnoreCase(incidentId))
                .findFirst();
    }

    // Search incidents by status
    public List<EmergencyIncident> searchByStatus(IncidentStatus status)
            throws DataPersistenceException {

        if (status == null) {
            return new ArrayList<>();
        }

        return loadAll()
                .stream()
                .filter(incident -> incident.getStatus() == status)
                .toList();
    }

    // Search incidents by description keyword
    public List<EmergencyIncident> searchByDescription(String keyword)
            throws DataPersistenceException {

        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>();
        }

        String searchTerm = keyword.toLowerCase();

        return loadAll()
                .stream()
                .filter(incident ->
                        incident.getDescription()
                                .toLowerCase()
                                .contains(searchTerm))
                .toList();
    }

    private String encode(String value) {
        if (value == null) {
            return "";
        }

        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8
        );
    }
}