package com.example.irctc.model;

public class Train {
    private int trainId;
    private String trainName;
    private String trainNumber;
    private String startStation;
    private String endStation;
    private String departureTime;
    private String arrivalTime;
    private int totalDistance;
    private double acFarePerKm;
    private double sleeperFarePerKm;
    private double generalFarePerKm;
    private int acCoaches;
    private int sleeperCoaches;
    private int generalCoaches;
    private int acSeatsPerCoach;
    private int sleeperSeatsPerCoach;
    private int generalSeatsPerCoach;

    // Constructors
    public Train() {}

    // Getters and Setters
    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getStartStation() { return startStation; }
    public void setStartStation(String startStation) { this.startStation = startStation; }

    public String getEndStation() { return endStation; }
    public void setEndStation(String endStation) { this.endStation = endStation; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public int getTotalDistance() { return totalDistance; }
    public void setTotalDistance(int totalDistance) { this.totalDistance = totalDistance; }

    public double getAcFarePerKm() { return acFarePerKm; }
    public void setAcFarePerKm(double acFarePerKm) { this.acFarePerKm = acFarePerKm; }

    public double getSleeperFarePerKm() { return sleeperFarePerKm; }
    public void setSleeperFarePerKm(double sleeperFarePerKm) { this.sleeperFarePerKm = sleeperFarePerKm; }

    public double getGeneralFarePerKm() { return generalFarePerKm; }
    public void setGeneralFarePerKm(double generalFarePerKm) { this.generalFarePerKm = generalFarePerKm; }

    public int getAcCoaches() { return acCoaches; }
    public void setAcCoaches(int acCoaches) { this.acCoaches = acCoaches; }

    public int getSleeperCoaches() { return sleeperCoaches; }
    public void setSleeperCoaches(int sleeperCoaches) { this.sleeperCoaches = sleeperCoaches; }

    public int getGeneralCoaches() { return generalCoaches; }
    public void setGeneralCoaches(int generalCoaches) { this.generalCoaches = generalCoaches; }

    public int getAcSeatsPerCoach() { return acSeatsPerCoach; }
    public void setAcSeatsPerCoach(int acSeatsPerCoach) { this.acSeatsPerCoach = acSeatsPerCoach; }

    public int getSleeperSeatsPerCoach() { return sleeperSeatsPerCoach; }
    public void setSleeperSeatsPerCoach(int sleeperSeatsPerCoach) { this.sleeperSeatsPerCoach = sleeperSeatsPerCoach; }

    public int getGeneralSeatsPerCoach() { return generalSeatsPerCoach; }
    public void setGeneralSeatsPerCoach(int generalSeatsPerCoach) { this.generalSeatsPerCoach = generalSeatsPerCoach; }
}
