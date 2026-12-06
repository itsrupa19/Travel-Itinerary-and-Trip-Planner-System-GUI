import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

// Feature 10: Trip Summary & Expense Report. It overrides run() because it has no add/edit/delete.
public class ReportMenu extends Feature {
    @Override String title() { return "Trip summary & expense report"; }

    @Override
    void run(Trip t) {
        while (true) {
            int c = Console.menu("Summary & report - " + t.name, "Back", new String[]{"Show on screen", "Save as a text file"});
            if (c == 0) return;
            String text = build(t);
            if (c == 1) {
                Console.say("\n" + text);
            } else {
                try {
                    Files.createDirectories(Path.of(Data.DIR));
                    String file = Data.DIR + "/report_" + t.id + "_" + t.name.replaceAll("[^A-Za-z0-9]", "_") + ".txt";
                    Files.writeString(Path.of(file), text);
                    Console.say("Report saved: " + file);
                } catch (IOException e) {
                    Console.say("Could not save the report: " + e.getMessage());
                }
            }
        }
    }

    // the whole report as one text
    static String build(Trip t) {
        String s = "==================== TRIP SUMMARY ====================\n";
        s += "Trip        : " + t.name + " [" + t.status() + "]\n";
        s += "Dates       : " + t.start + " to " + t.end + " (" + t.days() + " days)\n";
        s += "Travellers  : " + t.travellers + "\n";
        s += "Currency    : " + t.currency + "\n";
        s += "\n--- Destinations ---\n" + list(t, "destination");
        s += "\n--- Budget vs spending ---\n" + t.budgetTable();
        s += "\n--- Day-wise itinerary ---\n" + ItineraryMenu.dayWise(t);
        s += "\n--- Accommodation ---\n" + list(t, "accommodation");
        s += "\n--- Transport ---\n" + list(t, "transport");

        s += "\n--- Packing checklist ---\n" + list(t, "packing");
        s += "\n--- Notes & reminders ---\n" + list(t, "note");

        s += "\n==================== EXPENSE REPORT ====================\n" + list(t, "expense");
        s += "Bookings (accommodation + transport) are counted in the total.\n";
        s += "TOTAL SPENT: " + Util.money(t.totalSpent(), t.currency) + "\n";
        return s;
    }

    // all rows of one type, one per line
    static String list(Trip t, String type) {
        String s = "";
        for (String[] r : Data.rowsOf(type, t.id)) s += "  - " + show(r) + "\n";
        return s.isEmpty() ? "  (none)\n" : s;
    }
}
