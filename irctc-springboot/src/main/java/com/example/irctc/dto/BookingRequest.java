package com.example.irctc.dto;

import java.util.List;

public class BookingRequest {
    private int trainId;
    private String classType;
    private String quota;
    private String journeyDate;
    private String fromStation;
    private String toStation;
    private String mealOption;
    private String berthPreference;
    private boolean insuranceOpted;
    private boolean wheelchairRequested;
    private boolean extraBlanketRequested;
    private List<PassengerRequest> passengers;

    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }

    public String getClassType() { return classType; }
    public void setClassType(String classType) { this.classType = classType; }

    public String getQuota() { return quota; }
    public void setQuota(String quota) { this.quota = quota; }

    public String getJourneyDate() { return journeyDate; }
    public void setJourneyDate(String journeyDate) { this.journeyDate = journeyDate; }

    public String getFromStation() { return fromStation; }
    public void setFromStation(String fromStation) { this.fromStation = fromStation; }

    public String getToStation() { return toStation; }
    public void setToStation(String toStation) { this.toStation = toStation; }

    public String getMealOption() { return mealOption; }
    public void setMealOption(String mealOption) { this.mealOption = mealOption; }

    public String getBerthPreference() { return berthPreference; }
    public void setBerthPreference(String berthPreference) { this.berthPreference = berthPreference; }

    public boolean isInsuranceOpted() { return insuranceOpted; }
    public void setInsuranceOpted(boolean insuranceOpted) { this.insuranceOpted = insuranceOpted; }

    public boolean isWheelchairRequested() { return wheelchairRequested; }
    public void setWheelchairRequested(boolean wheelchairRequested) { this.wheelchairRequested = wheelchairRequested; }

    public boolean isExtraBlanketRequested() { return extraBlanketRequested; }
    public void setExtraBlanketRequested(boolean extraBlanketRequested) { this.extraBlanketRequested = extraBlanketRequested; }

    public List<PassengerRequest> getPassengers() { return passengers; }
    public void setPassengers(List<PassengerRequest> passengers) { this.passengers = passengers; }
}
