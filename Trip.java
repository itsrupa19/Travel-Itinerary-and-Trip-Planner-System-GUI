import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

// One trip. It also knows its own days, status and money calculations.
public class Trip {
    int id, ownerId, travellers;
    String name, currency;
    LocalDate start, end;
    double budget;

    int days() {
        return (int) ChronoUnit.DAYS.between(start, end) + 1;
    }

    String status() {
        LocalDate today = LocalDate.now();
        if (today.isBefore(start)) return "Upcoming";
        if (today.isAfter(end)) return "Completed";
        return "Ongoing";
    }

    // planned amount of one category (rows saved by BudgetMenu)
    double planned(String category) {
        double sum = 0;
        for (String[] r : Data.rowsOf("budget", id)) if (r[3].equalsIgnoreCase(category)) sum += Double.parseDouble(r[4]);
        return sum;
    }

    // spent = expenses of the category + bookings (accommodation and transport rows are saved with that type name)
    double spent(String category) {
        double sum = 0;
        for (String[] r : Data.rowsOf("expense", id)) if (r[3].equalsIgnoreCase(category)) sum += Double.parseDouble(r[5]);
        for (String[] r : Data.rowsOf(category.toLowerCase(), id)) sum += Double.parseDouble(r[7]);
        return sum;
    }

    double totalSpent() {
        double sum = 0;
        for (String c : Util.CATEGORIES) sum += spent(c);
        return sum;
    }

    // warning text when the spending is near or over the budget (null = fine)
    String alert() {
        double spent = totalSpent();
        if (spent > budget) return "[WARNING] Over budget by " + Util.money(spent - budget, currency);
        if (budget > 0 && spent >= 0.8 * budget) return "[CAREFUL] You have used " + (int) (spent * 100 / budget) + "% of the budget.";
        return null;
    }

    String budgetTable() {
        String s = String.format("%-15s %12s %12s %12s%n", "Category", "Planned", "Spent", "Left");
        double plan = 0;
        for (String c : Util.CATEGORIES) {
            s += String.format(Locale.US, "%-15s %12.2f %12.2f %12.2f%n", c, planned(c), spent(c), planned(c) - spent(c));
            plan += planned(c);
        }
        s += String.format(Locale.US, "%-15s %12.2f %12.2f %12.2f%n", "TOTAL", plan, totalSpent(), plan - totalSpent());
        s += "Trip budget : " + Util.money(budget, currency) + "\n";
        s += "Total spent : " + Util.money(totalSpent(), currency) + "\n";
        s += "Remaining   : " + Util.money(budget - totalSpent(), currency) + "\n";
        s += alert() != null ? alert() + "\n" : "Budget is on track.\n";
        return s;
    }

    // one line in trips.txt
    String toLine() {
        return id + "|" + ownerId + "|" + Util.clean(name) + "|" + start + "|" + end + "|" + travellers + "|" + currency + "|" + budget;
    }

    static Trip parse(String[] p) {
        Trip t = new Trip();
        t.id = Integer.parseInt(p[0]);
        t.ownerId = Integer.parseInt(p[1]);
        t.name = p[2];
        t.start = LocalDate.parse(p[3]);
        t.end = LocalDate.parse(p[4]);
        t.travellers = Integer.parseInt(p[5]);
        t.currency = p[6];
        t.budget = Double.parseDouble(p[7]);
        return t;
    }
}
