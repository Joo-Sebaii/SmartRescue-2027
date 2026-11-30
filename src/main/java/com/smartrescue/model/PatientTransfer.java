package com.smartrescue.model;

import java.time.LocalDateTime;

public class PatientTransfer {

    private String transferId;
    private LocalDateTime transferDateTime;
    private int numberOfPatients;
    private String notes;
    private Hospital hospital;

    public PatientTransfer(String transferId, LocalDateTime transferDateTime,
                           int numberOfPatients, String notes,
                           Hospital hospital) {
        this.transferId = transferId;
        this.transferDateTime = transferDateTime;
        this.numberOfPatients = numberOfPatients;
        this.notes = notes;
        this.hospital = hospital;
    }

    public void recordTransfer() {
        System.out.println("Transfer " + transferId + " recorded successfully.");
    }

    public boolean confirmTransfer() {
        return hospital != null && numberOfPatients > 0;
    }

    public String getTransferId() {
        return transferId;
    }

    public void setTransferId(String transferId) {
        this.transferId = transferId;
    }

    public LocalDateTime getTransferDateTime() {
        return transferDateTime;
    }

    public void setTransferDateTime(LocalDateTime transferDateTime) {
        this.transferDateTime = transferDateTime;
    }

    public int getNumberOfPatients() {
        return numberOfPatients;
    }

    public void setNumberOfPatients(int numberOfPatients) {
        this.numberOfPatients = numberOfPatients;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Hospital getHospital() {
        return hospital;
    }

    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
    }

    @Override
    public String toString() {
        return "PatientTransfer{" +
                "transferId='" + transferId + '\'' +
                ", numberOfPatients=" + numberOfPatients +
                ", hospital=" + (hospital != null ? hospital.getName() : "None") +
                '}';
    }
}