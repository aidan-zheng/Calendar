import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** 
 * Represnets an event in a calender
 * An event can either be one time or recurring
 * @author: Aidan Zheng
 */

public class Event {
    private String name; 
    private LocalDate date;
    private Set<DayOfWeek> recurringDays;
    private LocalDate sD;
    private LocalDate eD;
    private TimeInterval tI;

    //contructor for one time events
    public Event(String name, LocalDate date, TimeInterval tI){
        this.name = name;
        this.date = date;
        this.tI = tI;
    }

    //contructor for recurring events
    public Event(String name, Set<DayOfWeek> recurringDays, LocalDate sD, LocalDate eD, TimeInterval tI){
        this.name = name;
        this.recurringDays = recurringDays;
        this.sD = sD;
        this.eD = eD;
        this.tI = tI;
    }

    public String getName(){
        return name;
    }

    public LocalDate getDate(){
        return date;
    }

    public TimeInterval getInterval(){
        return tI;
    }

    public LocalDate getStartDate(){
        return sD;
    }

    public LocalDate getEndDate(){
        return eD;
    }

    public boolean isRecurring(){
        return recurringDays != null && !recurringDays.isEmpty();
    }

    //Checks when a specific even occurs
    public boolean occurs(LocalDate checkDate){
        if(isRecurring()){
            return !checkDate.isBefore(sD) && !checkDate.isAfter(eD) && recurringDays.contains(checkDate.getDayOfWeek());
        }
        else {
            return date.equals(checkDate);
        }
    }

    //*checks if there is any over laps with the other event in time interval and date */
    public boolean overLaps(Event other) {

        //One time event conflicts
        if (!this.isRecurring() && !other.isRecurring()) {
            return this.date.equals(other.date) && this.tI.overLaps(other.tI);
        }

        //One time vs recurring event conlflicts
        if (!this.isRecurring() && other.isRecurring()) {
            if(!this.date.isBefore(other.sD) && !this.date.isAfter(other.eD) && other.recurringDays.contains(this.date.getDayOfWeek())){
                return this.tI.overLaps(other.tI);
            }
        }

        //Recurring vs one time event conflicts
        if (this.isRecurring() && !other.isRecurring()) {
            if(!other.date.isBefore(this.sD) && !other.date.isAfter(this.eD) && this.recurringDays.contains(other.date.getDayOfWeek())){
                return this.tI.overLaps(other.tI);
            }
        }
        
        //Recurring event conlficts
        if(this.isRecurring() && other.isRecurring()){
            for(DayOfWeek d : this.recurringDays){
                if(other.recurringDays.contains(d)){
                    boolean dateRangeOverlap = !this.eD.isBefore(other.sD) && !this.sD.isAfter(other.eD);
                    if(dateRangeOverlap && this.tI.overLaps(other.tI)){
                        return true;
                    }
                }
            }
        }
        return false;
    }

    //*displays the correct format of events depending on recurring and one time events */
    public String display(){
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("M/d/y");
        DateTimeFormatter dateFormat1 = DateTimeFormatter.ofPattern("EEEE MMMM d");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm"); 

        if (isRecurring()){
            return String.format("%s\n%s %s %s %s %s\n", name, recurringDays, tI.getStartTime().format(timeFormatter), tI.getEndTime().format(timeFormatter), sD.format(dateFormat), eD.format(dateFormat));
        }
        else {
            return String.format("%s %s - %s %s\n", date.format(dateFormat1), tI.getStartTime().format(timeFormatter), tI.getEndTime().format(timeFormatter), name);
        }
    }
}
