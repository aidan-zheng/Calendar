import java.io.*;
import java.time.*;
import java.util.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Displays a calendar that can add, delete, events
 * Allowed to switch view points from month to specific days
 * @param the date string is always in MM/dd/yyyy format
 * @author: Aidan Zheng 
 */

public class MyCalendarTester {

    private static DateTimeFormatter dFormat = DateTimeFormatter.ofPattern("M/d/yyyy");
    private static DateTimeFormatter tFormat = DateTimeFormatter.ofPattern("H:mm");

    public static void main(String[]args) throws IOException{
        Scanner sc = new Scanner(System.in);
        MyCalendar cal = new MyCalendar();
        showMonthView(cal, LocalDate.now());
        //Load Events.txt
        try(BufferedReader br = new BufferedReader(new FileReader("Events.txt"))){
            String name;
            while((name = br.readLine()) != null){
                String details = br.readLine();
                String[] parts = details.split("\\s+");    
                if(parts[0].matches("[MTWRFSA]+")){
                    Set<DayOfWeek> days = new HashSet<>();
                    for (char c : parts[0].toCharArray()){
                        switch (c){
                            case 'S':
                                days.add(DayOfWeek.SUNDAY);
                                break;
                            case 'M':
                                days.add(DayOfWeek.MONDAY);
                                break;
                            case 'T':
                                days.add(DayOfWeek.TUESDAY);
                                break;
                            case 'W':
                                days.add(DayOfWeek.WEDNESDAY);
                                break;
                            case 'R':
                                days.add(DayOfWeek.THURSDAY);
                                break;
                            case 'F':
                                days.add(DayOfWeek.FRIDAY);
                                break;
                            case 'A':
                                days.add(DayOfWeek.SATURDAY);
                                break;
                        }
                    }
                    LocalTime start = LocalTime.parse(parts[1], tFormat);
                    LocalTime end = LocalTime.parse(parts[2], tFormat);
                    LocalDate sD = LocalDate.parse(parts[3], dFormat);
                    LocalDate eD = LocalDate.parse(parts[4], dFormat);
                    Event newEvent = new Event(name, days, sD, eD, new TimeInterval(start, end));
                    cal.addEvent(newEvent);
                }
                else{
                    LocalDate date = LocalDate.parse(parts[0], dFormat);
                    LocalTime start = LocalTime.parse(parts[1], tFormat);
                    LocalTime end = LocalTime.parse(parts[2], tFormat);
                    Event newEvent = new Event(name, date, new TimeInterval(start, end));
                    cal.addEvent(newEvent);
                }
            }
            System.out.println("Loading is done!");
        }
        catch (IOException e){
            System.out.println("Error: Events.txt not found");
            System.exit(0);
        }

        //Menu
        while(true){
            System.out.println("\nSelect one of the following main menu options:");
            System.out.print("[V]iew by  [C]reate, [G]o to [E]vent list [D]elete  [Q]uit ");
            String choice = sc.nextLine().toUpperCase();

            switch (choice) {
                case "V":
                    viewMenu(cal, sc);
                    break;
                case "C":
                    createEvent(cal, sc);
                    break;
                case "G":
                    goTo(cal, sc);
                    break;
                case "E":
                    listEvents(cal);
                    break;
                case "D":
                    deleteMenu(cal, sc);
                    break;
                case "Q":
                    System.out.println("Good Bye!");
                    BufferedWriter wr = new BufferedWriter(new FileWriter("output.txt"));

                    for (Event e : cal.getOneTimeEvents()){
                        wr.write(e.display());
                    }

                    for (Event e : cal.getRecurringEvents()){
                        wr.write(e.display());
                    }
                    wr.close();
                    return;
                default:
                    System.out.println("Invalid option. Please choose from the menu.");
            }
        }
    }

    //*The view menu [V] shows the day view option or month view option */
    private static void viewMenu(MyCalendar cal, Scanner sc){
        System.out.print("\n[D]ay view or [M]view ? ");
        String choice = sc.nextLine().toUpperCase();
        LocalDate curr = LocalDate.now();
        if(choice.equals("D")){
            while(true){
                showDayView(cal, curr);
                System.out.print("\n[P]revious or [N]ext or [G]o back to the main menu ? ");
                String c = sc.nextLine().toUpperCase();
                if(c.equals("P")) {
                    curr = curr.minusDays(1);
                }
                else if(c.equals("N")){
                    curr = curr.plusDays(1);
                }
                else if (c.equals("G")){
                    break;
                }
                else{
                    System.out.println("Invalid input\n");
                }
            }
        }
        else if (choice.equals("M")){
            while(true){
                showMonthView(cal, curr);
                System.out.print("\n[P]revious or [N]ext or [G]o back to the main menu ? ");
                String c = sc.nextLine().toUpperCase();
                if(c.equals("P")) {
                    curr = curr.minusMonths(1);
                }
                else if(c.equals("N")){
                    curr = curr.plusMonths(1);
                }
                else if (c.equals("G")){
                    break;
                }
                else{
                    System.out.println("Invalid input\n");
                }
            }
        }
    }

    //*Day view option shows specific date and its events */
    private static void showDayView(MyCalendar cal, LocalDate date) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("\nE, MMMM d, yyyy");
        System.out.println(fmt.format(date));

        List<Event> todaysEvents = new ArrayList<>();
        for(Event e : cal.getOneTimeEvents()){
            if(e.occurs(date)){
                todaysEvents.add(e);
            }
        }
        for(Event e : cal.getRecurringEvents()){
            if(e.occurs(date)){
                todaysEvents.add(e);
            }
        }
        Collections.sort(todaysEvents, new Comparator<Event>(){
            @Override
            public int compare(Event e1, Event e2) {
                return e1.getInterval().getStartTime().compareTo(e2.getInterval().getStartTime());
            }
        });
        for (Event e : todaysEvents){
            System.out.printf("%s : %s\n", e.getName(), e.getInterval());
        }
    }

    //*month view option shows a calendar view of a month with {} around specific days to show events on those dates and [] to show todays date*/
    private static void showMonthView(MyCalendar cal, LocalDate date) {
        YearMonth ym = YearMonth.from(date);
        LocalDate first = ym.atDay(1);
        int daysInMonth = first.lengthOfMonth();

        // Create the first two lines for format
        DateTimeFormatter header = DateTimeFormatter.ofPattern("MMMM yyyy");
        System.out.println(header.format(first));
        System.out.println("Su Mo Tu We Th Fr Sa");

        // Start at the correct day of the month
        int dayOfweek = first.getDayOfWeek().getValue();
        int whiteSpace = dayOfweek%7;

        for(int i = 0; i < whiteSpace; i++){
            System.out.print("   ");
        }

        // Print the days in the month
        for (int i = 1; i<=daysInMonth; i++){
            LocalDate curr = first.withDayOfMonth(i);
            boolean hasEvent = false;

            for (Event e : cal.getOneTimeEvents()){
                if(e.occurs(curr)){
                    hasEvent = true;
                    break;
                }
            }

            for (Event e : cal.getRecurringEvents()){
                if(e.occurs(curr)){
                    hasEvent = true;
                    break;
                }
            }

            if (curr.equals(LocalDate.now())){
                System.out.printf(" [%2d]", i);
            }
            else if (hasEvent){
                System.out.printf(" {%2d}", i);
            }
            else {
                System.out.printf("%3d", i);
            }
            
            // Print new line at end of week
            if((i + whiteSpace) % 7 == 0){
                System.out.println();
            }
        }        
        System.out.println();
    }

    //* creates one time events on specific day and time */
    private static void createEvent(MyCalendar cal, Scanner sc){
        while(true){
            try{
                System.out.print("Name: ");
                String name = sc.nextLine();
                System.out.print("Date (MM/DD/YYYY): ");
                String specifiedDate = sc.nextLine();
                LocalDate date = LocalDate.parse(specifiedDate, dFormat);
                System.out.print("Start Time (HH:MM): ");
                String sTime = sc.nextLine();
                LocalTime start = LocalTime.parse(sTime, tFormat);
                System.out.print("End Time (HH:MM): ");
                String eTime = sc.nextLine();
                LocalTime end = LocalTime.parse(eTime, tFormat);
    
                Event newEvent = new Event (name, date, new TimeInterval(start, end));
                if(!cal.addEvent(newEvent)){
                    System.out.println("Time conflict. Event was not added");
                }
                else{
                    System.out.println("Event added");
                }
                break;
            }
            catch (DateTimeParseException e){
                System.out.println("Invalid date format. Please use MM/DD/YYYY and (HH:MM).\n");
            }
        }
        
    }

    //*allows uesr to go to a specific date to see what events they have on that date */
    private static void goTo(MyCalendar cal, Scanner sc){
        LocalDate date = null;
        while (true){
            System.out.print("Enter date (MM/DD/YYYY): ");
            String enteredDate = sc.nextLine();
            try{date = LocalDate.parse(enteredDate, dFormat);
                break;
            }
            catch (DateTimeParseException e){
                System.out.println("Invalid date format\n");
            }
        }
        showDayView(cal, date);
    }

    //*ListEvents shows all events that are in the users calendar. They are seperated by year and either one time events or recurring events */
    private static void listEvents(MyCalendar cal){
        System.out.println("\nONE TIME EVENTS\n");
        List<Event> oneTime = new ArrayList<>(cal.getOneTimeEvents());
        Collections.sort(oneTime, new Comparator<Event>(){
            @Override
            public int compare(Event e1, Event e2) {
                int dateComp = e1.getDate().compareTo(e2.getDate());
                if (dateComp !=0){
                    return dateComp;
                }
                else{
                    return e1.getInterval().getStartTime().compareTo(e2.getInterval().getStartTime());
                }
            }
        });

        int year = -1;
        for (Event e : oneTime){
            int eventYear = e.getDate().getYear();
            if(eventYear != year) {
                year = eventYear;
                System.out.println(year);
            }
            System.out.print(e.display());
        }

        System.out.println("\nRECURRING EVENTS\n");
        List<Event> recurring = new ArrayList<>(cal.getRecurringEvents());
        Collections.sort(recurring, new Comparator<Event>(){
            @Override
            public int compare(Event e1, Event e2) {
                return e1.getStartDate().compareTo(e2.getStartDate());
            }
        });
        for (Event e : recurring){
            System.out.println(e.display());
        }
    }

    //* The deletemenu method allows the user to delte one time events, all events on a specified day, and all recurrences of a specific recurring event */
    private static void deleteMenu(MyCalendar cal, Scanner sc) {
        boolean exit = false;
        while(!exit){
            System.out.print("\n[S]elected  [A]ll   [R]ecurring ");
            String choice = sc.nextLine().toUpperCase();
            switch (choice) {
                case "S":
                    LocalDate sdate = null;
                    String schoice = null;
                    List<Event> eventsOnDate = new ArrayList<>();
                    while(true){
                        System.out.print("Date of event: MM/DD/YYYY: ");
                        schoice = sc.nextLine();
                        try{
                            sdate = LocalDate.parse(schoice, DateTimeFormatter.ofPattern("M/d/yyyy"));
                            System.out.println();
                            for(Event e : cal.getOneTimeEvents()){
                                if(e.occurs(sdate)){
                                eventsOnDate.add(e);
                                System.out.print(e.display());
                                }
                            }
                            if(eventsOnDate.isEmpty()){
                                System.out.println("Date specified has no events\n");
                                exit = true;
                                break;
                            }
                            else {
                                break;
                            }
                        }
                        catch (DateTimeParseException e){
                            System.out.println("Invalid date format\n");
                        }
                    }
                    if (!eventsOnDate.isEmpty()){
                        boolean removed = false;
                        while(!removed){
                            System.out.print("\nEnter the name of event to delete: ");
                            String dchoice = sc.nextLine().toUpperCase();
                            for(Event e : eventsOnDate){
                                if(e.getName().toUpperCase().equals(dchoice)){
                                    cal.deleteEvent(e);
                                    removed = true;
                                }
                            }
                            if(removed){
                                System.out.println("\nDeleted Event");
                                exit = true;
                                break;
                            }
                            else{
                                System.out.println("Error: No event found with the specified name on this date\n");
                            }
                        }
                    }
                    break;

                case "A":
                LocalDate adate = null;
                boolean date = false;
                String achoice = null;
                    while(!date){
                        System.out.print("Date of event: MM/DD/YYYY: ");
                        achoice = sc.nextLine();
                        try {   
                            adate = LocalDate.parse(achoice, DateTimeFormatter.ofPattern("M/d/yyyy"));
                            date = true;
                        }
                        catch (DateTimeParseException e){
                            System.out.println("Invalid Date format. Please try again\n");
                        }
                    }
                    List<Event> toRemove = new ArrayList<>();
                    boolean removed1 = false;
                    for(Event e : cal.getOneTimeEvents()){
                        if(e.occurs(adate)){
                            toRemove.add(e);
                        }
                    }
                    if(toRemove.size() > 0){
                        removed1 = true;
                    }

                    for (Event e : toRemove){
                        cal.deleteAllOn(e);
                    }
                    if(removed1){
                        System.out.println("Deleted all events on: " + achoice);
                        exit = true;
                    }
                    else{
                        System.out.println("The date " + achoice + " has no events scheduled");
                        exit = true;
                    }
                    break;

                case "R":
                    while(true){
                        System.out.print("Enter name of recurring event to delete: ");
                        String rchoice = sc.nextLine().toUpperCase();
                        boolean removed2 = cal.deleteRecurring(rchoice);
                        if (removed2){
                            System.out.println("\nRecurring event deleted");
                            exit = true;
                            break;
                        }
                        else if (rchoice.equals("EXIT")){
                            exit = true;
                            break;
                        }
                        else{
                            System.out.println("\nno recurring event named: " + rchoice + ". If you want to exit to main menu type EXIT");
                        }
                    }
                    break;
                default:
                System.out.println("Invalid Option");
            }
        }
    }
}