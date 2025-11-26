package com.example;

public class SoilMoistureSensor {
    private double moistureLevel;
    private static final double DRY_THRESHOLD = 30.0; // Percentage
    
    public SoilMoistureSensor() {
        // Initialize with a moderate moisture level
        this.moistureLevel = 50.0;
    }
    
    
    public void readMoisture() {
       
        this.moistureLevel = Math.random() * 100; // Random between 0-100%
        System.out.println("Soil moisture level: " + moistureLevel + "%");
    }
    
    public boolean needsWatering() {
        return moistureLevel < DRY_THRESHOLD;
    }
    
    public double getMoistureLevel() {
        return moistureLevel;
    }
}