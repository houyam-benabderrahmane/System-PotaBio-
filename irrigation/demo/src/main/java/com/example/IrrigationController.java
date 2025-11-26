package com.example;

/**
 * Component for controlling irrigation system
 */
public class IrrigationController {
    private boolean isActive;
    
    public IrrigationController() {
        this.isActive = false;
    }
    
    /**
     * Activates the irrigation system
     * @param reason Reason for activating irrigation
     */
    public void activateIrrigation(String reason) {
        if (!isActive) {
            isActive = true;
            System.out.println("Irrigation system activated: " + reason);
        }
    }
    
    /**
     * Deactivates the irrigation system
     */
    public void deactivateIrrigation() {
        if (isActive) {
            isActive = false;
            System.out.println("Irrigation system deactivated");
        }
    }
    
    /**
     * Checks if irrigation is currently active
     * @return true if active, false otherwise
     */
    public boolean isActive() {
        return isActive;
    }
}
