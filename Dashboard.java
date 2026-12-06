import java.time.LocalDate;
import java.util.ArrayList;

// Feature 2: Create and Manage Trips (+ search, reminders, profile). Inside a trip it calls the feature classes.
public class Dashboard {

    // all trip features. Every one of them IS-A Feature, so the same line FEATURES[i].run(trip) works for all.
    static final Feature[] FEATURES = {
        new DestinationMenu(), new ItineraryMenu(), new BudgetMenu(), new ExpenseMenu(),
        new BookingMenu("Accommodation"), new BookingMenu("Transport"),
        new PackingMenu(), new NoteMenu(), new ReportMenu()
    };

    static void run(User u) {
        Console.say("\nWelcome, " + u.getName() + "!");
        if (u.isGuest()) Console.say("Guest mode: you can try everything, but nothing is saved. Register to keep your trips.");
        else showReminders(u, 7);

        while (true) {
            int c = Console.menu("DASHBOARD - " + u.getName(), "Logout", new String[]{
                "Create a new trip", "My trips (open one)", "Edit trip details", "Delete a trip", "Search trips", "Reminders", "My profile"});
            if (c == 0) {
                if (u.isGuest()) for (Trip t : Data.tripsOf(u)) Data.deleteTrip(t);   // guest data is thrown away
                Console.say("Logged out.");
                return;
            }
            try {
                Trip t = (c >= 2 && c <= 4) ? pickTrip(u, c == 2 ? "open" : c == 3 ? "edit" : "delete") : null;
                if (c == 1) createTrip(u);
                else if (c == 2 && t != null) openTrip(t);
                else if (c == 3 && t != null && fillTrip(t)) Console.say("Trip updated.");
                else if (c == 4 && t != null && Console.yesNo("Delete trip " + t.name + " and everything inside it?")) Data.deleteTrip(t);
                else if (c == 5) search(u);
                else if (c == 6) showReminders(u, 3650);
                else if (c == 7 && profile(u)) return;       // true = account deleted
            } catch (BackException e) {
                Console.say("Back to the dashboard.");
            }
        }
    }

    // ---------------- inside one trip ----------------
    static void openTrip(Trip t) {
        String[] titles = new String[FEATURES.length];
        for (int i = 0; i < titles.length; i++) titles[i] = FEATURES[i].title();
        while (true) {
            int c = Console.menu("TRIP: " + t.name + " [" + t.status() + "]", "Back", titles);
            if (c == 0) return;
            FEATURES[c - 1].run(t);           // polymorphism: the right feature class runs
        }
    }

    // ---------------- trips: Create / Read / Update / Delete ----------------
    static void createTrip(User u) {
        Console.say("\n========== Create Trip ==========  (type back at any question to go back)");
        Trip t = new Trip();
        t.ownerId = u.getId();
        if (!fillTrip(t)) {
            Console.say("Cancelled.");
            return;
        }
        t.id = Data.nextId();
        Data.trips.add(t);
        Console.say("Trip created!");
        if (Console.yesNo("Open it now to add destinations, itinerary, budget...?")) openTrip(t);
    }

    // asks one value again and again until it is valid. kind: date, int, amount, currency
    static String ask(String label, String cur, String kind) {
        while (true) {
            String s = Console.text(label, cur);
            try {
                Util.check(kind, s);
                return s;
            } catch (InvalidInputException e) {
                Console.say("  " + e.getMessage());
            }
        }
    }

    // used for Create and for Edit (Enter keeps the old value). Returns false if the user typed 0 (= back).
    static boolean fillTrip(Trip t) {
        boolean add = (t.id == 0);
        String name = Console.text("Trip name", add ? null : t.name);
        if (name.equals("0")) return false;
        LocalDate start = LocalDate.parse(ask("Start date (yyyy-MM-dd)", add ? null : t.start.toString(), "date"));
        LocalDate end;
        while (true) {
            end = LocalDate.parse(ask("End date (yyyy-MM-dd)", add ? null : t.end.toString(), "date"));
            if (!end.isBefore(start)) break;
            Console.say("  End date cannot be before the start date.");
        }
        int travellers = Integer.parseInt(ask("Number of travellers", add ? null : "" + t.travellers, "int"));
        Console.say("  Currencies: " + String.join(", ", Util.CURRENCIES));
        String currency = ask("Currency", add ? null : t.currency, "currency").toUpperCase();
        double budget = Double.parseDouble(ask("Total budget (" + currency + ")", add ? null : "" + t.budget, "amount"));
        // everything answered: now save it (so "back" in the middle changes nothing)
        t.name = name;
        t.start = start;
        t.end = end;
        t.travellers = travellers;
        t.currency = currency;
        t.budget = budget;
        return true;
    }

    static Trip pickTrip(User u, String action) {
        ArrayList<Trip> list = Data.tripsOf(u);
        if (list.isEmpty()) {
            Console.say("You have no trips yet. Create one first.");
            return null;
        }
        Console.say("\nYour trips:");
        for (int i = 0; i < list.size(); i++) {
            Trip t = list.get(i);
            Console.say("  " + (i + 1) + ". " + t.name + " [" + t.status() + "] " + t.start + " to " + t.end + " | budget " + Util.money(t.budget, t.currency));
        }
        int n = Console.number("Trip number to " + action + " (0 = cancel)", 0, list.size());
        return n == 0 ? null : list.get(n - 1);
    }

    // ---------------- search my trips by trip name, city or country ----------------
    static void search(User u) {
        String word = Console.text("Search word (trip name, city or country)").toLowerCase();
        int found = 0;
        for (Trip t : Data.tripsOf(u)) {
            boolean hit = t.name.toLowerCase().contains(word);
            for (String[] r : Data.rowsOf("destination", t.id)) {
                if (r[3].toLowerCase().contains(word) || r[4].toLowerCase().contains(word)) hit = true;
            }
            if (hit) {
                Console.say("  - " + t.name + " [" + t.status() + "] " + t.start + " to " + t.end);
                found++;
            }
        }
        if (found == 0) Console.say("No trip found.");
    }

    // ---------------- reminders (from the notes of all trips) ----------------
    static void showReminders(User u, int days) {
        LocalDate limit = LocalDate.now().plusDays(days);
        boolean any = false;
        for (Trip t : Data.tripsOf(u)) {
            for (String[] r : Data.rowsOf("note", t.id)) {
                if (r[4].equalsIgnoreCase("none") || r[5].equalsIgnoreCase("yes") || LocalDate.parse(r[4]).isAfter(limit)) continue;
                if (!any) Console.say("\n*** REMINDERS ***");
                any = true;
                Console.say("  [" + (LocalDate.parse(r[4]).isBefore(LocalDate.now()) ? "OVERDUE " : "") + r[4] + "] " + t.name + ": " + r[3]);
            }
        }
        if (!any && days > 7) Console.say("No pending reminders.");
    }

    // ---------------- profile (returns true if the account was deleted) ----------------
    static boolean profile(User u) {
        if (u.isGuest()) {
            Console.say("Guests have no profile. Please register.");
            return false;
        }
        while (true) {
            int c = Console.menu("MY PROFILE", "Back", new String[]{"View profile", "Update profile", "Change password", "Delete my account"});
            if (c == 0) return false;
            try {
                if (c == 1) {
                    Console.say("Name  : " + u.getName() + "\nEmail : " + u.getEmail() + "\nPhone : " + u.getPhone());
                } else if (c == 2) {
                    String name = Auth.askName(u.getName());
                    if (name.equals("0")) continue;               // 0 = back
                    String email = Auth.askContact(true, u.getEmail(), u);
                    String phone = Auth.askContact(false, u.getPhone(), u);
                    u.setName(name);                              // saved only when all 3 answers are done
                    u.setEmail(email);
                    u.setPhone(phone);
                    Console.say("Profile updated.");
                } else if (c == 3) {
                    if (Auth.passwordMatches(u, Console.input("Current password: "))) {
                        u.setPassHash(Util.hash(Auth.askPassword()));
                        Console.say("Password changed.");
                    } else {
                        Console.say("Wrong current password.");
                    }
                } else if (Console.yesNo("This deletes your account and ALL your trips. Are you sure?")) {
                    if (Auth.passwordMatches(u, Console.input("Type your password to confirm: "))) {
                        Data.deleteUser(u);
                        Console.say("Account deleted.");
                        return true;
                    }
                    Console.say("Wrong password. Nothing deleted.");
                }
            } catch (BackException e) {
                Console.say("Back to the profile menu.");
            }
        }
    }
}
