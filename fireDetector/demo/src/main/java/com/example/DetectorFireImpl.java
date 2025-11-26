package com.example;


import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implementation of the DetectorFire interface with singleton pattern
 * Modified for better cross-machine compatibility
 */
public class DetectorFireImpl extends UnicastRemoteObject implements DetectorFire {
    private FireSensor fireSensor;
    
    // Singleton instance
    private static DetectorFireImpl instance;
    
    /**
     * Private constructor for singleton pattern
     */
    private DetectorFireImpl() throws RemoteException {
        super();
        this.fireSensor = FireSensor.getInstance();
    }
    
    /**
     * Get the singleton instance
     * @return the DetectorFireImpl instance
     * @throws RemoteException if RMI error occurs
     */
    public static synchronized DetectorFireImpl getInstance() throws RemoteException {
        if (instance == null) {
            instance = new DetectorFireImpl();
        }
        return instance;
    }
    
    @Override
    public boolean isFireDetected() throws RemoteException {
        fireSensor.updateReadings(); // Get fresh readings
        boolean fireDetected = fireSensor.isFireDetected();
        
        if (fireDetected) {
            System.out.println("ALERT: Fire detected!");
        }
        
        return fireDetected;
    }
    
    @Override
    public double getTemperature() throws RemoteException {
        return fireSensor.getTemperature();
    }
    
    @Override
    public double getSmokeLevel() throws RemoteException {
        return fireSensor.getSmokeLevel();
    }
}