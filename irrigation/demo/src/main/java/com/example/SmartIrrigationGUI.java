package com.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/**
 * Swing GUI for the Smart Irrigation System with Agricultural Theme
 */
public class SmartIrrigationGUI extends JFrame {
    private SoilMoistureSensor moistureSensor;
    private IrrigationController irrigationController;
    private DetectorFire fireDetector;
    private boolean isConnected = false;
    private ScheduledExecutorService scheduler;
    
    // Server details
    private static final String SERVER_IP = "192.168.137.1";
    private static final int SERVER_PORT = 100;
    private static final String SERVICE_NAME = "FireDetectorService";
    
    // Color Theme
    private static final Color DARK_GREEN = new Color(34, 139, 34);
    private static final Color LIGHT_GREEN = new Color(144, 238, 144);
    private static final Color BROWN = new Color(139, 69, 19);
    private static final Color LIGHT_BROWN = new Color(210, 180, 140);
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 220); // Beige background
    private static final Color TITLE_COLOR = new Color(85, 107, 47);        // Dark Olive Green
    
    // Custom Font
    private Font titleFont = new Font("SansSerif", Font.BOLD, 14);
    private Font regularFont = new Font("SansSerif", Font.PLAIN, 12);
    
    // GUI Components
    private JLabel statusLabel;
    private JLabel moistureLabel;
    private JLabel irrigationLabel;
    private JLabel fireLabel;
    private JButton irrigateButton;
    private JButton stopIrrigationButton;
    private JButton reconnectButton;
    private JTextArea logArea;
    private JTextField serverIpField;
    private JTextField serverPortField;
    private JPanel mainPanel;
    
    public SmartIrrigationGUI() {
        this.moistureSensor = new SoilMoistureSensor();
        this.irrigationController = new IrrigationController();
        
        // Set up the JFrame
        setTitle("Smart Irrigation System");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        createGUI();
        
        // Try to connect to the fire detector service
        connectToFireDetector();
        
        // Schedule regular checks
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(this::checkConditionsAndUpdateGUI, 0, 5, TimeUnit.SECONDS);
    }
    
    private void createGUI() {
        // Main panel with BorderLayout
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Custom borders
        Border lineBorder = BorderFactory.createLineBorder(BROWN, 2, true);
        Border emptyBorder = BorderFactory.createEmptyBorder(8, 10, 8, 10);
        Border compoundBorder = BorderFactory.createCompoundBorder(lineBorder, emptyBorder);
        
        // Status panel at the top with custom style
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setBorder(BorderFactory.createTitledBorder(compoundBorder, "System Status", 
                                                      TitledBorder.LEFT, TitledBorder.TOP, titleFont, DARK_GREEN));
        statusPanel.setBackground(LIGHT_BROWN);
        
        statusLabel = createStyledLabel("Status: Initializing...");
        moistureLabel = createStyledLabel("Soil Moisture: Reading...");
        irrigationLabel = createStyledLabel("Irrigation: Inactive");
        fireLabel = createStyledLabel("Fire Detection: Not connected");
        
        JPanel statusLabelsPanel = new JPanel(new GridLayout(2, 2, 15, 5));
        statusLabelsPanel.setOpaque(false);
        statusLabelsPanel.add(statusLabel);
        statusLabelsPanel.add(moistureLabel);
        statusLabelsPanel.add(irrigationLabel);
        statusLabelsPanel.add(fireLabel);
        
        // Create a panel for the system icon
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        iconPanel.setOpaque(false);
        JLabel iconLabel = new JLabel("🌱 💧");  // Plant and Water Drop emoji
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 36));
        iconPanel.add(iconLabel);
        
        statusPanel.add(iconPanel);
        statusPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        statusPanel.add(statusLabelsPanel);
        
        // Control panel on the left with custom style
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createTitledBorder(compoundBorder, "Controls", 
                                                      TitledBorder.LEFT, TitledBorder.TOP, titleFont, DARK_GREEN));
        controlPanel.setBackground(LIGHT_BROWN);
        controlPanel.setPreferredSize(new Dimension(220, 0));
        
        irrigateButton = createStyledButton("Start Irrigation", DARK_GREEN);
        stopIrrigationButton = createStyledButton("Stop Irrigation", BROWN);
        reconnectButton = createStyledButton("Reconnect to Fire Detector", TITLE_COLOR);
        
        // Server connection panel
        JPanel serverPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        serverPanel.setBorder(BorderFactory.createTitledBorder(lineBorder, "Server Connection", 
                                                     TitledBorder.LEFT, TitledBorder.TOP, titleFont, DARK_GREEN));
        serverPanel.setBackground(LIGHT_BROWN);
        
        serverIpField = new JTextField(SERVER_IP);
        serverIpField.setFont(regularFont);
        serverPortField = new JTextField(String.valueOf(SERVER_PORT));
        serverPortField.setFont(regularFont);
        JButton connectButton = createStyledButton("Connect", TITLE_COLOR);
        
        serverPanel.add(createStyledLabel("Server IP:"));
        serverPanel.add(serverIpField);
        serverPanel.add(createStyledLabel("Server Port:"));
        serverPanel.add(serverPortField);
        serverPanel.add(new JLabel(""));
        serverPanel.add(connectButton);
        
        // Wrap buttons in panels for proper alignment
        JPanel irrigateBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        irrigateBtnPanel.setOpaque(false);
        irrigateBtnPanel.add(irrigateButton);
        
        JPanel stopBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        stopBtnPanel.setOpaque(false);
        stopBtnPanel.add(stopIrrigationButton);
        
        JPanel reconnectBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        reconnectBtnPanel.setOpaque(false);
        reconnectBtnPanel.add(reconnectButton);
        
        // Add components to control panel
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(irrigateBtnPanel);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(stopBtnPanel);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        controlPanel.add(reconnectBtnPanel);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        controlPanel.add(serverPanel);
        
        // Log panel in the center with custom style
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(250, 250, 240)); // Slightly off-white for better readability
        logArea.setForeground(new Color(60, 60, 60));    // Dark gray text
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(compoundBorder, "System Log", 
                                                    TitledBorder.LEFT, TitledBorder.TOP, titleFont, DARK_GREEN));
        scrollPane.getViewport().setBackground(LIGHT_BROWN);
        
        // Add components to the main panel
        mainPanel.add(statusPanel, BorderLayout.NORTH);
        mainPanel.add(controlPanel, BorderLayout.WEST);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Add main panel to the frame
        add(mainPanel);
        
        // Button Actions
        irrigateButton.addActionListener(e -> {
            irrigationController.activateIrrigation("Manual irrigation activated by user");
            updateGUI();
            logMessage("Manual irrigation activated by user");
        });
        
        stopIrrigationButton.addActionListener(e -> {
            irrigationController.deactivateIrrigation();
            updateGUI();
            logMessage("Irrigation stopped manually by user");
        });
        
        reconnectButton.addActionListener(e -> {
            logMessage("Attempting to reconnect to Fire Detection service...");
            connectToFireDetector();
            updateGUI();
        });
        
        connectButton.addActionListener(e -> {
            String ip = serverIpField.getText().trim();
            int port;
            try {
                port = Integer.parseInt(serverPortField.getText().trim());
                logMessage("Attempting to connect to " + ip + ":" + port + "...");
                connectToFireDetector(ip, port);
                updateGUI();
            } catch (NumberFormatException ex) {
                logMessage("Error: Invalid port number");
            }
        });
        
        // Window listener to handle shutdown
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (scheduler != null) {
                    scheduler.shutdown();
                }
                System.exit(0);
            }
        });
    }
    
    // Helper method to create styled labels
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(regularFont);
        label.setForeground(BROWN);
        return label;
    }
    
    // Helper method to create styled buttons
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(regularFont);
        button.setBackground(LIGHT_GREEN);
        button.setForeground(color);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 1),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(175, 238, 175)); // Slightly lighter green on hover
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(LIGHT_GREEN);
            }
        });
        
        return button;
    }
    
    /**
     * Connects to the Fire Detection service
     */
    public boolean connectToFireDetector() {
        return connectToFireDetector(SERVER_IP, SERVER_PORT);
    }
    
    /**
     * Connects to the Fire Detection service with custom IP and port
     */
    public boolean connectToFireDetector(String ip, int port) {
        try {
            logMessage("Trying to connect to " + ip + ":" + port);
            
            // Get the registry
            Registry registry = LocateRegistry.getRegistry(ip, port);
            
            // Look up the fire detector service
            fireDetector = (DetectorFire) registry.lookup(SERVICE_NAME);
            logMessage("Connected to Fire Detection service at " + ip + ":" + port);
            isConnected = true;
            return true;
        } catch (Exception e) {
            logMessage("Fire detector lookup error: " + e.getMessage());
            isConnected = false;
            return false;
        }
    }
    
    /**
     * Checks conditions and manages irrigation, then updates the GUI
     */
    public void checkConditionsAndUpdateGUI() {
        try {
            if (!isConnected) {
                logMessage("Working in standalone mode - checking soil moisture only");
            }
            
            // Check for fire first if connected
            if (isConnected && fireDetector != null) {
                try {
                    if (fireDetector.isFireDetected()) {
                        // If fire detected, activate irrigation to help control the fire
                        irrigationController.activateIrrigation("Fire detected! Activating irrigation to help control fire.");
                        logMessage("ALERT: Fire detected! Activating irrigation to help control fire.");
                        playAlertSound();
                        updateGUI();
                        return;
                    }
                } catch (Exception e) {
                    logMessage("Lost connection to Fire Detection service: " + e.getMessage());
                    isConnected = false;
                }
            }
            
            // Normal soil moisture checking
            moistureSensor.readMoisture();
            if (moistureSensor.needsWatering()) {
                irrigationController.activateIrrigation("Soil moisture low. Watering plants.");
                logMessage("Soil moisture low. Automatic watering activated.");
            } else if (irrigationController.isActive()) {
                irrigationController.deactivateIrrigation();
                logMessage("Soil moisture adequate. Irrigation deactivated.");
            }
            
            updateGUI();
            
        } catch (Exception e) {
            logMessage("Error checking conditions: " + e.getMessage());
        }
    }
    
    /**
     * Play alert sound (placeholder - would need to implement the actual sound)
     */
    private void playAlertSound() {
        // This would be implemented with actual sound code
        // Toolkit.getDefaultToolkit().beep();
    }
    
    /**
     * Updates the GUI components with current system status
     */
    private void updateGUI() {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("Status: " + (isConnected ? "Connected to Fire Detection" : "Standalone Mode"));
            moistureLabel.setText("Soil Moisture: " + moistureSensor.getMoistureLevel() + "%");
            irrigationLabel.setText("Irrigation: " + (irrigationController.isActive() ? "Active" : "Inactive"));
            fireLabel.setText("Fire Detection: " + (isConnected ? 
                    (checkFireStatus() ? "FIRE DETECTED!" : "No Fire Detected") : 
                    "Not Connected"));
            
            // Update button states
            irrigateButton.setEnabled(!irrigationController.isActive());
            stopIrrigationButton.setEnabled(irrigationController.isActive());
            
            // Update colors for alerts
            if (isConnected && checkFireStatus()) {
                fireLabel.setForeground(Color.RED);
                fireLabel.setFont(fireLabel.getFont().deriveFont(Font.BOLD));
            } else {
                fireLabel.setForeground(BROWN);
                fireLabel.setFont(regularFont);
            }
            
            if (irrigationController.isActive()) {
                irrigationLabel.setForeground(DARK_GREEN);
                irrigationLabel.setFont(regularFont.deriveFont(Font.BOLD));
            } else {
                irrigationLabel.setForeground(BROWN);
                irrigationLabel.setFont(regularFont);
            }
            
            // Refresh the panel to ensure proper repainting
            mainPanel.revalidate();
            mainPanel.repaint();
        });
    }
    
    /**
     * Checks fire status with error handling
     */
    private boolean checkFireStatus() {
        if (isConnected && fireDetector != null) {
            try {
                return fireDetector.isFireDetected();
            } catch (Exception e) {
                isConnected = false;
                return false;
            }
        }
        return false;
    }
    
    /**
     * Adds a message to the log area
     */
    private void logMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalDateTime.now().toString();
            logArea.append(timestamp + " - " + message + "\n");
            // Auto-scroll to the bottom
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    public static void main(String[] args) {
        // Set system properties for nicer fonts
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        // Use the Event Dispatch Thread for Swing applications
        SwingUtilities.invokeLater(() -> {
            SmartIrrigationGUI gui = new SmartIrrigationGUI();
            gui.setVisible(true);
            
            // Center the frame on screen
            gui.setLocationRelativeTo(null);
            
            // Add welcome message
            gui.logMessage("Smart Irrigation System started. Welcome!");
        });
    }
}