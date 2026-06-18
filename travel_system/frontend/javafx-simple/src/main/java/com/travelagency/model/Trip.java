package com.travelagency.model;

public class Trip {
    public int id;
    public String attraction;
    public String company;
    public String departure;
    public int price;
    public int seats;

    public Trip(int id, String attraction, String company, String departure, int price, int seats) {
        this.id = id;
        this.attraction = attraction;
        this.company = company;
        this.departure = departure;
        this.price = price;
        this.seats = seats;
    }

    public int getId()           { return id; }
    public String getAttraction(){ return attraction; }
    public String getCompany()   { return company; }
    public String getDeparture() { return departure; }
    public int getPrice()        { return price; }
    public int getSeats()        { return seats; }
}
