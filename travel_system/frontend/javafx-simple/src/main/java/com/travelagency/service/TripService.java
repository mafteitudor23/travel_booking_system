package com.travelagency.service;

import com.travelagency.model.Reservation;
import com.travelagency.model.Trip;
import com.travelagency.network.ServerConnection;

import java.util.ArrayList;
import java.util.List;

public class TripService {

    private final ServerConnection connection = new ServerConnection();

    public void setOnTripsUpdated(Runnable listener) {
        connection.setNotificationListener(listener);
    }

    public List<Trip> getAllTrips() {
        String response = connection.sendRequest("{\"action\":\"GET_TRIPS\"}");
        checkError(response);
        return parseTrips(response);
    }

    public List<Trip> searchTrips(String attraction, String from, String to) {
        String request = "{\"action\":\"SEARCH_TRIPS\","
                + "\"attraction\":\"" + escape(attraction) + "\","
                + "\"from_time\":\"" + from + "\","
                + "\"to_time\":\"" + to + "\"}";
        String response = connection.sendRequest(request);
        checkError(response);
        return parseTrips(response);
    }

    public String bookTickets(Trip trip, String customerName, String phone, int tickets) {
        if (customerName.isEmpty()) return "Enter customer name.";
        if (phone.isEmpty()) return "Enter phone number.";
        if (tickets < 1) return "Tickets must be at least 1.";

        String request = "{\"action\":\"BOOK_TICKETS\","
                + "\"trip_id\":" + trip.id + ","
                + "\"customer_name\":\"" + escape(customerName) + "\","
                + "\"phone\":\"" + escape(phone) + "\","
                + "\"tickets\":" + tickets + "}";

        String response = connection.sendRequest(request);

        if (response.contains("\"status\":\"ERROR\"")) {
            return extractField(response, "message");
        }

        return null;
    }

    public List<Reservation> getReservations() {
        String response = connection.sendRequest("{\"action\":\"GET_RESERVATIONS\"}");
        checkError(response);
        return parseReservations(response);
    }

    private List<Trip> parseTrips(String json) {
        List<Trip> trips = new ArrayList<>();

        if (json == null || !json.contains("trips")) return trips;

        int start = json.indexOf('[');
        int end = json.lastIndexOf(']');
        if (start == -1 || end == -1) return trips;

        String array = json.substring(start + 1, end);
        if (array.trim().isEmpty()) return trips;

        for (String obj : splitObjects(array)) {
            try {
                int id = Integer.parseInt(extractField(obj, "id"));
                String attraction = extractField(obj, "attraction");
                String company = extractField(obj, "company");
                String departure = extractField(obj, "departure");
                int price = (int) Double.parseDouble(extractField(obj, "price"));
                int seats = Integer.parseInt(extractField(obj, "seats"));

                trips.add(new Trip(id, attraction, company, departure, price, seats));
            } catch (Exception ignored) {}
        }

        return trips;
    }

    private List<Reservation> parseReservations(String json) {
        List<Reservation> reservations = new ArrayList<>();

        if (json == null || !json.contains("reservations")) return reservations;

        int start = json.indexOf('[');
        int end = json.lastIndexOf(']');
        if (start == -1 || end == -1) return reservations;

        String array = json.substring(start + 1, end);
        if (array.trim().isEmpty()) return reservations;

        for (String obj : splitObjects(array)) {
            try {
                int tripId = Integer.parseInt(extractField(obj, "trip_id"));
                String name = extractField(obj, "customerName");
                String phone = extractField(obj, "phone");
                int tickets = Integer.parseInt(extractField(obj, "tickets"));

                reservations.add(new Reservation(tripId, name, phone, tickets));
            } catch (Exception ignored) {}
        }

        return reservations;
    }

    private List<String> splitObjects(String arrayBody) {
        List<String> objects = new ArrayList<>();
        int depth = 0, start = -1;

        for (int i = 0; i < arrayBody.length(); i++) {
            char c = arrayBody.charAt(i);

            if (c == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    objects.add(arrayBody.substring(start, i + 1));
                    start = -1;
                }
            }
        }

        return objects;
    }

    private String extractField(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int keyIdx = json.indexOf(searchKey);
        if (keyIdx == -1) return "";

        int valueStart = keyIdx + searchKey.length();

        if (json.charAt(valueStart) == '"') {
            int end = json.indexOf('"', valueStart + 1);
            return json.substring(valueStart + 1, end);
        } else {
            int end = valueStart;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') {
                end++;
            }
            return json.substring(valueStart, end).trim();
        }
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void checkError(String response) {
        if (response.contains("\"status\":\"ERROR\"")) {
            throw new RuntimeException(extractField(response, "message"));
        }
    }
}