package com.smartrescue.repository;

import com.smartrescue.exception.DataPersistenceException;
import com.smartrescue.model.Hospital;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class HospitalRepository {

    private final Path filePath;

    public HospitalRepository() {
        this("data/hospitals.csv");
    }

    public HospitalRepository(String fileName) {
        this.filePath = Path.of(fileName);
    }

    public void saveAll(List<Hospital> hospitals)
            throws DataPersistenceException {

        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }

            try (BufferedWriter writer = Files.newBufferedWriter(
                    filePath, StandardCharsets.UTF_8)) {

                writer.write("hospitalId,name,address,availableBeds,"
                        + "emergencyCapacity,specialties");
                writer.newLine();

                for (Hospital hospital : hospitals) {

                    String specialties = String.join(
                            "|", hospital.getMedicalSpecialties());

                    writer.write(String.join(",",
                            encode(hospital.getHospitalId()),
                            encode(hospital.getName()),
                            encode(hospital.getAddress()),
                            String.valueOf(hospital.getAvailableBeds()),
                            String.valueOf(hospital.getEmergencyCapacity()),
                            encode(specialties)
                    ));

                    writer.newLine();
                }
            }

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to save hospitals.", e);
        }
    }

    public List<Hospital> loadAll()
            throws DataPersistenceException {

        List<Hospital> hospitals = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return hospitals;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {

            reader.readLine();

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                if (fields.length != 6) {
                    throw new IllegalArgumentException(
                            "Invalid hospital CSV record.");
                }

                String specialtyData = decode(fields[5]);

                List<String> specialties = specialtyData.isBlank()
                        ? new ArrayList<>()
                        : new ArrayList<>(
                                List.of(specialtyData.split("\\|")));

                Hospital hospital = new Hospital(
                        decode(fields[0]),
                        decode(fields[1]),
                        decode(fields[2]),
                        Integer.parseInt(fields[3]),
                        Integer.parseInt(fields[4]),
                        specialties
                );

                hospitals.add(hospital);
            }

        } catch (IOException | RuntimeException e) {
            throw new DataPersistenceException(
                    "Failed to load hospitals.", e);
        }

        return hospitals;
    }

    public Hospital findById(String hospitalId)
            throws DataPersistenceException {

        return loadAll().stream()
                .filter(h -> h.getHospitalId()
                        .equalsIgnoreCase(hospitalId))
                .findFirst()
                .orElse(null);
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
                StandardCharsets.UTF_8);
    }
}