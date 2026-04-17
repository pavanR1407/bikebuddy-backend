package com.bikebuddy.controller;

import com.bikebuddy.entity.Rider;
import com.bikebuddy.repository.RiderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/riders")
@CrossOrigin(origins = "http://localhost:5173")
public class RiderController {

    private final RiderRepository riderRepository;

    public RiderController(RiderRepository riderRepository) {
        this.riderRepository = riderRepository;
    }

    // GET /api/riders/match — find riders near biker's route
    @GetMapping("/match")
    public ResponseEntity<?> matchRiders(
            @RequestParam double fromLat, @RequestParam double fromLng,
            @RequestParam double toLat,   @RequestParam double toLng,
            @RequestParam(defaultValue = "5") double radius) {

        List<Rider> activeRiders = riderRepository.findByStatus("active");

        List<Map<String, Object>> matched = activeRiders.stream()
            .filter(r -> {
                double fromDist = haversine(fromLat, fromLng, r.getFromLat(), r.getFromLng());
                double toDist   = haversine(toLat,   toLng,   r.getToLat(),   r.getToLng());
                return fromDist <= radius && toDist <= radius;
            })
            .map(r -> {
                Map<String, Object> m = new java.util.HashMap<>();
                m.put("id",             r.getId());
                m.put("name",           r.getUserName()     != null ? r.getUserName()     : "");
                m.put("phone",          r.getUserPhone()    != null ? r.getUserPhone()    : "");
                m.put("vehicle",        r.getVehicleType()  != null ? r.getVehicleType()  : "");
                m.put("vehicleNumber",  r.getVehicleNumber()!= null ? r.getVehicleNumber(): "");
                m.put("fromAddress",    r.getFromAddress()  != null ? r.getFromAddress()  : "");
                m.put("toAddress",      r.getToAddress()    != null ? r.getToAddress()    : "");
                m.put("availableSeats", r.getAvailableSeats());
                m.put("farePerSeat",    r.getFarePerSeat());
                m.put("departureTime",  r.getDepartureTime()!= null ? r.getDepartureTime(): "");
                m.put("distanceKm",     String.format("%.2f", haversine(fromLat, fromLng, toLat, toLng)));
                return m;
            })
            .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(matched);
    }

    // Haversine formula — distance in km
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon/2) * Math.sin(dLon/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    // GET /api/riders/check/{phone} — check if already registered as a rider
    @GetMapping("/check/{phone}")
    public ResponseEntity<?> checkRider(@PathVariable String phone) {
        List<Rider> riders = riderRepository.findByUserPhone(phone);
        if (!riders.isEmpty()) {
            Rider r = riders.get(0);
            Map<String, Object> res = new HashMap<>();
            res.put("registered",    true);
            res.put("vehicleType",   r.getVehicleType()   != null ? r.getVehicleType()   : "");
            res.put("vehicleNumber", r.getVehicleNumber() != null ? r.getVehicleNumber() : "");
            res.put("status",        r.getStatus()        != null ? r.getStatus()        : "");
            return ResponseEntity.ok(res);
        }
        return ResponseEntity.ok(Map.of("registered", false));
    }

    // POST /api/riders/register — register as a rider (first time)
    @PostMapping("/register")
    public ResponseEntity<?> registerRider(@RequestBody Map<String, Object> body) {
        try {
            Rider r = new Rider();
            r.setUserPhone((String)    body.getOrDefault("userPhone",    ""));
            r.setUserName((String)     body.getOrDefault("userName",     ""));
            r.setVehicleType((String)  body.getOrDefault("vehicleType",  "bike"));
            r.setVehicleNumber((String) body.getOrDefault("vehicleNumber", ""));
            r.setDocumentPhoto((String) body.getOrDefault("documentPhoto", ""));
            r.setStatus("active");
            riderRepository.save(r);
            return ResponseEntity.ok(Map.of("message", "Rider registered successfully.", "id", r.getId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    // GET /api/riders/history/{phone} — get all offered rides for a rider
    @GetMapping("/history/{phone}")
    public ResponseEntity<?> getRiderHistory(@PathVariable String phone) {
        return ResponseEntity.ok(riderRepository.findByUserPhone(phone));
    }

    // POST /api/riders/schedule — schedule a ride offer for a future date/time
    @PostMapping("/schedule")
    public ResponseEntity<?> scheduleRide(@RequestBody Map<String, Object> body) {
        try {
            Rider r = new Rider();
            r.setUserPhone((String)    body.getOrDefault("riderPhone",   ""));
            r.setUserName((String)     body.getOrDefault("riderName",    ""));
            r.setFromAddress((String)  body.getOrDefault("fromAddress",  ""));
            r.setToAddress((String)    body.getOrDefault("toAddress",    ""));
            r.setFromLat(toDouble(body.get("fromLat")));
            r.setFromLng(toDouble(body.get("fromLng")));
            r.setToLat(toDouble(body.get("toLat")));
            r.setToLng(toDouble(body.get("toLng")));
            r.setDistanceKm(toDouble(body.get("distanceKm")));
            r.setDurationMin(toInt(body.get("durationMin")));
            r.setRouteSummary((String) body.getOrDefault("routeSummary", ""));
            r.setAvailableSeats(toInt(body.get("availableSeats")));
            r.setFarePerSeat(toDouble(body.get("farePerSeat")));
            r.setScheduledAt((String)  body.getOrDefault("scheduledAt",  ""));
            r.setStatus("scheduled");
            riderRepository.save(r);
            return ResponseEntity.ok(Map.of("message", "Ride scheduled.", "id", r.getId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    // POST /api/riders/post — post a new ride offer
    @PostMapping("/post")
    public ResponseEntity<?> postRide(@RequestBody Map<String, Object> body) {
        try {
            Rider r = new Rider();
            r.setUserPhone((String)    body.getOrDefault("userPhone",    ""));
            r.setUserName((String)     body.getOrDefault("userName",     ""));
            r.setVehicleType((String)  body.getOrDefault("vehicleType",  "bike"));
            r.setVehicleNumber((String) body.getOrDefault("vehicleNumber", ""));
            r.setFromAddress((String)  body.getOrDefault("fromAddress",  ""));
            r.setToAddress((String)    body.getOrDefault("toAddress",    ""));
            r.setFromLat(toDouble(body.get("fromLat")));
            r.setFromLng(toDouble(body.get("fromLng")));
            r.setToLat(toDouble(body.get("toLat")));
            r.setToLng(toDouble(body.get("toLng")));
            r.setAvailableSeats(toInt(body.get("availableSeats")));
            r.setDepartureTime((String) body.getOrDefault("departureTime", ""));
            r.setFarePerSeat(toDouble(body.get("farePerSeat")));
            r.setStatus("active");
            riderRepository.save(r);
            return ResponseEntity.ok(Map.of("message", "Ride offer saved.", "id", r.getId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    // PATCH /api/riders/{phone}/vehicle — update vehicle type and number
    @PatchMapping("/{phone}/vehicle")
    public ResponseEntity<?> updateVehicle(@PathVariable String phone, @RequestBody Map<String, String> body) {
        List<Rider> riders = riderRepository.findByUserPhone(phone);
        if (riders.isEmpty()) return ResponseEntity.status(404).body(Map.of("message", "Rider not found."));
        Rider r = riders.get(0);
        if (body.containsKey("vehicleType"))   r.setVehicleType(body.get("vehicleType"));
        if (body.containsKey("vehicleNumber")) r.setVehicleNumber(body.get("vehicleNumber"));
        riderRepository.save(r);
        return ResponseEntity.ok(Map.of("message", "Vehicle details updated."));
    }

    // PATCH /api/riders/{id}/status — update ride status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return riderRepository.findById(id).map(r -> {
            r.setStatus(body.getOrDefault("status", r.getStatus()));
            riderRepository.save(r);
            return ResponseEntity.ok(Map.of("message", "Status updated."));
        }).orElse(ResponseEntity.status(404).body(Map.of("message", "Rider not found.")));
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
