// Feature 9: Travel Notes & Reminders (the reminder date is shown on the Dashboard after login)
public class NoteMenu extends Feature {
    @Override String title() { return "Notes & reminders"; }
    @Override String type() { return "note"; }
    @Override String[] labels() { return new String[]{"Note", "Reminder date (yyyy-MM-dd or none)", "Done (yes/no)"}; }
    @Override String[] kinds() { return new String[]{"text", "optdate", "yesno"}; }
    @Override String[] extras() { return new String[]{"Mark done / not done"}; }

    @Override
    String defaultValue(int i) {
        return i == 1 ? "none" : (i == 2 ? "no" : null);
    }

    @Override
    void extra(int n) {
        String[] r = pick("mark");
        if (r != null) {
            r[5] = r[5].equalsIgnoreCase("yes") ? "no" : "yes";
            Console.say("  " + show(r));
        }
    }
}
