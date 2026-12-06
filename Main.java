// Travel Itinerary & Trip Planner System (world-wide, console version)
// Compile: javac *.java      Run: java Main
// Data is saved in the "data" folder (txt files).
public class Main {

    // city, country, best time, highlights
    static final String[][] POPULAR = {
        {"Paris", "France", "Apr-Jun, Sep-Oct", "Eiffel Tower, Louvre"},
        {"Tokyo", "Japan", "Mar-May, Oct-Nov", "Shibuya, Senso-ji temple"},
        {"Dubai", "UAE", "Nov-Mar", "Burj Khalifa, desert safari"},
        {"New York", "USA", "Apr-Jun, Sep-Nov", "Central Park, Statue of Liberty"},
        {"Bali", "Indonesia", "Apr-Oct", "Ubud, beaches"},
        {"Cox's Bazar", "Bangladesh", "Nov-Mar", "World's longest sea beach"},
        {"Kathmandu", "Nepal", "Mar-Apr, Oct-Nov", "Durbar Square, Himalayan views"},
        {"Sydney", "Australia", "Sep-Nov, Mar-May", "Opera House, Bondi Beach"}
    };

    public static void main(String[] args) {
        Data.load();
        Console.say("=======================================================");
        Console.say("     TRAVEL ITINERARY & TRIP PLANNER SYSTEM");
        Console.say("=======================================================");

        while (true) {
            int c = Console.menu("HOME PAGE", "Exit", new String[]{
                "Register", "Login", "Forgot password", "Login as Guest", "Explore popular destinations"});
            if (c == 0) {
                Data.save();
                Console.say("Thank you for using the Trip Planner. Goodbye!");
                return;
            }
            if (c == 1) {
                Auth.register();
            } else if (c == 2) {
                User u = Auth.login();
                if (u != null) Dashboard.run(u);
            } else if (c == 3) {
                Auth.forgotPassword();
            } else if (c == 4) {
                Dashboard.run(new User());
            } else {
                showPopular();
            }
        }
    }

    static void showPopular() {
        Console.say("\n========== Popular destinations around the world ==========");
        for (String[] d : POPULAR) {
            Console.say(String.format("  %-12s %-13s Best time: %-17s %s", d[0], d[1], d[2], d[3]));
        }
        Console.say("Login or continue as Guest to plan a trip to any of them (or anywhere else!).");
    }
}
