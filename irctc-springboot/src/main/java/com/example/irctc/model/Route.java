package com.example.irctc.model;

public class Route {
    private int routeId;
    private int trainId;
    private String stationName;
    private int stationOrder;
    private int distanceFromStart;

    public Route() {}

    public int getRouteId() { return routeId; }
    public void setRouteId(int routeId) { this.routeId = routeId; }

    public int getTrainId() { return trainId; }
    public void setTrainId(int trainId) { this.trainId = trainId; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public int getStationOrder() { return stationOrder; }
    public void setStationOrder(int stationOrder) { this.stationOrder = stationOrder; }

    public int getDistanceFromStart() { return distanceFromStart; }
    public void setDistanceFromStart(int distanceFromStart) { this.distanceFromStart = distanceFromStart; }
}
