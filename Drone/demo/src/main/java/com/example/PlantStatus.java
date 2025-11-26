package com.example;
import java.io.Serializable;

public class PlantStatus implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private boolean isHealthy;
    private String plantCondition;
    private String requiredAction;
    
    public PlantStatus(boolean isHealthy, String plantCondition, String requiredAction) {
        this.isHealthy = isHealthy;
        this.plantCondition = plantCondition;
        this.requiredAction = requiredAction;
    }
    
    public boolean isHealthy() {
        return isHealthy;
    }
    
    public String getPlantCondition() {
        return plantCondition;
    }
    
    public String getRequiredAction() {
        return requiredAction;
    }
    
    @Override
    public String toString() {
        return "Plant Status: " + (isHealthy ? "Healthy" : "Unhealthy") + 
               "\nCondition: " + plantCondition + 
               "\nRequired Action: " + requiredAction;
    }
}
