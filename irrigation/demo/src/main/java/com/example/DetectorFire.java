package com.example;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * RMI interface for the Fire Detector service.
 * This interface is shared between the Fire Detection and Smart Irrigation systems.
 */
public interface DetectorFire extends Remote {
    /**
     * Checks if a fire is detected
     * @return true if fire is detected, false otherwise
     * @throws RemoteException if RMI communication fails
     */
    boolean isFireDetected() throws RemoteException;
    
    /**
     * Gets the current temperature reading
     * @return temperature value in Celsius
     * @throws RemoteException if RMI communication fails
     */
    double getTemperature() throws RemoteException;
    
    /**
     * Gets the smoke level
     * @return smoke level percentage
     * @throws RemoteException if RMI communication fails
     */
    double getSmokeLevel() throws RemoteException;
}