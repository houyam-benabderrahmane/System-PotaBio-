package com.example;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.awt.*;
import java.net.URL;
import javax.imageio.ImageIO;

public class DroneServiceImpl extends UnicastRemoteObject implements DroneService {
    private static final long serialVersionUID = 1L;
    private JFrame frame;
    private JLabel imageLabel;
    private JLabel statusLabel;
    private boolean isRunning = true;
    private String ipCamUrl = "http://10.243.75.188:8080/shot.jpg"; // Replace with your phone's IP camera URL
    
    public DroneServiceImpl() throws RemoteException {
        super();
        setupCamera();
    }
    
    private void setupCamera() {
        try {
            System.out.println("Setting up camera connection...");
            
            // Setup GUI for camera display
            frame = new JFrame("Plant Health Monitor");
            frame.setSize(800, 600);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            
            imageLabel = new JLabel();
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            frame.add(imageLabel, BorderLayout.CENTER);
            
            // Status panel at the bottom
            JPanel statusPanel = new JPanel();
            statusPanel.setBackground(Color.BLACK);
            statusLabel = new JLabel("Waiting for capture...");
            statusLabel.setFont(new Font("Arial", Font.BOLD, 24));
            statusLabel.setForeground(Color.WHITE);
            statusPanel.add(statusLabel);
            frame.add(statusPanel, BorderLayout.SOUTH);
            
            // Add a capture button
            JButton captureButton = new JButton("Capture Image");
            captureButton.addActionListener(e -> {
                try {
                    analyzePlant();
                } catch (RemoteException ex) {
                    ex.printStackTrace();
                }
            });
            frame.add(captureButton, BorderLayout.NORTH);
            
            frame.setVisible(true);
            
            // Start camera feed
            Thread cameraThread = new Thread(() -> {
                while (isRunning) {
                    try {
                        // Get image from IP webcam
                        BufferedImage img = ImageIO.read(new URL(ipCamUrl));
                        
                        if (img != null) {
                            // Resize image to fit the frame if needed
                            Image scaledImg = img.getScaledInstance(
                                imageLabel.getWidth(), 
                                imageLabel.getHeight(), 
                                Image.SCALE_SMOOTH);
                            
                            imageLabel.setIcon(new ImageIcon(scaledImg));
                        } else {
                            displayErrorMessage("Cannot connect to camera");
                        }
                        
                        Thread.sleep(500); // Update every half second
                    } catch (Exception e) {
                        displayErrorMessage("Camera Error: " + e.getMessage());
                        try {
                            Thread.sleep(2000); // Wait before retry
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            });
            cameraThread.setDaemon(true);
            cameraThread.start();
            
        } catch (Exception e) {
            System.out.println("Error setting up camera: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void displayErrorMessage(String message) {
        BufferedImage errorImg = new BufferedImage(640, 480, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = errorImg.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, 640, 480);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString(message, 150, 240);
        g.dispose();
        
        imageLabel.setIcon(new ImageIcon(errorImg));
    }
    
    @Override
    public PlantStatus getPlantStatus() throws RemoteException {
        return analyzePlant();
    }
    
    private PlantStatus analyzePlant() throws RemoteException {
        System.out.println("Taking picture and analyzing plant...");
        
        // Flash effect for picture taking
        flashEffect();
        
        // Simple color-based analysis (no AI)
        BufferedImage capturedImage = null;
        try {
            capturedImage = ImageIO.read(new URL(ipCamUrl));
        } catch (Exception e) {
            System.out.println("Error capturing image: " + e.getMessage());
            return new PlantStatus(false, "Error: Cannot capture image", "Check camera connection");
        }
        
        // Simple analysis based on green pixels
        boolean isHealthy = true;
        String condition = "Unknown";
        String action = "Unknown";
        
        if (capturedImage != null) {
            int greenPixels = countGreenPixels(capturedImage);
            int totalPixels = capturedImage.getWidth() * capturedImage.getHeight();
            double greenRatio = (double) greenPixels / totalPixels;
            
            if (greenRatio > 0.3) {
                isHealthy = true;
                condition = "Plant appears green and healthy";
                action = "Continue regular care";
                statusLabel.setText("Plant Health: GOOD");
                statusLabel.setForeground(Color.GREEN);
            } else {
                isHealthy = false;
                condition = "Plant appears to lack green color";
                action = "Check for water and nutrients";
                statusLabel.setText("Plant Health: NEEDS ATTENTION");
                statusLabel.setForeground(Color.RED);
            }
        }
        
        System.out.println("Analysis complete: " + condition);
        return new PlantStatus(isHealthy, condition, action);
    }
    
    private int countGreenPixels(BufferedImage image) {
        int count = 0;
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                Color c = new Color(image.getRGB(x, y));
                // Simple green detection - more green than red and blue
                if (c.getGreen() > c.getRed() && c.getGreen() > c.getBlue() && c.getGreen() > 100) {
                    count++;
                }
            }
        }
        return count;
    }
    
    private void flashEffect() {
        try {
            // Flash effect to simulate taking a picture
            frame.getContentPane().setBackground(Color.WHITE);
            Thread.sleep(200);
            frame.getContentPane().setBackground(null);
            
            System.out.println("Picture taken!");
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    public void shutdown() {
        isRunning = false;
        if (frame != null) {
            frame.dispose();
        }
    }
}