import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;

public class WeatherAppGUI extends JFrame implements LocationPanel.LocationSelectionListener {
    private WeatherGUI mainGUI;
    private CurrentWeatherPanel currentWeatherPanel;
    private ForecastPanel forecastPanel;
    private LocationPanel locationPanel;
    private WeatherGenerator weatherGenerator;
    private WeatherForecast weatherForecast;
    private Location currentLocation;
    private Timer refreshTimer;
    
    // Menu components
    private JMenuBar menuBar;
    private JMenu fileMenu;
    private JMenu viewMenu;
    private JMenu helpMenu;
    
    public WeatherAppGUI() {
        initializeComponents();
        setupGUI();
        setupMenuBar();
        setupRefreshTimer();
        
        // Set default location and generate initial weather
        setDefaultLocation();
    }
    
    private void initializeComponents() {
        weatherGenerator = new WeatherGenerator();
        weatherForecast = new WeatherForecast("New York");
        
        // Create main GUI window
        mainGUI = new WeatherGUI();
        
        // Create individual panels
        currentWeatherPanel = new CurrentWeatherPanel();
        forecastPanel = new ForecastPanel();
        locationPanel = new LocationPanel();
        
        // Set up location listener
        locationPanel.setLocationSelectionListener(this);
    }
    
    private void setupGUI() {
        setTitle("Weather Forecast System - GUI Version");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Set application icon
        try {
            setIconImage(createWeatherIcon());
        } catch (Exception e) {
            // Fallback if icon creation fails
        }
        
        // Create main tabbed pane
        JTabbedPane mainTabbedPane = new JTabbedPane();
        mainTabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Add tabs
        mainTabbedPane.addTab("Current Weather", createCurrentWeatherTab());
        mainTabbedPane.addTab("Forecasts", forecastPanel);
        mainTabbedPane.addTab("Locations", locationPanel);
        
        // Create status bar
        JPanel statusBar = createStatusBar();
        
        // Layout main window
        setLayout(new BorderLayout());
        add(mainTabbedPane, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            // Use default look and feel
        }
    }
    
    private JPanel createCurrentWeatherTab() {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(new Color(240, 248, 255));
        
        // Add current weather panel
        tab.add(currentWeatherPanel, BorderLayout.CENTER);
        
        // Add refresh button panel
        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        refreshPanel.setOpaque(false);
        refreshPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton refreshButton = new JButton("Refresh Weather");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(new Color(33, 150, 243));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshWeatherData();
            }
        });
        
        refreshPanel.add(refreshButton);
        tab.add(refreshPanel, BorderLayout.SOUTH);
        
        return tab;
    }
    
    private void setupMenuBar() {
        menuBar = new JMenuBar();
        
        // File menu
        fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');
        
        JMenuItem refreshItem = new JMenuItem("Refresh Weather");
        refreshItem.setMnemonic('R');
        refreshItem.setAccelerator(KeyStroke.getKeyStroke("F5"));
        refreshItem.addActionListener(e -> refreshWeatherData());
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setMnemonic('x');
        exitItem.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // View menu
        viewMenu = new JMenu("View");
        viewMenu.setMnemonic('V');
        
        JMenuItem currentWeatherItem = new JMenuItem("Current Weather");
        currentWeatherItem.setMnemonic('C');
        currentWeatherItem.setAccelerator(KeyStroke.getKeyStroke("ctrl 1"));
        currentWeatherItem.addActionListener(e -> switchToTab(0));
        
        JMenuItem forecastsItem = new JMenuItem("Forecasts");
        forecastsItem.setMnemonic('F');
        forecastsItem.setAccelerator(KeyStroke.getKeyStroke("ctrl 2"));
        forecastsItem.addActionListener(e -> switchToTab(1));
        
        JMenuItem locationsItem = new JMenuItem("Locations");
        locationsItem.setMnemonic('L');
        locationsItem.setAccelerator(KeyStroke.getKeyStroke("ctrl 3"));
        locationsItem.addActionListener(e -> switchToTab(2));
        
        viewMenu.add(currentWeatherItem);
        viewMenu.add(forecastsItem);
        viewMenu.add(locationsItem);
        
        // Help menu
        helpMenu = new JMenu("Help");
        helpMenu.setMnemonic('H');
        
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setMnemonic('A');
        aboutItem.addActionListener(e -> showAboutDialog());
        
        JMenuItem helpItem = new JMenuItem("Help");
        helpItem.setMnemonic('e');
        helpItem.setAccelerator(KeyStroke.getKeyStroke("F1"));
        helpItem.addActionListener(e -> showHelpDialog());
        
        helpMenu.add(helpItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        
        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(240, 240, 240));
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        JLabel statusLabel = new JLabel("Ready - Select a location to view weather data");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(85, 85, 85));
        
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        timeLabel.setForeground(new Color(85, 85, 85));
        
        // Update time every second
        Timer timeTimer = new Timer(1000, e -> {
            timeLabel.setText(LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            ));
        });
        timeTimer.start();
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(timeLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    private void setupRefreshTimer() {
        // Auto-refresh weather data every 5 minutes
        refreshTimer = new Timer(300000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentLocation != null) {
                    refreshWeatherData();
                }
            }
        });
        refreshTimer.start();
    }
    
    private void setDefaultLocation() {
        // Set the first available location as default
        Location defaultLocation = locationPanel.getSelectedLocation();
        if (defaultLocation != null) {
            onLocationSelected(defaultLocation);
        }
    }
    
    private void refreshWeatherData() {
        if (currentLocation != null) {
            try {
                // Generate new weather data
                Weather currentWeather = weatherGenerator.generateWeather(LocalDateTime.now(), currentLocation.getName());
                weatherForecast.generateHourlyForecast(7);
                
                // Update all panels
                currentWeatherPanel.updateWeather(currentWeather, currentLocation);
                forecastPanel.updateForecast(weatherForecast);
                
                // Update status
                updateStatus("Weather data refreshed for " + currentLocation.getName());
                
            } catch (Exception e) {
                showErrorDialog("Failed to refresh weather data: " + e.getMessage());
            }
        }
    }
    
    private void updateStatus(String message) {
        // Find and update status label
        Component[] components = ((JPanel) getContentPane().getComponent(1)).getComponents();
        if (components.length > 0 && components[0] instanceof JLabel) {
            ((JLabel) components[0]).setText(message);
        }
    }
    
    private void switchToTab(int tabIndex) {
        JTabbedPane tabbedPane = (JTabbedPane) getContentPane().getComponent(0);
        if (tabIndex >= 0 && tabIndex < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(tabIndex);
        }
    }
    
    private Image createWeatherIcon() {
        // Create a simple weather icon
        int size = 32;
        java.awt.image.BufferedImage icon = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw sun
        g2d.setColor(new Color(255, 215, 0));
        g2d.fillOval(8, 8, 16, 16);
        
        // Draw rays
        g2d.setStroke(new BasicStroke(2));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            int x1 = 16 + (int) (Math.cos(angle) * 12);
            int y1 = 16 + (int) (Math.sin(angle) * 12);
            int x2 = 16 + (int) (Math.cos(angle) * 15);
            int y2 = 16 + (int) (Math.sin(angle) * 15);
            g2d.drawLine(x1, y1, x2, y2);
        }
        
        g2d.dispose();
        return icon;
    }
    
    private void showAboutDialog() {
        String aboutText = "Weather Forecast System - GUI Version\n\n" +
                          "A comprehensive weather application with:\n" +
                          "• Real-time weather data\n" +
                          "• 7-day and 24-hour forecasts\n" +
                          "• Multiple location support\n" +
                          "• Interactive GUI interface\n\n" +
                          "Version 2.0\n" +
                          "Built with Java Swing";
        
        JOptionPane.showMessageDialog(this, aboutText, "About Weather Forecast System", 
                                    JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showHelpDialog() {
        String helpText = "Weather Forecast System Help\n\n" +
                         "Navigation:\n" +
                         "• Use tabs to switch between different views\n" +
                         "• Current Weather: View real-time weather data\n" +
                         "• Forecasts: View daily and hourly forecasts\n" +
                         "• Locations: Manage weather locations\n\n" +
                         "Keyboard Shortcuts:\n" +
                         "• F5: Refresh weather data\n" +
                         "• Ctrl+1: Current Weather tab\n" +
                         "• Ctrl+2: Forecasts tab\n" +
                         "• Ctrl+3: Locations tab\n" +
                         "• Ctrl+Q: Exit application\n" +
                         "• F1: Show this help\n\n" +
                         "Features:\n" +
                         "• Auto-refresh every 5 minutes\n" +
                         "• Add/remove custom locations\n" +
                         "• Detailed weather information\n" +
                         "• Visual weather icons";
        
        JTextArea textArea = new JTextArea(helpText);
        textArea.setEditable(false);
        textArea.setFont(new Font("Arial", Font.PLAIN, 12));
        textArea.setBackground(getBackground());
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Help - Weather Forecast System", 
                                    JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    // LocationPanel.LocationSelectionListener implementation
    @Override
    public void onLocationSelected(Location location) {
        this.currentLocation = location;
        refreshWeatherData();
        updateStatus("Location changed to " + location.getName() + ", " + location.getCountry());
    }
    
    @Override
    public void onLocationAdded(Location location) {
        updateStatus("Added new location: " + location.getName() + ", " + location.getCountry());
    }
    
    @Override
    public void onLocationRemoved(Location location) {
        updateStatus("Removed location: " + location.getName() + ", " + location.getCountry());
        
        // If the removed location was the current one, switch to the first available
        if (currentLocation != null && currentLocation.equals(location)) {
            Location newLocation = locationPanel.getSelectedLocation();
            if (newLocation != null) {
                onLocationSelected(newLocation);
            }
        }
    }
    
    @Override
    public void dispose() {
        // Clean up timers
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.dispose();
    }
    
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Use default look and feel
        }
        
        // Create and show GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    WeatherAppGUI app = new WeatherAppGUI();
                    app.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, 
                        "Failed to start Weather Forecast System: " + e.getMessage(),
                        "Startup Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}