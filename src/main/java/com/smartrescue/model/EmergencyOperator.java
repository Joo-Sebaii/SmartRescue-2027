package com.smartrescue.model;

public class EmergencyOperator extends Person {

    private String employeeNumber;

    public EmergencyOperator(String personId, String fullName,
                             String employeeNumber) {
        super(personId, fullName);
        this.employeeNumber = employeeNumber;
    }

    public void reviewIncident() {
        System.out.println("Operator is reviewing the incident.");
    }

    public void verifyIncident() {
        System.out.println("Operator is verifying the incident.");
    }

    public void assignAmbulance() {
        System.out.println("Operator is assigning an ambulance.");
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public void setEmployeeNumber(String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }

    @Override
    public String describeRole() {
        return "Emergency Operator";
    }
}