package application;

public class Task {
	private String name;
    private double time;   
    private int value;  
    
   
    public Task(String name, double time, int value) {
        if (time <= 0 || value <= 0) {
            throw new IllegalArgumentException("Time and value must be positive");
        }
        this.name = name;
        this.time = roundTime(time);
        this.value = value;
    }
    
    private double roundTime(double time) {
        return Math.round(time * 2.0) / 2.0;
    }
    
    public String getName() {
        return name;
    }
    
    public double getTime() {
        return time;
    }
    
    public int getValue() {
        return value;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public void setTime(int time) {
        if (time <= 0) {
            throw new IllegalArgumentException("Time must be positive");
        }
        this.time = roundTime(time);
    }

    public void setValue(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("Value must be positive");
        }
        this.value = value;
    }
    
    @Override
    public String toString() {
        return String.format("%s (Time: %f.1 hrs, Value: %d)", 
                           name, time, value);
    }
    
    public double getEfficiency() {
        return (double) value / time;
    }
    
    

}
