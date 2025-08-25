import java.util.List;
import java.util.Scanner;
import java.time.format.DateTimeFormatter;

public class WeatherUI {
    private Scanner scanner;
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";
    private static final String MAGENTA = "\u001B[35m";
    
    public WeatherUI() {
        this.scanner = new Scanner(System.in);
    }
    
    public void displayWelcome() {
        clearScreen();
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                    " + BOLD + CYAN + "WEATHER FORECAST SYSTEM" + RESET + "                    " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                                                              " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "           " + GREEN + "Dynamic Weather Simulation - No API Required!" + RESET + "           " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println();
    }
    
    public void displayMainMenu() {
        System.out.println(BOLD + "MAIN MENU" + RESET);
        System.out.println("=======================================");
        System.out.println("1. Current Weather");
        System.out.println("2. Daily Forecast (7 days)");
        System.out.println("3. Hourly Forecast (24 hours)");
        System.out.println("4. Weather Trends");
        System.out.println("5. Change Location");
        System.out.println("6. Location Information");
        System.out.println("7. Available Locations");
        System.out.println("8. Exit");
        System.out.println("=======================================");
        System.out.print("Enter your choice (1-8): ");
    }
    
    public int getUserChoice() {
        try {
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            return choice;
        } catch (Exception e) {
            scanner.nextLine(); // Clear invalid input
            return -1;
        }
    }
    
    public String getUserInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    public void displayCurrentWeather(Weather weather, Location location) {
        clearScreen();
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                    " + BOLD + GREEN + "CURRENT WEATHER" + RESET + "                    " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println();
        
        // Location info
        System.out.println(BOLD + "Location: " + RESET + CYAN + location.getName() + ", " + location.getCountry() + RESET);
        System.out.println(BOLD + "Time: " + RESET + weather.getFormattedDateTime());
        System.out.println();
        
        // Main weather display
        String tempColor = getTemperatureColor(weather.getTemperature());
        System.out.println("+-------------------------------------------------------------+");
        System.out.println("|  " + weather.getCondition().getIcon() + "  " + BOLD + weather.getCondition().getDescription() + RESET + 
                          String.format("%" + (50 - weather.getCondition().getDescription().length()) + "s", "") + "|");
        System.out.println("|                                                             |");
        System.out.println(String.format("|     " + BOLD + tempColor + "%.1f°C" + RESET + " (" + tempColor + "%.1f°F" + RESET + ")" +
                          "%" + (40 - String.format("%.1f°C (%.1f°F)", weather.getTemperature(), weather.getTemperatureInFahrenheit()).length()) + "s" + "|",
                          weather.getTemperature(), weather.getTemperatureInFahrenheit(), ""));
        System.out.println("+-------------------------------------------------------------+");
        System.out.println();
        
        // Detailed information in two columns
        System.out.println(BOLD + "DETAILED INFORMATION" + RESET);
        System.out.println("===============================================================");
        
        String leftColumn = String.format(
            "Humidity:      %s%.0f%%" + RESET + "\n" +
            "Wind:         %s%.1f km/h %s" + RESET + "\n" +
            "Visibility:   %s%.1f km" + RESET + "\n" +
            "UV Index:     %s%.1f" + RESET,
            getHumidityColor(weather.getHumidity()), weather.getHumidity(),
            getWindColor(weather.getWindSpeed()), weather.getWindSpeed(), weather.getWindDirection().getAbbreviation(),
            getVisibilityColor(weather.getVisibility()), weather.getVisibility(),
            getUVColor(weather.getUvIndex()), weather.getUvIndex()
        );
        
        String rightColumn = String.format(
            "Pressure:     %s%.1f hPa" + RESET + "\n" +
            "Precipitation: %s%.0f%% chance" + RESET + "\n" +
            "Amount:        %s%.1f mm" + RESET + "\n" +
            "Feels like:   %s%.1f°C" + RESET,
            getPressureColor(weather.getPressure()), weather.getPressure(),
            getPrecipitationColor(weather.getPrecipitationChance()), weather.getPrecipitationChance(),
            weather.getPrecipitationAmount() > 0 ? BLUE : RESET, weather.getPrecipitationAmount(),
            tempColor, calculateFeelsLike(weather.getTemperature(), weather.getHumidity(), weather.getWindSpeed())
        );
        
        String[] leftLines = leftColumn.split("\n");
        String[] rightLines = rightColumn.split("\n");
        
        for (int i = 0; i < Math.max(leftLines.length, rightLines.length); i++) {
            String left = i < leftLines.length ? leftLines[i] : "";
            String right = i < rightLines.length ? rightLines[i] : "";
            System.out.printf("%-40s %s%n", left, right);
        }
        
        System.out.println();
        displayWeatherAdvice(weather);
    }
    
    public void displayDailyForecast(List<WeatherForecast.DailySummary> forecast, Location location) {
        clearScreen();
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                   " + BOLD + GREEN + "7-DAY FORECAST" + RESET + "                    " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println();
        System.out.println(BOLD + "Location: " + RESET + CYAN + location.getName() + ", " + location.getCountry() + RESET);
        System.out.println();
        
        System.out.println("+-------------+-----+--------------+-------------+--------------+");
        System.out.println("|    Date     |     | Temperature  | Condition   | Precipitation|");
        System.out.println("+-------------+-----+--------------+-------------+--------------+");
        
        for (WeatherForecast.DailySummary day : forecast) {
            String tempColor = getTemperatureColor(day.getAvgTemperature());
            String precipColor = getPrecipitationColor(day.getTotalPrecipitation());
            
            System.out.printf("| %-11s | %s | %s%4.0f°C-%2.0f°C" + RESET + " | %-11s | %s%8.1f mm" + RESET + " |%n",
                day.getDate().format(DateTimeFormatter.ofPattern("MMM dd")),
                day.getDominantCondition().getIcon(),
                tempColor, day.getMinTemperature(), day.getMaxTemperature(),
                day.getDominantCondition().getDescription().substring(0, Math.min(11, day.getDominantCondition().getDescription().length())),
                precipColor, day.getTotalPrecipitation()
            );
        }
        
        System.out.println("+-------------+-----+--------------+-------------+--------------+");
        System.out.println();
        
        // Weekly summary
        displayWeeklySummary(forecast);
    }
    
    public void displayHourlyForecast(List<Weather> forecast, Location location) {
        clearScreen();
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                  " + BOLD + GREEN + "24-HOUR FORECAST" + RESET + "                  " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println();
        System.out.println(BOLD + "Location: " + RESET + CYAN + location.getName() + ", " + location.getCountry() + RESET);
        System.out.println();
        
        System.out.println("+------+-----+---------+-------------+------+---------+----------+");
        System.out.println("| Time |     |  Temp   | Condition   | Wind | Humid.  | Precip.  |");
        System.out.println("+------+-----+---------+-------------+------+---------+----------+");
        
        for (int i = 0; i < Math.min(24, forecast.size()); i++) {
            Weather weather = forecast.get(i);
            String tempColor = getTemperatureColor(weather.getTemperature());
            String windColor = getWindColor(weather.getWindSpeed());
            String humidColor = getHumidityColor(weather.getHumidity());
            String precipColor = getPrecipitationColor(weather.getPrecipitationChance());
            
            System.out.printf("| %s | %s | %s%5.1f°C" + RESET + " | %-11s | %s%4.0f" + RESET + " | %s%6.0f%%" + RESET + " | %s%7.0f%%" + RESET + " |%n",
                weather.getFormattedTime(),
                weather.getCondition().getIcon(),
                tempColor, weather.getTemperature(),
                weather.getCondition().getDescription().substring(0, Math.min(11, weather.getCondition().getDescription().length())),
                windColor, weather.getWindSpeed(),
                humidColor, weather.getHumidity(),
                precipColor, weather.getPrecipitationChance()
            );
        }
        
        System.out.println("+------+-----+---------+-------------+------+---------+----------+");
        System.out.println();
    }
    
    public void displayWeatherTrend(WeatherForecast.WeatherTrend trend) {
        clearScreen();
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                   " + BOLD + GREEN + "WEATHER TRENDS" + RESET + "                   " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "================================================================" + RESET);
        System.out.println();
        
        System.out.println(BOLD + "TREND ANALYSIS" + RESET);
        System.out.println("===============================================================");
        System.out.println();
        
        // Temperature trend
        String tempTrendIcon = trend.isTemperatureRising() ? "Rising" : "Falling";
        String tempTrendColor = trend.isTemperatureRising() ? RED : BLUE;
        System.out.println(tempTrendIcon + " " + BOLD + "Temperature Trend: " + RESET + tempTrendColor + 
                          (trend.isTemperatureRising() ? "Rising" : "Falling") + RESET + 
                          String.format(" (%.2f°C/day)", trend.getAvgTemperatureChange()));
        
        // Pressure trend
        String pressureTrendIcon = trend.isPressureRising() ? "Rising" : "Falling";
        String pressureTrendColor = trend.isPressureRising() ? GREEN : YELLOW;
        System.out.println(pressureTrendIcon + " " + BOLD + "Pressure Trend: " + RESET + pressureTrendColor + 
                          (trend.isPressureRising() ? "Rising" : "Falling") + RESET + 
                          String.format(" (%.2f hPa/day)", trend.getAvgPressureChange()));
        
        System.out.println();
        System.out.println(BOLD + "FORECAST SUMMARY" + RESET);
        System.out.println("===============================================================");
        System.out.println("Trend: " + trend.getTrendDescription());
        System.out.println();
    }
    
    public void displayLocationInfo(Location location) {
        clearScreen();
        System.out.println(BOLD + BLUE + "+==============================================================+" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                  " + BOLD + GREEN + "LOCATION INFORMATION" + RESET + "                 " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "+==============================================================+" + RESET);
        System.out.println();
        
        System.out.println(location.getDetailedInfo());
        System.out.println();
    }
    
    public void displayAvailableLocations() {
        clearScreen();
        System.out.println(BOLD + BLUE + "+==============================================================+" + RESET);
        System.out.println(BOLD + BLUE + "|" + RESET + "                 " + BOLD + GREEN + "AVAILABLE LOCATIONS" + RESET + "                 " + BOLD + BLUE + "|" + RESET);
        System.out.println(BOLD + BLUE + "+==============================================================+" + RESET);
        System.out.println();
        
        String[] locations = Location.getAvailableLocations();
        System.out.println(BOLD + "PREDEFINED LOCATIONS:" + RESET);
        System.out.println("===============================================================");
        
        int columns = 3;
        int rows = (locations.length + columns - 1) / columns;
        
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                int index = row + col * rows;
                if (index < locations.length) {
                    System.out.printf("%-20s", "- " + locations[index]);
                }
            }
            System.out.println();
        }
        
        System.out.println();
        System.out.println(CYAN + "Tip: You can also enter custom location names!" + RESET);
        System.out.println();
    }
    
    public void displayError(String message) {
        System.out.println(RED + "Error: " + message + RESET);
    }
    
    public void displaySuccess(String message) {
        System.out.println(GREEN + "Success: " + message + RESET);
    }
    
    public void displayInfo(String message) {
        System.out.println(CYAN + "Info: " + message + RESET);
    }
    
    public void pauseForUser() {
        System.out.println();
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
    
    private void clearScreen() {
        // Clear screen for better presentation
        System.out.print("\033[2J\033[H");
    }
    
    private String getTemperatureColor(double temp) {
        if (temp >= 30) return RED;
        else if (temp >= 20) return YELLOW;
        else if (temp >= 10) return GREEN;
        else if (temp >= 0) return CYAN;
        else return BLUE;
    }
    
    private String getHumidityColor(double humidity) {
        if (humidity >= 80) return BLUE;
        else if (humidity >= 60) return CYAN;
        else if (humidity >= 40) return GREEN;
        else return YELLOW;
    }
    
    private String getWindColor(double windSpeed) {
        if (windSpeed >= 25) return RED;
        else if (windSpeed >= 15) return YELLOW;
        else if (windSpeed >= 10) return GREEN;
        else return CYAN;
    }
    
    private String getVisibilityColor(double visibility) {
        if (visibility >= 15) return GREEN;
        else if (visibility >= 8) return YELLOW;
        else if (visibility >= 3) return MAGENTA;
        else return RED;
    }
    
    private String getUVColor(double uvIndex) {
        if (uvIndex >= 8) return RED;
        else if (uvIndex >= 6) return YELLOW;
        else if (uvIndex >= 3) return GREEN;
        else return CYAN;
    }
    
    private String getPressureColor(double pressure) {
        if (pressure >= 1020) return GREEN;
        else if (pressure >= 1010) return YELLOW;
        else return RED;
    }
    
    private String getPrecipitationColor(double precipitation) {
        if (precipitation >= 70) return BLUE;
        else if (precipitation >= 40) return CYAN;
        else if (precipitation >= 20) return YELLOW;
        else return GREEN;
    }
    
    private double calculateFeelsLike(double temp, double humidity, double windSpeed) {
        // Simple feels-like temperature calculation
        double feelsLike = temp;
        
        // Humidity effect
        if (temp > 26.7) {
            feelsLike += (humidity - 40) * 0.1;
        }
        
        // Wind chill effect
        if (temp < 10 && windSpeed > 4.8) {
            feelsLike -= Math.pow(windSpeed / 1.6, 0.16) * (temp - 37);
        }
        
        return Math.round(feelsLike * 10.0) / 10.0;
    }
    
    private void displayWeatherAdvice(Weather weather) {
        System.out.println(BOLD + "WEATHER ADVICE" + RESET);
        System.out.println("===============================================================");
        
        if (weather.getTemperature() > 30) {
            System.out.println("Temperature: " + YELLOW + "Hot weather! Stay hydrated and avoid prolonged sun exposure." + RESET);
        } else if (weather.getTemperature() < 0) {
            System.out.println("Temperature: " + BLUE + "Freezing temperatures! Dress warmly and watch for ice." + RESET);
        }
        
        if (weather.getPrecipitationChance() > 70) {
            System.out.println("Rain: " + BLUE + "High chance of rain! Don't forget your umbrella." + RESET);
        }
        
        if (weather.getWindSpeed() > 20) {
            System.out.println("Wind: " + YELLOW + "Strong winds expected! Secure loose objects." + RESET);
        }
        
        if (weather.getUvIndex() > 7) {
            System.out.println("UV: " + RED + "High UV index! Use sunscreen and protective clothing." + RESET);
        }
        
        if (weather.getVisibility() < 5) {
            System.out.println("Visibility: " + MAGENTA + "Poor visibility! Drive carefully and use headlights." + RESET);
        }
    }
    
    private void displayWeeklySummary(List<WeatherForecast.DailySummary> forecast) {
        double avgTemp = forecast.stream().mapToDouble(WeatherForecast.DailySummary::getAvgTemperature).average().orElse(0);
        double totalPrecip = forecast.stream().mapToDouble(WeatherForecast.DailySummary::getTotalPrecipitation).sum();
        double maxWind = forecast.stream().mapToDouble(WeatherForecast.DailySummary::getMaxWindSpeed).max().orElse(0);
        
        System.out.println(BOLD + "WEEKLY SUMMARY" + RESET);
        System.out.println("===============================================================");
        System.out.printf("Average Temperature: %s%.1f°C" + RESET + "\n", getTemperatureColor(avgTemp), avgTemp);
        System.out.printf("Total Precipitation: %s%.1f mm" + RESET + "\n", getPrecipitationColor(totalPrecip), totalPrecip);
        System.out.printf("Maximum Wind Speed: %s%.1f km/h" + RESET + "\n", getWindColor(maxWind), maxWind);
        System.out.println();
    }
    
    public void close() {
        scanner.close();
    }
}