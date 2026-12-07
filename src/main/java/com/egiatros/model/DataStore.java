package com.egiatros.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.util.List;

public class DataStore {
    private final ObservableList<Doctor> doctors = FXCollections.observableArrayList();
    private final ObservableList<Appointment> appointments = FXCollections.observableArrayList();
    private int nextCode = 104;

    public static final List<String> TIME_SLOTS = List.of(
            "09:00", "10:30", "11:30", "17:00", "18:00", "19:00"
    );

    public DataStore() {
        Doctor alexiou = new Doctor(
                "D1", "Δρ. Μαρία Αλεξίου", "Παιδίατρος", false,
                "Δευτέρα – Παρασκευή, 09:00–14:00 & 17:00–20:00",
                "10/12, 18:00", "Τσιμισκή 45, Θεσσαλονίκη"
        );
        Doctor papagiannis = new Doctor(
                "D2", "Δρ. Νικόλαος Παπαγιάννης", "Καρδιολόγος", true,
                "Δευτέρα – Παρασκευή, 09:00–14:00 & 17:00–20:00",
                "10/12, 11:30", "Εγνατία 112, Θεσσαλονίκη"
        );
        Doctor konstantinou = new Doctor(
                "D3", "Δρ. Ελένη Κωνσταντίνου", "Παθολόγος", true,
                "Δευτέρα – Παρασκευή, 09:00–14:00 & 17:00–20:00",
                "12/12, 10:30", "Βασ. Όλγας 78, Θεσσαλονίκη"
        );
        Doctor antoniadis = new Doctor(
                "D4", "Δρ. Γεώργιος Αντωνιάδης", "Ορθοπαιδικός", true,
                "Δευτέρα – Παρασκευή, 09:00–14:00 & 17:00–20:00",
                "11/12, 17:00", "Μητροπόλεως 30, Θεσσαλονίκη"
        );

        doctors.addAll(alexiou, papagiannis, konstantinou, antoniadis);

        // Αρχικά ραντεβού (το 10/12 στις 10:30 είναι κλεισμένο για ρεαλισμό, το 18:00 είναι ελεύθερο για το Scenario 1)
        appointments.addAll(
                new Appointment("#EG-101", alexiou, LocalDate.of(2026, 12, 10), "10:30",
                        "Μαρία Νικολάου", "20031904567", "6941234567", "Εμβολιασμός"),
                new Appointment("#EG-102", papagiannis, LocalDate.of(2026, 12, 10), "11:00",
                        "Κώστας Δημητρίου", "15045800987", "6939876543", "Έλεγχος πίεσης"),
                new Appointment("#EG-103", konstantinou, LocalDate.of(2026, 12, 12), "09:00",
                        "Κώστας Δημητρίου", "15045800987", "6939876543", "Συνταγογράφηση")
        );
    }

    public ObservableList<Doctor> getDoctors() {
        return doctors;
    }

    public ObservableList<Appointment> getAppointments() {
        return appointments;
    }

    public boolean isSlotBooked(Doctor doctor, LocalDate date, String time) {
        if (doctor == null || date == null || time == null) return false;
        return appointments.stream().anyMatch(a ->
                a.getDoctor().getId().equals(doctor.getId()) &&
                        a.getDate().equals(date) &&
                        a.getTime().equals(time)
        );
    }

    public Appointment createAppointment(Doctor doctor, LocalDate date, String time,
                                         String patientName, String amka, String phone, String notes) {
        String code = "#EG-" + (nextCode++);
        Appointment appt = new Appointment(code, doctor, date, time, patientName, amka, phone, notes);
        appointments.add(0, appt);
        return appt;
    }

    public void cancelAppointment(Appointment appt) {
        appointments.remove(appt);
    }
}