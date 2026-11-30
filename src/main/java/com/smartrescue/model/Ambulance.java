package com.smartrescue.model;

public class Ambulance {

    private String ambulanceId;
    private String registrationNumber;
    private AmbulanceStatus status;
    private boolean isAvailable;
    private AmbulanceTeam team;

    public Ambulance(String ambulanceId, String registrationNumber,
                     AmbulanceStatus status, boolean isAvailable) {
        this.ambulanceId = ambulanceId;
        this.registrationNumber = registrationNumber;
        this.status = status;
        this.isAvailable = isAvailable;
    }

    public void updateAvailability(boolean available) {
        if (available) {
            markAvailable();
        } else {
            markUnavailable();
        }
    }

    public void markAvailable() {
        this.status = AmbulanceStatus.AVAILABLE;
        this.isAvailable = true;
    }

    public void markUnavailable() {
        this.status = AmbulanceStatus.ASSIGNED;
        this.isAvailable = false;
    }

    public String getAmbulanceId() {
        return ambulanceId;
    }

    public void setAmbulanceId(String ambulanceId) {
        this.ambulanceId = ambulanceId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public AmbulanceStatus getStatus() {
        return status;
    }

    public void setStatus(AmbulanceStatus status) {
        this.status = status;
        this.isAvailable = status == AmbulanceStatus.AVAILABLE;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    @Override
    public String toString() {
        return "Ambulance{" +
                "ambulanceId='" + ambulanceId + '\'' +
                ", registrationNumber='" + registrationNumber + '\'' +
                ", status=" + status +
                ", isAvailable=" + isAvailable +
                '}';
    }
    public AmbulanceTeam getTeam() {
        return team;
    }

    public void setTeam(AmbulanceTeam team) {
        this.team = team;
    }
}