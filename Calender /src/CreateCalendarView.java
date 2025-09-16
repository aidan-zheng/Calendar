import java.time.*;
import java.time.format.DateTimeFormatter;
public class CreateCalendarView {
    public static void main(String[] args){
        LocalDate today = LocalDate.now();
        LocalDate firstofMonth = today.withDayOfMonth(1);
        int daysInMonth = firstofMonth.lengthOfMonth();

        // Create the first two lines for format
        DateTimeFormatter header = DateTimeFormatter.ofPattern("MMMM yyyy");
        System.out.println(header.format(firstofMonth));
        System.out.println("Su Mo Tu We Th Fr Sa");

        // Start at the correct day of the month
        int dayOfweek = firstofMonth.getDayOfWeek().getValue();
        int whiteSpace = dayOfweek%7;

        for(int i = 0; i < whiteSpace; i++){
            System.out.print("   ");
        }

        // Print the days in the month
        for (int i = 1; i<=daysInMonth; i++){
            LocalDate curr = firstofMonth.withDayOfMonth(i);
            if (curr.equals(today)){
                System.out.printf(" [%2d]", i);
            }
            else {
                System.out.printf("%3d", i);
            }
            // Print new line at end of week
            if((i + whiteSpace) % 7 == 0){
                System.out.println();
            }
        }        
    }
}
