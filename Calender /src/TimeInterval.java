import java.time.*;
import java.time.format.DateTimeFormatter;

/**
 * Represents a time interval within a day (24hours)
 * used to scehdule events and cheking time conflicts
 * @author: Aidan Zheng
 */

public class TimeInterval {
    private LocalTime startTime;
    private LocalTime endTime;

    //Contructor with specified start and end times
    public TimeInterval(LocalTime startTime, LocalTime endTime){
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LocalTime getStartTime(){
        return startTime;
    }

    public LocalTime getEndTime(){
        return endTime;
    }

    //Checks if there is any interval overlaps with other events
    public boolean overLaps(TimeInterval other){
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    //returns a string instead of hashcode for time intervals
    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return startTime.format(fmt) + " " + endTime.format(fmt);
    }
}

