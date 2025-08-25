import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Weather {
    // Enums for different weather aspects
    public enum WeatherCondition {
        SUNNY("Sunny", "Clear skies"),
        PARTLY_CLOUDY("Partly Cloudy", "Partly cloudy"),
        CLOUDY("Cloudy", "Overcast"),
        RAINY("Rainy", "Rain"),
        THUNDERSTORM("Thunderstorm", "Thunderstorm"),
        SNOWY("Snowy", "Snow"),
        FOGGY("Foggy", "Fog"),
        WINDY("Windy", "Windy");
        
        private final String icon;
        private final String description;
        
        WeatherCondition(String icon, String description) {
            this.icon = icon;
            this.description = description;
        }
        
        public String getIcon() { return icon; }
        public String getDescription() { return description; }
    }
    
    public enum WindDirection {
        NORTH("N"), NORTHEAST("NE"), EAST("E"), SOUTHEAST("SE"),
        SOUTH("S"), SOUTHWEST("SW"), WEST("W"), NORTHWEST("NW");
        
        private final String abbreviation;
        
        WindDirection(String abbreviation) {
            this.abbreviation = abbreviation;
        }
        
        public String getAbbreviation() { return abbreviation; }
    }
    
    // Weather data fields
    private LocalDateTime dateTime;
    private WeatherCondition condition;
    private double temperature; // in Celsius
    private double humidity; // percentage (0-100)
    private double pressure; // in hPa
    private double windSpeed; // in km/h
    private WindDirection windDirection;
    private double visibility; // in km
    private double uvIndex; // 0-11+
    private double precipitationChance; // percentage (0-100)
    private double precipitationAmount; // in mm
    
    // Constructor
    public Weather(LocalDateTime dateTime, WeatherCondition condition, 
                   double temperature, double humidity, double pressure,
                   double windSpeed, WindDirection windDirection, 
                   double visibility, double uvIndex, 
                   double precipitationChance, double precipitationAmount) {
        this.dateTime = dateTime;
        this.condition = condition;
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.visibility = visibility;
        this.uvIndex = uvIndex;
        this.precipitationChance = precipitationChance;
        this.precipitationAmount = precipitationAmount;
    }
    
    // Getters and Setters
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    
    public WeatherCondition getCondition() { return condition; }
    public void setCondition(WeatherCondition condition) { this.condition = condition; }
    
    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }
    
    public double getHumidity() { return humidity; }
    public void setHumidity(double humidity) { this.humidity = humidity; }
    
    public double getPressure() { return pressure; }
    public void setPressure(double pressure) { this.pressure = pressure; }
    
    public double getWindSpeed() { return windSpeed; }
    public void setWindSpeed(double windSpeed) { this.windSpeed = windSpeed; }
    
    public WindDirection getWindDirection() { return windDirection; }
    public void setWindDirection(WindDirection windDirection) { this.windDirection = windDirection; }
    
    public double getVisibility() { return visibility; }
    public void setVisibility(double visibility) { this.visibility = visibility; }
    
    public double getUvIndex() { return uvIndex; }
    public void setUvIndex(double uvIndex) { this.uvIndex = uvIndex; }
    
    public double getPrecipitationChance() { return precipitationChance; }
    public void setPrecipitationChance(double precipitationChance) { this.precipitationChance = precipitationChance; }
    
    public double getPrecipitationAmount() { return precipitationAmount; }
    public void setPrecipitationAmount(double precipitationAmount) { this.precipitationAmount = precipitationAmount; }
    
    // Utility methods
    public double getTemperatureInFahrenheit() {
        return (temperature * 9.0 / 5.0) + 32.0;
    }
    
    public double getWindSpeedInMph() {
        return windSpeed * 0.621371;
    }
    
    public String getFormattedDateTime() {
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
    
    public String getFormattedDate() {
        return dateTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
    }
    
    public String getFormattedTime() {
        return dateTime.format(DateTimeFormatter.ofPattern("HH:mm"));
    }
    
    @Override
    public String toString() {
        return String.format(
            "Weather [%s] %s %s\n" +
            "Temperature: %.1f°C (%.1f°F)\n" +
            "Condition: %s %s\n" +
            "Humidity: %.0f%%\n" +
            "Pressure: %.1f hPa\n" +
            "Wind: %.1f km/h %s\n" +
            "Visibility: %.1f km\n" +
            "UV Index: %.1f\n" +
            "Precipitation: %.0f%% chance, %.1f mm",
            getFormattedDate(), getFormattedTime(), condition.getIcon(),
            temperature, getTemperatureInFahrenheit(),
            condition.getIcon(), condition.getDescription(),
            humidity, pressure,
            windSpeed, windDirection.getAbbreviation(),
            visibility, uvIndex,
            precipitationChance, precipitationAmount
        );
    }
}