package com.bikebuddy.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "offering_details")
public class Rider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to the user who is offering the ride
    private String userPhone;
    private String userName;

    // Vehicle details
    private String vehicleType;   // "bike" or "car"
    private String vehicleNumber;

    // Route details
    private String fromAddress;
    private String toAddress;
    private double fromLat;
    private double fromLng;
    private double toLat;
    private double toLng;

    // Ride details
    private int availableSeats;
    private String departureTime;
    private double farePerSeat;   // bus fare equivalent per seat

    private String status;        // "active", "completed", "cancelled", "scheduled"

    @Column(columnDefinition = "LONGTEXT")
    private String documentPhoto; // base64 of Aadhaar or Licence

    private String scheduledAt;   // ISO datetime string for scheduled rides
    private double distanceKm;
    private int    durationMin;
    private String routeSummary;
    private String createdAt;

    public Rider() {
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    public Long getId()                        { return id; }
    public String getUserPhone()               { return userPhone; }
    public void setUserPhone(String v)         { this.userPhone = v; }
    public String getUserName()                { return userName; }
    public void setUserName(String v)          { this.userName = v; }
    public String getVehicleType()             { return vehicleType; }
    public void setVehicleType(String v)       { this.vehicleType = v; }
    public String getVehicleNumber()           { return vehicleNumber; }
    public void setVehicleNumber(String v)     { this.vehicleNumber = v; }
    public String getFromAddress()             { return fromAddress; }
    public void setFromAddress(String v)       { this.fromAddress = v; }
    public String getToAddress()               { return toAddress; }
    public void setToAddress(String v)         { this.toAddress = v; }
    public double getFromLat()                 { return fromLat; }
    public void setFromLat(double v)           { this.fromLat = v; }
    public double getFromLng()                 { return fromLng; }
    public void setFromLng(double v)           { this.fromLng = v; }
    public double getToLat()                   { return toLat; }
    public void setToLat(double v)             { this.toLat = v; }
    public double getToLng()                   { return toLng; }
    public void setToLng(double v)             { this.toLng = v; }
    public int getAvailableSeats()             { return availableSeats; }
    public void setAvailableSeats(int v)       { this.availableSeats = v; }
    public String getDepartureTime()           { return departureTime; }
    public void setDepartureTime(String v)     { this.departureTime = v; }
    public double getFarePerSeat()             { return farePerSeat; }
    public void setFarePerSeat(double v)       { this.farePerSeat = v; }
    public String getStatus()                  { return status; }
    public void setStatus(String v)            { this.status = v; }
    public String getDocumentPhoto()           { return documentPhoto; }
    public void setDocumentPhoto(String v)     { this.documentPhoto = v; }
    public String getScheduledAt()             { return scheduledAt; }
    public void setScheduledAt(String v)       { this.scheduledAt = v; }
    public double getDistanceKm()              { return distanceKm; }
    public void setDistanceKm(double v)        { this.distanceKm = v; }
    public int getDurationMin()                { return durationMin; }
    public void setDurationMin(int v)          { this.durationMin = v; }
    public String getRouteSummary()            { return routeSummary; }
    public void setRouteSummary(String v)      { this.routeSummary = v; }
    public String getCreatedAt()               { return createdAt; }
    public void setCreatedAt(String v)         { this.createdAt = v; }
}
