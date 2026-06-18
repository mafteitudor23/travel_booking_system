package com.travelagency.data;

import com.travelagency.model.Reservation;
import com.travelagency.model.Trip;

import java.util.ArrayList;
import java.util.List;

public class Repository {

    public static List<Trip> trips = new ArrayList<>();
    public static List<Reservation> reservations = new ArrayList<>();

    static {
        trips.add(new Trip(1, "Peles Castle",     "SunTours",  "08:00", 120, 5));
        trips.add(new Trip(2, "Peles Castle",     "AlphaTrip", "10:30", 100, 0));
        trips.add(new Trip(3, "Bran Castle",      "SunTours",  "09:00",  90, 12));
        trips.add(new Trip(4, "Bran Castle",      "RoVoyage",  "13:00",  95, 3));
        trips.add(new Trip(5, "Sinaia Monastery", "AlphaTrip", "11:00",  75, 8));
        trips.add(new Trip(6, "Sinaia Monastery", "RoVoyage",  "14:30",  80, 0));
        trips.add(new Trip(7, "Transfagarasan",   "SunTours",  "07:00", 150, 20));
        trips.add(new Trip(8, "Transfagarasan",   "AlphaTrip", "08:30", 145, 2));
    }
}
