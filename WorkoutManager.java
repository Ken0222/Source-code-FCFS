
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

class WorkoutManager {
    // Private collections - encapsulation
    private List<Workout> workouts;
    private Set<String> workoutTypes;
    
    // Constructor - initializes data structures
    public WorkoutManager() {
        workouts = new ArrayList<>();
        workoutTypes = new HashSet<>();
        
        // Add default workout types
        workoutTypes.add("Run");
        workoutTypes.add("Walk");
        workoutTypes.add("Bike");
        workoutTypes.add("Gym");
    }
    
    // Method to add a new workout type
    public void addWorkoutType(String type) {
        workoutTypes.add(type);
    }
    
    // Method to remove a workout type (with validation)
    public boolean removeWorkoutType(String type) {
        // Check if any workouts use this type
        for (Workout w : workouts) {
            if (w.getType().equals(type)) {
                return false; // Cannot remove if in use
            }
        }
        return workoutTypes.remove(type);
    }
    
    // Getter for workout types
    public Set<String> getWorkoutTypes() {
        return new HashSet<>(workoutTypes); // Return copy for safety
    }
    
    // Method to add a workout
    public void addWorkout(Workout workout) {
        workouts.add(workout);
    }
    
    // Method to remove a workout by index
    public void removeWorkout(int index) {
        if (index >= 0 && index < workouts.size()) {
            workouts.remove(index);
        }
    }
    
    // Getter for all workouts
    public List<Workout> getWorkouts() {
        return new ArrayList<>(workouts); // Return copy for safety
    }
    
    // Calculate total distance by workout type
    public Map<String, Double> getTotalDistanceByType() {
        Map<String, Double> totals = new HashMap<>();
        for (Workout w : workouts) {
            if (w.getDistance() > 0) {
                totals.put(w.getType(), 
                    totals.getOrDefault(w.getType(), 0.0) + w.getDistance());
            }
        }
        return totals;
    }
    
    // Calculate total duration by workout type
    public Map<String, Double> getTotalDurationByType() {
        Map<String, Double> totals = new HashMap<>();
        for (Workout w : workouts) {
            totals.put(w.getType(), 
                totals.getOrDefault(w.getType(), 0.0) + w.getDuration());
        }
        return totals;
    }
    
    // Calculate weekly distance for current year
    public Map<Integer, Double> getWeeklyDistance() {
        Map<Integer, Double> weekly = new HashMap<>();
        LocalDate now = LocalDate.now();
        int currentYear = now.getYear();
        
        for (Workout w : workouts) {
            if (w.getYear() == currentYear && w.getDistance() > 0) {
                int week = w.getWeekNumber();
                weekly.put(week, weekly.getOrDefault(week, 0.0) + w.getDistance());
            }
        }
        return weekly;
    }
    
    // Calculate weekly duration for current year
    public Map<Integer, Double> getWeeklyDuration() {
        Map<Integer, Double> weekly = new HashMap<>();
        LocalDate now = LocalDate.now();
        int currentYear = now.getYear();
        
        for (Workout w : workouts) {
            if (w.getYear() == currentYear) {
                int week = w.getWeekNumber();
                weekly.put(week, weekly.getOrDefault(week, 0.0) + w.getDuration());
            }
        }
        return weekly;
    }
}