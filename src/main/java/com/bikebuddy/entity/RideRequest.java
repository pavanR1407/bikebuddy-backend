package com.bikebuddy.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "booking_details")
public class RideRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to the user who is booking the ride
    private String userPhone;
    private String userName;

    // Pickup and drop
    private String pickupAddress;
    private String dropAddress;
    private double pickupLat;
    private double pickupLng;
    private double dropLat;
    private double dropLng;

    // Route info
    private double distanceKm;
    private String routeSummary;
    private int durationMin;

    private String status; // "pending", "matched", "completed", "cancelled", "scheduled"

    private String createdAt;  // ISO date string
    private String scheduledAt; // ISO datetime string for scheduled rides

    public RideRequest() {
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    public Long getId()                        { return id; }
    public String getUserPhone()               { return userPhone; }
    public void setUserPhone(String v)         { this.userPhone = v; }
    public String getUserName()                { return userName; }
    public void setUserName(String v)          { this.userName = v; }
    public String getPickupAddress()           { return pickupAddress; }
    public void setPickupAddress(String v)     { this.pickupAddress = v; }
    public String getDropAddress()             { return dropAddress; }
    public void setDropAddress(String v)       { this.dropAddress = v; }
    public double getPickupLat()               { return pickupLat; }
    public void setPickupLat(double v)         { this.pickupLat = v; }
    public double getPickupLng()               { return pickupLng; }
    public void setPickupLng(double v)         { this.pickupLng = v; }
    public double getDropLat()                 { return dropLat; }
    public void setDropLat(double v)           { this.dropLat = v; }
    public double getDropLng()                 { return dropLng; }
    public void setDropLng(double v)           { this.dropLng = v; }
    public double getDistanceKm()              { return distanceKm; }
    public void setDistanceKm(double v)        { this.distanceKm = v; }
    public String getRouteSummary()            { return routeSummary; }
    public void setRouteSummary(String v)      { this.routeSummary = v; }
    public int getDurationMin()                { return durationMin; }
    public void setDurationMin(int v)          { this.durationMin = v; }
    public String getStatus()                  { return status; }
    public void setStatus(String v)            { this.status = v; }
    public String getCreatedAt()               { return createdAt; }
    public void setCreatedAt(String v)         { this.createdAt = v; }
    public String getScheduledAt()             { return scheduledAt; }
    public void setScheduledAt(String v)       { this.scheduledAt = v; }
}
