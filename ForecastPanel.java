import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ForecastPanel extends JPanel {
    private JTabbedPane forecastTabs;
    private DailyForecastPanel dailyPanel;
    private HourlyForecastPanel hourlyPanel;
    private WeatherForecast weatherForecast;
    
    public ForecastPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 249, 250));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initializeComponents();
        layoutComponents();
    }
    
    private void initializeComponents() {
        forecastTabs = new JTabbedPane();
        forecastTabs.setFont(new Font("Arial", Font.PLAIN, 14));
        
        dailyPanel = new DailyForecastPanel();
        hourlyPanel = new HourlyForecastPanel();
        
        forecastTabs.addTab("7-Day Forecast", dailyPanel);
        forecastTabs.addTab("24-Hour Forecast", hourlyPanel);
    }
    
    private void layoutComponents() {
        add(forecastTabs, BorderLayout.CENTER);
    }
    
    public void updateForecast(WeatherForecast forecast) {
        this.weatherForecast = forecast;
        
        if (forecast != null) {
            dailyPanel.updateDailyForecast(forecast.generateDailyForecast(7));
            hourlyPanel.updateHourlyForecast(forecast.generateHourlyForecast(7));
        }
    }
    
    // Daily forecast panel with table
    private class DailyForecastPanel extends JPanel {
        private JTable dailyTable;
        private DefaultTableModel tableModel;
        
        public DailyForecastPanel() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            initializeTable();
            layoutComponents();
        }
        
        private void initializeTable() {
            String[] columnNames = {"Day", "Condition", "High", "Low", "Humidity", "Wind", "Precipitation"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            dailyTable = new JTable(tableModel);
            dailyTable.setFont(new Font("Arial", Font.PLAIN, 13));
            dailyTable.setRowHeight(35);
            dailyTable.setGridColor(new Color(230, 230, 230));
            dailyTable.setSelectionBackground(new Color(230, 240, 255));
            
            // Set column widths
            dailyTable.getColumnModel().getColumn(0).setPreferredWidth(100); // Day
            dailyTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Condition
            dailyTable.getColumnModel().getColumn(2).setPreferredWidth(60);  // High
            dailyTable.getColumnModel().getColumn(3).setPreferredWidth(60);  // Low
            dailyTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Humidity
            dailyTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Wind
            dailyTable.getColumnModel().getColumn(6).setPreferredWidth(100); // Precipitation
            
            // Center align numeric columns
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
            dailyTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
            dailyTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
            dailyTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
            dailyTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
            dailyTable.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
            
            // Custom header renderer
            JTableHeader header = dailyTable.getTableHeader();
            header.setFont(new Font("Arial", Font.BOLD, 14));
            header.setBackground(new Color(240, 240, 240));
            header.setForeground(new Color(51, 51, 51));
        }
        
        private void layoutComponents() {
            JScrollPane scrollPane = new JScrollPane(dailyTable);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            
            JLabel titleLabel = new JLabel("7-Day Weather Forecast");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setForeground(new Color(51, 51, 51));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
            
            add(titleLabel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
        }
        
        public void updateDailyForecast(List<Weather> dailyForecast) {
            tableModel.setRowCount(0);
            
            if (dailyForecast != null) {
                DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEE, MMM d");
                
                for (Weather weather : dailyForecast) {
                    Object[] row = {
                        weather.getDateTime().format(dayFormatter),
                        weather.getCondition().getDescription(),
                        String.format("%.0f°C", weather.getTemperature()),
                        String.format("%.0f°C", weather.getTemperature()),
                        String.format("%.0f%%", weather.getHumidity()),
                        String.format("%.0f km/h", weather.getWindSpeed()),
                        String.format("%.0f%%", weather.getPrecipitationChance())
                    };
                    tableModel.addRow(row);
                }
            }
        }
    }
    
    // Hourly forecast panel with detailed table
    private class HourlyForecastPanel extends JPanel {
        private JTable hourlyTable;
        private DefaultTableModel tableModel;
        
        public HourlyForecastPanel() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            initializeTable();
            layoutComponents();
        }
        
        private void initializeTable() {
            String[] columnNames = {"Time", "Condition", "Temp", "Feels Like", "Humidity", "Wind", "Pressure", "UV Index"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            
            hourlyTable = new JTable(tableModel);
            hourlyTable.setFont(new Font("Arial", Font.PLAIN, 12));
            hourlyTable.setRowHeight(30);
            hourlyTable.setGridColor(new Color(230, 230, 230));
            hourlyTable.setSelectionBackground(new Color(230, 240, 255));
            
            // Set column widths
            hourlyTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Time
            hourlyTable.getColumnModel().getColumn(1).setPreferredWidth(100); // Condition
            hourlyTable.getColumnModel().getColumn(2).setPreferredWidth(60);  // Temp
            hourlyTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Feels Like
            hourlyTable.getColumnModel().getColumn(4).setPreferredWidth(70);  // Humidity
            hourlyTable.getColumnModel().getColumn(5).setPreferredWidth(70);  // Wind
            hourlyTable.getColumnModel().getColumn(6).setPreferredWidth(70);  // Pressure
            hourlyTable.getColumnModel().getColumn(7).setPreferredWidth(70);  // UV Index
            
            // Center align numeric columns
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(JLabel.CENTER);
            for (int i = 2; i < 8; i++) {
                hourlyTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
            
            // Custom header renderer
            JTableHeader header = hourlyTable.getTableHeader();
            header.setFont(new Font("Arial", Font.BOLD, 13));
            header.setBackground(new Color(240, 240, 240));
            header.setForeground(new Color(51, 51, 51));
        }
        
        private void layoutComponents() {
            JScrollPane scrollPane = new JScrollPane(hourlyTable);
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
            
            JLabel titleLabel = new JLabel("24-Hour Weather Forecast");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setForeground(new Color(51, 51, 51));
            titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
            
            add(titleLabel, BorderLayout.NORTH);
            add(scrollPane, BorderLayout.CENTER);
        }
        
        public void updateHourlyForecast(List<Weather> hourlyForecast) {
            tableModel.setRowCount(0);
            
            if (hourlyForecast != null) {
                DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
                
                for (Weather weather : hourlyForecast) {
                    Object[] row = {
                        weather.getDateTime().format(timeFormatter),
                        weather.getCondition().getDescription(),
                        String.format("%.0f°C", weather.getTemperature()),
                        String.format("%.0f°C", weather.getTemperature()),
                        String.format("%.0f%%", weather.getHumidity()),
                        String.format("%.0f km/h", weather.getWindSpeed()),
                        String.format("%.0f hPa", weather.getPressure()),
                        String.format("%.1f", weather.getUvIndex())
                    };
                    tableModel.addRow(row);
                }
            }
        }
    }
}