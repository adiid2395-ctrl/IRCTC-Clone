package com.example.irctc.controller;

import com.example.irctc.dto.*;
import com.example.irctc.model.*;
import com.example.irctc.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {

    @Autowired
    private UserService userService;

    @Autowired
    private TrainService trainService;

    @Autowired
    private BookingService bookingService;

    // ============== AUTH ==============

    @PostMapping("/captcha")
    public ResponseEntity<Map<String, String>> getCaptcha() {
        Map<String, String> response = new HashMap<>();
        response.put("captcha", userService.generateCaptcha());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();

        if (!userService.validateCaptcha(request.getCaptcha())) {
            response.put("success", false);
            response.put("message", "Invalid Captcha!");
            return ResponseEntity.badRequest().body(response);
        }

        User user = userService.login(request);
        if (user != null) {
            response.put("success", true);
            response.put("userId", user.getUserId());
            response.put("name", user.getName());
            response.put("message", "Login successful!");
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "Invalid credentials!");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.register(request);
            response.put("success", true);
            response.put("message", "Registration successful!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/generate-userid")
    public ResponseEntity<Map<String, String>> generateUserId() {
        Map<String, String> response = new HashMap<>();
        response.put("userId", userService.generateUserId());
        return ResponseEntity.ok(response);
    }

    // ============== TRAINS ==============

    @GetMapping("/stations")
    public ResponseEntity<List<String>> getStations() {
        return ResponseEntity.ok(trainService.getAllStations());
    }

    @PostMapping("/trains/search")
    public ResponseEntity<?> searchTrains(@RequestBody TrainSearchRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Train> trains = trainService.searchTrains(request.getFromStation(), request.getToStation());
            response.put("success", true);
            response.put("trains", trains);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/trains")
    public ResponseEntity<List<Train>> getAllTrains() {
        return ResponseEntity.ok(trainService.getAllTrains());
    }

    @GetMapping("/trains/{trainId}/schedule")
    public ResponseEntity<List<Route>> getTrainSchedule(@PathVariable int trainId) {
        return ResponseEntity.ok(trainService.getTrainSchedule(trainId));
    }

    @GetMapping("/trains/{trainId}/availability")
    public ResponseEntity<Map<String, String>> getAvailability(
            @PathVariable int trainId,
            @RequestParam String classType,
            @RequestParam String journeyDate) {
        Map<String, String> response = new HashMap<>();
        String status = bookingService.getAvailabilityStatus(trainId, classType, journeyDate);
        response.put("status", status);
        response.put("probability", bookingService.getConfirmationProbability(status));
        return ResponseEntity.ok(response);
    }

    // ============== BOOKING ==============

    @PostMapping("/booking")
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request, 
                                           @RequestHeader("X-User-Id") String userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Booking booking = bookingService.createBooking(request, userId);
            response.put("success", true);
            response.put("pnr", booking.getPnr());
            response.put("totalAmount", booking.getTotalAmount());
            response.put("message", "Booking successful!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/booking/{pnr}")
    public ResponseEntity<?> getBooking(@PathVariable String pnr) {
        Map<String, Object> response = new HashMap<>();
        Booking booking = bookingService.getBookingByPnr(pnr);
        if (booking != null) {
            List<Passenger> passengers = bookingService.getPassengersByPnr(pnr);
            response.put("success", true);
            response.put("booking", booking);
            response.put("passengers", passengers);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "PNR not found!");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user/bookings")
    public ResponseEntity<?> getUserBookings(@RequestHeader("X-User-Id") String userId) {
        Map<String, Object> response = new HashMap<>();
        List<Booking> bookings = bookingService.getUserBookings(userId);
        User user = userService.getUserById(userId);
        response.put("success", true);
        response.put("bookings", bookings);
        response.put("user", user);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/booking/{pnr}")
    public ResponseEntity<?> cancelBooking(@PathVariable String pnr,
                                          @RequestHeader("X-User-Id") String userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            bookingService.cancelTicket(pnr, userId);
            response.put("success", true);
            response.put("message", "Ticket cancelled successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/user/profile")
    public ResponseEntity<?> getProfile(@RequestHeader("X-User-Id") String userId) {
        Map<String, Object> response = new HashMap<>();
        User user = userService.getUserById(userId);
        if (user != null) {
            response.put("success", true);
            response.put("user", user);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "User not found!");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Global exception handler for debugging
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", ex.getMessage());
        response.put("errorType", ex.getClass().getSimpleName());
        ex.printStackTrace();
        return ResponseEntity.badRequest().body(response);
    }
}