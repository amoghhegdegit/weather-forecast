import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.time.format.DateTimeFormatter;

public class CurrentWeatherPanel extends JPanel {
    private Weather currentWeather;
    private Location currentLocation;
    private JLabel temperatureLabel;
    private JLabel conditionLabel;
    private JLabel locationLabel;
    private JLabel timeLabel;
    private JLabel humidityLabel;
    private JLabel windLabel;
    private JLabel pressureLabel;
    private JLabel uvIndexLabel;
    private JLabel visibilityLabel;
    private JLabel feelsLikeLabel;
    private WeatherIconPanel iconPanel;
    
    public CurrentWeatherPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 248, 255)); // Light blue background
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        initializeComponents();
        layoutComponents();
    }
    
    private void initializeComponents() {
        // Main weather info
        temperatureLabel = new JLabel("--°C");
        temperatureLabel.setFont(new Font("Arial", Font.BOLD, 48));
        temperatureLabel.setForeground(new Color(51, 51, 51));
        
        conditionLabel = new JLabel("Loading...");
        conditionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        conditionLabel.setForeground(new Color(102, 102, 102));
        
        locationLabel = new JLabel("Select Location");
        locationLabel.setFont(new Font("Arial", Font.BOLD, 16));
        locationLabel.setForeground(new Color(51, 51, 51));
        
        timeLabel = new JLabel("--:--");
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        timeLabel.setForeground(new Color(102, 102, 102));
        
        // Weather details
        feelsLikeLabel = createDetailLabel("Feels like: --°C");
        humidityLabel = createDetailLabel("Humidity: --%");
        windLabel = createDetailLabel("Wind: -- km/h");
        pressureLabel = createDetailLabel("Pressure: -- hPa");
        uvIndexLabel = createDetailLabel("UV Index: --");
        visibilityLabel = createDetailLabel("Visibility: -- km");
        
        // Weather icon panel
        iconPanel = new WeatherIconPanel();
        iconPanel.setPreferredSize(new Dimension(120, 120));
    }
    
    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(new Color(85, 85, 85));
        return label;
    }
    
    private void layoutComponents() {
        // Main panel with header and content
        JPanel headerPanel = createHeaderPanel();
        JPanel contentPanel = createContentPanel();
        
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JPanel locationTimePanel = new JPanel(new BorderLayout());
        locationTimePanel.setOpaque(false);
        locationTimePanel.add(locationLabel, BorderLayout.WEST);
        locationTimePanel.add(timeLabel, BorderLayout.EAST);
        
        panel.add(locationTimePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        // Left side - main weather info
        JPanel mainWeatherPanel = createMainWeatherPanel();
        
        // Right side - weather details
        JPanel detailsPanel = createDetailsPanel();
        
        panel.add(mainWeatherPanel, BorderLayout.WEST);
        panel.add(detailsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMainWeatherPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 30));
        
        // Temperature and condition
        JPanel tempConditionPanel = new JPanel();
        tempConditionPanel.setLayout(new BoxLayout(tempConditionPanel, BoxLayout.Y_AXIS));
        tempConditionPanel.setOpaque(false);
        
        temperatureLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        conditionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        tempConditionPanel.add(temperatureLabel);
        tempConditionPanel.add(Box.createVerticalStrut(5));
        tempConditionPanel.add(conditionLabel);
        tempConditionPanel.add(Box.createVerticalStrut(10));
        tempConditionPanel.add(feelsLikeLabel);
        
        panel.add(tempConditionPanel, BorderLayout.WEST);
        panel.add(iconPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 0, 8));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Weather Details",
            0, 0, new Font("Arial", Font.BOLD, 14), new Color(51, 51, 51)
        ));
        
        panel.add(humidityLabel);
        panel.add(windLabel);
        panel.add(pressureLabel);
        panel.add(uvIndexLabel);
        panel.add(visibilityLabel);
        
        return panel;
    }
    
    public void updateWeather(Weather weather, Location location) {
        this.currentWeather = weather;
        this.currentLocation = location;
        
        if (weather != null && location != null) {
            // Update main weather info
            temperatureLabel.setText(String.format("%.0f°C", weather.getTemperature()));
            conditionLabel.setText(weather.getCondition().getDescription());
            locationLabel.setText(location.getName() + ", " + location.getCountry());
            
            // Update time
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            timeLabel.setText("Updated: " + weather.getDateTime().format(timeFormatter));
            
            // Update details
            feelsLikeLabel.setText(String.format("Feels like: %.0f°C", weather.getTemperature()));
            humidityLabel.setText(String.format("Humidity: %.0f%%", weather.getHumidity()));
            windLabel.setText(String.format("Wind: %.1f km/h %s", weather.getWindSpeed(), weather.getWindDirection()));
            pressureLabel.setText(String.format("Pressure: %.0f hPa", weather.getPressure()));
            uvIndexLabel.setText(String.format("UV Index: %.1f", weather.getUvIndex()));
            visibilityLabel.setText(String.format("Visibility: %.1f km", weather.getVisibility()));
            
            // Update weather icon
            iconPanel.setWeatherCondition(weather.getCondition());
            
            repaint();
        }
    }
    
    // Custom panel for drawing weather icons
    private class WeatherIconPanel extends JPanel {
        private Weather.WeatherCondition condition;
        
        public WeatherIconPanel() {
            setOpaque(false);
        }
        
        public void setWeatherCondition(Weather.WeatherCondition condition) {
            this.condition = condition;
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if (condition == null) return;
            
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            int centerX = width / 2;
            int centerY = height / 2;
            
            switch (condition) {
                case SUNNY:
                    drawSun(g2d, centerX, centerY, 35);
                    break;
                case PARTLY_CLOUDY:
                    drawSun(g2d, centerX - 15, centerY - 10, 25);
                    drawCloud(g2d, centerX + 10, centerY + 5, 30);
                    break;
                case CLOUDY:
                    drawCloud(g2d, centerX, centerY, 40);
                    break;
                case RAINY:
                    drawCloud(g2d, centerX, centerY - 10, 35);
                    drawRain(g2d, centerX, centerY + 15, condition);
                    break;
                case THUNDERSTORM:
                    drawCloud(g2d, centerX, centerY - 10, 35);
                    drawLightning(g2d, centerX, centerY + 10);
                    break;
                case SNOWY:
                    drawCloud(g2d, centerX, centerY - 10, 35);
                    drawSnow(g2d, centerX, centerY + 15);
                    break;
                case FOGGY:
                    drawFog(g2d, centerX, centerY);
                    break;
                default:
                    drawCloud(g2d, centerX, centerY, 35);
                    break;
            }
            
            g2d.dispose();
        }
        
        private void drawSun(Graphics2D g2d, int x, int y, int radius) {
            // Sun body
            g2d.setColor(new Color(255, 215, 0));
            g2d.fillOval(x - radius, y - radius, radius * 2, radius * 2);
            
            // Sun rays
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                int x1 = x + (int) (Math.cos(angle) * (radius + 5));
                int y1 = y + (int) (Math.sin(angle) * (radius + 5));
                int x2 = x + (int) (Math.cos(angle) * (radius + 15));
                int y2 = y + (int) (Math.sin(angle) * (radius + 15));
                g2d.drawLine(x1, y1, x2, y2);
            }
        }
        
        private void drawCloud(Graphics2D g2d, int x, int y, int size) {
            g2d.setColor(new Color(200, 200, 200));
            
            // Cloud body made of overlapping circles
            g2d.fillOval(x - size, y - size/2, size, size);
            g2d.fillOval(x - size/2, y - size, size, size);
            g2d.fillOval(x, y - size/2, size, size);
            g2d.fillOval(x - size/4, y - size/4, size/2, size/2);
        }
        
        private void drawRain(Graphics2D g2d, int x, int y, Weather.WeatherCondition condition) {
            g2d.setColor(new Color(100, 150, 255));
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            int drops = condition == Weather.WeatherCondition.RAINY ? 6 : 4;
            
            for (int i = 0; i < drops; i++) {
                int dropX = x - 20 + (i * 8);
                g2d.drawLine(dropX, y, dropX, y + 15);
            }
        }
        
        private void drawLightning(Graphics2D g2d, int x, int y) {
            g2d.setColor(new Color(255, 255, 0));
            g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            int[] xPoints = {x, x - 5, x + 5, x};
            int[] yPoints = {y, y + 10, y + 15, y + 25};
            
            for (int i = 0; i < xPoints.length - 1; i++) {
                g2d.drawLine(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);
            }
        }
        
        private void drawSnow(Graphics2D g2d, int x, int y) {
            g2d.setColor(Color.WHITE);
            
            for (int i = 0; i < 6; i++) {
                int snowX = x - 15 + (i * 6);
                g2d.fillOval(snowX, y + (i % 2) * 5, 4, 4);
                g2d.fillOval(snowX, y + 10 + (i % 2) * 5, 4, 4);
            }
        }
        
        private void drawFog(Graphics2D g2d, int x, int y) {
            g2d.setColor(new Color(180, 180, 180, 150));
            g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            
            for (int i = 0; i < 4; i++) {
                g2d.drawLine(x - 25, y - 10 + (i * 8), x + 25, y - 10 + (i * 8));
            }
        }
    }
}