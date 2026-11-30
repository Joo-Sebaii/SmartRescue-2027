package com.smartrescue.model;

import java.util.ArrayList;
import java.util.List;

public class Hospital {

    private String hospitalId;
    private String name;
    private String address;
    private int availableBeds;
    private int emergencyCapacity;
    private List<String> medicalSpecialties;

    public Hospital(String hospitalId, String name, String address,
                    int availableBeds, int emergencyCapacity,
                    List<String> medicalSpecialties) {

        this.hospitalId = hospitalId;
        this.name = name;
        this.address = address;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.medicalSpecialties = new ArrayList<>(medicalSpecialties);
    }

    public boolean checkCapacity(int numberOfPatients) {
        return availableBeds >= numberOfPatients
                && emergencyCapacity >= numberOfPatients;
    }

    public boolean hasSpecialty(String specialty) {
        return medicalSpecialties.stream()
                .anyMatch(s -> s.equalsIgnoreCase(specialty));
    }

    public void updateAvailableBeds(int bedsUsed) {
        if (bedsUsed < 0 || bedsUsed > availableBeds) {
            throw new IllegalArgumentException("Invalid bed update.");
        }

        availableBeds -= bedsUsed;
    }

    public String getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(String hospitalId) {
        this.hospitalId = hospitalId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getAvailableBeds() {
        return availableBeds;
    }

    public void setAvailableBeds(int availableBeds) {
        this.availableBeds = availableBeds;
    }

    public int getEmergencyCapacity() {
        return emergencyCapacity;
    }

    public void setEmergencyCapacity(int emergencyCapacity) {
        this.emergencyCapacity = emergencyCapacity;
    }

    public List<String> getMedicalSpecialties() {
        return new ArrayList<>(medicalSpecialties);
    }

    public void setMedicalSpecialties(List<String> medicalSpecialties) {
        this.medicalSpecialties = new ArrayList<>(medicalSpecialties);
    }

    @Override
    public String toString() {
        return "Hospital{" +
                "hospitalId='" + hospitalId + '\'' +
                ", name='" + name + '\'' +
                ", availableBeds=" + availableBeds +
                ", emergencyCapacity=" + emergencyCapacity +
                '}';
    }
}