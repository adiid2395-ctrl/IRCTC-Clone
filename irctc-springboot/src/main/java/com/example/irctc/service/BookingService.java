package com.example.irctc.service;

import com.example.irctc.dto.BookingRequest;
import com.example.irctc.dto.PassengerRequest;
import com.example.irctc.model.*;
import com.example.irctc.repository.BookingRepository;
import com.example.irctc.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TrainRepository trainRepository;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    public String getAvailabilityStatus(int trainId, String classType, String journeyDate) {
        Train train = trainRepository.findById(trainId);
        String type = classType.contains("AC") ? "AC" : classType.contains("Sleeper") ? "Sleeper" : "General";

        int coaches = 0, seatsPerCoach = 0;
        if (type.equals("AC")) { coaches = train.getAcCoaches(); seatsPerCoach = train.getAcSeatsPerCoach(); }
        else if (type.equals("Sleeper")) { coaches = train.getSleeperCoaches(); seatsPerCoach = train.getSleeperSeatsPerCoach(); }
        else { coaches = train.getGeneralCoaches(); seatsPerCoach = train.getGeneralSeatsPerCoach(); }

        int totalConfirmed = coaches * seatsPerCoach;
        int racLimit = 10, wlLimit = 20;

        int filled = bookingRepository.countBookedSeats(trainId, type, journeyDate);

        if (filled < totalConfirmed) return "AVAILABLE-" + (totalConfirmed - filled);
        else if (filled < totalConfirmed + racLimit) return "RAC-" + (filled - totalConfirmed + 1);
        else if (filled < totalConfirmed + racLimit + wlLimit) return "WL-" + (filled - totalConfirmed - racLimit + 1);
        else return "REGRET";
    }

    public String getConfirmationProbability(String status) {
        if (status.startsWith("AVAILABLE")) return "Confirmed";
        if (status.startsWith("RAC")) return "100% (Berth Assured)";
        if (status.equals("REGRET")) return "0%";
        try {
            int wlNum = Integer.parseInt(status.split("-")[1]);
            if (wlNum <= 5) return "85% (High)";
            if (wlNum <= 10) return "65% (Medium)";
            if (wlNum <= 15) return "45% (Low)";
            return "30% (Very Low)";
        } catch (Exception e) { return ""; }
    }

    @Transactional
    public Booking createBooking(BookingRequest request, String userId) {
        String status = getAvailabilityStatus(request.getTrainId(), request.getClassType(), request.getJourneyDate());
        if (status.equals("REGRET")) {
            throw new RuntimeException("Train is Full (Regret)!");
        }

        if (request.getPassengers() == null || request.getPassengers().isEmpty() || request.getPassengers().size() > 6) {
            throw new RuntimeException("Invalid passenger count (1-6)");
        }

        String pnr = "PNR" + (100000 + new Random().nextInt(900000));
        String classType = request.getClassType().contains("AC") ? "AC" : 
            request.getClassType().contains("Sleeper") ? "Sleeper" : "General";

        Train train = trainRepository.findById(request.getTrainId());
        Route fromRoute = trainRepository.findRouteByTrainAndStation(request.getTrainId(), request.getFromStation());
        Route toRoute = trainRepository.findRouteByTrainAndStation(request.getTrainId(), request.getToStation());

        int travelDist = toRoute.getDistanceFromStart() - fromRoute.getDistanceFromStart();

        // Calculate arrival time
        String[] parts = train.getDepartureTime().split(":");
        int depH = Integer.parseInt(parts[0]);
        int depM = Integer.parseInt(parts[1]);
        int travelMinutes = (int) ((travelDist / 60.0) * 60);

        LocalDateTime depDateTime = LocalDateTime.now().withHour(depH).withMinute(depM).withSecond(0);
        LocalDateTime arrDateTime = depDateTime.plusMinutes(travelMinutes);
        String arrivalTime = String.format("%02d:%02d", arrDateTime.getHour(), arrDateTime.getMinute());

        double totalFare = 0;
        List<Passenger> passengers = new ArrayList<>();
        List<String> seatNumbers = allocateSeats(request.getTrainId(), classType, request.getJourneyDate(), request.getPassengers().size());

        for (int i = 0; i < request.getPassengers().size(); i++) {
            PassengerRequest pr = request.getPassengers().get(i);
            double fare = calculateFare(train, classType, request.getQuota(), travelDist, pr);
            totalFare += fare;

            Passenger p = new Passenger();
            p.setPnr(pnr);
            p.setName(pr.getName());
            p.setAge(pr.getAge());
            p.setGender(pr.getGender());
            p.setContact(pr.getContact());
            p.setSeatStatus(seatNumbers.get(i));
            p.setSeatNumber(seatNumbers.get(i).replaceAll(".* / ", ""));
            p.setDisabled(pr.isDisabled());
            passengers.add(p);
        }

        // Add meal charges
        if (request.getMealOption() != null && request.getMealOption().contains("Rs")) {
            int start = request.getMealOption().indexOf("Rs ") + 3;
            int end = request.getMealOption().indexOf(" ", start);
            if (end == -1) end = request.getMealOption().length();
            double mealPrice = Double.parseDouble(request.getMealOption().substring(start, end).trim());
            totalFare += mealPrice * request.getPassengers().size();
        }

        // Add insurance
        if (request.isInsuranceOpted()) {
            totalFare += 0.50 * request.getPassengers().size();
        }

        // Add wheelchair charge
        if (request.isWheelchairRequested()) {
            totalFare += 50;
        }

        Booking booking = new Booking();
        booking.setPnr(pnr);
        booking.setUserId(userId);
        booking.setTrainId(request.getTrainId());
        booking.setClassType(classType);
        booking.setQuota(request.getQuota());
        booking.setJourneyDate(LocalDate.parse(request.getJourneyDate(), dateFormatter));
        booking.setFromStation(request.getFromStation());
        booking.setToStation(request.getToStation());
        booking.setDepartureTime(train.getDepartureTime());
        booking.setArrivalTime(arrivalTime);
        booking.setTotalAmount(totalFare);
        booking.setStatus("CONFIRMED");
        booking.setMealOption(request.getMealOption());
        booking.setBerthPreference(request.getBerthPreference());
        booking.setInsuranceOpted(request.isInsuranceOpted());

        bookingRepository.saveBooking(booking);

        for (Passenger p : passengers) {
            bookingRepository.savePassenger(p);
        }

        // Save seat allocations
        for (int i = 0; i < passengers.size(); i++) {
            String seatStatus = passengers.get(i).getSeatStatus();
            if (!seatStatus.startsWith("WL")) {
                SeatAvailability seat = new SeatAvailability();
                seat.setTrainId(request.getTrainId());
                seat.setClassType(classType);
                seat.setJourneyDate(LocalDate.parse(request.getJourneyDate(), dateFormatter));
                seat.setPnr(pnr);

                if (seatStatus.startsWith("RAC")) {
                    seat.setCoachNumber(99);
                    seat.setSeatNumber(Integer.parseInt(seatStatus.replaceAll("[^0-9]", "")));
                } else {
                    String seatStr = seatStatus.replaceAll(".* / ", "");
                    String numPart = seatStr.substring(1);
                    String[] seatParts = numPart.split("-");
                    seat.setCoachNumber(Integer.parseInt(seatParts[0]));
                    seat.setSeatNumber(Integer.parseInt(seatParts[1]));
                }
                bookingRepository.saveSeatAvailability(seat);
            }
        }

        // Save facilities
        if (request.isWheelchairRequested()) {
            bookingRepository.saveFacility(pnr, "Wheelchair", "Wheelchair assistance at station", 50.00);
        }
        if (request.isExtraBlanketRequested()) {
            bookingRepository.saveFacility(pnr, "Extra Blanket", "Additional blanket and pillow set", 30.00);
        }

        return booking;
    }

    private List<String> allocateSeats(int trainId, String classType, String journeyDate, int passengerCount) {
        List<String> result = new ArrayList<>();
        Train train = trainRepository.findById(trainId);

        int coaches = 0, seatsPerCoach = 0;
        if (classType.equals("AC")) { coaches = train.getAcCoaches(); seatsPerCoach = train.getAcSeatsPerCoach(); }
        else if (classType.equals("Sleeper")) { coaches = train.getSleeperCoaches(); seatsPerCoach = train.getSleeperSeatsPerCoach(); }
        else { coaches = train.getGeneralCoaches(); seatsPerCoach = train.getGeneralSeatsPerCoach(); }

        int totalConfirmed = coaches * seatsPerCoach;
        int racLimit = 10, wlLimit = 20;
        int filled = bookingRepository.countBookedSeats(trainId, classType, journeyDate);

        String prefix = classType.equals("AC") ? "A" : classType.equals("Sleeper") ? "S" : "G";

        for (int i = 0; i < passengerCount; i++) {
            if (filled + i < totalConfirmed) {
                int seatIdx = filled + i;
                int coachNum = seatIdx / seatsPerCoach + 1;
                int seatNum = seatIdx % seatsPerCoach + 1;
                result.add("CNF / " + prefix + coachNum + "-" + seatNum);
            } else if (filled + i < totalConfirmed + racLimit) {
                result.add("RAC / " + (filled + i - totalConfirmed + 1));
            } else if (filled + i < totalConfirmed + racLimit + wlLimit) {
                result.add("WL / " + (filled + i - totalConfirmed - racLimit + 1));
            } else {
                result.add("REGRET");
            }
        }
        return result;
    }

    private double calculateFare(Train train, String classType, String quota, int travelDist, PassengerRequest passenger) {
        double ratePerKm = classType.equals("AC") ? train.getAcFarePerKm() :
            classType.equals("Sleeper") ? train.getSleeperFarePerKm() : train.getGeneralFarePerKm();

        double fare = travelDist * ratePerKm;

        if (classType.equals("AC") && fare < 500) fare = 500;
        else if (classType.equals("Sleeper") && fare < 200) fare = 200;
        else if (fare < 50) fare = 50;

        if (quota.equals("Tatkal")) {
            if (classType.equals("AC")) fare += Math.max(fare * 0.30, 300);
            else if (classType.equals("Sleeper")) fare += Math.max(fare * 0.10, 100);
        } else if (quota.equals("Premium Tatkal")) {
            fare += fare * 0.50;
        }

        int age = passenger.getAge();
        boolean disabled = passenger.isDisabled();

        if (age < 5) return 0;
        if (quota.equals("Divyangjan") || disabled) {
            if (classType.equals("AC")) fare *= 0.50;
            else fare *= 0.25;
        } else if (quota.equals("Ladies")) {
            fare *= 0.75;
        } else if (quota.equals("Senior Citizen") && age >= 60) {
            if (classType.equals("AC")) fare *= 0.60;
            else fare *= 0.40;
        }

        return Math.round(fare);
    }

    public Booking getBookingByPnr(String pnr) {
        return bookingRepository.findByPnr(pnr);
    }

    public Booking getBookingByPnrAndUser(String pnr, String userId) {
        return bookingRepository.findByPnrAndUserId(pnr, userId);
    }

    public List<Booking> getUserBookings(String userId) {
        return bookingRepository.findByUserId(userId);
    }

    public List<Passenger> getPassengersByPnr(String pnr) {
        return bookingRepository.findPassengersByPnr(pnr);
    }

    @Transactional
    public void cancelTicket(String pnr, String userId) {
        Booking booking = bookingRepository.findByPnrAndUserId(pnr, userId);
        if (booking == null) {
            throw new RuntimeException("PNR not found or not authorized to cancel!");
        }
        bookingRepository.cancelBooking(pnr);
    }
}
