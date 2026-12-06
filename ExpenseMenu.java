import java.time.LocalDate;

// Feature 6: Expense Tracking
public class ExpenseMenu extends Feature {
    @Override String title() { return "Expense tracking"; }
    @Override String type() { return "expense"; }
    @Override String[] labels() { return new String[]{"Category", "Description", "Amount", "Date (yyyy-MM-dd)"}; }
    @Override String[] kinds() { return new String[]{"category", "text", "amount", "date"}; }
    @Override String[] extras() { return new String[]{"Spending by category", "Cost per person"}; }

    // the date is today when the user just presses Enter
    @Override
    String defaultValue(int i) {
        return i == 3 ? LocalDate.now().toString() : null;
    }

    @Override
    void extra(int n) {
        if (n == 1) Console.say("\n" + trip.budgetTable());
        else Console.say("Total " + Util.money(trip.totalSpent(), trip.currency) + " for " + trip.travellers + " traveller(s) = "
                + Util.money(trip.totalSpent() / trip.travellers, trip.currency) + " per person");
    }

    // budget warning after every change
    @Override
    void changed() {
        if (trip.alert() != null) Console.say(trip.alert());
    }
}
