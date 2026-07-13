package com.example.irctc.service;

import com.example.irctc.model.Train;
import com.example.irctc.model.Route;
import com.example.irctc.repository.TrainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainService {

    @Autowired
    private TrainRepository trainRepository;

    public List<Train> searchTrains(String fromStation, String toStation) {
        if (fromStation.equalsIgnoreCase(toStation)) {
            throw new RuntimeException("Source and Destination cannot be same!");
        }
        return trainRepository.findTrainsByRoute(fromStation, toStation);
    }

    public List<String> getAllStations() {
        return trainRepository.findAllStations();
    }

    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }

    public Train getTrainById(int trainId) {
        return trainRepository.findById(trainId);
    }

    public List<Route> getTrainSchedule(int trainId) {
        return trainRepository.findRoutesByTrainId(trainId);
    }

    public Route getRouteInfo(int trainId, String stationName) {
        return trainRepository.findRouteByTrainAndStation(trainId, stationName);
    }
}
