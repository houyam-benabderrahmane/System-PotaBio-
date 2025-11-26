package main.java.com.example;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class SoilpHRegulationServer implements SoilRegulationInterface {
    
    // Store pH values for different field locations
    private Map<String, Double> fieldpHValues = new HashMap<>();
    
    // Store treatment history
    private Map<String, String> treatmentHistory = new HashMap<>();
    
    public SoilpHRegulationServer() {
        // Initialize with some default values
        fieldpHValues.put("field-A", 6.2);
        fieldpHValues.put("field-B", 5.5);
        fieldpHValues.put("field-C", 7.8);
        fieldpHValues.put("field-D", 6.8);
    }
    
    @Override
    public double getCurrentpH(String fieldLocation) throws RemoteException {
        System.out.println("pH request received for location: " + fieldLocation);
        
        // If field doesn't exist, return neutral pH
        if (!fieldpHValues.containsKey(fieldLocation)) {
            System.out.println("Location not found, returning default pH value");
            return 7.0;
        }
        
        double pH = fieldpHValues.get(fieldLocation);
        System.out.println("Returning pH value: " + pH + " for location: " + fieldLocation);
        return pH;
    }
    
    @Override
    public String getTreatmentRecommendation(double pH) throws RemoteException {
        System.out.println("Treatment recommendation requested for pH: " + pH);
        
        // Determine treatment based on pH value
        if (pH < 5.5) {
            return "LIME:HIGH"; // Very acidic soil needs significant lime
        } else if (pH < 6.5) {
            return "LIME:LOW"; // Slightly acidic soil needs some lime
        } else if (pH > 7.5) {
            return "SULFUR:MEDIUM"; // Alkaline soil needs sulfur
        } else if (pH > 8.0) {
            return "SULFUR:HIGH"; // Very alkaline soil needs significant sulfur
        } else {
            return "ORGANIC_MATTER:MAINTENANCE"; // pH is good, just maintain with organic matter
        }
    }
    
    @Override
    public void reportTreatmentApplied(String fieldLocation, String treatment, double amount) 
            throws RemoteException {
        System.out.println("Treatment applied report received:");
        System.out.println("Location: " + fieldLocation);
        System.out.println("Treatment: " + treatment);
        System.out.println("Amount: " + amount + " kg/ha");
        
        // Update treatment history
        treatmentHistory.put(fieldLocation, treatment + ":" + amount);
        
        // Simulate pH change based on treatment
        if (fieldpHValues.containsKey(fieldLocation)) {
            double currentpH = fieldpHValues.get(fieldLocation);
            double newpH = currentpH;
            
            if (treatment.equals("LIME")) {
                // Lime increases pH
                newpH = currentpH + (amount * 0.01);
            } else if (treatment.equals("SULFUR")) {
                // Sulfur decreases pH
                newpH = currentpH - (amount * 0.01);
            }
            
            // Ensure pH stays within realistic bounds
            newpH = Math.max(3.0, Math.min(9.0, newpH));
            
            fieldpHValues.put(fieldLocation, newpH);
            System.out.println("pH updated for " + fieldLocation + ": " + currentpH + " -> " + newpH);
        }
    }
    
    public static void main(String[] args) {
        try {
            // Create server instance
            SoilpHRegulationServer server = new SoilpHRegulationServer();
            
            // Create and export stub on port 1099
            SoilRegulationInterface stub = (SoilRegulationInterface) 
                    UnicastRemoteObject.exportObject(server, 0);
            
            // Create registry on port 1099
            Registry registry = LocateRegistry.createRegistry(103);
            
            // Bind the stub in the registry
            registry.rebind("SoilpHRegulation", stub);
            
            System.out.println("Soil pH Regulation Server is running...");
            System.out.println("Monitoring soil pH and providing treatment recommendations");
        } catch (Exception e) {
            System.err.println("Server exception: " + e.toString());
            e.printStackTrace();
        }
    }
}