package main.java.com.example;
// AgriculturalRobotClient.java
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class AgriculturalRobotClient {
    
    private SoilRegulationInterface soilRegulation;
    private static final String SERVER_IP = "192.168.137.1";
    private static final int SERVER_PORT = 102;
    private static final String SERVICE_NAME = "SoilpHRegulation";
    
    public AgriculturalRobotClient() {



        try {

            // Get the registry
            Registry registry = LocateRegistry.getRegistry(SERVER_IP,SERVER_PORT);
            
            // Look up the remote object3
            soilRegulation = (SoilRegulationInterface) registry.lookup(SERVICE_NAME);
            
            System.out.println("Connected to Soil pH Regulation server successfully");
        } catch (Exception e) {
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
        }
    }
    
    public void performSoilAnalysis(String fieldLocation) {
        try {
            System.out.println("\n--- Starting soil analysis for " + fieldLocation + " ---");
            
            // Get current pH
            double currentpH = soilRegulation.getCurrentpH(fieldLocation);
            System.out.println("Current pH level at " + fieldLocation + ": " + currentpH);
            
            // Get treatment recommendation
            String treatmentRecommendation = soilRegulation.getTreatmentRecommendation(currentpH);
            System.out.println("Recommended treatment: " + treatmentRecommendation);
            
            // Parse recommendation
            String[] parts = treatmentRecommendation.split(":");
            String treatmentType = parts[0];
            String intensity = parts[1];
            
            // Calculate amount based on intensity
            double amount = 0;
            switch (intensity) {
                case "HIGH":
                    amount = 100.0;
                    break;
                case "MEDIUM":
                    amount = 50.0;
                    break;
                case "LOW":
                    amount = 25.0;
                    break;
                case "MAINTENANCE":
                    amount = 10.0;
                    break;
            }
            
            // Apply the treatment
            System.out.println("Robot is now applying " + treatmentType + " at " + amount + " kg/ha");
            
            // Simulate treatment duration
            System.out.println("Treatment in progress...");
            for (int i = 0; i < 5; i++) {
                System.out.print(".");
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("\nTreatment complete!");
            
            // Report back to server
            soilRegulation.reportTreatmentApplied(fieldLocation, treatmentType, amount);
            
            // Get updated pH
            double newpH = soilRegulation.getCurrentpH(fieldLocation);
            System.out.println("Updated pH level at " + fieldLocation + ": " + newpH);
            
            System.out.println("--- Soil analysis and treatment complete for " + fieldLocation + " ---\n");
        } catch (Exception e) {
            System.err.println("Error during soil analysis: " + e.toString());
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        AgriculturalRobotClient client = new AgriculturalRobotClient();
        
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        System.out.println("Agricultural Robot System");
        System.out.println("========================");
        
        while (running) {
            System.out.println("\nSelect an option:");
            System.out.println("1. Analyze field A");
            System.out.println("2. Analyze field B");
            System.out.println("3. Analyze field C");
            System.out.println("4. Analyze field D");
            System.out.println("5. Exit");
            
            System.out.print("\nEnter choice (1-5): ");
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    client.performSoilAnalysis("field-A");
                    break;
                case "2":
                    client.performSoilAnalysis("field-B");
                    break;
                case "3":
                    client.performSoilAnalysis("field-C");
                    break;
                case "4":
                    client.performSoilAnalysis("field-D");
                    break;
                case "5":
                    running = false;
                    System.out.println("Shutting down Agricultural Robot System...");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 5.");
            }
        }
        
        scanner.close();
    }
}