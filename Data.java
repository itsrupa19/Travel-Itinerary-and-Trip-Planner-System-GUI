import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

// Keeps all data in memory and saves / loads it from txt files in the "data" folder.
//   users.txt : id|name|email|phone|passwordHash
//   trips.txt : id|ownerId|name|start|end|travellers|currency|budget
//   items.txt : type|id|tripId|field1|field2 ...   (every row of every feature)
// Guest data (ownerId 0) is never saved.
public class Data {
    static final String DIR = "data";

    static ArrayList<User> users = new ArrayList<>();
    static ArrayList<Trip> trips = new ArrayList<>();
    static ArrayList<String[]> items = new ArrayList<>();
    static int lastId = 0;

    static int nextId() {
        return ++lastId;
    }

    static Trip findTrip(int id) {
        for (Trip t : trips) if (t.id == id) return t;
        return null;
    }

    static ArrayList<Trip> tripsOf(User u) {
        ArrayList<Trip> list = new ArrayList<>();
        for (Trip t : trips) if (t.ownerId == u.getId()) list.add(t);
        return list;
    }

    // all rows of one feature type (destination, expense ...) inside one trip
    static ArrayList<String[]> rowsOf(String type, int tripId) {
        ArrayList<String[]> list = new ArrayList<>();
        for (String[] r : items) if (r[0].equals(type) && r[2].equals("" + tripId)) list.add(r);
        return list;
    }

    // deleting a trip also deletes everything inside it
    static void deleteTrip(Trip t) {
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i)[2].equals("" + t.id)) items.remove(i);
        }
        trips.remove(t);
    }

    static void deleteUser(User u) {
        for (Trip t : tripsOf(u)) deleteTrip(t);
        users.remove(u);
    }

    // ---------------- load ----------------
    static void load() {
        for (String[] p : read("users.txt")) {
            try { User u = User.parse(p); users.add(u); lastId = Math.max(lastId, u.getId()); }
            catch (Exception e) { System.out.println("Skipped a damaged line in users.txt"); }
        }
        for (String[] p : read("trips.txt")) {
            try { Trip t = Trip.parse(p); trips.add(t); lastId = Math.max(lastId, t.id); }
            catch (Exception e) { System.out.println("Skipped a damaged line in trips.txt"); }
        }
        for (String[] p : read("items.txt")) {
            try { lastId = Math.max(lastId, Integer.parseInt(p[1])); items.add(p); }
            catch (Exception e) { System.out.println("Skipped a damaged line in items.txt"); }
        }
    }

    static ArrayList<String[]> read(String file) {
        ArrayList<String[]> list = new ArrayList<>();
        Path path = Path.of(DIR, file);
        if (!Files.exists(path)) return list;
        try {
            for (String line : Files.readAllLines(path)) {
                if (!line.isBlank()) list.add(line.split("\\|", -1));
            }
        } catch (IOException e) {
            System.out.println("Could not read " + file + ": " + e.getMessage());
        }
        return list;
    }

    // ---------------- save ----------------
    static void save() {
        try {
            Files.createDirectories(Path.of(DIR));

            ArrayList<String> out = new ArrayList<>();
            for (User u : users) out.add(u.toLine());
            Files.write(Path.of(DIR, "users.txt"), out);

            out = new ArrayList<>();
            for (Trip t : trips) if (t.ownerId != 0) out.add(t.toLine());
            Files.write(Path.of(DIR, "trips.txt"), out);

            out = new ArrayList<>();
            for (String[] r : items) {
                Trip t = findTrip(Integer.parseInt(r[2]));
                if (t != null && t.ownerId != 0) out.add(String.join("|", r));
            }
            Files.write(Path.of(DIR, "items.txt"), out);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
