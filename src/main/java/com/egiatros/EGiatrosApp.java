package com.egiatros;

import com.egiatros.model.Appointment;
import com.egiatros.model.DataStore;
import com.egiatros.model.Doctor;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class EGiatrosApp extends Application {

    private static final DateTimeFormatter GR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale GR_LOCALE = Locale.forLanguageTag("el-GR");

    private final DataStore store = new DataStore();
    private final BorderPane root = new BorderPane();

    private Button navSearchBtn;
    private Button navBookingBtn;
    private Button navMyApptsBtn;

    @Override
    public void start(Stage stage) {
        root.getStyleClass().add("app-root");
        root.setTop(buildTopNavBar());

        showSearchScreen();

        Scene scene = new Scene(root, 1024, 700);
        URL cssUrl = getClass().getResource("/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("Προειδοποίηση: Δεν βρέθηκε το /styles.css στον φάκελο resources.");
        }

        stage.setTitle("e-Giatros — Σύστημα Διαχείρισης Ιατρικών Ραντεβού");
        stage.setMinWidth(980);
        stage.setMinHeight(660);
        stage.setScene(scene);
        stage.show();
    }

    // ==================== ΕΠΑΝΩ ΜΠΑΡΑ ΠΛΟΗΓΗΣΗΣ ====================
    private HBox buildTopNavBar() {
        HBox bar = new HBox(16);
        bar.getStyleClass().add("top-nav");
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 28, 12, 28));

        Label logoBadge = new Label("+");
        logoBadge.getStyleClass().add("logo-badge");
        Label logoText = new Label("e-Giatros");
        logoText.getStyleClass().add("logo-text");
        HBox logoBox = new HBox(10, logoBadge, logoText);
        logoBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navSearchBtn = new Button("🔍  Αναζήτηση Ιατρών");
        navBookingBtn = new Button("📅  Νέο Ραντεβού");
        navMyApptsBtn = new Button("📋  Τα Ραντεβού μου");

        for (Button btn : List.of(navSearchBtn, navBookingBtn, navMyApptsBtn)) {
            btn.getStyleClass().add("nav-btn");
        }

        navSearchBtn.setOnAction(e -> showSearchScreen());
        navBookingBtn.setOnAction(e -> showBookingScreen(store.getDoctors().get(0)));
        navMyApptsBtn.setOnAction(e -> showMyAppointmentsScreen());

        bar.getChildren().addAll(logoBox, spacer, navSearchBtn, navBookingBtn, navMyApptsBtn);
        return bar;
    }

    private void setActiveNav(Button active) {
        for (Button btn : List.of(navSearchBtn, navBookingBtn, navMyApptsBtn)) {
            btn.getStyleClass().remove("nav-btn-active");
        }
        if (active != null) {
            active.getStyleClass().add("nav-btn-active");
        }
    }

    // ==================== ΟΘΟΝΗ 1: ΑΝΑΖΗΤΗΣΗ ΙΑΤΡΩΝ ====================
    private void showSearchScreen() {
        setActiveNav(navSearchBtn);

        VBox content = new VBox(18);
        content.setPadding(new Insets(24, 32, 24, 32));

        Label title = new Label("Αναζήτηση Ιατρών");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Επιλέξτε ειδικότητα ή ασφαλιστική κάλυψη για να κλείσετε εύκολα το ραντεβού σας.");
        subtitle.getStyleClass().add("page-subtitle");

        // Μπάρα φίλτρων (Χωρίς "Περιοχή", με CheckBox ΕΟΠΥΥ και Καθαρισμό Φίλτρων)
        ComboBox<String> specialtyCombo = new ComboBox<>();
        specialtyCombo.getItems().addAll("Όλες οι Ειδικότητες", "Παιδίατρος", "Καρδιολόγος", "Παθολόγος", "Ορθοπαιδικός");
        specialtyCombo.setValue("Όλες οι Ειδικότητες");
        specialtyCombo.setPrefWidth(240);
        specialtyCombo.getStyleClass().add("form-control");

        CheckBox eopyyCheck = new CheckBox("Μόνο ιατροί συμβεβλημένοι με ΕΟΠΥΥ");
        eopyyCheck.getStyleClass().add("eopyy-check");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button clearBtn = new Button("Καθαρισμός Φίλτρων");
        clearBtn.getStyleClass().add("secondary-btn");

        HBox filterBar = new HBox(18, new Label("Ειδικότητα:"), specialtyCombo, eopyyCheck, spacer, clearBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.getStyleClass().add("card-box");
        filterBar.setPadding(new Insets(14, 18, 14, 18));

        // Πλέγμα καρτών ιατρών (2 στήλες)
        GridPane cardsGrid = new GridPane();
        cardsGrid.setHgap(20);
        cardsGrid.setVgap(20);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        cardsGrid.getColumnConstraints().addAll(col1, col2);

        Runnable refreshDoctors = () -> {
            cardsGrid.getChildren().clear();
            String selectedSpec = specialtyCombo.getValue();
            boolean onlyEopyy = eopyyCheck.isSelected();

            List<Doctor> filtered = store.getDoctors().stream()
                    .filter(d -> "Όλες οι Ειδικότητες".equals(selectedSpec) || d.getSpecialty().equals(selectedSpec))
                    .filter(d -> !onlyEopyy || d.isEopyy())
                    .toList();

            if (filtered.isEmpty()) {
                Label emptyLbl = new Label("Δεν βρέθηκαν ιατροί με αυτά τα κριτήρια. Πατήστε «Καθαρισμός Φίλτρων».");
                emptyLbl.getStyleClass().add("page-subtitle");
                cardsGrid.add(emptyLbl, 0, 0, 2, 1);
                return;
            }

            for (int i = 0; i < filtered.size(); i++) {
                Doctor doc = filtered.get(i);
                cardsGrid.add(buildDoctorCard(doc), i % 2, i / 2);
            }
        };

        specialtyCombo.setOnAction(e -> refreshDoctors.run());
        eopyyCheck.setOnAction(e -> refreshDoctors.run());
        clearBtn.setOnAction(e -> {
            specialtyCombo.setValue("Όλες οι Ειδικότητες");
            eopyyCheck.setSelected(false);
            refreshDoctors.run();
        });

        refreshDoctors.run();

        content.getChildren().addAll(title, subtitle, filterBar, cardsGrid);
        ScrollPane scroll = wrapInScroll(content);
        root.setCenter(scroll);
    }

    private VBox buildDoctorCard(Doctor doc) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card-box");
        card.setPadding(new Insets(18, 20, 18, 20));

        Label nameLbl = new Label(doc.getName());
        nameLbl.getStyleClass().add("card-title");

        Label specLbl = new Label(doc.getSpecialty());
        specLbl.getStyleClass().add("doctor-specialty");

        Label badge = new Label(doc.isEopyy() ? "✓ ΕΟΠΥΥ" : "Ιδιώτης");
        badge.getStyleClass().add(doc.isEopyy() ? "badge-eopyy" : "badge-private");

        HBox topRow = new HBox(10, nameLbl, new Region(), badge);
        HBox.setHgrow(topRow.getChildren().get(1), Priority.ALWAYS);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label addressLbl = new Label("📍  " + doc.getAddress());
        addressLbl.getStyleClass().add("info-text");

        Label nextSlotLbl = new Label("🕒  Επόμενο διαθέσιμο: " + doc.getNextAvailable());
        nextSlotLbl.getStyleClass().add("info-text-bold");

        Button bookBtn = new Button("Κλείσιμο Ραντεβού  →");
        bookBtn.getStyleClass().add("primary-btn");
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        bookBtn.setOnAction(e -> showBookingScreen(doc));

        VBox.setMargin(bookBtn, new Insets(8, 0, 0, 0));
        card.getChildren().addAll(topRow, specLbl, addressLbl, nextSlotLbl, bookBtn);
        return card;
    }

    // ==================== ΟΘΟΝΗ 2: ΝΕΟ ΡΑΝΤΕΒΟΥ ====================
    private void showBookingScreen(Doctor preselectedDoctor) {
        setActiveNav(navBookingBtn);

        VBox content = new VBox(16);
        content.setPadding(new Insets(20, 32, 24, 32));

        Label title = new Label("Κλείσιμο Νέου Ραντεβού");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Συμπληρώστε τα στοιχεία της επίσκεψης και του ασθενούς. Τα πεδία με * είναι υποχρεωτικά.");
        subtitle.getStyleClass().add("page-subtitle");

        // --- Αριστερή κάρτα: 1. Στοιχεία Επίσκεψης ---
        VBox visitCard = new VBox(12);
        visitCard.getStyleClass().add("card-box");
        visitCard.setPadding(new Insets(18, 20, 18, 20));

        Label visitHeader = new Label("1. Στοιχεία Επίσκεψης");
        visitHeader.getStyleClass().add("card-title");

        ComboBox<Doctor> doctorCombo = new ComboBox<>(store.getDoctors());
        doctorCombo.setValue(preselectedDoctor != null ? preselectedDoctor : store.getDoctors().get(0));
        doctorCombo.setMaxWidth(Double.MAX_VALUE);
        doctorCombo.getStyleClass().add("form-control");

        DatePicker datePicker = new DatePicker(LocalDate.of(2026, 12, 10));
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.getStyleClass().add("form-control");
        datePicker.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate date) {
                return date != null ? GR_DATE.format(date) : "";
            }
            @Override public LocalDate fromString(String s) {
                try { return (s != null && !s.isBlank()) ? LocalDate.parse(s, GR_DATE) : null; }
                catch (Exception ex) { return null; }
            }
        });
        Label dateError = createErrorLabel();

        Label scheduleLbl = new Label("Ωράριο: " + doctorCombo.getValue().getSchedule());
        scheduleLbl.getStyleClass().add("helper-text");
        scheduleLbl.setWrapText(true);

        Label slotsTitle = new Label("Διαθέσιμες Ώρες *");
        slotsTitle.getStyleClass().add("field-label");

        GridPane slotsGrid = new GridPane();
        slotsGrid.setHgap(10);
        slotsGrid.setVgap(10);
        for (int c = 0; c < 3; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.33);
            slotsGrid.getColumnConstraints().add(cc);
        }

        final String[] selectedSlot = {null};
        Label slotError = createErrorLabel();

        Runnable rebuildSlots = () -> {
            slotsGrid.getChildren().clear();
            Doctor doc = doctorCombo.getValue();
            LocalDate date = datePicker.getValue();
            scheduleLbl.setText("Ωράριο: " + (doc != null ? doc.getSchedule() : ""));

            // Αν η προηγουμένως επιλεγμένη ώρα είναι κλεισμένη, καθάρισέ την
            if (selectedSlot[0] != null && store.isSlotBooked(doc, date, selectedSlot[0])) {
                selectedSlot[0] = null;
            }

            for (int i = 0; i < DataStore.TIME_SLOTS.size(); i++) {
                String time = DataStore.TIME_SLOTS.get(i);
                boolean booked = store.isSlotBooked(doc, date, time);
                boolean chosen = time.equals(selectedSlot[0]);

                String statusText = booked ? "✕ Κλεισμένο" : (chosen ? "● Επιλεγμένο" : "✓ Διαθέσιμο");
                Button slotBtn = new Button(time + "\n" + statusText);
                slotBtn.setMaxWidth(Double.MAX_VALUE);
                slotBtn.setMinHeight(56);
                slotBtn.getStyleClass().add("slot-btn");

                if (booked) {
                    slotBtn.getStyleClass().add("slot-booked");
                    slotBtn.setDisable(true);
                } else if (chosen) {
                    slotBtn.getStyleClass().add("slot-selected");
                } else {
                    slotBtn.getStyleClass().add("slot-available");
                }

                slotBtn.setOnAction(e -> {
                    selectedSlot[0] = time;
                    hideError(slotError);
                    // Επανασχεδίαση για ενημέρωση κατάστασης επιλογής
                    for (var node : slotsGrid.getChildren()) {
                        if (node instanceof Button b && !b.isDisabled()) {
                            String t = b.getText().substring(0, 5);
                            b.getStyleClass().removeAll("slot-selected", "slot-available");
                            if (t.equals(time)) {
                                b.getStyleClass().add("slot-selected");
                                b.setText(t + "\n● Επιλεγμένο");
                            } else {
                                b.getStyleClass().add("slot-available");
                                b.setText(t + "\n✓ Διαθέσιμο");
                            }
                        }
                    }
                });

                slotsGrid.add(slotBtn, i % 3, i / 3);
            }
        };

        doctorCombo.setOnAction(e -> { selectedSlot[0] = null; rebuildSlots.run(); });
        datePicker.setOnAction(e -> { selectedSlot[0] = null; hideError(dateError); rebuildSlots.run(); });
        rebuildSlots.run();

        visitCard.getChildren().addAll(
                visitHeader,
                createFieldLabel("Ιατρός *"), doctorCombo,
                createFieldLabel("Ημερομηνία Επίσκεψης *"), datePicker, dateError,
                scheduleLbl,
                slotsTitle, slotsGrid, slotError
        );

        // --- Δεξιά κάρτα: 2. Στοιχεία Ασθενούς ---
        VBox patientCard = new VBox(10);
        patientCard.getStyleClass().add("card-box");
        patientCard.setPadding(new Insets(18, 20, 18, 20));

        Label patientHeader = new Label("2. Στοιχεία Ασθενούς");
        patientHeader.getStyleClass().add("card-title");

        TextField nameField = new TextField();
        nameField.setPromptText("π.χ. Γιώργος Παπαδόπουλος");
        nameField.getStyleClass().add("form-control");
        Label nameError = createErrorLabel();

        TextField amkaField = new TextField();
        amkaField.setPromptText("11 ψηφία χωρίς κενά (π.χ. 14052001234)");
        amkaField.getStyleClass().add("form-control");
        Label amkaError = createErrorLabel();

        TextField phoneField = new TextField();
        phoneField.setPromptText("10 ψηφία (π.χ. 6974123456)");
        phoneField.getStyleClass().add("form-control");
        Label phoneError = createErrorLabel();

        TextArea notesArea = new TextArea();
        notesArea.setPromptText("π.χ. Προληπτικός έλεγχος — συνοδός: Ελένη Παπαδοπούλου");
        notesArea.setPrefRowCount(3);
        notesArea.setWrapText(true);
        notesArea.getStyleClass().add("form-control");

        // Καθαρισμός σφάλματος μόλις ο χρήστης διορθώσει το πεδίο
        nameField.textProperty().addListener((o, ov, nv) -> { nameField.getStyleClass().remove("error-field"); hideError(nameError); });
        amkaField.textProperty().addListener((o, ov, nv) -> { amkaField.getStyleClass().remove("error-field"); hideError(amkaError); });
        phoneField.textProperty().addListener((o, ov, nv) -> { phoneField.getStyleClass().remove("error-field"); hideError(phoneError); });

        patientCard.getChildren().addAll(
                patientHeader,
                createFieldLabel("Ονοματεπώνυμο Ασθενούς *"), nameField, nameError,
                createFieldLabel("ΑΜΚΑ (11 ψηφία) *"), amkaField, amkaError,
                createFieldLabel("Τηλέφωνο Επικοινωνίας (10 ψηφία) *"), phoneField, phoneError,
                createFieldLabel("Σημειώσεις (προαιρετικό)"), notesArea
        );

        // Διάταξη 2 καρτών δίπλα-δίπλα
        GridPane formGrid = new GridPane();
        formGrid.setHgap(20);
        ColumnConstraints leftCol = new ColumnConstraints();
        leftCol.setPercentWidth(50);
        ColumnConstraints rightCol = new ColumnConstraints();
        rightCol.setPercentWidth(50);
        formGrid.getColumnConstraints().addAll(leftCol, rightCol);
        formGrid.add(visitCard, 0, 0);
        formGrid.add(patientCard, 1, 0);

        // Κάτω κουμπιά
        Button backBtn = new Button("←  Επιστροφή");
        backBtn.getStyleClass().add("secondary-btn");
        backBtn.setOnAction(e -> showSearchScreen());

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        Button confirmBtn = new Button("✓  Επιβεβαίωση Ραντεβού");
        confirmBtn.getStyleClass().add("primary-btn");
        confirmBtn.setOnAction(e -> {
            boolean valid = true;

            Doctor doc = doctorCombo.getValue();
            LocalDate date = datePicker.getValue();
            String name = nameField.getText().trim();
            String amka = amkaField.getText().trim();
            String phone = phoneField.getText().trim();
            String notes = notesArea.getText().trim();

            // 1. Έλεγχος Ημερομηνίας
            if (date == null) {
                showError(dateError, "⚠ Επιλέξτε έγκυρη ημερομηνία (ΗΗ/ΜΜ/ΕΕΕΕ).");
                valid = false;
            } else if (date.isBefore(LocalDate.now())) {
                showError(dateError, "⚠ Δεν μπορείτε να επιλέξετε παρελθοντική ημερομηνία.");
                valid = false;
            }

            // 2. Έλεγχος Ώρας & Διπλοκράτησης
            if (selectedSlot[0] == null) {
                showError(slotError, "⚠ Επιλέξτε μία διαθέσιμη ώρα επίσκεψης.");
                valid = false;
            } else if (store.isSlotBooked(doc, date, selectedSlot[0])) {
                showError(slotError, "⚠ Η ώρα αυτή έχει ήδη κλειστεί. Επιλέξτε άλλη ώρα.");
                valid = false;
            }

            // 3. Έλεγχος Ονοματεπωνύμου
            if (name.length() < 3) {
                markFieldError(nameField, nameError, "⚠ Εισάγετε το ονοματεπώνυμο του ασθενούς.");
                valid = false;
            }

            // 4. Έλεγχος ΑΜΚΑ (ακριβώς 11 ψηφία — inline ακριβώς κάτω από το πεδίο)
            if (!amka.matches("\\d{11}")) {
                String msg = amka.matches("\\d+")
                        ? "⚠ Ο ΑΜΚΑ πρέπει να έχει 11 ψηφία (έχετε εισάγει " + amka.length() + ")."
                        : "⚠ Ο ΑΜΚΑ πρέπει να αποτελείται μόνο από 11 αριθμητικά ψηφία.";
                markFieldError(amkaField, amkaError, msg);
                valid = false;
            }

            // 5. Έλεγχος Τηλεφώνου (10 ψηφία)
            if (!phone.matches("\\d{10}")) {
                markFieldError(phoneField, phoneError, "⚠ Το τηλέφωνο πρέπει να έχει ακριβώς 10 ψηφία.");
                valid = false;
            }

            if (valid) {
                Appointment created = store.createAppointment(doc, date, selectedSlot[0], name, amka, phone, notes);
                showConfirmationScreen(created);
            }
        });

        HBox actionBar = new HBox(16, backBtn, bottomSpacer, confirmBtn);
        actionBar.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(title, subtitle, formGrid, actionBar);
        root.setCenter(wrapInScroll(content));
    }

    // ==================== ΟΘΟΝΗ 3: ΕΠΙΒΕΒΑΙΩΣΗ ΡΑΝΤΕΒΟΥ ====================
    private void showConfirmationScreen(Appointment appt) {
        setActiveNav(null);

        VBox wrapper = new VBox(20);
        wrapper.setAlignment(Pos.TOP_CENTER);
        wrapper.setPadding(new Insets(36, 32, 32, 32));

        VBox card = new VBox(16);
        card.getStyleClass().add("card-box");
        card.setMaxWidth(680);
        card.setPadding(new Insets(28, 32, 28, 32));

        Label successIcon = new Label("✓  Επιτυχής Καταχώρηση Ραντεβού");
        successIcon.getStyleClass().add("success-title");

        Label codeLbl = new Label("Κωδικός Κράτησης: " + appt.getCode());
        codeLbl.getStyleClass().add("booking-code");

        Separator sep = new Separator();

        GridPane details = new GridPane();
        details.setHgap(18);
        details.setVgap(10);
        addDetailRow(details, 0, "Ιατρός:", appt.getDoctor().getName() + " — " + appt.getDoctor().getSpecialty()
                + " (" + appt.getDoctor().getInsuranceLabel() + ")");
        addDetailRow(details, 1, "Ημερομηνία & Ώρα:", appt.getDateFormatted() + " — " + appt.getTime());
        addDetailRow(details, 2, "Ασθενής:", appt.getPatientName() + " (ΑΜΚΑ: " + appt.getAmka() + ")");
        addDetailRow(details, 3, "Τηλέφωνο:", appt.getPhone());
        if (!appt.getNotes().isEmpty()) {
            addDetailRow(details, 4, "Σημειώσεις:", appt.getNotes());
        }

        // Ρεαλιστική ενημέρωση (ΧΩΡΙΣ ψευδή υπόσχεση SMS)
        Label infoBanner = new Label("ℹ  Η κράτησή σας αποθηκεύτηκε και είναι διαθέσιμη ανά πάσα στιγμή στην καρτέλα «Τα Ραντεβού μου».");
        infoBanner.getStyleClass().add("info-banner");
        infoBanner.setWrapText(true);
        infoBanner.setMaxWidth(Double.MAX_VALUE);

        // Σωστή ιεραρχία κουμπιών: κύριο μπλε "Προβολή στα Ραντεβού μου"
        Button viewApptsBtn = new Button("📋  Προβολή στα Ραντεβού μου");
        viewApptsBtn.getStyleClass().add("primary-btn");
        viewApptsBtn.setOnAction(e -> showMyAppointmentsScreen());

        Button newSearchBtn = new Button("🔍  Νέα Αναζήτηση Ιατρού");
        newSearchBtn.getStyleClass().add("secondary-btn");
        newSearchBtn.setOnAction(e -> showSearchScreen());

        HBox buttons = new HBox(14, viewApptsBtn, newSearchBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(buttons, new Insets(8, 0, 0, 0));

        card.getChildren().addAll(successIcon, codeLbl, sep, details, infoBanner, buttons);
        wrapper.getChildren().add(card);
        root.setCenter(wrapInScroll(wrapper));
    }

    private void addDetailRow(GridPane grid, int row, String label, String value) {
        Label k = new Label(label);
        k.getStyleClass().add("detail-key");
        Label v = new Label(value);
        v.getStyleClass().add("detail-value");
        v.setWrapText(true);
        grid.add(k, 0, row);
        grid.add(v, 1, row);
    }

    // ==================== ΟΘΟΝΗ 4: ΤΑ ΡΑΝΤΕΒΟΥ ΜΟΥ ====================
    private void showMyAppointmentsScreen() {
        setActiveNav(navMyApptsBtn);

        VBox content = new VBox(16);
        content.setPadding(new Insets(24, 32, 24, 32));

        Label title = new Label("Τα Ραντεβού μου");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Αναζητήστε, προβάλετε ή ακυρώστε προγραμματισμένα ραντεβού.");
        subtitle.getStyleClass().add("page-subtitle");

        // Μπάρα αναζήτησης (FR5)
        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Αναζήτηση με όνομα ασθενούς, ΑΜΚΑ ή ιατρό...");
        searchField.getStyleClass().add("form-control");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button clearSearchBtn = new Button("Καθαρισμός");
        clearSearchBtn.getStyleClass().add("secondary-btn");
        clearSearchBtn.setOnAction(e -> searchField.clear());

        HBox searchBar = new HBox(12, searchField, clearSearchBtn);
        searchBar.setAlignment(Pos.CENTER_LEFT);

        // Πίνακας Ραντεβού με live φιλτράρισμα
        FilteredList<Appointment> filtered = new FilteredList<>(store.getAppointments(), p -> true);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String query = newVal == null ? "" : newVal.trim().toLowerCase(GR_LOCALE);
            filtered.setPredicate(appt -> {
                if (query.isEmpty()) return true;
                return appt.getPatientName().toLowerCase(GR_LOCALE).contains(query)
                        || appt.getAmka().contains(query)
                        || appt.getDoctor().getName().toLowerCase(GR_LOCALE).contains(query)
                        || appt.getDoctor().getSpecialty().toLowerCase(GR_LOCALE).contains(query);
            });
        });

        TableView<Appointment> table = new TableView<>(filtered);
        table.getStyleClass().add("appointments-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Δεν βρέθηκαν προγραμματισμένα ραντεβού."));
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Appointment, String> dateCol = new TableColumn<>("Ημερομηνία");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDateFormatted()));

        TableColumn<Appointment, String> timeCol = new TableColumn<>("Ώρα");
        timeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTime()));

        TableColumn<Appointment, String> docCol = new TableColumn<>("Ιατρός");
        docCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDoctor().getName()));

        TableColumn<Appointment, String> specCol = new TableColumn<>("Ειδικότητα");
        specCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDoctor().getSpecialty()));

        TableColumn<Appointment, String> patientCol = new TableColumn<>("Ασθενής");
        patientCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPatientName()));

        TableColumn<Appointment, String> amkaCol = new TableColumn<>("ΑΜΚΑ");
        amkaCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAmka()));

        table.getColumns().addAll(dateCol, timeCol, docCol, specCol, patientCol, amkaCol);

        // Κάτω μπάρα ενεργειών: μετρητής + κουμπί ακύρωσης (απενεργοποιημένο χωρίς επιλογή)
        Label countLabel = new Label();
        countLabel.getStyleClass().add("helper-text");
        Runnable updateCount = () -> countLabel.setText("Εμφανίζονται " + filtered.size() + " προγραμματισμένα ραντεβού");
        updateCount.run();
        filtered.addListener((ListChangeListener<Appointment>) c -> updateCount.run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button cancelBtn = new Button("✕  Ακύρωση Επιλεγμένου Ραντεβού");
        cancelBtn.getStyleClass().add("danger-btn");
        cancelBtn.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        cancelBtn.setOnAction(e -> {
            Appointment selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            // Μονοτροπικό Modal επιβεβαίωσης (Αρχή σύμμετρων ενεργειών)
            Alert confirmModal = new Alert(Alert.AlertType.CONFIRMATION);
            confirmModal.setTitle("Επιβεβαίωση Ακύρωσης");
            confirmModal.setHeaderText("⚠  Επιβεβαίωση Ακύρωσης Ραντεβού");
            confirmModal.setContentText(
                    "Είστε βέβαιος ότι θέλετε να ακυρώσετε το ραντεβού με " + selected.getDoctor().getName()
                            + " στις " + selected.getDateFormatted() + ", ώρα " + selected.getTime()
                            + ";\nΗ ενέργεια δεν μπορεί να αναιρεθεί."
            );

            ButtonType keepBtn = new ButtonType("Όχι, Επιστροφή", ButtonBar.ButtonData.CANCEL_CLOSE);
            ButtonType deleteBtn = new ButtonType("Ναι, Ακύρωση Ραντεβού", ButtonBar.ButtonData.OK_DONE);
            confirmModal.getButtonTypes().setAll(keepBtn, deleteBtn);

            Optional<ButtonType> result = confirmModal.showAndWait();
            if (result.isPresent() && result.get() == deleteBtn) {
                store.cancelAppointment(selected);
                Alert doneAlert = new Alert(Alert.AlertType.INFORMATION);
                doneAlert.setTitle("Ολοκλήρωση Ακύρωσης");
                doneAlert.setHeaderText(null);
                doneAlert.setContentText("Το ραντεβού ακυρώθηκε επιτυχώς.");
                doneAlert.showAndWait();
            }
        });

        HBox bottomBar = new HBox(16, countLabel, spacer, cancelBtn);
        bottomBar.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(title, subtitle, searchBar, table, bottomBar);
        root.setCenter(content);
    }

    // ==================== ΒΟΗΘΗΤΙΚΕΣ ΜΕΘΟΔΟΙ ====================
    private ScrollPane wrapInScroll(VBox content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.getStyleClass().add("clean-scroll");
        return sp;
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("field-label");
        return lbl;
    }

    private Label createErrorLabel() {
        Label lbl = new Label();
        lbl.getStyleClass().add("error-label");
        lbl.setWrapText(true);
        lbl.setVisible(false);
        lbl.setManaged(false);
        return lbl;
    }

    private void showError(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private void hideError(Label lbl) {
        lbl.setVisible(false);
        lbl.setManaged(false);
    }

    private void markFieldError(TextField field, Label lbl, String msg) {
        if (!field.getStyleClass().contains("error-field")) {
            field.getStyleClass().add("error-field");
        }
        showError(lbl, msg);
    }

    public static void main(String[] args) {
        launch(args);
    }
}