package com.example;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class RobotClient {
    private DroneService droneService;
    private JFrame clientFrame;
    private JTextArea resultArea;
    private JButton analyzeButton;
    private JLabel statusLabel;
    private boolean connected = false;
    
    public RobotClient() {
        initializeGUI();
        connectToService();
    }
    
    private void initializeGUI() {
        // Create the main client window
        clientFrame = new JFrame("Plant Health Monitor - Client");
        clientFrame.setSize(500, 400);
        clientFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        clientFrame.setLayout(new BorderLayout(10, 10));
        
        // Top panel with status and connection info
        JPanel topPanel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Status: Disconnected", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(Color.RED);
        topPanel.add(statusLabel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel();
        analyzeButton = new JButton("Analyze Plant");
        analyzeButton.setEnabled(false);
        analyzeButton.addActionListener(this::analyzeButtonAction);
        
        JButton reconnectButton = new JButton("Reconnect");
        reconnectButton.addActionListener(e -> connectToService());
        
        buttonPanel.add(analyzeButton);
        buttonPanel.add(reconnectButton);
        
        // Results area
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane scrollPane = new JScrollPane(resultArea);
        
        // Add components to frame
        clientFrame.add(topPanel, BorderLayout.NORTH);
        clientFrame.add(scrollPane, BorderLayout.CENTER);
        clientFrame.add(buttonPanel, BorderLayout.SOUTH);
        
        // Handle window closing
        clientFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.out.println("Client shutting down...");
                System.exit(0);
            }
        });
        
        clientFrame.setVisible(true);
    }
    
    private void connectToService() {
        try {
            statusLabel.setText("Status: Connecting to service...");
            statusLabel.setForeground(Color.ORANGE);
            
            // Look up the remote service
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            droneService = (DroneService) registry.lookup("DroneService");
            
            // Update UI to reflect connection
            connected = true;
            analyzeButton.setEnabled(true);
            statusLabel.setText("Status: Connected to drone service");
            statusLabel.setForeground(new Color(0, 128, 0)); // Dark green
            
            resultArea.setText("Successfully connected to plant monitoring service.\n" +
                              "Click 'Analyze Plant' to capture and analyze images from the webcam.");
            
        } catch (Exception e) {
            connected = false;
            analyzeButton.setEnabled(false);
            statusLabel.setText("Status: Connection failed");
            statusLabel.setForeground(Color.RED);
            
            resultArea.setText("Failed to connect to the drone service: " + e.getMessage() + 
                              "\n\nPlease make sure the service is running and click 'Reconnect'.");
            
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
        }
    }
    
    private void analyzeButtonAction(ActionEvent e) {
        if (!connected) {
            JOptionPane.showMessageDialog(clientFrame, 
                                          "Not connected to service. Try reconnecting.",
                                          "Connection Error", 
                                          JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            resultArea.setText("Requesting plant analysis...\n");
            
            // Request the plant status from the remote service
            PlantStatus status = droneService.getPlantStatus();
            
            // Display the results
            StringBuilder result = new StringBuilder();
            result.append("===== PLANT ANALYSIS RESULTS =====\n\n");
            result.append("Health Status: ").append(status.isHealthy() ? "HEALTHY" : "UNHEALTHY").append("\n");
            result.append("Condition: ").append(status.getPlantCondition()).append("\n");
            result.append("Recommended Action: ").append(status.getRequiredAction()).append("\n\n");
            result.append("Analysis completed at: ").append(new java.util.Date()).append("\n");
            
            resultArea.setText(result.toString());
            
        } catch (Exception ex) {
            resultArea.setText("Error while analyzing plant: " + ex.getMessage());
            System.err.println("Analysis error: " + ex.toString());
            ex.printStackTrace();
        }
    }
    
    /**
     * Main method to start the client application
     */
    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set Look and Feel: " + e);
        }
        
        // Start client on EDT
        SwingUtilities.invokeLater(() -> {
            new RobotClient();
        });
    }
}