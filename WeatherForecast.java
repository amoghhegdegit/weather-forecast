import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class WeatherForecast {
    private WeatherGenerator generator;
    private List<Weather> forecast;
    private String location;
    private LocalDateTime startDateTime;
    private int forecastDays;
    
    public WeatherForecast(String location) {
        this.location = location;
        this.generator = new WeatherGenerator();
        this.forecast = new ArrayList<>();
        this.startDateTime = LocalDateTime.now();
        this.forecastDays = 7; // Default 7-day forecast
    }
    
    public WeatherForecast(String location, long seed) {
        this.location = location;
        this.generator = new WeatherGenerator(seed);
        this.forecast = new ArrayList<>();
        this.startDateTime = LocalDateTime.now();
        this.forecastDays = 7;
    }
    
    // Generate hourly forecast for specified number of days
    public List<Weather> generateHourlyForecast(int days) {
        this.forecastDays = days;
        forecast.clear();
        
        LocalDateTime currentTime = startDateTime;
        
        // Adjust generator settings based on location
        adjustGeneratorForLocation();
        
        // Generate hourly weather data
        for (int day = 0; day < days; day++) {
            for (int hour = 0; hour < 24; hour++) {
                Weather weather = generator.generateWeather(currentTime, location);
                forecast.add(weather);
                currentTime = currentTime.plusHours(1);
            }
        }
        
        return new ArrayList<>(forecast);
    }
    
    // Generate daily forecast (one reading per day at noon)
    public List<Weather> generateDailyForecast(int days) {
        this.forecastDays = days;
        List<Weather> dailyForecast = new ArrayList<>();
        
        LocalDateTime currentTime = startDateTime.withHour(12).withMinute(0).withSecond(0);
        
        adjustGeneratorForLocation();
        
        for (int day = 0; day < days; day++) {
            Weather weather = generator.generateWeather(currentTime, location);
            dailyForecast.add(weather);
            currentTime = currentTime.plusDays(1);
        }
        
        return dailyForecast;
    }
    
    // Generate current weather
    public Weather getCurrentWeather() {
        adjustGeneratorForLocation();
        return generator.generateWeather(LocalDateTime.now(), location);
    }
    
    // Get weather for specific date and time
    public Weather getWeatherAt(LocalDateTime dateTime) {
        adjustGeneratorForLocation();
        return generator.generateWeather(dateTime, location);
    }
    
    // Get daily summary from hourly data
    public List<DailySummary> getDailySummaries(int days) {
        List<Weather> hourlyData = generateHourlyForecast(days);
        List<DailySummary> summaries = new ArrayList<>();
        
        for (int day = 0; day < days; day++) {
            List<Weather> dayData = new ArrayList<>();
            
            // Extract 24 hours of data for this day
            for (int hour = 0; hour < 24; hour++) {
                int index = day * 24 + hour;
                if (index < hourlyData.size()) {
                    dayData.add(hourlyData.get(index));
                }
            }
            
            if (!dayData.isEmpty()) {
                summaries.add(new DailySummary(dayData));
            }
        }
        
        return summaries;
    }
    
    // Adjust generator settings based on location
    private void adjustGeneratorForLocation() {
        String locationLower = location.toLowerCase();
        
        // Simulate different climate zones
        if (locationLower.contains("tropical") || locationLower.contains("miami") || 
            locationLower.contains("hawaii") || locationLower.contains("singapore")) {
            generator.setBaseTemperature(28.0);
            generator.setTemperatureVariation(8.0);
        } else if (locationLower.contains("arctic") || locationLower.contains("alaska") || 
                   locationLower.contains("siberia") || locationLower.contains("antarctica")) {
            generator.setBaseTemperature(-10.0);
            generator.setTemperatureVariation(20.0);
        } else if (locationLower.contains("desert") || locationLower.contains("sahara") || 
                   locationLower.contains("arizona") || locationLower.contains("nevada")) {
            generator.setBaseTemperature(35.0);
            generator.setTemperatureVariation(25.0);
        } else if (locationLower.contains("mountain") || locationLower.contains("denver") || 
                   locationLower.contains("tibet") || locationLower.contains("alps")) {
            generator.setBaseTemperature(10.0);
            generator.setTemperatureVariation(18.0);
        } else if (locationLower.contains("coastal") || locationLower.contains("california") || 
                   locationLower.contains("mediterranean")) {
            generator.setBaseTemperature(22.0);
            generator.setTemperatureVariation(12.0);
        } else {
            // Default temperate climate
            generator.setBaseTemperature(20.0);
            generator.setTemperatureVariation(15.0);
        }
    }
    
    // Get weather trend analysis
    public WeatherTrend getWeatherTrend(int days) {
        List<Weather> dailyData = generateDailyForecast(days);
        return new WeatherTrend(dailyData);
    }
    
    // Getters and setters
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }
    
    public int getForecastDays() { return forecastDays; }
    
    // Inner class for daily weather summary
    public static class DailySummary {
        private LocalDateTime date;
        private double minTemperature;
        private double maxTemperature;
        private double avgTemperature;
        private Weather.WeatherCondition dominantCondition;
        private double totalPrecipitation;
        private double maxWindSpeed;
        private double avgHumidity;
        private double avgPressure;
        private Weather morningWeather;
        private Weather afternoonWeather;
        private Weather eveningWeather;
        
        public DailySummary(List<Weather> dayData) {
            if (dayData.isEmpty()) return;
            
            this.date = dayData.get(0).getDateTime().toLocalDate().atStartOfDay();
            
            // Calculate temperature statistics
            double tempSum = 0;
            double minTemp = Double.MAX_VALUE;
            double maxTemp = Double.MIN_VALUE;
            
            // Calculate other statistics
            double precipSum = 0;
            double maxWind = 0;
            double humiditySum = 0;
            double pressureSum = 0;
            
            // Count weather conditions
            int[] conditionCounts = new int[Weather.WeatherCondition.values().length];
            
            for (Weather weather : dayData) {
                double temp = weather.getTemperature();
                tempSum += temp;
                minTemp = Math.min(minTemp, temp);
                maxTemp = Math.max(maxTemp, temp);
                
                precipSum += weather.getPrecipitationAmount();
                maxWind = Math.max(maxWind, weather.getWindSpeed());
                humiditySum += weather.getHumidity();
                pressureSum += weather.getPressure();
                
                conditionCounts[weather.getCondition().ordinal()]++;
                
                // Store specific time periods
                int hour = weather.getDateTime().getHour();
                if (hour == 8) morningWeather = weather;
                else if (hour == 14) afternoonWeather = weather;
                else if (hour == 20) eveningWeather = weather;
            }
            
            this.minTemperature = minTemp;
            this.maxTemperature = maxTemp;
            this.avgTemperature = tempSum / dayData.size();
            this.totalPrecipitation = precipSum;
            this.maxWindSpeed = maxWind;
            this.avgHumidity = humiditySum / dayData.size();
            this.avgPressure = pressureSum / dayData.size();
            
            // Find dominant weather condition
            int maxCount = 0;
            int dominantIndex = 0;
            for (int i = 0; i < conditionCounts.length; i++) {
                if (conditionCounts[i] > maxCount) {
                    maxCount = conditionCounts[i];
                    dominantIndex = i;
                }
            }
            this.dominantCondition = Weather.WeatherCondition.values()[dominantIndex];
        }
        
        // Getters
        public LocalDateTime getDate() { return date; }
        public double getMinTemperature() { return minTemperature; }
        public double getMaxTemperature() { return maxTemperature; }
        public double getAvgTemperature() { return avgTemperature; }
        public Weather.WeatherCondition getDominantCondition() { return dominantCondition; }
        public double getTotalPrecipitation() { return totalPrecipitation; }
        public double getMaxWindSpeed() { return maxWindSpeed; }
        public double getAvgHumidity() { return avgHumidity; }
        public double getAvgPressure() { return avgPressure; }
        public Weather getMorningWeather() { return morningWeather; }
        public Weather getAfternoonWeather() { return afternoonWeather; }
        public Weather getEveningWeather() { return eveningWeather; }
        
        @Override
        public String toString() {
            return String.format(
                "%s %s %s\n" +
                "Temperature: %.1f°C to %.1f°C (avg: %.1f°C)\n" +
                "Condition: %s\n" +
                "Precipitation: %.1f mm\n" +
                "Max Wind: %.1f km/h\n" +
                "Avg Humidity: %.0f%%\n" +
                "Avg Pressure: %.1f hPa",
                date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
                dominantCondition.getIcon(),
                dominantCondition.getDescription(),
                minTemperature, maxTemperature, avgTemperature,
                dominantCondition.getDescription(),
                totalPrecipitation, maxWindSpeed,
                avgHumidity, avgPressure
            );
        }
    }
    
    // Inner class for weather trend analysis
    public static class WeatherTrend {
        private boolean temperatureRising;
        private boolean pressureRising;
        private double avgTemperatureChange;
        private double avgPressureChange;
        private String trendDescription;
        
        public WeatherTrend(List<Weather> weatherData) {
            if (weatherData.size() < 2) {
                trendDescription = "Insufficient data for trend analysis";
                return;
            }
            
            // Calculate temperature and pressure trends
            double tempChange = 0;
            double pressureChange = 0;
            int validComparisons = 0;
            
            for (int i = 1; i < weatherData.size(); i++) {
                tempChange += weatherData.get(i).getTemperature() - weatherData.get(i-1).getTemperature();
                pressureChange += weatherData.get(i).getPressure() - weatherData.get(i-1).getPressure();
                validComparisons++;
            }
            
            this.avgTemperatureChange = tempChange / validComparisons;
            this.avgPressureChange = pressureChange / validComparisons;
            this.temperatureRising = avgTemperatureChange > 0;
            this.pressureRising = avgPressureChange > 0;
            
            // Generate trend description
            generateTrendDescription();
        }
        
        private void generateTrendDescription() {
            StringBuilder desc = new StringBuilder();
            
            if (Math.abs(avgTemperatureChange) > 0.5) {
                desc.append(temperatureRising ? "Warming trend" : "Cooling trend");
            } else {
                desc.append("Stable temperatures");
            }
            
            desc.append(", ");
            
            if (Math.abs(avgPressureChange) > 1.0) {
                desc.append(pressureRising ? "rising pressure" : "falling pressure");
            } else {
                desc.append("stable pressure");
            }
            
            // Add weather implications
            if (!pressureRising && avgPressureChange < -2.0) {
                desc.append(" (stormy weather likely)");
            } else if (pressureRising && avgPressureChange > 2.0) {
                desc.append(" (clear weather likely)");
            }
            
            this.trendDescription = desc.toString();
        }
        
        // Getters
        public boolean isTemperatureRising() { return temperatureRising; }
        public boolean isPressureRising() { return pressureRising; }
        public double getAvgTemperatureChange() { return avgTemperatureChange; }
        public double getAvgPressureChange() { return avgPressureChange; }
        public String getTrendDescription() { return trendDescription; }
        
        @Override
        public String toString() {
            return String.format(
                "Weather Trend Analysis:\n" +
                "Temperature: %s (%.2f°C/day)\n" +
                "Pressure: %s (%.2f hPa/day)\n" +
                "Summary: %s",
                temperatureRising ? "Rising" : "Falling", avgTemperatureChange,
                pressureRising ? "Rising" : "Falling", avgPressureChange,
                trendDescription
            );
        }
    }
}