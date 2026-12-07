package com.egiatros.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Appointment {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String code;
    private final Doctor doctor;
    private final LocalDate date;
    private final String time;
    private final String patientName;
    private final String amka;
    private final String phone;
    private final String notes;

    public Appointment(String code, Doctor doctor, LocalDate date, String time,
                       String patientName, String amka, String phone, String notes) {
        this.code = code;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.patientName = patientName;
        this.amka = amka;
        this.phone = phone;
        this.notes = notes;
    }

    public String getCode() { return code; }
    public Doctor getDoctor() { return doctor; }
    public LocalDate getDate() { return date; }
    public String getDateFormatted() { return date.format(DATE_FMT); }
    public String getTime() { return time; }
    public String getPatientName() { return patientName; }
    public String getAmka() { return amka; }
    public String getPhone() { return phone; }
    public String getNotes() { return notes; }
}