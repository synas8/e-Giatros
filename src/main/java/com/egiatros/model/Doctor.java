package com.egiatros.model;

public class Doctor {
    private final String id;
    private final String name;
    private final String specialty;
    private final boolean eopyy;
    private final String schedule;
    private final String nextAvailable;
    private final String address;

    public Doctor(String id, String name, String specialty, boolean eopyy,
                  String schedule, String nextAvailable, String address) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.eopyy = eopyy;
        this.schedule = schedule;
        this.nextAvailable = nextAvailable;
        this.address = address;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public boolean isEopyy() { return eopyy; }
    public String getSchedule() { return schedule; }
    public String getNextAvailable() { return nextAvailable; }
    public String getAddress() { return address; }

    public String getInsuranceLabel() {
        return eopyy ? "Συμβεβλημένος με ΕΟΠΥΥ" : "Ιδιώτης";
    }

    @Override
    public String toString() {
        return name + " — " + specialty;
    }
}