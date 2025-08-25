import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.ArrayList;

public class LocationPanel extends JPanel {
    private JComboBox<Location> locationComboBox;
    private JButton addLocationButton;
    private JButton removeLocationButton;
    private JButton refreshButton;
    private JTextArea locationDetailsArea;
    private JPanel currentLocationPanel;
    private JLabel currentLocationLabel;
    private JLabel coordinatesLabel;
    private JLabel timezoneLabel;
    private JLabel climateZoneLabel;
    private List<Location> availableLocations;
    private LocationSelectionListener locationListener;
    
    public interface LocationSelectionListener {
        void onLocationSelected(Location location);
        void onLocationAdded(Location location);
        void onLocationRemoved(Location location);
    }
    
    public LocationPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 249, 250));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        availableLocations = new ArrayList<>();
        initializeDefaultLocations();
        
        initializeComponents();
        layoutComponents();
        setupEventHandlers();
    }
    
    private void initializeDefaultLocations() {
        // Add some default locations
        availableLocations.add(new Location("New York", "USA", 40.7128, -74.0060, 10, Location.ClimateType.TEMPERATE, "America/New_York"));
        availableLocations.add(new Location("London", "UK", 51.5074, -0.1278, 35, Location.ClimateType.OCEANIC, "Europe/London"));
        availableLocations.add(new Location("Tokyo", "Japan", 35.6762, 139.6503, 40, Location.ClimateType.SUBTROPICAL, "Asia/Tokyo"));
        availableLocations.add(new Location("Sydney", "Australia", -33.8688, 151.2093, 58, Location.ClimateType.TEMPERATE, "Australia/Sydney"));
        availableLocations.add(new Location("Mumbai", "India", 19.0760, 72.8777, 14, Location.ClimateType.TROPICAL, "Asia/Kolkata"));
        availableLocations.add(new Location("Cairo", "Egypt", 30.0444, 31.2357, 74, Location.ClimateType.ARID, "Africa/Cairo"));
        availableLocations.add(new Location("Moscow", "Russia", 55.7558, 37.6176, 156, Location.ClimateType.CONTINENTAL, "Europe/Moscow"));
        availableLocations.add(new Location("Reykjavik", "Iceland", 64.1466, -21.9426, 61, Location.ClimateType.POLAR, "Atlantic/Reykjavik"));
    }
    
    private void initializeComponents() {
        // Location selection combo box
        locationComboBox = new JComboBox<>();
        locationComboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        locationComboBox.setRenderer(new LocationComboBoxRenderer());
        updateLocationComboBox();
        
        // Buttons
        addLocationButton = new JButton("Add Location");
        removeLocationButton = new JButton("Remove Location");
        refreshButton = new JButton("Refresh");
        
        styleButton(addLocationButton, new Color(76, 175, 80));
        styleButton(removeLocationButton, new Color(244, 67, 54));
        styleButton(refreshButton, new Color(33, 150, 243));
        
        // Current location details
        currentLocationLabel = new JLabel("No location selected");
        currentLocationLabel.setFont(new Font("Arial", Font.BOLD, 16));
        currentLocationLabel.setForeground(new Color(51, 51, 51));
        
        coordinatesLabel = new JLabel("Coordinates: --");
        timezoneLabel = new JLabel("Timezone: --");
        climateZoneLabel = new JLabel("Climate Zone: --");
        
        styleDetailLabel(coordinatesLabel);
        styleDetailLabel(timezoneLabel);
        styleDetailLabel(climateZoneLabel);
        
        // Location details text area
        locationDetailsArea = new JTextArea(8, 30);
        locationDetailsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        locationDetailsArea.setEditable(false);
        locationDetailsArea.setBackground(new Color(250, 250, 250));
        locationDetailsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
    
    private void styleButton(JButton button, Color backgroundColor) {
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    private void styleDetailLabel(JLabel label) {
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(new Color(85, 85, 85));
    }
    
    private void layoutComponents() {
        // Top panel - location selection
        JPanel selectionPanel = createSelectionPanel();
        
        // Center panel - current location details
        JPanel detailsPanel = createDetailsPanel();
        
        // Bottom panel - location information
        JPanel infoPanel = createInfoPanel();
        
        add(selectionPanel, BorderLayout.NORTH);
        add(detailsPanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createSelectionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Location Selection",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(51, 51, 51)
        ));
        
        JPanel comboPanel = new JPanel(new BorderLayout());
        comboPanel.setOpaque(false);
        comboPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel selectLabel = new JLabel("Select Location:");
        selectLabel.setFont(new Font("Arial", Font.BOLD, 13));
        selectLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        
        comboPanel.add(selectLabel, BorderLayout.NORTH);
        comboPanel.add(locationComboBox, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addLocationButton);
        buttonPanel.add(removeLocationButton);
        buttonPanel.add(refreshButton);
        
        panel.add(comboPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Current Location Details",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(51, 51, 51)
        ));
        
        currentLocationPanel = new JPanel();
        currentLocationPanel.setLayout(new BoxLayout(currentLocationPanel, BoxLayout.Y_AXIS));
        currentLocationPanel.setOpaque(false);
        currentLocationPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        currentLocationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        coordinatesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        timezoneLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        climateZoneLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        currentLocationPanel.add(currentLocationLabel);
        currentLocationPanel.add(Box.createVerticalStrut(10));
        currentLocationPanel.add(coordinatesLabel);
        currentLocationPanel.add(Box.createVerticalStrut(5));
        currentLocationPanel.add(timezoneLabel);
        currentLocationPanel.add(Box.createVerticalStrut(5));
        currentLocationPanel.add(climateZoneLabel);
        
        panel.add(currentLocationPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            "Available Locations",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(51, 51, 51)
        ));
        
        JScrollPane scrollPane = new JScrollPane(locationDetailsArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        updateLocationDetailsArea();
        
        return panel;
    }
    
    private void setupEventHandlers() {
        locationComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Location selectedLocation = (Location) locationComboBox.getSelectedItem();
                if (selectedLocation != null) {
                    updateCurrentLocationDetails(selectedLocation);
                    if (locationListener != null) {
                        locationListener.onLocationSelected(selectedLocation);
                    }
                }
            }
        });
        
        addLocationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddLocationDialog();
            }
        });
        
        removeLocationButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeSelectedLocation();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshLocationData();
            }
        });
    }
    
    private void updateLocationComboBox() {
        locationComboBox.removeAllItems();
        for (Location location : availableLocations) {
            locationComboBox.addItem(location);
        }
    }
    
    private void updateCurrentLocationDetails(Location location) {
        if (location != null) {
            currentLocationLabel.setText(location.getName() + ", " + location.getCountry());
            coordinatesLabel.setText(String.format("Coordinates: %.4f°, %.4f°", 
                location.getLatitude(), location.getLongitude()));
            timezoneLabel.setText("Timezone: " + location.getTimeZone());
            climateZoneLabel.setText("Climate Zone: " + location.getClimateType().toString());
        } else {
            currentLocationLabel.setText("No location selected");
            coordinatesLabel.setText("Coordinates: --");
            timezoneLabel.setText("Timezone: --");
            climateZoneLabel.setText("Climate Zone: --");
        }
    }
    
    private void updateLocationDetailsArea() {
        StringBuilder sb = new StringBuilder();
        sb.append("Available Locations:\n");
        sb.append("===================\n\n");
        
        for (Location location : availableLocations) {
            sb.append(String.format("%-15s %-12s %8.4f° %9.4f° %-15s %s\n",
                location.getName(),
                location.getCountry(),
                location.getLatitude(),
                location.getLongitude(),
                location.getTimeZone(),
                location.getClimateType()
            ));
        }
        
        locationDetailsArea.setText(sb.toString());
    }
    
    private void showAddLocationDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Location", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        JTextField nameField = new JTextField(15);
        JTextField countryField = new JTextField(15);
        JTextField latField = new JTextField(15);
        JTextField lonField = new JTextField(15);
        JTextField timezoneField = new JTextField(15);
        JComboBox<Location.ClimateType> climateCombo = new JComboBox<>(Location.ClimateType.values());
        
        // Add form fields
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; formPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Country:"), gbc);
        gbc.gridx = 1; formPanel.add(countryField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Latitude:"), gbc);
        gbc.gridx = 1; formPanel.add(latField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Longitude:"), gbc);
        gbc.gridx = 1; formPanel.add(lonField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Timezone:"), gbc);
        gbc.gridx = 1; formPanel.add(timezoneField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Climate Zone:"), gbc);
        gbc.gridx = 1; formPanel.add(climateCombo, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton okButton = new JButton("Add");
        JButton cancelButton = new JButton("Cancel");
        
        okButton.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String country = countryField.getText().trim();
                double lat = Double.parseDouble(latField.getText().trim());
                double lon = Double.parseDouble(lonField.getText().trim());
                String timezone = timezoneField.getText().trim();
                Location.ClimateType climate = (Location.ClimateType) climateCombo.getSelectedItem();
                
                if (!name.isEmpty() && !country.isEmpty() && !timezone.isEmpty()) {
                    Location newLocation = new Location(name, country, lat, lon, 0.0, climate, timezone);
                    availableLocations.add(newLocation);
                    updateLocationComboBox();
                    updateLocationDetailsArea();
                    
                    if (locationListener != null) {
                        locationListener.onLocationAdded(newLocation);
                    }
                    
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid coordinates.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }
    
    private void removeSelectedLocation() {
        Location selectedLocation = (Location) locationComboBox.getSelectedItem();
        if (selectedLocation != null && availableLocations.size() > 1) {
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove " + selectedLocation.getName() + "?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION
            );
            
            if (result == JOptionPane.YES_OPTION) {
                availableLocations.remove(selectedLocation);
                updateLocationComboBox();
                updateLocationDetailsArea();
                
                if (locationListener != null) {
                    locationListener.onLocationRemoved(selectedLocation);
                }
            }
        } else if (availableLocations.size() <= 1) {
            JOptionPane.showMessageDialog(this, "Cannot remove the last location.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshLocationData() {
        updateLocationDetailsArea();
        Location selectedLocation = (Location) locationComboBox.getSelectedItem();
        if (selectedLocation != null && locationListener != null) {
            locationListener.onLocationSelected(selectedLocation);
        }
    }
    
    public void setLocationSelectionListener(LocationSelectionListener listener) {
        this.locationListener = listener;
    }
    
    public Location getSelectedLocation() {
        return (Location) locationComboBox.getSelectedItem();
    }
    
    public void setSelectedLocation(Location location) {
        locationComboBox.setSelectedItem(location);
    }
    
    // Custom renderer for location combo box
    private class LocationComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Location) {
                Location location = (Location) value;
                setText(location.getName() + ", " + location.getCountry());
            }
            
            return this;
        }
    }
}