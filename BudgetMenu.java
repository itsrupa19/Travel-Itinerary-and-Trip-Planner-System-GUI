// Feature 5: Trip Budget Planning (planned amount for each category + total budget)
public class BudgetMenu extends Feature {
    @Override String title() { return "Budget planning"; }
    @Override String type() { return "budget"; }
    @Override String[] labels() { return new String[]{"Category", "Planned amount"}; }
    @Override String[] kinds() { return new String[]{"category", "amount"}; }
    @Override String[] extras() { return new String[]{"Change total budget", "Budget status"}; }

    @Override
    void extra(int n) {
        if (n == 1) {
            while (true) {
                String s = Console.text("Total budget (" + trip.currency + ")", "" + trip.budget);
                try {
                    Util.checkAmount(s);
                    trip.budget = Double.parseDouble(s);
                    break;
                } catch (InvalidInputException e) {
                    Console.say("  " + e.getMessage());
                }
            }
        } else {
            Console.say("\n" + trip.budgetTable());
        }
    }
}
