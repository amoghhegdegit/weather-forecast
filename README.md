# Weather Forecast Application

A comprehensive Java-based weather forecast application with both console and GUI interfaces. This application provides current weather information, daily forecasts, hourly forecasts, and location management capabilities.

## Features

- **Current Weather Display**: Real-time weather information with visual weather icons
- **Daily Forecast**: 7-day weather forecast with detailed information
- **Hourly Forecast**: Detailed hourly weather predictions
- **Location Management**: Support for multiple predefined locations worldwide
- **Climate Zone Support**: Different climate types (Tropical, Arid, Temperate, Continental, Polar, etc.)
- **Dual Interface**: Both console-based and graphical user interfaces
- **Weather Simulation**: Realistic weather generation based on location and climate

## Requirements

- Java Development Kit (JDK) 8 or higher
- Windows, macOS, or Linux operating system

## Installation and Setup

1. **Download the Source Code**
   - Ensure all Java files are in the same directory

2. **Compile the Application**
   ```bash
   javac *.java
   ```
   This will compile all Java source files and generate the necessary .class files.

## Running the Application

### GUI Version (Recommended)

```bash
java WeatherAppGUI
```

This launches the graphical user interface with the following features:
- **Current Weather Tab**: Displays current weather with visual icons
- **Daily Forecast Tab**: Shows 7-day forecast in a table format
- **Hourly Forecast Tab**: Displays hourly predictions
- **Location Management**: Dropdown to select different cities

### Console Version

```bash
java WeatherApp
```

This launches the text-based interface with menu options:
1. View current weather
2. View daily forecast
3. View hourly forecast
4. Change location
5. Exit

### Alternative Console Interface

```bash
java WeatherUI
```

Provides an alternative console-based interface for weather information.

## Using the Application

### GUI Interface

1. **Viewing Current Weather**
   - The "Current Weather" tab shows real-time weather information
   - Includes temperature, humidity, wind speed, pressure, and visual weather icons
   - Updates automatically when location is changed

2. **Daily Forecast**
   - Click the "Daily Forecast" tab
   - View 7-day forecast with date, condition, temperature, humidity, and wind
   - Data is presented in an easy-to-read table format

3. **Hourly Forecast**
   - Click the "Hourly Forecast" tab
   - View detailed hourly predictions
   - Includes temperature, condition, humidity, and wind information

4. **Changing Location**
   - Use the location dropdown in the header
   - Select from predefined cities worldwide
   - Weather data updates automatically for the new location

### Console Interface

1. **Navigation**
   - Use the numbered menu options
   - Enter the corresponding number and press Enter

2. **Viewing Weather Data**
   - Select option 1 for current weather
   - Select option 2 for daily forecast
   - Select option 3 for hourly forecast

3. **Changing Location**
   - Select option 4 to change location
   - Choose from the list of available cities

## Available Locations

The application includes the following predefined locations:
- **New York, USA** (Temperate climate)
- **London, UK** (Oceanic climate)
- **Tokyo, Japan** (Subtropical climate)
- **Sydney, Australia** (Temperate climate)
- **Mumbai, India** (Tropical climate)
- **Cairo, Egypt** (Arid climate)
- **Moscow, Russia** (Continental climate)
- **Reykjavik, Iceland** (Polar climate)

## Weather Conditions

The application simulates various weather conditions:
- Sunny
- Partly Cloudy
- Cloudy
- Rainy
- Thunderstorm
- Snowy
- Foggy
- Windy

## Technical Details

### Core Classes

- **Weather.java**: Core weather data structure with enums for conditions and wind directions
- **WeatherGenerator.java**: Generates realistic weather data based on location and time
- **WeatherForecast.java**: Manages forecast generation and provides daily/hourly predictions
- **Location.java**: Handles geographical data and climate information
- **WeatherAppGUI.java**: Main GUI application class
- **WeatherApp.java**: Console-based application
- **CurrentWeatherPanel.java**: GUI panel for current weather display
- **ForecastPanel.java**: GUI panel for forecast tables
- **LocationPanel.java**: GUI panel for location management

### Climate Simulation

The application uses realistic climate simulation based on:
- Geographical coordinates (latitude/longitude)
- Climate zones (Tropical, Arid, Temperate, etc.)
- Seasonal variations
- Time-based weather patterns

## Troubleshooting

### Common Issues

1. **Compilation Errors**
   - Ensure all Java files are in the same directory
   - Check that you have JDK 8 or higher installed
   - Verify Java is properly configured in your system PATH

2. **GUI Not Displaying**
   - Ensure your system supports Swing GUI components
   - Try running the console version as an alternative

3. **Application Won't Start**
   - Check that all .class files were generated during compilation
   - Ensure you're running the command from the correct directory

### System Requirements

- **Memory**: Minimum 256MB RAM
- **Display**: For GUI version, graphical display required
- **Java Version**: JDK/JRE 8 or higher

## Development

To modify or extend the application:

1. **Adding New Locations**
   - Edit the `initializeDefaultLocations()` method in `LocationPanel.java`
   - Add new Location objects with appropriate coordinates and climate types

2. **Customizing Weather Conditions**
   - Modify the `WeatherCondition` enum in `Weather.java`
   - Update corresponding GUI rendering in `CurrentWeatherPanel.java`

3. **Extending Forecast Periods**
   - Adjust the forecast generation methods in `WeatherForecast.java`
   - Modify GUI table sizes in `ForecastPanel.java`

## License

This is an educational project. Feel free to use and modify for learning purposes.

## Support

For issues or questions about the application, please refer to the source code comments or create an issue in the project repository.