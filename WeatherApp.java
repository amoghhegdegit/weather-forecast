import java.time.LocalDateTime;
import java.util.List;

public class WeatherApp {
    private WeatherUI ui;
    private WeatherForecast forecast;
    private Location currentLocation;
    private boolean running;
    
    public WeatherApp() {
        this.ui = new WeatherUI();
        this.currentLocation = Location.getPredefinedLocation("new york"); // Default location
        this.forecast = new WeatherForecast(currentLocation.getName());
        this.running = true;
    }
    
    public static void main(String[] args) {
        WeatherApp app = new WeatherApp();
        app.run();
    }
    
    public void run() {
        ui.displayWelcome();
        ui.displayInfo("Welcome to the Dynamic Weather Forecast System!");
        ui.displayInfo("Current location: " + currentLocation.getName() + ", " + currentLocation.getCountry());
        ui.pauseForUser();
        
        while (running) {
            try {
                showMainMenu();
            } catch (Exception e) {
                ui.displayError("An unexpected error occurred: " + e.getMessage());
                ui.pauseForUser();
            }
        }
        
        ui.displaySuccess("Thank you for using the Weather Forecast System!");
        ui.close();
    }
    
    private void showMainMenu() {
        ui.displayMainMenu();
        int choice = ui.getUserChoice();
        
        switch (choice) {
            case 1:
                showCurrentWeather();
                break;
            case 2:
                showDailyForecast();
                break;
            case 3:
                showHourlyForecast();
                break;
            case 4:
                showWeatherTrends();
                break;
            case 5:
                changeLocation();
                break;
            case 6:
                showLocationInfo();
                break;
            case 7:
                showAvailableLocations();
                break;
            case 8:
                exitApplication();
                break;
            default:
                ui.displayError("Invalid choice! Please enter a number between 1 and 8.");
                ui.pauseForUser();
        }
    }
    
    private void showCurrentWeather() {
        try {
            ui.displayInfo("Generating current weather data...");
            Weather currentWeather = forecast.getCurrentWeather();
            ui.displayCurrentWeather(currentWeather, currentLocation);
            
            // Show additional options
            System.out.println();
            System.out.println("Additional Options:");
            System.out.println("1. Refresh weather");
            System.out.println("2. Show weather at specific time");
            System.out.println("3. Return to main menu");
            System.out.print("Choose an option (1-3): ");
            
            int choice = ui.getUserChoice();
            switch (choice) {
                case 1:
                    showCurrentWeather(); // Refresh
                    break;
                case 2:
                    showWeatherAtSpecificTime();
                    break;
                case 3:
                default:
                    return; // Return to main menu
            }
        } catch (Exception e) {
            ui.displayError("Failed to generate current weather: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void showWeatherAtSpecificTime() {
        try {
            System.out.println();
            ui.displayInfo("Enter date and time (or press Enter for current time):");
            String dateInput = ui.getUserInput("Date (YYYY-MM-DD): ");
            String timeInput = ui.getUserInput("Time (HH:MM): ");
            
            LocalDateTime targetTime;
            if (dateInput.isEmpty() || timeInput.isEmpty()) {
                targetTime = LocalDateTime.now();
            } else {
                try {
                    targetTime = LocalDateTime.parse(dateInput + "T" + timeInput);
                } catch (Exception e) {
                    ui.displayError("Invalid date/time format. Using current time.");
                    targetTime = LocalDateTime.now();
                }
            }
            
            Weather weather = forecast.getWeatherAt(targetTime);
            ui.displayCurrentWeather(weather, currentLocation);
            ui.pauseForUser();
        } catch (Exception e) {
            ui.displayError("Failed to get weather for specified time: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void showDailyForecast() {
        try {
            ui.displayInfo("Generating 7-day forecast...");
            
            // Ask for number of days
            System.out.print("Enter number of days (1-14, default 7): ");
            int days = ui.getUserChoice();
            if (days < 1 || days > 14) {
                days = 7;
                ui.displayInfo("Using default 7-day forecast.");
            }
            
            List<WeatherForecast.DailySummary> dailyForecast = forecast.getDailySummaries(days);
            ui.displayDailyForecast(dailyForecast, currentLocation);
            ui.pauseForUser();
        } catch (Exception e) {
            ui.displayError("Failed to generate daily forecast: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void showHourlyForecast() {
        try {
            ui.displayInfo("Generating 24-hour forecast...");
            
            // Ask for number of hours
            System.out.print("Enter number of hours (1-72, default 24): ");
            int hours = ui.getUserChoice();
            if (hours < 1 || hours > 72) {
                hours = 24;
                ui.displayInfo("Using default 24-hour forecast.");
            }
            
            int days = (hours + 23) / 24; // Convert hours to days (rounded up)
            List<Weather> hourlyForecast = forecast.generateHourlyForecast(days);
            
            // Limit to requested hours
            if (hourlyForecast.size() > hours) {
                hourlyForecast = hourlyForecast.subList(0, hours);
            }
            
            ui.displayHourlyForecast(hourlyForecast, currentLocation);
            ui.pauseForUser();
        } catch (Exception e) {
            ui.displayError("Failed to generate hourly forecast: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void showWeatherTrends() {
        try {
            ui.displayInfo("Analyzing weather trends...");
            
            // Ask for analysis period
            System.out.print("Enter number of days for trend analysis (3-14, default 7): ");
            int days = ui.getUserChoice();
            if (days < 3 || days > 14) {
                days = 7;
                ui.displayInfo("Using default 7-day analysis period.");
            }
            
            WeatherForecast.WeatherTrend trend = forecast.getWeatherTrend(days);
            ui.displayWeatherTrend(trend);
            
            // Show additional trend information
            System.out.println();
            ui.displayInfo("Trend analysis is based on " + days + " days of forecasted data.");
            ui.displayInfo("This helps predict general weather patterns and changes.");
            
            ui.pauseForUser();
        } catch (Exception e) {
            ui.displayError("Failed to analyze weather trends: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void changeLocation() {
        try {
            ui.displayInfo("Current location: " + currentLocation.getName() + ", " + currentLocation.getCountry());
            System.out.println();
            
            String locationName = ui.getUserInput("Enter new location name (or 'list' to see available locations): ");
            
            if (locationName.equalsIgnoreCase("list")) {
                showAvailableLocations();
                locationName = ui.getUserInput("Enter location name: ");
            }
            
            if (locationName.trim().isEmpty()) {
                ui.displayError("Location name cannot be empty.");
                ui.pauseForUser();
                return;
            }
            
            // Try to find predefined location first
            Location newLocation = Location.getPredefinedLocation(locationName);
            
            if (newLocation != null) {
                currentLocation = newLocation;
                forecast = new WeatherForecast(currentLocation.getName());
                ui.displaySuccess("Location changed to: " + currentLocation.getName() + ", " + currentLocation.getCountry());
            } else {
                // Create custom location
                ui.displayInfo("Location not found in predefined list. Creating custom location...");
                
                String country = ui.getUserInput("Enter country: ");
                if (country.trim().isEmpty()) country = "Unknown";
                
                // Use default coordinates for custom locations
                currentLocation = new Location(locationName, country, 40.0, 0.0);
                forecast = new WeatherForecast(currentLocation.getName());
                ui.displaySuccess("Custom location created: " + currentLocation.getName() + ", " + currentLocation.getCountry());
                ui.displayInfo("Note: Custom locations use default climate settings.");
            }
            
            ui.pauseForUser();
        } catch (Exception e) {
            ui.displayError("Failed to change location: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void showLocationInfo() {
        try {
            ui.displayLocationInfo(currentLocation);
            
            // Show additional location options
            System.out.println();
            System.out.println("Additional Options:");
            System.out.println("1. Compare with another location");
            System.out.println("2. Show climate statistics");
            System.out.println("3. Return to main menu");
            System.out.print("Choose an option (1-3): ");
            
            int choice = ui.getUserChoice();
            switch (choice) {
                case 1:
                    compareLocations();
                    break;
                case 2:
                    showClimateStatistics();
                    break;
                case 3:
                default:
                    return;
            }
        } catch (Exception e) {
            ui.displayError("Failed to show location information: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void compareLocations() {
        try {
            String otherLocationName = ui.getUserInput("Enter location to compare with: ");
            Location otherLocation = Location.getPredefinedLocation(otherLocationName);
            
            if (otherLocation == null) {
                ui.displayError("Location not found. Please use a predefined location.");
                ui.pauseForUser();
                return;
            }
            
            System.out.println();
            ui.displayInfo("LOCATION COMPARISON");
            System.out.println("===============================================================");
            
            System.out.println("Current Location:");
            System.out.println(currentLocation.toString());
            System.out.println();
            
            System.out.println("Comparison Location:");
            System.out.println(otherLocation.toString());
            System.out.println();
            
            double distance = currentLocation.distanceTo(otherLocation);
            System.out.printf("Distance: %.0f km\n", distance);
            
            // Generate weather for both locations
            WeatherForecast otherForecast = new WeatherForecast(otherLocation.getName());
            Weather currentWeather = forecast.getCurrentWeather();
            Weather otherWeather = otherForecast.getCurrentWeather();
            
            System.out.println();
            System.out.printf("Temperature difference: %.1f°C\n", 
                            Math.abs(currentWeather.getTemperature() - otherWeather.getTemperature()));
            System.out.printf("Humidity difference: %.0f%%\n", 
                            Math.abs(currentWeather.getHumidity() - otherWeather.getHumidity()));
            
            ui.pauseForUser();
        } catch (Exception e) {
            ui.displayError("Failed to compare locations: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void showClimateStatistics() {
        try {
            System.out.println();
            ui.displayInfo("CLIMATE STATISTICS FOR " + currentLocation.getName().toUpperCase());
            System.out.println("===============================================================");
            
            Location.ClimateType climate = currentLocation.getClimateType();
            System.out.printf("Base Temperature: %.1f°C\n", climate.getBaseTemperature());
            System.out.printf("Temperature Range: +/-%.1f°C\n", climate.getTemperatureRange());
            System.out.printf("Base Humidity: %.0f%%\n", climate.getBaseHumidity());
            
            // Show seasonal information
            System.out.println();
            System.out.println("SEASONAL INFORMATION:");
            String[] seasons = {"Winter", "Spring", "Summer", "Autumn"};
            int[] seasonMonths = {1, 4, 7, 10}; // Representative months
            
            for (int i = 0; i < seasons.length; i++) {
                double tempAdjustment = currentLocation.getSeasonalTemperatureAdjustment(seasonMonths[i]);
                double expectedTemp = climate.getBaseTemperature() + tempAdjustment;
                System.out.printf("%-8s: %.1f°C (adjustment: %+.1f°C)\n", 
                                seasons[i], expectedTemp, tempAdjustment);
            }
            
            ui.pauseForUser();
        } catch (Exception e) {
            ui.displayError("Failed to show climate statistics: " + e.getMessage());
            ui.pauseForUser();
        }
    }
    
    private void showAvailableLocations() {
        ui.displayAvailableLocations();
        ui.pauseForUser();
    }
    
    private void exitApplication() {
        ui.displayInfo("Are you sure you want to exit? (y/n): ");
        String confirmation = ui.getUserInput("").toLowerCase();
        
        if (confirmation.equals("y") || confirmation.equals("yes")) {
            running = false;
        }
    }
    
    // Utility method to handle application errors gracefully
    private void handleError(String operation, Exception e) {
        ui.displayError("Failed to " + operation + ": " + e.getMessage());
        ui.displayInfo("Please try again or contact support if the problem persists.");
        ui.pauseForUser();
    }
    
    // Method to get application information
    public void showAbout() {
        System.out.println();
        ui.displayInfo("ABOUT WEATHER FORECAST SYSTEM");
        System.out.println("===============================================================");
        System.out.println("Dynamic Weather Forecast System v1.0");
        System.out.println("Developed in Java");
        System.out.println("Features:");
        System.out.println("   - Real-time weather simulation");
        System.out.println("   - 7-day and hourly forecasts");
        System.out.println("   - Multiple climate zones");
        System.out.println("   - Weather trend analysis");
        System.out.println("   - No external API required");
        System.out.println("All weather data is dynamically generated using algorithms");
        System.out.println("   that simulate realistic weather patterns and conditions.");
        ui.pauseForUser();
    }
}