import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.List;

public class WeatherGUI extends JFrame {
    private WeatherForecast weatherForecast;
    private Location currentLocation;
    private JTabbedPane tabbedPane;
    private CurrentWeatherPanel currentWeatherPanel;
    private DailyForecastPanel dailyForecastPanel;
    private HourlyForecastPanel hourlyForecastPanel;
    private LocationPanel locationPanel;
    private JLabel locationLabel;
    
    // Color scheme
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180);
    private static final Color SECONDARY_COLOR = new Color(135, 206, 235);
    private static final Color BACKGROUND_COLOR = new Color(240, 248, 255);
    private static final Color TEXT_COLOR = new Color(25, 25, 112);
    
    public WeatherGUI() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        
        // Initialize with default location
        currentLocation = Location.getPredefinedLocation("New York");
        weatherForecast = new WeatherForecast("New York");
        updateLocationDisplay();
        refreshAllPanels();
    }
    
    private void initializeComponents() {
        setTitle("Dynamic Weather Forecast System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Set application icon (using a simple colored rectangle as placeholder)
        setIconImage(createWeatherIcon());
        
        // Create main components
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));
        tabbedPane.setBackground(BACKGROUND_COLOR);
        
        currentWeatherPanel = new CurrentWeatherPanel();
        dailyForecastPanel = new DailyForecastPanel();
        hourlyForecastPanel = new HourlyForecastPanel();
        locationPanel = new LocationPanel();
        
        // Add tabs
        tabbedPane.addTab("Current Weather", createTabIcon("current"), currentWeatherPanel, "View current weather conditions");
        tabbedPane.addTab("7-Day Forecast", createTabIcon("daily"), dailyForecastPanel, "View 7-day weather forecast");
        tabbedPane.addTab("24-Hour Forecast", createTabIcon("hourly"), hourlyForecastPanel, "View hourly weather forecast");
        tabbedPane.addTab("Locations", createTabIcon("location"), locationPanel, "Manage weather locations");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Create header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Add main content
        add(tabbedPane, BorderLayout.CENTER);
        
        // Create footer panel
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
        
        // Apply consistent styling
        getContentPane().setBackground(BACKGROUND_COLOR);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
        
        // Title
        JLabel titleLabel = new JLabel("Weather Forecast System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        // Current location display
        locationLabel = new JLabel();
        locationLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        locationLabel.setForeground(Color.WHITE);
        
        // Refresh button
        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 12));
        refreshButton.setBackground(SECONDARY_COLOR);
        refreshButton.setForeground(TEXT_COLOR);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(BorderFactory.createRaisedBevelBorder());
        refreshButton.addActionListener(e -> refreshAllPanels());
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(locationLabel, BorderLayout.CENTER);
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(PRIMARY_COLOR);
        footerPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        JLabel footerLabel = new JLabel("Dynamic Weather Forecast System - No Internet Required");
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        footerLabel.setForeground(Color.WHITE);
        
        footerPanel.add(footerLabel);
        return footerPanel;
    }
    
    private void setupEventHandlers() {
        // Tab change listener
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            switch (selectedIndex) {
                case 0: // Current Weather
                    currentWeatherPanel.updateWeather();
                    break;
                case 1: // Daily Forecast
                    dailyForecastPanel.updateForecast();
                    break;
                case 2: // Hourly Forecast
                    hourlyForecastPanel.updateForecast();
                    break;
                case 3: // Locations
                    locationPanel.refreshLocations();
                    break;
            }
        });
    }
    
    private Image createWeatherIcon() {
        // Create a simple weather icon
        BufferedImage icon = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw sun
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(8, 8, 16, 16);
        
        // Draw rays
        g2d.setStroke(new BasicStroke(2));
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            int x1 = (int) (16 + 12 * Math.cos(angle));
            int y1 = (int) (16 + 12 * Math.sin(angle));
            int x2 = (int) (16 + 18 * Math.cos(angle));
            int y2 = (int) (16 + 18 * Math.sin(angle));
            g2d.drawLine(x1, y1, x2, y2);
        }
        
        g2d.dispose();
        return icon;
    }
    
    private Icon createTabIcon(String type) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                switch (type) {
                    case "current":
                        g2d.setColor(Color.ORANGE);
                        g2d.fillOval(x + 2, y + 2, 12, 12);
                        break;
                    case "daily":
                        g2d.setColor(Color.BLUE);
                        g2d.fillRect(x + 2, y + 2, 12, 12);
                        break;
                    case "hourly":
                        g2d.setColor(Color.GREEN);
                        g2d.fillOval(x + 2, y + 2, 12, 12);
                        break;
                    case "location":
                        g2d.setColor(Color.RED);
                        g2d.fillOval(x + 2, y + 2, 12, 12);
                        break;
                }
                g2d.dispose();
            }
            
            @Override
            public int getIconWidth() { return 16; }
            
            @Override
            public int getIconHeight() { return 16; }
        };
    }
    
    public void updateLocationDisplay() {
        if (currentLocation != null) {
            locationLabel.setText("Current Location: " + currentLocation.getName() + ", " + currentLocation.getCountry());
        }
    }
    
    public void refreshAllPanels() {
        if (weatherForecast != null) {
            currentWeatherPanel.updateWeather();
            dailyForecastPanel.updateForecast();
            hourlyForecastPanel.updateForecast();
        }
    }
    
    public void changeLocation(Location newLocation) {
        this.currentLocation = newLocation;
        this.weatherForecast = new WeatherForecast(newLocation.getName());
        updateLocationDisplay();
        refreshAllPanels();
    }
    
    // Getter methods for panels to access weather data
    public WeatherForecast getWeatherForecast() {
        return weatherForecast;
    }
    
    public Location getCurrentLocation() {
        return currentLocation;
    }
    
    // Inner panel classes will be implemented in separate files
    private class CurrentWeatherPanel extends JPanel {
        public CurrentWeatherPanel() {
            setBackground(BACKGROUND_COLOR);
            setLayout(new BorderLayout());
            add(new JLabel("Current Weather Panel - To be implemented", JLabel.CENTER));
        }
        
        public void updateWeather() {
            // Will be implemented with actual weather display
        }
    }
    
    private class DailyForecastPanel extends JPanel {
        public DailyForecastPanel() {
            setBackground(BACKGROUND_COLOR);
            setLayout(new BorderLayout());
            add(new JLabel("Daily Forecast Panel - To be implemented", JLabel.CENTER));
        }
        
        public void updateForecast() {
            // Will be implemented with actual forecast display
        }
    }
    
    private class HourlyForecastPanel extends JPanel {
        public HourlyForecastPanel() {
            setBackground(BACKGROUND_COLOR);
            setLayout(new BorderLayout());
            add(new JLabel("Hourly Forecast Panel - To be implemented", JLabel.CENTER));
        }
        
        public void updateForecast() {
            // Will be implemented with actual forecast display
        }
    }
    
    private class LocationPanel extends JPanel {
        public LocationPanel() {
            setBackground(BACKGROUND_COLOR);
            setLayout(new BorderLayout());
            add(new JLabel("Location Panel - To be implemented", JLabel.CENTER));
        }
        
        public void refreshLocations() {
            // Will be implemented with actual location management
        }
    }
}