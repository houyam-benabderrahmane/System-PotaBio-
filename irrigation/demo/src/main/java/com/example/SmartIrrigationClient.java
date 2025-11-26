package com.example;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Client for the Smart Irrigation System with improved error handling
 */
public class SmartIrrigationClient {
    private SoilMoistureSensor moistureSensor;
    private IrrigationController irrigationController;
    private DetectorFire fireDetector;
    private boolean isConnected = false;
    
    // Server details
    private static final String SERVER_IP = "192.168.137.1";
    private static final int SERVER_PORT = 100;
    private static final String SERVICE_NAME = "FireDetectorService";
    
    public SmartIrrigationClient() {
        this.moistureSensor = new SoilMoistureSensor();
        this.irrigationController = new IrrigationController();
    }
    
    /**
     * Connects to the Fire Detection service
     */
    public boolean connectToFireDetector() {
        try {
            System.out.println("Trying to connect to " + SERVER_IP + ":" + SERVER_PORT);
            
            // Get the registry
            Registry registry = LocateRegistry.getRegistry(SERVER_IP, SERVER_PORT);
            
            // Look up the fire detector service
            fireDetector = (DetectorFire) registry.lookup(SERVICE_NAME);
            System.out.println("Connected to Fire Detection service at " + SERVER_IP + ":" + SERVER_PORT);
            isConnected = true;
            return true;
        } catch (Exception e) {
            System.err.println("Fire detector lookup error: " + e.getMessage());
            e.printStackTrace();
            isConnected = false;
            return false;
        }
    }
    
    /**
     * Checks conditions and manages irrigation
     */
    public void checkConditions() {
        try {
            if (!isConnected) {
                System.out.println("Attempting to reconnect to Fire Detection service...");
                connectToFireDetector();
                if (!isConnected) {
                    System.out.println("Working in standalone mode - checking soil moisture only");
                }
            }
            
            // Check for fire first if connected
            if (isConnected && fireDetector != null) {
                try {
                    if (fireDetector.isFireDetected()) {
                        // If fire detected, activate irrigation to help control the fire
                        irrigationController.activateIrrigation("Fire detected! Activating irrigation to help control fire.");
                        return;
                    }
                } catch (Exception e) {
                    System.err.println("Lost connection to Fire Detection service: " + e.getMessage());
                    isConnected = false;
                }
            }
            
            // Normal soil moisture checking
            moistureSensor.readMoisture();
            if (moistureSensor.needsWatering()) {
                irrigationController.activateIrrigation("Soil moisture low. Watering plants.");
            } else if (irrigationController.isActive()) {
                irrigationController.deactivateIrrigation();
            }
            
        } catch (Exception e) {
            System.err.println("Error checking conditions: " + e.getMessage());
            // Only print stack trace for non-connection errors
            if (!e.getMessage().contains("Connection refused")) {
                e.printStackTrace();
            }
        }
    }
    
    public static void main(String[] args) {
        SmartIrrigationClient client = new SmartIrrigationClient();
        
        // Try to connect to the fire detector service
        client.connectToFireDetector();
        
        // Schedule regular checks regardless of initial connection status
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(client::checkConditions, 0, 5, TimeUnit.SECONDS);
        
        System.out.println("Smart Irrigation System is running...");
    }
}