package com.smartrescue.model;

public class Reporter extends Person {

    private String phoneNumber;

    public Reporter(String personId, String fullName, String phoneNumber) {
        super(personId, fullName);
        this.phoneNumber = phoneNumber;
    }

    public EmergencyIncident submitEmergency(EmergencyIncident incident) {
        if (incident == null) {
            throw new IllegalArgumentException("Incident cannot be null.");
        }

        return incident;
    }

    public void updateContactDetails(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String describeRole() {
        return "Emergency Reporter";
    }
}