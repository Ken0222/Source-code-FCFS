import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.List;


public class FitnessTrackerGUI extends JFrame {
    // GUI components
    private WorkoutManager manager;
    private JTable workoutTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> typeComboBox;
    private JComboBox<Integer> yearComboBox;
    private JComboBox<String> monthComboBox;
    private JComboBox<Integer> dayComboBox;
    private JTextField durationField;
    private JTextField distanceField;
    private JTextArea notesArea;
    private JTextArea summaryArea;
    
    // Constructor - sets up the application
    public FitnessTrackerGUI() {
        manager = new WorkoutManager();
        setupWindow();
    }
    
    // Initialize the main window
    private void setupWindow() {
        setTitle("Fitness Tracker Application");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Create and add panels
        add(buildInputPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildSummaryPanel(), BorderLayout.EAST);
        
        setLocationRelativeTo(null); // Center on screen
        setVisible(true);
    }
    
    // Build the input form panel
    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Workout"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Workout Type selection
        gbc.gridx = 0; 
        gbc.gridy = 0;
        panel.add(new JLabel("Workout Type:"), gbc);
        
        gbc.gridx = 1;
        typeComboBox = new JComboBox<>();
        refreshTypeComboBox();
        panel.add(typeComboBox, gbc);
        
        gbc.gridx = 2;
        JButton addTypeBtn = new JButton("Add New Type");
        addTypeBtn.addActionListener(e -> handleAddType());
        panel.add(addTypeBtn, gbc);
        
        gbc.gridx = 3;
        JButton removeTypeBtn = new JButton("Remove Type");
        removeTypeBtn.addActionListener(e -> handleRemoveType());
        panel.add(removeTypeBtn, gbc);
        
        // Date selection with dropdowns
        gbc.gridx = 0; 
        gbc.gridy = 1;
        panel.add(new JLabel("Date:"), gbc);
        
        gbc.gridx = 1; 
        gbc.gridwidth = 3;
        panel.add(buildDatePanel(), gbc);
        gbc.gridwidth = 1;
        
        // Duration input
        gbc.gridx = 0; 
        gbc.gridy = 2;
        panel.add(new JLabel("Duration (minutes):"), gbc);
        
        gbc.gridx = 1;
        durationField = new JTextField(15);
        panel.add(durationField, gbc);
        
        // Distance input
        gbc.gridx = 0; 
        gbc.gridy = 3;
        panel.add(new JLabel("Distance (km - optional):"), gbc);
        
        gbc.gridx = 1;
        distanceField = new JTextField(15);
        panel.add(distanceField, gbc);
        
        // Notes input
        gbc.gridx = 0; 
        gbc.gridy = 4;
        panel.add(new JLabel("Notes:"), gbc);
        
        gbc.gridx = 1; 
        gbc.gridwidth = 2;
        notesArea = new JTextArea(3, 15);
        notesArea.setLineWrap(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        panel.add(notesScroll, gbc);
        
        // Add workout button
        gbc.gridx = 1; 
        gbc.gridy = 5; 
        gbc.gridwidth = 1;
        JButton addBtn = new JButton("Add Workout");
        addBtn.addActionListener(e -> handleAddWorkout());
        panel.add(addBtn, gbc);
        
        return panel;
    }
    
    // Build the date selection panel
    private JPanel buildDatePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        
        LocalDate today = LocalDate.now();
        
        // Year dropdown (editable for any year)
        panel.add(new JLabel("Year:"));
        yearComboBox = new JComboBox<>();
        yearComboBox.setEditable(true);
        for (int year = today.getYear() + 5; year >= today.getYear() - 50; year--) {
            yearComboBox.addItem(year);
        }
        yearComboBox.setSelectedItem(today.getYear());
        yearComboBox.setPreferredSize(new Dimension(80, 25));
        yearComboBox.addActionListener(e -> updateDayOptions());
        panel.add(yearComboBox);
        
        // Month dropdown
        panel.add(new JLabel("Month:"));
        String[] months = {"01-Jan", "02-Feb", "03-Mar", "04-Apr", "05-May", "06-Jun",
                          "07-Jul", "08-Aug", "09-Sep", "10-Oct", "11-Nov", "12-Dec"};
        monthComboBox = new JComboBox<>(months);
        monthComboBox.setSelectedIndex(today.getMonthValue() - 1);
        monthComboBox.setPreferredSize(new Dimension(80, 25));
        monthComboBox.addActionListener(e -> updateDayOptions());
        panel.add(monthComboBox);
        
        // Day dropdown
        panel.add(new JLabel("Day:"));
        dayComboBox = new JComboBox<>();
        updateDayOptions();
        dayComboBox.setPreferredSize(new Dimension(60, 25));
        panel.add(dayComboBox);
        
        return panel;
    }
    
    // Update day options based on selected month and year
    private void updateDayOptions() {
        try {
            Object yearObj = yearComboBox.getSelectedItem();
            int year;
            if (yearObj instanceof Integer) {
                year = (Integer) yearObj;
            } else {
                year = Integer.parseInt(yearObj.toString());
            }
            
            int month = monthComboBox.getSelectedIndex() + 1;
            YearMonth yearMonth = YearMonth.of(year, month);
            int daysInMonth = yearMonth.lengthOfMonth();
            
            Integer currentDay = (Integer) dayComboBox.getSelectedItem();
            
            dayComboBox.removeAllItems();
            for (int day = 1; day <= daysInMonth; day++) {
                dayComboBox.addItem(day);
            }
            
            // Keep previous day if valid
            if (currentDay != null && currentDay <= daysInMonth) {
                dayComboBox.setSelectedItem(currentDay);
            } else {
                LocalDate today = LocalDate.now();
                if (year == today.getYear() && month == today.getMonthValue()) {
                    dayComboBox.setSelectedItem(today.getDayOfMonth());
                }
            }
        } catch (Exception e) {
            // Keep current days if error
        }
    }
    
    // Build the workout history table panel
    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Workout History"));
        
        // Create table
        String[] columns = {"Type", "Date", "Duration (min)", "Distance (km)", "Notes"};
        tableModel = new DefaultTableModel(columns, 0);
        workoutTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(workoutTable);
        
        // Create bottom panel with search and remove
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(buildSearchPanel(), BorderLayout.NORTH);
        
        JButton removeBtn = new JButton("Remove Selected Workout");
        removeBtn.addActionListener(e -> handleRemoveWorkout());
        bottomPanel.add(removeBtn, BorderLayout.SOUTH);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Build the search panel
    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Search"));
        
        panel.add(new JLabel("Search by:"));
        
        JComboBox<String> searchCriteria = new JComboBox<>(
            new String[]{"Type", "Date", "Notes"}
        );
        panel.add(searchCriteria);
        
        JTextField searchField = new JTextField(15);
        panel.add(searchField);
        
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> performSearch(
            (String) searchCriteria.getSelectedItem(), 
            searchField.getText()
        ));
        panel.add(searchBtn);
        
        JButton clearBtn = new JButton("Show All");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadAllWorkouts();
        });
        panel.add(clearBtn);
        
        return panel;
    }
    
    // Build the summary statistics panel
    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Statistics"));
        panel.setPreferredSize(new Dimension(300, 0));
        
        summaryArea = new JTextArea();
        summaryArea.setEditable(false);
        summaryArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(summaryArea);
        
        JButton refreshBtn = new JButton("Refresh Statistics");
        refreshBtn.addActionListener(e -> calculateStatistics());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(refreshBtn, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Refresh the workout type dropdown
    private void refreshTypeComboBox() {
        typeComboBox.removeAllItems();
        for (String type : manager.getWorkoutTypes()) {
            typeComboBox.addItem(type);
        }
    }
    
    // Handle adding a new workout type
    private void handleAddType() {
        String newType = JOptionPane.showInputDialog(this, "Enter workout type:");
        if (newType != null && !newType.trim().isEmpty()) {
            manager.addWorkoutType(newType.trim());
            refreshTypeComboBox();
            JOptionPane.showMessageDialog(this, "Type added successfully!");
        }
    }
    
    // Handle removing a workout type
    private void handleRemoveType() {
        String selectedType = (String) typeComboBox.getSelectedItem();
        if (selectedType == null) {
            JOptionPane.showMessageDialog(this, "No type selected.", 
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Remove type '" + selectedType + "'?", 
            "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean removed = manager.removeWorkoutType(selectedType);
            if (removed) {
                refreshTypeComboBox();
                JOptionPane.showMessageDialog(this, "Type removed!");
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Cannot remove. Type is being used by existing workouts.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Handle adding a new workout
    private void handleAddWorkout() {
        try {
            // Get workout type
            String type = (String) typeComboBox.getSelectedItem();
            
            // Get date
            Object yearObj = yearComboBox.getSelectedItem();
            int year = (yearObj instanceof Integer) ? (Integer) yearObj : 
                       Integer.parseInt(yearObj.toString());
            int month = monthComboBox.getSelectedIndex() + 1;
            int day = (Integer) dayComboBox.getSelectedItem();
            LocalDate date = LocalDate.of(year, month, day);
            
            // Validate and get duration
            String durationText = durationField.getText().trim();
            if (durationText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Duration is required!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            double duration = Double.parseDouble(durationText);
            if (duration <= 0) {
                JOptionPane.showMessageDialog(this, "Duration must be positive!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Get distance (optional)
            double distance = 0.0;
            String distanceText = distanceField.getText().trim();
            if (!distanceText.isEmpty()) {
                distance = Double.parseDouble(distanceText);
                if (distance < 0) {
                    JOptionPane.showMessageDialog(this, "Distance cannot be negative!", 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            String notes = notesArea.getText();
            
            // Create and add workout
            Workout workout = new Workout(type, date, duration, distance, notes);
            manager.addWorkout(workout);
            
            // Add to table
            String distDisplay = (distance > 0) ? String.format("%.2f", distance) : "-";
            tableModel.addRow(new Object[]{type, date, duration, distDisplay, notes});
            
            // Clear form
            clearForm();
            calculateStatistics();
            
            JOptionPane.showMessageDialog(this, "Workout added successfully!");
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!", 
                "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Clear the input form
    private void clearForm() {
        durationField.setText("");
        distanceField.setText("");
        notesArea.setText("");
        
        LocalDate today = LocalDate.now();
        yearComboBox.setSelectedItem(today.getYear());
        monthComboBox.setSelectedIndex(today.getMonthValue() - 1);
        dayComboBox.setSelectedItem(today.getDayOfMonth());
    }
    
    // Handle removing a workout
    private void handleRemoveWorkout() {
        int row = workoutTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a workout to remove.", 
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Remove this workout?", "Confirm", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            manager.removeWorkout(row);
            tableModel.removeRow(row);
            calculateStatistics();
            JOptionPane.showMessageDialog(this, "Workout removed!");
        }
    }
    
    // Perform search on workouts
    private void performSearch(String criteria, String searchText) {
        if (searchText.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search text.", 
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        tableModel.setRowCount(0);
        String searchLower = searchText.toLowerCase().trim();
        int count = 0;
        
        for (Workout w : manager.getWorkouts()) {
            boolean match = false;
            
            if (criteria.equals("Type")) {
                match = w.getType().toLowerCase().contains(searchLower);
            } else if (criteria.equals("Date")) {
                match = w.getDate().toString().contains(searchLower);
            } else if (criteria.equals("Notes")) {
                match = w.getNotes().toLowerCase().contains(searchLower);
            }
            
            if (match) {
                String distDisplay = (w.getDistance() > 0) ? 
                    String.format("%.2f", w.getDistance()) : "-";
                tableModel.addRow(new Object[]{
                    w.getType(), w.getDate(), w.getDuration(), distDisplay, w.getNotes()
                });
                count++;
            }
        }
        
        if (count == 0) {
            JOptionPane.showMessageDialog(this, "No results found.", 
                "Search", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Found " + count + " workout(s).", 
                "Search", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    // Load all workouts into table
    private void loadAllWorkouts() {
        tableModel.setRowCount(0);
        for (Workout w : manager.getWorkouts()) {
            String distDisplay = (w.getDistance() > 0) ? 
                String.format("%.2f", w.getDistance()) : "-";
            tableModel.addRow(new Object[]{
                w.getType(), w.getDate(), w.getDuration(), distDisplay, w.getNotes()
            });
        }
    }
    
    // Calculate and display statistics
    private void calculateStatistics() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== WORKOUT SUMMARY ===\n\n");
        
        // Count workouts by type
        Map<String, Integer> countByType = new HashMap<>();
        for (Workout w : manager.getWorkouts()) {
            countByType.put(w.getType(), 
                countByType.getOrDefault(w.getType(), 0) + 1);
        }
        
        // Simple summary per type
        sb.append("WORKOUTS PER TYPE:\n");
        sb.append("------------------\n");
        for (Map.Entry<String, Integer> entry : countByType.entrySet()) {
            sb.append(String.format("%s: %d workout(s)\n", 
                entry.getKey(), entry.getValue()));
        }
        
        // Distance by type
        Map<String, Double> distByType = manager.getTotalDistanceByType();
        if (!distByType.isEmpty()) {
            sb.append("\nTOTAL DISTANCE BY TYPE:\n");
            sb.append("-----------------------\n");
            for (Map.Entry<String, Double> entry : distByType.entrySet()) {
                sb.append(String.format("%s: %.2f km\n", 
                    entry.getKey(), entry.getValue()));
            }
        }
        
        // Duration by type
        sb.append("\nTOTAL DURATION BY TYPE:\n");
        sb.append("-----------------------\n");
        Map<String, Double> durByType = manager.getTotalDurationByType();
        for (Map.Entry<String, Double> entry : durByType.entrySet()) {
            sb.append(String.format("%s: %.2f min\n", 
                entry.getKey(), entry.getValue()));
        }
        
        // Weekly statistics - show all weeks from week 1 with dates
        sb.append("\n=== WEEKLY STATISTICS ===\n");
        sb.append("-------------------------\n");
        Map<Integer, Double> weeklyDist = manager.getWeeklyDistance();
        Map<Integer, Double> weeklyDur = manager.getWeeklyDuration();
        
        // Get all unique week numbers and sort them
        Set<Integer> allWeeks = new TreeSet<>();
        allWeeks.addAll(weeklyDist.keySet());
        allWeeks.addAll(weeklyDur.keySet());
        
        if (allWeeks.isEmpty()) {
            sb.append("No workouts recorded yet.\n");
        } else {
            LocalDate today = LocalDate.now();
            int currentYear = today.getYear();
            WeekFields weekFields = WeekFields.of(Locale.getDefault());
            
            for (Integer week : allWeeks) {
                double dist = weeklyDist.getOrDefault(week, 0.0);
                double dur = weeklyDur.getOrDefault(week, 0.0);
                
                // Calculate date range for the week
                LocalDate weekStart = LocalDate.of(currentYear, 1, 1)
                    .with(weekFields.weekOfYear(), week)
                    .with(weekFields.dayOfWeek(), 1);
                LocalDate weekEnd = weekStart.plusDays(6);
                
                String dateRange = String.format("(%s to %s)", 
                    weekStart.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd")),
                    weekEnd.format(java.time.format.DateTimeFormatter.ofPattern("MMM dd")));
                
                if (dist > 0) {
                    sb.append(String.format("Week %d %s: %.2f km, %.2f min\n", 
                        week, dateRange, dist, dur));
                } else {
                    sb.append(String.format("Week %d %s: %.2f min\n", 
                        week, dateRange, dur));
                }
            }
        }
        
        summaryArea.setText(sb.toString());
    }
    
    // Main method - entry point
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FitnessTrackerGUI());
    }
}