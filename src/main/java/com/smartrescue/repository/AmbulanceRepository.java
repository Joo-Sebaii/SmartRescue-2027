package com.smartrescue.repository;

import com.smartrescue.exception.DataPersistenceException;
import com.smartrescue.model.Ambulance;
import com.smartrescue.model.AmbulanceStatus;
import com.smartrescue.model.AmbulanceTeam;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class AmbulanceRepository {

    private final Path filePath;

    public AmbulanceRepository() {
        this("data/ambulances.csv");
    }

    public AmbulanceRepository(String filePath) {
        this.filePath = Path.of(filePath);
    }

    public void saveAll(List<Ambulance> ambulances)
            throws DataPersistenceException {

        try {
            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer =
                         Files.newBufferedWriter(filePath)) {

                writer.write(
                    "ambulanceId,registrationNumber,status,isAvailable,"
                    + "teamId,teamLeaderName,teamContactNumber"
                );

                writer.newLine();

                for (Ambulance ambulance : ambulances) {

                    AmbulanceTeam team = ambulance.getTeam();

                    String teamId = team == null
                            ? "" : encode(team.getTeamId());

                    String teamLeader = team == null
                            ? "" : encode(team.getTeamLeaderName());

                    String teamContact = team == null
                            ? "" : encode(team.getContactNumber());

                    writer.write(
                        encode(ambulance.getAmbulanceId()) + ","
                        + encode(ambulance.getRegistrationNumber()) + ","
                        + ambulance.getStatus() + ","
                        + ambulance.isAvailable() + ","
                        + teamId + ","
                        + teamLeader + ","
                        + teamContact
                    );

                    writer.newLine();
                }
            }

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to save ambulances.", e);
        }
    }

    public List<Ambulance> loadAll()
            throws DataPersistenceException {

        List<Ambulance> ambulances = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return ambulances;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(filePath)) {

            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null) {

                String[] fields = line.split(",", -1);

                if (fields.length != 7) {
                    throw new IOException(
                            "Invalid ambulance record: " + line);
                }

                Ambulance ambulance = new Ambulance(
                        decode(fields[0]),
                        decode(fields[1]),
                        AmbulanceStatus.valueOf(fields[2]),
                        Boolean.parseBoolean(fields[3])
                );

                if (!fields[4].isEmpty()) {

                    AmbulanceTeam team = new AmbulanceTeam(
                            decode(fields[4]),
                            decode(fields[5]),
                            decode(fields[6])
                    );

                    ambulance.setTeam(team);
                }

                ambulances.add(ambulance);
            }

            return ambulances;

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to load ambulances.", e);
        }
    }

    public Ambulance findById(String ambulanceId)
            throws DataPersistenceException {

        return loadAll().stream()
                .filter(a -> a.getAmbulanceId().equals(ambulanceId))
                .findFirst()
                .orElse(null);
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                java.nio.charset.StandardCharsets.UTF_8);
    }
}