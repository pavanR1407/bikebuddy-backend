package com.bikebuddy.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "app_users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, updatable = false)
    private String userId; // BB-XXXXXXXX format (legacy / shared)

    @Column(unique = true, nullable = true)
    private String bookingUserId; // BB-BOOK-XXXXXXXX — generated on first booking section entry

    @Column(unique = true, nullable = true)
    private String riderUserId;   // BB-RIDE-XXXXXXXX — generated on first offering section entry

    @Column(nullable = false, length = 10)
    private String phone;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "LONGTEXT")
    private String profilePhoto;

    private String preferredVehicle; // "bike", "car", "both"

    private boolean verified;

    public User() {
        this.userId = "BB-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    public User(String name, String phone, String email) {
        this();
        this.name  = name;
        this.phone = phone;
        this.email = email;
    }

    public Long getId()                          { return id; }
    public String getUserId()                    { return userId; }
    public String getBookingUserId()             { return bookingUserId; }
    public void setBookingUserId(String v)       { this.bookingUserId = v; }
    public String getRiderUserId()               { return riderUserId; }
    public void setRiderUserId(String v)         { this.riderUserId = v; }
    public String getName()                      { return name; }
    public void setName(String v)                { this.name = v; }
    public String getPhone()                     { return phone; }
    public void setPhone(String v)               { this.phone = v; }
    public String getEmail()                     { return email; }
    public void setEmail(String v)               { this.email = v; }
    public String getProfilePhoto()              { return profilePhoto; }
    public void setProfilePhoto(String v)        { this.profilePhoto = v; }
    public String getPreferredVehicle()          { return preferredVehicle; }
    public void setPreferredVehicle(String v)    { this.preferredVehicle = v; }
    public boolean isVerified()                  { return verified; }
    public void setVerified(boolean v)           { this.verified = v; }
}
