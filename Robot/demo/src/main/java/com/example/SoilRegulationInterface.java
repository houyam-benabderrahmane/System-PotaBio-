package main.java.com.example;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface SoilRegulationInterface extends Remote {
    // Get the current pH value
    double getCurrentpH(String fieldLocation) throws RemoteException;
    
    // Get treatment recommendation based on pH
    String getTreatmentRecommendation(double pH) throws RemoteException;
    
    // Report back that treatment was applied
    void reportTreatmentApplied(String fieldLocation, String treatment, double amount) throws RemoteException;
}
