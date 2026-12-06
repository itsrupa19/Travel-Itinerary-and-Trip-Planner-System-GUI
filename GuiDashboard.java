import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

// GUI: Dashboard (trips table) + open a trip + profile. Same logic as Dashboard.java, but with buttons.
public class GuiDashboard {
    static User user;
    static DefaultTableModel model;
    static JTable table;
    static ArrayList<Trip> shown;          // the trips that are in the table now (same order)

    // after login: dashboard + reminders
    static void show(User u) {
        user = u;
        showPage();
        if (!u.isGuest()) {
            String r = GuiMain.capture(() -> Dashboard.showReminders(u, 7));
            if (!r.isEmpty()) GuiMain.showText("Reminders", r);
        }
    }

    static void showPage() {
        JPanel p = GuiMain.page("DASHBOARD - " + user.getName() + (user.isGuest() ? "   (Guest: nothing is saved)" : ""));
        model = new DefaultTableModel(new String[]{"Trip name", "Status", "Start", "End", "Travellers", "Budget"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel b = new JPanel();
        b.add(GuiMain.button("Create trip", GuiDashboard::create));
        b.add(GuiMain.button("Open trip", GuiDashboard::open));
        b.add(GuiMain.button("Edit trip", GuiDashboard::edit));
        b.add(GuiMain.button("Delete trip", GuiDashboard::delete));
        b.add(GuiMain.button("Search", GuiDashboard::search));
        b.add(GuiMain.button("Show all", () -> fill(Data.tripsOf(user))));
        b.add(GuiMain.button("Reminders", () -> GuiMain.showText("Reminders", GuiMain.capture(() -> Dashboard.showReminders(user, 3650)))));
        b.add(GuiMain.button("My profile", GuiDashboard::profile));
        b.add(GuiMain.button("Logout", GuiDashboard::logout));
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(b, BorderLayout.SOUTH);
        fill(Data.tripsOf(user));
        GuiMain.show(p);
    }

    static void fill(ArrayList<Trip> list) {
        shown = list;
        model.setRowCount(0);
        for (Trip t : list) model.addRow(new Object[]{t.name, t.status(), t.start, t.end, t.travellers, Util.money(t.budget, t.currency)});
    }

    // the trip selected in the table (null + message if none)
    static Trip selected() {
        int r = table.getSelectedRow();
        if (r < 0) {
            GuiMain.message("Select a trip in the table first.");
            return null;
        }
        return shown.get(r);
    }

    static void logout() {
        if (user.isGuest()) for (Trip t : Data.tripsOf(user)) Data.deleteTrip(t);   // guest data is thrown away
        GuiMain.home();
    }

    // ---------------- trips: Create / Edit / Delete / Search ----------------
    static void create() {
        Trip t = new Trip();
        t.ownerId = user.getId();
        if (!tripForm(t)) return;
        t.id = Data.nextId();
        Data.trips.add(t);
        fill(Data.tripsOf(user));
        if (GuiMain.confirm("Trip created! Open it now to add destinations, itinerary, budget...?")) openTrip(t);
    }

    static void edit() {
        Trip t = selected();
        if (t != null && tripForm(t)) {
            fill(Data.tripsOf(user));
            GuiMain.message("Trip updated.");
        }
    }

    static void delete() {
        Trip t = selected();
        if (t != null && GuiMain.confirm("Delete trip " + t.name + " and everything inside it?")) {
            Data.deleteTrip(t);
            fill(Data.tripsOf(user));
        }
    }

    // used for Create and for Edit (the boxes already show the old values). Returns false if the user pressed Cancel.
    static boolean tripForm(Trip t) {
        boolean add = (t.id == 0);
        String[] old = add ? new String[]{"", "", "", "", "", ""}
                : new String[]{t.name, "" + t.start, "" + t.end, "" + t.travellers, t.currency, "" + t.budget};
        String[] v = GuiMain.form(add ? "Create Trip" : "Edit Trip",
                new String[]{"Trip name", "Start date (yyyy-MM-dd)", "End date (yyyy-MM-dd)", "Number of travellers", "Currency (" + String.join(", ", Util.CURRENCIES) + ")", "Total budget"},
                old, x -> {
                    if (x[0].isEmpty()) throw new InvalidInputException("Trip name is required.");
                    Util.check("date", x[1]);
                    Util.check("date", x[2]);
                    if (LocalDate.parse(x[2]).isBefore(LocalDate.parse(x[1]))) throw new InvalidInputException("End date cannot be before the start date.");
                    Util.check("int", x[3]);
                    Util.check("currency", x[4]);
                    Util.check("amount", x[5]);
                });
        if (v == null) return false;
        t.name = Util.clean(v[0]);
        t.start = LocalDate.parse(v[1]);
        t.end = LocalDate.parse(v[2]);
        t.travellers = Integer.parseInt(v[3]);
        t.currency = v[4].toUpperCase();
        t.budget = Double.parseDouble(v[5]);
        return true;
    }

    // search my trips by trip name, city or country
    static void search() {
        String word = JOptionPane.showInputDialog(GuiMain.frame, "Search word (trip name, city or country):");
        if (word == null || word.isBlank()) return;
        word = word.trim().toLowerCase();
        ArrayList<Trip> found = new ArrayList<>();
        for (Trip t : Data.tripsOf(user)) {
            boolean hit = t.name.toLowerCase().contains(word);
            for (String[] r : Data.rowsOf("destination", t.id)) {
                if (r[3].toLowerCase().contains(word) || r[4].toLowerCase().contains(word)) hit = true;
            }
            if (hit) found.add(t);
        }
        if (found.isEmpty()) GuiMain.message("No trip found.");
        else fill(found);
    }

    // ---------------- inside one trip: one tab for every feature ----------------
    static void open() {
        Trip t = selected();
        if (t != null) openTrip(t);
    }

    static void openTrip(Trip t) {
        JPanel p = GuiMain.page("TRIP: " + t.name + " [" + t.status() + "]");
        JTabbedPane tabs = new JTabbedPane();
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        for (Feature f : Dashboard.FEATURES) tabs.addTab(f.title(), new GuiFeature(f, t));
        tabs.addChangeListener(e -> ((GuiFeature) tabs.getSelectedComponent()).reload());     // fresh data when a tab is opened
        JPanel b = new JPanel();
        b.add(GuiMain.button("Back", GuiDashboard::showPage));
        p.add(tabs, BorderLayout.CENTER);
        p.add(b, BorderLayout.SOUTH);
        GuiMain.show(p);
    }

    // ---------------- profile ----------------
    static void profile() {
        if (user.isGuest()) {
            GuiMain.message("Guests have no profile. Please register.");
            return;
        }
        JPanel p = GuiMain.page("MY PROFILE");
        JLabel info = new JLabel("<html>Name : " + user.getName() + "<br>Email : " + user.getEmail() + "<br>Phone : " + user.getPhone() + "</html>");
        info.setFont(new Font("SansSerif", Font.PLAIN, 18));
        JPanel b = new JPanel();
        b.add(GuiMain.button("Update profile", GuiDashboard::updateProfile));
        b.add(GuiMain.button("Change password", GuiDashboard::changePassword));
        b.add(GuiMain.button("Delete my account", GuiDashboard::deleteAccount));
        b.add(GuiMain.button("Back", GuiDashboard::showPage));
        p.add(GuiMain.center(info), BorderLayout.CENTER);
        p.add(b, BorderLayout.SOUTH);
        GuiMain.show(p);
    }

    static void updateProfile() {
        String[] v = GuiMain.form("Update profile", new String[]{"Full name", "Email", "Phone"},
                new String[]{user.getName(), user.getEmail(), user.getPhone()}, x -> {
                    Util.checkName(x[0]);
                    Util.checkEmail(x[1]);
                    Util.checkPhone(x[2]);
                    User other = Auth.find(x[1]);
                    if (other != null && other != user) throw new InvalidInputException("This email is already registered.");
                    other = Auth.find(x[2]);
                    if (other != null && other != user) throw new InvalidInputException("This phone is already registered.");
                });
        if (v == null) return;
        user.setName(v[0]);
        user.setEmail(v[1].toLowerCase());
        user.setPhone(Util.cleanPhone(v[2]));
        GuiMain.message("Profile updated.");
        profile();
    }

    static void changePassword() {
        String[] v = GuiMain.form("Change password", new String[]{"Current password", "New password", "Confirm password"}, new String[]{"", "", ""}, x -> {
            if (!Auth.passwordMatches(user, x[0])) throw new InvalidInputException("Wrong current password.");
            Util.checkPassword(x[1]);
            if (!x[1].equals(x[2])) throw new InvalidInputException("Passwords do not match.");
        });
        if (v == null) return;
        user.setPassHash(Util.hash(v[1]));
        GuiMain.message("Password changed.");
    }

    static void deleteAccount() {
        if (!GuiMain.confirm("This deletes your account and ALL your trips. Are you sure?")) return;
        String[] v = GuiMain.form("Type your password to confirm", new String[]{"Password"}, new String[]{""}, x -> {
            if (!Auth.passwordMatches(user, x[0])) throw new InvalidInputException("Wrong password. Nothing deleted.");
        });
        if (v == null) return;
        Data.deleteUser(user);
        GuiMain.message("Account deleted.");
        GuiMain.home();
    }
}
