package com.travelagency.ui;

import com.travelagency.model.Reservation;
import com.travelagency.model.Trip;
import com.travelagency.service.TripService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainWindow {

    private TripService service = new TripService();
    private Trip selectedTrip = null;

    private TableView<Trip> allTripsTable = new TableView<>();
    private TableView<Trip> searchTable   = new TableView<>();
    private TableView<Reservation> reservationsTable = new TableView<>();

    private Label feedbackLabel = new Label();
    private Label selectedLabel = new Label("No trip selected.");

    // Remember the last search so we can re-run it when the server notifies us.
    private boolean hasSearched = false;
    private String lastAttraction = "";
    private String lastFrom = "00:00";
    private String lastTo = "23:59";

    public void start(Stage stage) {
        stage.setTitle("Travel Agency");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        root.getChildren().add(buildAllTripsSection());
        root.getChildren().add(buildSearchSection());
        root.getChildren().add(buildReservationSection());
        root.getChildren().add(buildReservationsSection());
        root.getChildren().add(buildLogoutSection());

        // Listen for server pushes. When trips change, refresh on the JavaFX thread.
        service.setOnTripsUpdated(() -> Platform.runLater(this::refreshFromServer));

        stage.setScene(new Scene(new ScrollPane(root), 850, 750));
        stage.show();
    }

    /**
     * Reload tables from the server. Called when the server pushes a notification
     * (e.g. someone else booked tickets) so all open windows stay in sync.
     */
    private void refreshFromServer() {
        try {
            allTripsTable.setItems(FXCollections.observableArrayList(service.getAllTrips()));
            reservationsTable.setItems(FXCollections.observableArrayList(service.getReservations()));

            if (hasSearched) {
                List<Trip> results = service.searchTrips(lastAttraction, lastFrom, lastTo);
                searchTable.setItems(FXCollections.observableArrayList(results));
            }
        } catch (RuntimeException ex) {
            // Server is gone - just keep showing what we have.
        }
    }

    // ── 1. ALL TRIPS ────────────────────────────────────────────────

    private VBox buildAllTripsSection() {
        Label title = new Label("All Trips");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        setupTripTable(allTripsTable);
        allTripsTable.setPrefHeight(180);

        try {
            allTripsTable.setItems(FXCollections.observableArrayList(service.getAllTrips()));
            reservationsTable.setItems(FXCollections.observableArrayList(service.getReservations()));

        } catch (RuntimeException e) {
            showAlert("Server Error", e.getMessage());
        }

        allTripsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedTrip = newVal;
            if (newVal != null) {
                selectedLabel.setText("Selected: " + newVal.attraction + " - " + newVal.company
                        + " at " + newVal.departure + " (" + newVal.seats + " seats left)");
            }
        });

        colorSoldOutRows(allTripsTable);
        return new VBox(5, title, allTripsTable);
    }

    // ── 2. SEARCH ───────────────────────────────────────────────────

    private VBox buildSearchSection() {
        Label title = new Label("Search Trips");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        TextField attractionField = new TextField();
        attractionField.setPromptText("Attraction name");

        TextField fromField = new TextField("00:00");
        fromField.setPrefWidth(65);

        TextField toField = new TextField("23:59");
        toField.setPrefWidth(65);

        Button searchBtn = new Button("Search");
        Button clearBtn  = new Button("Clear");

        searchBtn.setOnAction(e -> {
            try {
                lastAttraction = attractionField.getText();
                lastFrom = fromField.getText();
                lastTo = toField.getText();
                hasSearched = true;

                List<Trip> results = service.searchTrips(lastAttraction, lastFrom, lastTo);
                searchTable.setItems(FXCollections.observableArrayList(results));
            } catch (RuntimeException ex) {
                showAlert("Server Error", ex.getMessage());
            }
        });

        clearBtn.setOnAction(e -> {
            attractionField.clear();
            fromField.setText("00:00");
            toField.setText("23:59");
            searchTable.getItems().clear();
            hasSearched = false;
        });

        HBox controls = new HBox(8,
                new Label("Attraction:"), attractionField,
                new Label("From:"), fromField,
                new Label("To:"), toField,
                searchBtn, clearBtn);

        setupTripTable(searchTable);
        searchTable.setPrefHeight(160);
        colorSoldOutRows(searchTable);

        return new VBox(5, title, controls, searchTable);
    }

    // ── 3. RESERVATION ──────────────────────────────────────────────

    private VBox buildReservationSection() {
        Label title = new Label("Make a Reservation");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        TextField nameField    = new TextField();
        nameField.setPromptText("Customer name");

        TextField phoneField   = new TextField();
        phoneField.setPromptText("Phone number");

        TextField ticketsField = new TextField("1");
        ticketsField.setPrefWidth(50);

        Button bookBtn  = new Button("Book");
        Button resetBtn = new Button("Reset");

        bookBtn.setOnAction(e -> {
            feedbackLabel.setText("");
            if (selectedTrip == null) {
                feedbackLabel.setStyle("-fx-text-fill: red;");
                feedbackLabel.setText("Please click a trip in the All Trips table first.");
                return;
            }
            try {
                int tickets = Integer.parseInt(ticketsField.getText().trim());

                // bookTickets now returns null on success or an error message
                String error = service.bookTickets(
                        selectedTrip,
                        nameField.getText().trim(),
                        phoneField.getText().trim(),
                        tickets);

                if (error != null) {
                    feedbackLabel.setStyle("-fx-text-fill: red;");
                    feedbackLabel.setText(error);
                } else {
                    feedbackLabel.setStyle("-fx-text-fill: green;");
                    feedbackLabel.setText("Booked " + tickets + " ticket(s)!");

                    nameField.clear();
                    phoneField.clear();
                    ticketsField.setText("1");
                    selectedLabel.setText("No trip selected.");
                    selectedTrip = null;

                    refreshFromServer();
                }

            } catch (NumberFormatException ex) {
                feedbackLabel.setStyle("-fx-text-fill: red;");
                feedbackLabel.setText("Tickets must be a number.");
            } catch (RuntimeException ex) {
                feedbackLabel.setStyle("-fx-text-fill: red;");
                feedbackLabel.setText(ex.getMessage());
            }
        });

        resetBtn.setOnAction(e -> {
            nameField.clear();
            phoneField.clear();
            ticketsField.setText("1");
            feedbackLabel.setText("");
        });

        HBox controls = new HBox(8,
                new Label("Name:"), nameField,
                new Label("Phone:"), phoneField,
                new Label("Tickets:"), ticketsField,
                bookBtn, resetBtn);

        return new VBox(5, title, selectedLabel, controls, feedbackLabel);
    }

    // ── 4. RESERVATIONS LIST ─────────────────────────────────────────

    private VBox buildReservationsSection() {
        Label title = new Label("Reservations Made");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        TableColumn<Reservation, Integer> tripIdCol = new TableColumn<>("Trip ID");
        tripIdCol.setCellValueFactory(new PropertyValueFactory<>("tripId"));
        tripIdCol.setPrefWidth(70);

        TableColumn<Reservation, String> nameCol = new TableColumn<>("Customer");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        nameCol.setPrefWidth(180);

        TableColumn<Reservation, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(130);

        TableColumn<Reservation, Integer> ticketsCol = new TableColumn<>("Tickets");
        ticketsCol.setCellValueFactory(new PropertyValueFactory<>("tickets"));
        ticketsCol.setPrefWidth(70);

        reservationsTable.getColumns().addAll(tripIdCol, nameCol, phoneCol, ticketsCol);
        reservationsTable.setPrefHeight(150);

        return new VBox(5, title, reservationsTable);
    }

    // ── HELPERS ──────────────────────────────────────────────────────

    private void setupTripTable(TableView<Trip> table) {
        TableColumn<Trip, String> attractionCol = new TableColumn<>("Attraction");
        attractionCol.setCellValueFactory(new PropertyValueFactory<>("attraction"));
        attractionCol.setPrefWidth(170);

        TableColumn<Trip, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(new PropertyValueFactory<>("company"));
        companyCol.setPrefWidth(110);

        TableColumn<Trip, String> departureCol = new TableColumn<>("Departure");
        departureCol.setCellValueFactory(new PropertyValueFactory<>("departure"));
        departureCol.setPrefWidth(80);

        TableColumn<Trip, Integer> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setPrefWidth(70);

        TableColumn<Trip, Integer> seatsCol = new TableColumn<>("Seats");
        seatsCol.setCellValueFactory(new PropertyValueFactory<>("seats"));
        seatsCol.setPrefWidth(60);

        table.getColumns().addAll(attractionCol, companyCol, departureCol, priceCol, seatsCol);
    }

    private HBox buildLogoutSection() {
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        logoutBtn.setOnAction(e -> feedbackLabel.getScene().getWindow().hide());
        HBox box = new HBox(logoutBtn);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-alignment: center-right;");
        return box;
    }

    private void colorSoldOutRows(TableView<Trip> table) {
        table.setRowFactory(tv -> new TableRow<Trip>() {
            @Override
            protected void updateItem(Trip trip, boolean empty) {
                super.updateItem(trip, empty);
                if (!empty && trip != null && trip.seats == 0) {
                    setStyle("-fx-background-color: #ffcccc;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
