package com.example.irctc.model;

import java.time.LocalDate;

public class SeatAvailability {
    private int availId;
    private int trainId;
    private String classType;
    private LocalDate journeyDate;
    private int coachNumber;
    private int seatNumber;
    private boolean booked;
    private String pnr;

    public SeatAvailability() {}

    public int getAvailId() { return availId; }
    public void setAvailId(int availId) { this.availId = availId; }

    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }

    public String getClassType() { return classType; }
    public void setClassType(String classType) { this.classType = classType; }

    public LocalDate getJourneyDate() { return journeyDate; }
    public void setJourneyDate(LocalDate journeyDate) { this.journeyDate = journeyDate; }

    public int getCoachNumber() { return coachNumber; }
    public void setCoachNumber(int coachNumber) { this.coachNumber = coachNumber; }

    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }

    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }

    public String getPnr() { return pnr; }
    public void setPnr(String pnr) { this.pnr = pnr; }
}
