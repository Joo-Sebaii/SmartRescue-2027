package com.smartrescue.model;

public abstract class Person {

    private String personId;
    private String fullName;

    public Person(String personId, String fullName) {
        this.personId = personId;
        this.fullName = fullName;
    }

    public String getPersonId() {
        return personId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public abstract String describeRole();

    @Override
    public String toString() {
        return describeRole() + " [ID=" + personId
                + ", Name=" + fullName + "]";
    }
}