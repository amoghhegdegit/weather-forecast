import java.time.LocalDateTime;
import java.time.Month;
import java.util.Random;

public class WeatherGenerator {
    private Random random;
    private double baseTemperature;
    private double temperatureVariation;
    private Weather.WeatherCondition lastCondition;
    private double lastTemperature;
    private double lastPressure;
    
    public WeatherGenerator() {
        this.random = new Random();
        this.baseTemperature = 20.0; // Default base temperature
        this.temperatureVariation = 15.0;
        this.lastCondition = Weather.WeatherCondition.SUNNY;
        this.lastTemperature = 20.0;
        this.lastPressure = 1013.25; // Standard atmospheric pressure
    }
    
    public WeatherGenerator(long seed) {
        this.random = new Random(seed);
        this.baseTemperature = 20.0;
        this.temperatureVariation = 15.0;
        this.lastCondition = Weather.WeatherCondition.SUNNY;
        this.lastTemperature = 20.0;
        this.lastPressure = 1013.25;
    }
    
    public Weather generateWeather(LocalDateTime dateTime, String location) {
        // Calculate seasonal temperature adjustment
        double seasonalTemp = calculateSeasonalTemperature(dateTime.getMonth());
        
        // Calculate daily temperature variation (cooler at night, warmer during day)
        double dailyVariation = calculateDailyTemperatureVariation(dateTime.getHour());
        
        // Generate temperature with some randomness and continuity from last reading
        double temperature = generateTemperature(seasonalTemp, dailyVariation);
        
        // Generate weather condition based on various factors
        Weather.WeatherCondition condition = generateWeatherCondition(temperature, dateTime);
        
        // Generate other weather parameters
        double humidity = generateHumidity(condition, temperature);
        double pressure = generatePressure(condition);
        double windSpeed = generateWindSpeed(condition);
        Weather.WindDirection windDirection = generateWindDirection();
        double visibility = generateVisibility(condition);
        double uvIndex = generateUVIndex(condition, dateTime);
        double precipitationChance = generatePrecipitationChance(condition);
        double precipitationAmount = generatePrecipitationAmount(condition, precipitationChance);
        
        // Update last values for continuity
        this.lastTemperature = temperature;
        this.lastCondition = condition;
        this.lastPressure = pressure;
        
        return new Weather(dateTime, condition, temperature, humidity, pressure,
                          windSpeed, windDirection, visibility, uvIndex,
                          precipitationChance, precipitationAmount);
    }
    
    private double calculateSeasonalTemperature(Month month) {
        // Simulate seasonal temperature changes
        switch (month) {
            case DECEMBER: case JANUARY: case FEBRUARY:
                return baseTemperature - 10; // Winter
            case MARCH: case APRIL: case MAY:
                return baseTemperature + 5; // Spring
            case JUNE: case JULY: case AUGUST:
                return baseTemperature + 15; // Summer
            case SEPTEMBER: case OCTOBER: case NOVEMBER:
                return baseTemperature + 2; // Autumn
            default:
                return baseTemperature;
        }
    }
    
    private double calculateDailyTemperatureVariation(int hour) {
        // Temperature is lowest around 6 AM and highest around 2 PM
        double hourAngle = (hour - 6) * Math.PI / 12.0; // Shift so minimum is at 6 AM
        return 8 * Math.sin(hourAngle); // ±8 degrees variation
    }
    
    private double generateTemperature(double seasonalTemp, double dailyVariation) {
        // Add some continuity from the last temperature
        double continuityFactor = 0.7;
        double randomVariation = (random.nextGaussian() * 3); // Random variation ±3°C
        
        double newTemp = (continuityFactor * lastTemperature) + 
                        ((1 - continuityFactor) * (seasonalTemp + dailyVariation)) + 
                        randomVariation;
        
        return Math.round(newTemp * 10.0) / 10.0; // Round to 1 decimal place
    }
    
    private Weather.WeatherCondition generateWeatherCondition(double temperature, LocalDateTime dateTime) {
        // Weather condition probability based on temperature and season
        double conditionRandom = random.nextDouble();
        
        // Cold weather conditions
        if (temperature < 0) {
            if (conditionRandom < 0.3) return Weather.WeatherCondition.SNOWY;
            if (conditionRandom < 0.6) return Weather.WeatherCondition.CLOUDY;
            if (conditionRandom < 0.8) return Weather.WeatherCondition.PARTLY_CLOUDY;
            return Weather.WeatherCondition.SUNNY;
        }
        
        // Hot weather conditions
        if (temperature > 30) {
            if (conditionRandom < 0.1) return Weather.WeatherCondition.THUNDERSTORM;
            if (conditionRandom < 0.2) return Weather.WeatherCondition.RAINY;
            if (conditionRandom < 0.4) return Weather.WeatherCondition.PARTLY_CLOUDY;
            return Weather.WeatherCondition.SUNNY;
        }
        
        // Moderate weather conditions
        // Add some persistence - weather doesn't change too rapidly
        if (lastCondition == Weather.WeatherCondition.RAINY && conditionRandom < 0.4) {
            return Weather.WeatherCondition.RAINY;
        }
        if (lastCondition == Weather.WeatherCondition.SUNNY && conditionRandom < 0.6) {
            return Weather.WeatherCondition.SUNNY;
        }
        
        // General probability distribution
        if (conditionRandom < 0.05) return Weather.WeatherCondition.THUNDERSTORM;
        if (conditionRandom < 0.15) return Weather.WeatherCondition.RAINY;
        if (conditionRandom < 0.25) return Weather.WeatherCondition.CLOUDY;
        if (conditionRandom < 0.45) return Weather.WeatherCondition.PARTLY_CLOUDY;
        if (conditionRandom < 0.75) return Weather.WeatherCondition.SUNNY;
        if (conditionRandom < 0.85) return Weather.WeatherCondition.WINDY;
        if (conditionRandom < 0.95) return Weather.WeatherCondition.FOGGY;
        return Weather.WeatherCondition.SUNNY;
    }
    
    private double generateHumidity(Weather.WeatherCondition condition, double temperature) {
        double baseHumidity;
        
        switch (condition) {
            case RAINY: case THUNDERSTORM: case FOGGY:
                baseHumidity = 80 + random.nextGaussian() * 10;
                break;
            case SNOWY:
                baseHumidity = 70 + random.nextGaussian() * 15;
                break;
            case CLOUDY: case PARTLY_CLOUDY:
                baseHumidity = 60 + random.nextGaussian() * 15;
                break;
            case SUNNY:
                baseHumidity = 45 + random.nextGaussian() * 15;
                break;
            default:
                baseHumidity = 55 + random.nextGaussian() * 20;
        }
        
        // Higher temperatures generally mean lower relative humidity
        baseHumidity -= (temperature - 20) * 0.5;
        
        return Math.max(10, Math.min(100, baseHumidity));
    }
    
    private double generatePressure(Weather.WeatherCondition condition) {
        double basePressure = 1013.25;
        double variation = 0;
        
        switch (condition) {
            case THUNDERSTORM:
                variation = -15 + random.nextGaussian() * 5;
                break;
            case RAINY:
                variation = -8 + random.nextGaussian() * 4;
                break;
            case CLOUDY:
                variation = -3 + random.nextGaussian() * 3;
                break;
            case SUNNY:
                variation = 5 + random.nextGaussian() * 3;
                break;
            default:
                variation = random.nextGaussian() * 5;
        }
        
        // Add some continuity
        double newPressure = (0.8 * lastPressure) + (0.2 * (basePressure + variation));
        return Math.round(newPressure * 10.0) / 10.0;
    }
    
    private double generateWindSpeed(Weather.WeatherCondition condition) {
        double baseSpeed;
        
        switch (condition) {
            case THUNDERSTORM:
                baseSpeed = 25 + random.nextGaussian() * 10;
                break;
            case WINDY:
                baseSpeed = 20 + random.nextGaussian() * 8;
                break;
            case RAINY:
                baseSpeed = 15 + random.nextGaussian() * 5;
                break;
            case CLOUDY: case PARTLY_CLOUDY:
                baseSpeed = 10 + random.nextGaussian() * 5;
                break;
            case SUNNY:
                baseSpeed = 5 + random.nextGaussian() * 3;
                break;
            default:
                baseSpeed = 8 + random.nextGaussian() * 4;
        }
        
        return Math.max(0, Math.round(baseSpeed * 10.0) / 10.0);
    }
    
    private Weather.WindDirection generateWindDirection() {
        Weather.WindDirection[] directions = Weather.WindDirection.values();
        return directions[random.nextInt(directions.length)];
    }
    
    private double generateVisibility(Weather.WeatherCondition condition) {
        switch (condition) {
            case FOGGY:
                return 0.5 + random.nextDouble() * 2; // 0.5-2.5 km
            case RAINY: case THUNDERSTORM:
                return 3 + random.nextDouble() * 5; // 3-8 km
            case SNOWY:
                return 2 + random.nextDouble() * 4; // 2-6 km
            case CLOUDY:
                return 8 + random.nextDouble() * 7; // 8-15 km
            default:
                return 15 + random.nextDouble() * 10; // 15-25 km
        }
    }
    
    private double generateUVIndex(Weather.WeatherCondition condition, LocalDateTime dateTime) {
        int hour = dateTime.getHour();
        Month month = dateTime.getMonth();
        
        // Base UV index based on time of day
        double baseUV = 0;
        if (hour >= 10 && hour <= 16) {
            // Peak UV hours
            baseUV = 6 + Math.sin((hour - 10) * Math.PI / 6) * 4; // 6-10 range
        } else if (hour >= 8 && hour <= 18) {
            // Moderate UV hours
            baseUV = 2 + random.nextDouble() * 3;
        }
        
        // Seasonal adjustment
        switch (month) {
            case JUNE: case JULY: case AUGUST:
                baseUV *= 1.2; // Summer boost
                break;
            case DECEMBER: case JANUARY: case FEBRUARY:
                baseUV *= 0.6; // Winter reduction
                break;
        }
        
        // Weather condition adjustment
        switch (condition) {
            case SUNNY:
                baseUV *= 1.0;
                break;
            case PARTLY_CLOUDY:
                baseUV *= 0.8;
                break;
            case CLOUDY:
                baseUV *= 0.4;
                break;
            case RAINY: case THUNDERSTORM: case SNOWY: case FOGGY:
                baseUV *= 0.2;
                break;
        }
        
        return Math.max(0, Math.round(baseUV * 10.0) / 10.0);
    }
    
    private double generatePrecipitationChance(Weather.WeatherCondition condition) {
        switch (condition) {
            case THUNDERSTORM:
                return 85 + random.nextDouble() * 15; // 85-100%
            case RAINY:
                return 70 + random.nextDouble() * 25; // 70-95%
            case SNOWY:
                return 60 + random.nextDouble() * 30; // 60-90%
            case CLOUDY:
                return 20 + random.nextDouble() * 30; // 20-50%
            case PARTLY_CLOUDY:
                return 5 + random.nextDouble() * 20; // 5-25%
            case FOGGY:
                return 10 + random.nextDouble() * 15; // 10-25%
            default:
                return random.nextDouble() * 10; // 0-10%
        }
    }
    
    private double generatePrecipitationAmount(Weather.WeatherCondition condition, double chance) {
        if (chance < 20) return 0;
        
        switch (condition) {
            case THUNDERSTORM:
                return 10 + random.nextDouble() * 40; // 10-50mm
            case RAINY:
                return 2 + random.nextDouble() * 15; // 2-17mm
            case SNOWY:
                return 5 + random.nextDouble() * 20; // 5-25mm (snow equivalent)
            case CLOUDY:
                return random.nextDouble() * 3; // 0-3mm
            default:
                return random.nextDouble() * 1; // 0-1mm
        }
    }
    
    // Setters for customization
    public void setBaseTemperature(double baseTemperature) {
        this.baseTemperature = baseTemperature;
    }
    
    public void setTemperatureVariation(double temperatureVariation) {
        this.temperatureVariation = temperatureVariation;
    }
}