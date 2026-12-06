import java.util.ArrayList;

// PARENT of all trip features. It has the whole CRUD code: View (Read), Add (Create), Edit (Update), Delete.
// A child class only tells: its title, its type name, its field names and what kind of value each field is.
// Every row is saved as a String[]:  [0] type  [1] id  [2] tripId  [3...] the fields
public abstract class Feature {
    Trip trip;                                         // the trip we are working in
    String[] selected;                                 // GUI only: the row chosen in the table (null in the terminal version)

    abstract String title();                           // name in the menu
    String type() { return ""; }                       // name used inside items.txt
    String[] labels() { return new String[0]; }        // field names
    String defaultValue(int i) { return null; }        // value used when the user just presses Enter while adding
    String[] extras() { return new String[0]; }        // extra menu options of this feature
    void extra(int n) { }                              // runs extra option number n
    void changed() { }                                 // called after an add / edit / delete

    // what kind of value each field is: text, int, amount, date, time, yesno, category ...
    String[] kinds() {
        String[] k = new String[labels().length];
        java.util.Arrays.fill(k, "text");
        return k;
    }

    // checks one value. A child class can override it for special rules.
    void check(int i, String value) throws InvalidInputException {
        Util.check(kinds()[i], value);
    }

    // ---------------- menu of the feature ----------------
    void run(Trip t) {
        trip = t;
        String[] options = new String[4 + extras().length];
        options[0] = "View";
        options[1] = "Add";
        options[2] = "Edit";
        options[3] = "Delete";
        for (int i = 0; i < extras().length; i++) options[4 + i] = extras()[i];

        while (true) {
            int c = Console.menu(title() + " - " + trip.name, "Back", options);
            if (c == 0) return;
            try {
                if (c == 1) view();
                else if (c == 2) add();
                else if (c == 3) edit();
                else if (c == 4) delete();
                else extra(c - 4);
            } catch (BackException e) {
                Console.say("Back to the menu.");
            }
        }
    }

    // ---------------- CRUD ----------------
    ArrayList<String[]> rows() {
        return Data.rowsOf(type(), trip.id);
    }

    // one row as text: field1 | field2 | field3
    static String show(String[] r) {
        return String.join(" | ", java.util.Arrays.copyOfRange(r, 3, r.length));
    }

    // READ
    void view() {
        ArrayList<String[]> list = rows();
        if (list.isEmpty()) {
            Console.say("  (nothing added yet)");
            return;
        }
        Console.say("  " + String.join(" | ", labels()) + "   [" + trip.currency + "]");
        for (int i = 0; i < list.size(); i++) Console.say("  " + (i + 1) + ". " + show(list.get(i)));
    }

    // asks the user for every field. old = the row when editing (Enter keeps the old value), null when adding
    // Returns null when the user types 0 at the first question (= back).
    String[] ask(String[] old) {
        Console.say("  (type back at any question to go back)");
        String[] v = new String[labels().length];
        for (int i = 0; i < v.length; i++) {
            String cur = old != null ? old[3 + i] : defaultValue(i);
            while (true) {
                String answer = Console.text(labels()[i], cur);
                if (i == 0 && answer.equals("0")) return null;
                v[i] = Util.clean(answer);
                try {
                    check(i, v[i]);
                    break;
                } catch (InvalidInputException e) {
                    Console.say("  " + e.getMessage());
                }
            }
        }
        return v;
    }

    // CREATE
    void add() {
        String[] v = ask(null);
        if (v == null) {
            Console.say("Cancelled.");
            return;
        }
        String[] r = new String[3 + v.length];
        r[0] = type();
        r[1] = "" + Data.nextId();
        r[2] = "" + trip.id;
        for (int i = 0; i < v.length; i++) r[3 + i] = v[i];
        Data.items.add(r);
        Console.say("Added.");
        changed();
    }

    // lets the user choose one row (null = cancelled)
    String[] pick(String action) {
        if (selected != null) return selected;
        ArrayList<String[]> list = rows();
        if (list.isEmpty()) {
            Console.say("  (nothing added yet)");
            return null;
        }
        view();
        int n = Console.number("Number to " + action + " (0 = cancel)", 0, list.size());
        return n == 0 ? null : list.get(n - 1);
    }

    // UPDATE
    void edit() {
        String[] r = pick("edit");
        if (r == null) return;
        String[] v = ask(r);
        if (v == null) {
            Console.say("Cancelled.");
            return;
        }
        for (int i = 0; i < v.length; i++) r[3 + i] = v[i];
        Console.say("Updated.");
        changed();
    }

    // DELETE
    void delete() {
        String[] r = pick("delete");
        if (r != null && Console.yesNo("Delete: " + show(r) + " ?")) {
            Data.items.remove(r);
            Console.say("Deleted.");
            changed();
        }
    }
}
