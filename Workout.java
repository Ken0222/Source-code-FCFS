
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

class Workout {
    // Private fields - encapsulation
    private String type;
    private LocalDate date;
    private double duration;
    private double distance;
    private String notes;
    
    // Constructor
    public Workout(String type, LocalDate date, double duration, double distance, String notes) {
        this.type = type;
        this.date = date;
        this.duration = duration;
        this.distance = distance;
        this.notes = notes;
    }
    
    // Getter methods
    public String getType() { 
        return type; 
    }
    
    public LocalDate getDate() { 
        return date; 
    }
    
    public double getDuration() { 
        return duration; 
    }
    
    public double getDistance() { 
        return distance; 
    }
    
    public String getNotes() { 
        return notes; 
    }
    
    // Setter methods
    public void setType(String type) { 
        this.type = type; 
    }
    
    public void setDate(LocalDate date) { 
        this.date = date; 
    }
    
    public void setDuration(double duration) { 
        this.duration = duration; 
    }
    
    public void setDistance(double distance) { 
        this.distance = distance; 
    }
    
    public void setNotes(String notes) { 
        this.notes = notes; 
    }
    
    // Helper method to get week number
    public int getWeekNumber() {
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        return date.get(weekFields.weekOfWeekBasedYear());
    }
    
    // Helper method to get year
    public int getYear() {
        return date.getYear();
    }
}