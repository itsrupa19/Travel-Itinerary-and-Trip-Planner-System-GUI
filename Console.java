import java.util.Scanner;

// All keyboard input and menus. For the GUI later, only this class and the menu classes change.
public class Console {
    static Scanner sc = new Scanner(System.in);

    static void say(String s) {
        System.out.println(s);
    }

    static String line(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) { Data.save(); System.exit(0); }
        return sc.nextLine().trim();
    }

    // like line(), but typing "back" or 0 goes back (BackException is caught by the screen that started the question)
    // Used for email, phone, password, OTP: 0 is never a valid answer there.
    static String input(String prompt) {
        String s = line(prompt);
        if (s.equalsIgnoreCase("back") || s.equals("0")) throw new BackException();
        return s;
    }

    // overloading: text(prompt) = the answer is required
    static String text(String prompt) {
        return text(prompt, null);
    }

    // cur = current value. Enter keeps it. cur == null means the answer is required.
    static String text(String prompt, String cur) {
        while (true) {
            String s = line(prompt + (cur != null ? " [" + cur + "]" : "") + ": ");
            if (s.equalsIgnoreCase("back")) throw new BackException();
            if (!s.isEmpty()) return s;
            if (cur != null) return cur;
            say("  This field is required.");
        }
    }

    // a whole number from min to max (menu choices)
    static int number(String prompt, int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(line(prompt + ": "));
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException e) { }
            say("  Enter a number from " + min + " to " + max + ".");
        }
    }

    static boolean yesNo(String prompt) {
        while (true) {
            String s = line(prompt + " (y/n): ").toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
        }
    }

    // Shows a menu and returns the chosen number (0 = back). Data is saved every time a menu is shown.
    static int menu(String title, String zeroText, String[] items) {
        Data.save();
        say("\n========== " + title + " ==========");
        for (int i = 0; i < items.length; i++) say("  " + (i + 1) + ". " + items[i]);
        say("  0. " + zeroText);
        return number("Choose", 0, items.length);
    }
}

// Thrown when the user types "back" at any question. The screen that started the questions catches it.
class BackException extends RuntimeException {
    private static final long serialVersionUID = 1L;
}
