package com.bikebuddy.controller;

import com.bikebuddy.entity.RideRequest;
import com.bikebuddy.entity.Rider;
import com.bikebuddy.repository.RideRequestRepository;
import com.bikebuddy.repository.RiderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rides")
@CrossOrigin(origins = "http://localhost:5173")
public class RideController {

    private final RideRequestRepository rideRequestRepo;
    private final RiderRepository       riderRepo;

    public RideController(RideRequestRepository rideRequestRepo, RiderRepository riderRepo) {
        this.rideRequestRepo = rideRequestRepo;
        this.riderRepo       = riderRepo;
    }

    // ── GET /api/rides/rider-check/{phone} — check if already registered as rider ──
    @GetMapping("/rider-check/{phone}")
    public ResponseEntity<?> checkRider(@PathVariable String phone) {
        var riders = riderRepo.findByUserPhone(phone);
        if (!riders.isEmpty()) {
            var r = riders.get(0);
            return ResponseEntity.ok(Map.of(
                "registered", true,
                "vehicleType", r.getVehicleType() != null ? r.getVehicleType() : "",
                "vehicleNumber", r.getVehicleNumber() != null ? r.getVehicleNumber() : ""
            ));
        }
        return ResponseEntity.ok(Map.of("registered", false));
    }

    // ── GET /api/rides/history/{phone} — all rides for a user ──
    @GetMapping("/history/{phone}")
    public ResponseEntity<?> getRideHistory(@PathVariable String phone) {
        return ResponseEntity.ok(rideRequestRepo.findByUserPhone(phone));
    }

    // ── GET /api/rides/upcoming/{phone} — pending rides ──
    @GetMapping("/upcoming/{phone}")
    public ResponseEntity<?> getUpcoming(@PathVariable String phone) {
        return ResponseEntity.ok(rideRequestRepo.findByUserPhoneAndStatus(phone, "pending"));
    }

    // ── GET /api/rides/completed/{phone} — completed rides ──
    @GetMapping("/completed/{phone}")
    public ResponseEntity<?> getCompleted(@PathVariable String phone) {
        return ResponseEntity.ok(rideRequestRepo.findByUserPhoneAndStatus(phone, "completed"));
    }

    // ── PATCH /api/rides/{id}/status — update ride status ──
    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, String>> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return rideRequestRepo.findById(id).map(r -> {
            r.setStatus(body.getOrDefault("status", r.getStatus()));
            rideRequestRepo.save(r);
            return ResponseEntity.ok(Map.of("message", "Status updated."));
        }).orElse(ResponseEntity.status(404).body(Map.of("message", "Ride not found.")));
    }

    // ── POST /api/rides/schedule — user schedules a ride for a future date/time ──
    @PostMapping("/schedule")
    public ResponseEntity<?> scheduleRide(@RequestBody Map<String, Object> body) {
        try {
            RideRequest r = new RideRequest();
            r.setUserPhone((String)   body.getOrDefault("userPhone", ""));
            r.setUserName((String)    body.getOrDefault("userName", ""));
            r.setPickupAddress((String) body.getOrDefault("pickupAddress", ""));
            r.setDropAddress((String)   body.getOrDefault("dropAddress", ""));
            r.setPickupLat(toDouble(body.get("pickupLat")));
            r.setPickupLng(toDouble(body.get("pickupLng")));
            r.setDropLat(toDouble(body.get("dropLat")));
            r.setDropLng(toDouble(body.get("dropLng")));
            r.setDistanceKm(toDouble(body.get("distanceKm")));
            r.setRouteSummary((String) body.getOrDefault("routeSummary", ""));
            r.setDurationMin(toInt(body.get("durationMin")));
            r.setScheduledAt((String) body.getOrDefault("scheduledAt", ""));
            r.setStatus("scheduled");
            rideRequestRepo.save(r);
            return ResponseEntity.ok(Map.of("message", "Ride scheduled.", "id", r.getId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    // ── POST /api/rides/request — user books a ride ──
    @PostMapping("/request")
    public ResponseEntity<?> bookRide(@RequestBody Map<String, Object> body) {
        try {
            RideRequest r = new RideRequest();
            r.setUserPhone((String)   body.getOrDefault("userPhone", ""));
            r.setUserName((String)    body.getOrDefault("userName", ""));
            r.setPickupAddress((String) body.getOrDefault("pickupAddress", ""));
            r.setDropAddress((String)   body.getOrDefault("dropAddress", ""));
            r.setPickupLat(toDouble(body.get("pickupLat")));
            r.setPickupLng(toDouble(body.get("pickupLng")));
            r.setDropLat(toDouble(body.get("dropLat")));
            r.setDropLng(toDouble(body.get("dropLng")));
            r.setDistanceKm(toDouble(body.get("distanceKm")));
            r.setRouteSummary((String) body.getOrDefault("routeSummary", ""));
            r.setDurationMin(toInt(body.get("durationMin")));
            r.setStatus("pending");
            rideRequestRepo.save(r);
            return ResponseEntity.ok(Map.of("message", "Ride request saved.", "id", r.getId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    // ── POST /api/rides/offer — rider offers a ride ──
    @PostMapping("/offer")
    public ResponseEntity<?> offerRide(@RequestBody Map<String, Object> body) {
        try {
            Rider r = new Rider();
            r.setUserPhone((String)    body.getOrDefault("userPhone", ""));
            r.setUserName((String)     body.getOrDefault("userName", ""));
            r.setVehicleType((String)  body.getOrDefault("vehicleType", "bike"));
            r.setVehicleNumber((String) body.getOrDefault("vehicleNumber", ""));
            r.setFromAddress((String)  body.getOrDefault("fromAddress", ""));
            r.setToAddress((String)    body.getOrDefault("toAddress", ""));
            r.setFromLat(toDouble(body.get("fromLat")));
            r.setFromLng(toDouble(body.get("fromLng")));
            r.setToLat(toDouble(body.get("toLat")));
            r.setToLng(toDouble(body.get("toLng")));
            r.setAvailableSeats(toInt(body.get("availableSeats")));
            r.setDepartureTime((String) body.getOrDefault("departureTime", ""));
            r.setFarePerSeat(toDouble(body.get("farePerSeat")));
            r.setStatus("active");
            riderRepo.save(r);
            return ResponseEntity.ok(Map.of("message", "Ride offer saved.", "id", r.getId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    private double toDouble(Object v) {
        if (v == null) return 0.0;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try { return Double.parseDouble(v.toString()); } catch (Exception e) { return 0.0; }
    }

    private int toInt(Object v) {
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return 0; }
    }
}
