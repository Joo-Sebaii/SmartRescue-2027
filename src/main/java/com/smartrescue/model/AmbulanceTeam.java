package com.smartrescue.model;

public class AmbulanceTeam {

    private String teamId;
    private String teamLeaderName;
    private String contactNumber;

    public AmbulanceTeam(String teamId, String teamLeaderName,
                         String contactNumber) {
        this.teamId = teamId;
        this.teamLeaderName = teamLeaderName;
        this.contactNumber = contactNumber;
    }

    public void receiveAssignment() {
        System.out.println("Team " + teamId + " received an emergency assignment.");
    }

    public void updateIncidentStatus() {
        System.out.println("Team " + teamId + " updated the incident status.");
    }

    public void recordArrival() {
        System.out.println("Team " + teamId + " arrived at the incident location.");
    }

    public void provideAssistance() {
        System.out.println("Team " + teamId + " is providing emergency assistance.");
    }

    public void selectHospital() {
        System.out.println("Team " + teamId + " selected a suitable hospital.");
    }

    public void transferPatients() {
        System.out.println("Team " + teamId + " transferred the patients.");
    }

    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public String getTeamLeaderName() {
        return teamLeaderName;
    }

    public void setTeamLeaderName(String teamLeaderName) {
        this.teamLeaderName = teamLeaderName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    @Override
    public String toString() {
        return "AmbulanceTeam{" +
                "teamId='" + teamId + '\'' +
                ", teamLeaderName='" + teamLeaderName + '\'' +
                '}';
    }
}