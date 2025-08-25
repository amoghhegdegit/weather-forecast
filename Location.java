import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Arrays;

public class Location {
    public enum ClimateType {
        TROPICAL("Tropical", 28.0, 8.0, 80.0),
        SUBTROPICAL("Subtropical", 24.0, 12.0, 65.0),
        TEMPERATE("Temperate", 15.0, 20.0, 60.0),
        CONTINENTAL("Continental", 10.0, 25.0, 55.0),
        POLAR("Polar", -15.0, 15.0, 70.0),
        ARID("Arid/Desert", 25.0, 30.0, 25.0),
        MEDITERRANEAN("Mediterranean", 18.0, 15.0, 55.0),
        OCEANIC("Oceanic", 12.0, 12.0, 75.0),
        MOUNTAIN("Mountain", 5.0, 20.0, 65.0),
        COASTAL("Coastal", 20.0, 10.0, 70.0);
        
        private final String description;
        private final double baseTemperature;
        private final double temperatureRange;
        private final double baseHumidity;
        
        ClimateType(String description, double baseTemperature, double temperatureRange, double baseHumidity) {
            this.description = description;
            this.baseTemperature = baseTemperature;
            this.temperatureRange = temperatureRange;
            this.baseHumidity = baseHumidity;
        }
        
        public String getDescription() { return description; }
        public double getBaseTemperature() { return baseTemperature; }
        public double getTemperatureRange() { return temperatureRange; }
        public double getBaseHumidity() { return baseHumidity; }
    }
    
    private String name;
    private String country;
    private double latitude;
    private double longitude;
    private double elevation; // in meters
    private ClimateType climateType;
    private String timeZone;
    private Map<String, Object> climateData;
    
    // Predefined locations
    private static final Map<String, Location> PREDEFINED_LOCATIONS = new HashMap<>();
    
    static {
        // Initialize predefined locations
        initializePredefinedLocations();
    }
    
    public Location(String name, String country, double latitude, double longitude, 
                   double elevation, ClimateType climateType, String timeZone) {
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.elevation = elevation;
        this.climateType = climateType;
        this.timeZone = timeZone;
        this.climateData = new HashMap<>();
        initializeClimateData();
    }
    
    public Location(String name, String country, double latitude, double longitude) {
        this(name, country, latitude, longitude, 0, determineClimateFromCoordinates(latitude), "UTC");
    }
    
    private static void initializePredefinedLocations() {
        // Major cities around the world
        PREDEFINED_LOCATIONS.put("new york", new Location("New York", "USA", 40.7128, -74.0060, 10, ClimateType.TEMPERATE, "EST"));
        PREDEFINED_LOCATIONS.put("london", new Location("London", "UK", 51.5074, -0.1278, 35, ClimateType.OCEANIC, "GMT"));
        PREDEFINED_LOCATIONS.put("tokyo", new Location("Tokyo", "Japan", 35.6762, 139.6503, 40, ClimateType.SUBTROPICAL, "JST"));
        PREDEFINED_LOCATIONS.put("sydney", new Location("Sydney", "Australia", -33.8688, 151.2093, 58, ClimateType.TEMPERATE, "AEST"));
        PREDEFINED_LOCATIONS.put("dubai", new Location("Dubai", "UAE", 25.2048, 55.2708, 16, ClimateType.ARID, "GST"));
        PREDEFINED_LOCATIONS.put("moscow", new Location("Moscow", "Russia", 55.7558, 37.6176, 156, ClimateType.CONTINENTAL, "MSK"));
        PREDEFINED_LOCATIONS.put("mumbai", new Location("Mumbai", "India", 19.0760, 72.8777, 14, ClimateType.TROPICAL, "IST"));
        PREDEFINED_LOCATIONS.put("cairo", new Location("Cairo", "Egypt", 30.0444, 31.2357, 74, ClimateType.ARID, "EET"));
        PREDEFINED_LOCATIONS.put("rio de janeiro", new Location("Rio de Janeiro", "Brazil", -22.9068, -43.1729, 2, ClimateType.TROPICAL, "BRT"));
        PREDEFINED_LOCATIONS.put("reykjavik", new Location("Reykjavik", "Iceland", 64.1466, -21.9426, 61, ClimateType.POLAR, "GMT"));
        PREDEFINED_LOCATIONS.put("los angeles", new Location("Los Angeles", "USA", 34.0522, -118.2437, 71, ClimateType.MEDITERRANEAN, "PST"));
        PREDEFINED_LOCATIONS.put("singapore", new Location("Singapore", "Singapore", 1.3521, 103.8198, 15, ClimateType.TROPICAL, "SGT"));
        PREDEFINED_LOCATIONS.put("denver", new Location("Denver", "USA", 39.7392, -104.9903, 1609, ClimateType.MOUNTAIN, "MST"));
        PREDEFINED_LOCATIONS.put("miami", new Location("Miami", "USA", 25.7617, -80.1918, 2, ClimateType.TROPICAL, "EST"));
        PREDEFINED_LOCATIONS.put("anchorage", new Location("Anchorage", "USA", 61.2181, -149.9003, 102, ClimateType.POLAR, "AKST"));
        
        // Climate-specific examples
        PREDEFINED_LOCATIONS.put("sahara", new Location("Sahara Desert", "Africa", 23.4162, 25.6628, 400, ClimateType.ARID, "UTC"));
        PREDEFINED_LOCATIONS.put("amazon", new Location("Amazon Rainforest", "Brazil", -3.4653, -62.2159, 130, ClimateType.TROPICAL, "AMT"));
        PREDEFINED_LOCATIONS.put("antarctica", new Location("Antarctica", "Antarctica", -82.8628, 135.0000, 2835, ClimateType.POLAR, "UTC"));
        PREDEFINED_LOCATIONS.put("himalayas", new Location("Himalayas", "Nepal", 28.0000, 84.0000, 5500, ClimateType.MOUNTAIN, "NPT"));
        PREDEFINED_LOCATIONS.put("mediterranean", new Location("Mediterranean Coast", "Spain", 41.3851, 2.1734, 12, ClimateType.MEDITERRANEAN, "CET"));
    }
    
    private static ClimateType determineClimateFromCoordinates(double latitude) {
        double absLat = Math.abs(latitude);
        
        if (absLat >= 66.5) return ClimateType.POLAR;
        else if (absLat >= 50) return ClimateType.CONTINENTAL;
        else if (absLat >= 35) return ClimateType.TEMPERATE;
        else if (absLat >= 23.5) return ClimateType.SUBTROPICAL;
        else return ClimateType.TROPICAL;
    }
    
    private void initializeClimateData() {
        // Initialize climate-specific data based on climate type
        switch (climateType) {
            case TROPICAL:
                climateData.put("rainySeasonMonths", Arrays.asList(6, 7, 8, 9)); // June-September
                climateData.put("drySeasonMonths", Arrays.asList(12, 1, 2, 3)); // Dec-March
                climateData.put("averageRainfall", 2000.0); // mm per year
                climateData.put("temperatureVariation", 5.0);
                break;
                
            case ARID:
                climateData.put("rainySeasonMonths", Arrays.asList());
                climateData.put("drySeasonMonths", Arrays.asList(1,2,3,4,5,6,7,8,9,10,11,12));
                climateData.put("averageRainfall", 100.0);
                climateData.put("temperatureVariation", 25.0);
                break;
                
            case POLAR:
                climateData.put("rainySeasonMonths", Arrays.asList(6, 7, 8));
                climateData.put("drySeasonMonths", Arrays.asList(12, 1, 2));
                climateData.put("averageRainfall", 400.0);
                climateData.put("temperatureVariation", 30.0);
                break;
                
            case MEDITERRANEAN:
                climateData.put("rainySeasonMonths", Arrays.asList(10, 11, 12, 1, 2, 3));
                climateData.put("drySeasonMonths", Arrays.asList(6, 7, 8));
                climateData.put("averageRainfall", 600.0);
                climateData.put("temperatureVariation", 15.0);
                break;
                
            default:
                climateData.put("rainySeasonMonths", Arrays.asList(4, 5, 6, 7, 8, 9));
                climateData.put("drySeasonMonths", Arrays.asList(12, 1, 2));
                climateData.put("averageRainfall", 800.0);
                climateData.put("temperatureVariation", 20.0);
        }
        
        // Elevation adjustments
        if (elevation > 1000) {
            // Higher elevation = cooler temperatures
            double tempReduction = (elevation / 1000.0) * 6.5; // 6.5°C per 1000m
            climateData.put("elevationTempAdjustment", -tempReduction);
        } else {
            climateData.put("elevationTempAdjustment", 0.0);
        }
    }
    
    // Static method to get predefined location
    public static Location getPredefinedLocation(String locationName) {
        return PREDEFINED_LOCATIONS.get(locationName.toLowerCase());
    }
    
    // Get all available predefined locations
    public static String[] getAvailableLocations() {
        return PREDEFINED_LOCATIONS.keySet().toArray(new String[0]);
    }
    
    // Check if location exists in predefined list
    public static boolean isLocationAvailable(String locationName) {
        return PREDEFINED_LOCATIONS.containsKey(locationName.toLowerCase());
    }
    
    // Get temperature adjustment for current season
    public double getSeasonalTemperatureAdjustment(int month) {
        double baseAdjustment = 0;
        
        // Northern hemisphere seasonal adjustment
        if (latitude >= 0) {
            switch (month) {
                case 12: case 1: case 2: // Winter
                    baseAdjustment = -climateType.getTemperatureRange() * 0.4;
                    break;
                case 3: case 4: case 5: // Spring
                    baseAdjustment = -climateType.getTemperatureRange() * 0.1;
                    break;
                case 6: case 7: case 8: // Summer
                    baseAdjustment = climateType.getTemperatureRange() * 0.3;
                    break;
                case 9: case 10: case 11: // Autumn
                    baseAdjustment = climateType.getTemperatureRange() * 0.1;
                    break;
            }
        } else {
            // Southern hemisphere - seasons are reversed
            switch (month) {
                case 6: case 7: case 8: // Winter
                    baseAdjustment = -climateType.getTemperatureRange() * 0.4;
                    break;
                case 9: case 10: case 11: // Spring
                    baseAdjustment = -climateType.getTemperatureRange() * 0.1;
                    break;
                case 12: case 1: case 2: // Summer
                    baseAdjustment = climateType.getTemperatureRange() * 0.3;
                    break;
                case 3: case 4: case 5: // Autumn
                    baseAdjustment = climateType.getTemperatureRange() * 0.1;
                    break;
            }
        }
        
        // Add elevation adjustment
        baseAdjustment += (Double) climateData.get("elevationTempAdjustment");
        
        return baseAdjustment;
    }
    
    // Check if it's rainy season
    public boolean isRainySeason(int month) {
        @SuppressWarnings("unchecked")
        List<Integer> rainyMonths = (List<Integer>) climateData.get("rainySeasonMonths");
        return rainyMonths.contains(month);
    }
    
    // Check if it's dry season
    public boolean isDrySeason(int month) {
        @SuppressWarnings("unchecked")
        List<Integer> dryMonths = (List<Integer>) climateData.get("drySeasonMonths");
        return dryMonths.contains(month);
    }
    
    // Get precipitation probability modifier based on season
    public double getPrecipitationModifier(int month) {
        if (isRainySeason(month)) {
            return 1.5; // 50% more likely to rain
        } else if (isDrySeason(month)) {
            return 0.3; // 70% less likely to rain
        } else {
            return 1.0; // Normal precipitation
        }
    }
    
    // Calculate distance to another location (in km)
    public double distanceTo(Location other) {
        double lat1Rad = Math.toRadians(this.latitude);
        double lat2Rad = Math.toRadians(other.latitude);
        double deltaLat = Math.toRadians(other.latitude - this.latitude);
        double deltaLon = Math.toRadians(other.longitude - this.longitude);
        
        double a = Math.sin(deltaLat/2) * Math.sin(deltaLat/2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon/2) * Math.sin(deltaLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        
        return 6371 * c; // Earth's radius in km
    }
    
    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    
    public double getElevation() { return elevation; }
    public void setElevation(double elevation) { this.elevation = elevation; }
    
    public ClimateType getClimateType() { return climateType; }
    public void setClimateType(ClimateType climateType) { this.climateType = climateType; }
    
    public String getTimeZone() { return timeZone; }
    public void setTimeZone(String timeZone) { this.timeZone = timeZone; }
    
    public Map<String, Object> getClimateData() { return climateData; }
    
    @Override
    public String toString() {
        return String.format(
            "%s, %s\n" +
            "Coordinates: %.4f°, %.4f°\n" +
            "Elevation: %.0f m\n" +
            "Climate: %s\n" +
            "Time Zone: %s",
            name, country, latitude, longitude, elevation,
            climateType.getDescription(), timeZone
        );
    }
    
    public String getDetailedInfo() {
        StringBuilder info = new StringBuilder(toString());
        info.append("\n\nClimate Details:\n");
        info.append(String.format("Base Temperature: %.1f°C\n", climateType.getBaseTemperature()));
        info.append(String.format("Temperature Range: ±%.1f°C\n", climateType.getTemperatureRange()));
        info.append(String.format("Base Humidity: %.0f%%\n", climateType.getBaseHumidity()));
        info.append(String.format("Average Rainfall: %.0f mm/year\n", (Double) climateData.get("averageRainfall")));
        
        @SuppressWarnings("unchecked")
        List<Integer> rainyMonths = (List<Integer>) climateData.get("rainySeasonMonths");
        if (!rainyMonths.isEmpty()) {
            info.append("Rainy Season: ");
            for (int i = 0; i < rainyMonths.size(); i++) {
                if (i > 0) info.append(", ");
                info.append(getMonthName(rainyMonths.get(i)));
            }
            info.append("\n");
        }
        
        return info.toString();
    }
    
    private String getMonthName(int month) {
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                          "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return months[month - 1];
    }
}