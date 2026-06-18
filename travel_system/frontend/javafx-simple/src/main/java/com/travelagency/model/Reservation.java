package com.travelagency.model;

public class Reservation {
    public int tripId;
    public String customerName;
    public String phone;
    public int tickets;

    public Reservation(int tripId, String customerName, String phone, int tickets) {
        this.tripId = tripId;
        this.customerName = customerName;
        this.phone = phone;
        this.tickets = tickets;
    }

    public int getTripId()          { return tripId; }
    public String getCustomerName() { return customerName; }
    public String getPhone()        { return phone; }
    public int getTickets()         { return tickets; }
}
