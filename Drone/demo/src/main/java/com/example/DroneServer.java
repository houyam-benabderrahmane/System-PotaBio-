package com.example;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class DroneServer {
    public static void main(String[] args) {
        try {
            // Create and export the remote object
            DroneServiceImpl droneService = new DroneServiceImpl();
            
            // Create and start the registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            
            // Bind the remote object to the registry
            registry.rebind("DroneService", droneService);
            
            System.out.println("Drone Server is ready and running...");
            
            // Add shutdown hook to clean up resources
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down server...");
                droneService.shutdown();
            }));
            
        } catch (Exception e) {
            System.err.println("Server exception: " + e.toString());
            e.printStackTrace();
        }
    }
}

