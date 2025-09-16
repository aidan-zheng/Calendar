import java.util.*;

/**
 * Represnts a calender with one-time and recurring events
 * Provides methods like add and deletion of events
 * @author: Aidan Zheng
 */

public class MyCalendar {
    private final List<Event> oneTimeEvents;
    private final List<Event> recurringEvents;

    public MyCalendar(){
        this.oneTimeEvents = new ArrayList<>();
        this.recurringEvents = new ArrayList<>();
    }

    public List<Event> getOneTimeEvents(){
        return oneTimeEvents;
    }

    public List<Event> getRecurringEvents(){
        return recurringEvents;
    }

    //checks to see if there are any conflicts with evens overlapping for allevents when added from events.txt and created events by user
    public boolean hasConflict(Event newEvent){
        List<Event> allEvents = new ArrayList<>();
        allEvents.addAll(oneTimeEvents);
        allEvents.addAll(recurringEvents);
        for (Event existing : allEvents){
            if (existing.overLaps(newEvent)){
                return true;
            }
        }
        return false;
    }

    //implements the hasconflict method to check for overlapping 
    public boolean addEvent(Event e){
        if (hasConflict(e)){
            return false;
        }
        if(e.isRecurring()){
            recurringEvents.add(e);
        }
        else {
            oneTimeEvents.add(e);
        }
        return true;
    }

    //Deetes one event (one time events only)
    public boolean deleteEvent(Event e){
        return oneTimeEvents.remove(e);
    }

    //Deletes all events on a specified day (one time events only)
    public boolean deleteAllOn(Event e){
        return oneTimeEvents.remove(e);
    }

    //Deletes a recurring event for everytime it recurrs
    public boolean deleteRecurring(String name){
        boolean removed  = false;
        for (int i = 0; i < recurringEvents.size();){
            Event e = recurringEvents.get(i);
            
            if(e.getName().toUpperCase().equals(name)){
                recurringEvents.remove(i);
                removed = true;
            }
            else {
                i++;
            }
        }
        return removed;
    }
}
