# e-Giatros — Medical Appointment Management Desktop App

A desktop application built with **JavaFX** and **Maven**, designed around Human-Computer Interaction (HCI) and accessibility principles to simplify doctor discovery, appointment booking, and cancellation for everyday users.

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21.0.2-blue)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)

## Interactive Prototype
- **Figma High-Fidelity Prototype:** [View Interactive Prototype](https://www.figma.com/proto/b3ZyfieLWb38A4LSTpMONy/e-Giatros?node-id=1-170&p=f&t=VHAu7BzpDt7L5AIi-1&scaling=min-zoom&content-scaling=fixed&page-id=0%3A1)

## Key Features
- **Doctor Search & Filtering:** Filter doctors by medical specialty and EOPYY (national health insurance) coverage, with one-click filter reset.
- **Conflict-Free Appointment Booking:** Real-time time-slot availability checking to prevent double bookings (`✓ Available`, `● Selected`, `✕ Booked`).
- **Real-Time Form Validation:** Inline validation for 11-digit Greek SSN (AMKA), 10-digit phone numbers, and past dates—preserving user input during error recovery.
- **Appointment Management & Safe Cancellation:** Live search filtering by patient name, AMKA, or doctor, paired with a confirmation modal dialog to prevent accidental deletions.

## HCI & Accessibility Highlights
- **Color-Blind Friendly States:** Time slots pair distinct icons and text labels with colors rather than relying on color alone.
- **High-Contrast Palette & Large Click Targets:** Buttons maintain a minimum height of `42–44px` with high-contrast styling defined in `styles.css`.
- **Error Prevention & Recovery:** Disabled destructive actions when no row is selected, symmetric confirmation modals, and self-clearing inline error messages.

## Screenshots

| Doctor Search | Inline AMKA Validation |
| :---: | :---: |
| ![Doctor Search](docs/screenshots/screen1-search.png) | ![Validation](docs/screenshots/screen2-validation.png) |

| Booking Confirmation | My Appointments |
| :---: | :---: |
| ![Confirmation](docs/screenshots/screen3-confirmation.png) | ![My Appointments](docs/screenshots/screen4-appointments.png) |

## Project Structure
```text
e-Giatros/
├── pom.xml
├── docs/screenshots/
└── src/main/
    ├── java/com/egiatros/
    │   ├── Launcher.java
    │   ├── EGiatrosApp.java
    │   └── model/
    │       ├── Doctor.java
    │       ├── Appointment.java
    │       └── DataStore.java
    └── resources/
        └── styles.css