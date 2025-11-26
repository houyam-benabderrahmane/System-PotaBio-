package com.example;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/**
 * Server for the Fire Detection System - Fixed for remote access
 */
public class FireDetectorServer {
    // The RMI service name
    public static final String SERVICE_NAME = "FireDetectorService";
    
    public static void main(String[] args) {
        try {
            // Set required system properties for RMI to work across machines
            
            // Set the server hostname that will be used by clients to connect back 
            // Replace this with your actual server IP address visible to the client
            System.setProperty("java.rmi.server.hostname", "192.168.137.1");
            
            // Create and set up the singleton service
            DetectorFireImpl detectorService = DetectorFireImpl.getInstance();
            
            // Create or get the registry at port 1098 (as specified in your client)
            Registry registry = LocateRegistry.createRegistry(1098);
            
            // Bind the service to the registry
            registry.rebind(SERVICE_NAME, detectorService);
            
            System.out.println("Fire Detection Server is running on port 1098...");
            System.out.println("Service bound to registry as: " + SERVICE_NAME);
        } catch (Exception e) {
            System.err.println("Fire Detection Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}