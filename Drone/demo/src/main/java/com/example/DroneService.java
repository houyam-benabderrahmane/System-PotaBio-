package com.example;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface DroneService extends Remote {
    // Method to get plant health status
    PlantStatus getPlantStatus() throws RemoteException;
}
