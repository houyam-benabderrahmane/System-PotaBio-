package com.example;


public class FireSensor {
    private double temperature;
    private double smokeLevel;
    private static final double FIRE_TEMPERATURE_THRESHOLD = 60.0; // Celsius
    private static final double FIRE_SMOKE_THRESHOLD = 70.0; // Percentage
    
   
    private static FireSensor instance;
   
    public FireSensor() {
       
        this.temperature = 25.0;
        this.smokeLevel = 0.0;
    }
    
    /**
     * Get the singleton instance
     * @return the FireSensor instance
     */
    public static synchronized FireSensor getInstance() {
        if (instance == null) {
            instance = new FireSensor();
        }
        return instance;
    }
    
    /**
     * Simulates sensor readings
     */
    public void updateReadings() {
        // In a real system, this would get data from actual sensors
        // For demonstration, we'll use simulated values
        this.temperature = 20.0 + Math.random() * 70; // Random between 20-90°C
        this.smokeLevel = Math.random() * 100; // Random between 0-100%
        
        System.out.println("Sensor readings updated: Temperature=" + temperature + "°C, Smoke=" + smokeLevel + "%");
    }
    
    public boolean isFireDetected() {
        return temperature > FIRE_TEMPERATURE_THRESHOLD || smokeLevel > FIRE_SMOKE_THRESHOLD;
    }
    
    public double getTemperature() {
        return temperature;
    }
    
    public double getSmokeLevel() {
        return smokeLevel;
    }
}