import java.util.ArrayList;
import java.util.Collections;

// Feature 4: Day-Wise Travel Itinerary
public class ItineraryMenu extends Feature {
    @Override String title() { return "Day-wise itinerary"; }
    @Override String type() { return "itinerary"; }
    @Override String[] labels() { return new String[]{"Day", "Time (HH:mm)", "Activity", "Place", "Cost"}; }
    @Override String[] kinds() { return new String[]{"int", "time", "text", "text", "amount"}; }
    @Override String[] extras() { return new String[]{"Show day-wise plan"}; }

    // the day must be inside the trip days
    @Override
    void check(int i, String value) throws InvalidInputException {
        if (i == 0) Util.checkNumber(value, 1, trip.days());
        else super.check(i, value);
    }

    @Override
    void extra(int n) {
        Console.say("\n" + dayWise(trip));
    }

    // the plan of every day, sorted by time (row: [3] day [4] time [5] activity [6] place [7] cost)
    static String dayWise(Trip t) {
        String s = "";
        for (int d = 1; d <= t.days(); d++) {
            s += "Day " + d + " (" + t.start.plusDays(d - 1) + ")\n";
            ArrayList<String> day = new ArrayList<>();
            for (String[] r : Data.rowsOf("itinerary", t.id)) {
                if (Integer.parseInt(r[3]) == d) day.add(r[4] + "  " + r[5] + " @ " + r[6] + "  (" + r[7] + " " + t.currency + ")");
            }
            Collections.sort(day);                      // the time is at the start, so this sorts by time
            if (day.isEmpty()) s += "  - free day -\n";
            for (String x : day) s += "  " + x + "\n";
        }
        return s;
    }
}
