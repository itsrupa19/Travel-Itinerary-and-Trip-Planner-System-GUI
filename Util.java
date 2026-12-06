import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.Locale;

// Helper methods: lists, hash, money, and the checks (email, phone, password, date ...)
// Every check throws InvalidInputException when the value is wrong.
public class Util {
    static final String[] CURRENCIES = {"BDT", "USD", "EUR", "GBP", "INR", "JPY", "AED", "SGD", "AUD", "CAD", "MYR", "THB"};
    static final String[] CATEGORIES = {"Accommodation", "Transport", "Food", "Activities", "Shopping", "Other"};

    // removes the | sign, because | separates the fields in the txt file
    static String clean(String s) {
        return s.replace("|", "/");
    }

    // password is saved as SHA-256 hash, never as plain text
    static String hash(String s) {
        try {
            byte[] b = MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            return s;
        }
    }

    static String money(double v, String currency) {
        return String.format(Locale.US, "%,.2f %s", v, currency);
    }

    // "+880 1712-345678" -> "+8801712345678"
    static String cleanPhone(String s) {
        return s.replaceAll("[\\s-]", "");
    }

    // ---------------- checks ----------------

    static void checkName(String s) throws InvalidInputException {
        if (!s.matches("[\\p{L} .'-]{2,50}")) throw new InvalidInputException("Name must have 2-50 letters (spaces allowed).");
    }

    static void checkEmail(String s) throws InvalidInputException {
        if (!s.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}"))
            throw new InvalidInputException("Not a valid email. Example: name@example.com");
    }

    // international phone: optional + and country code, 7 to 15 digits
    static void checkPhone(String s) throws InvalidInputException {
        if (!cleanPhone(s).matches("\\+?[0-9]{7,15}"))
            throw new InvalidInputException("Not a valid phone. Use 7-15 digits, optional + at the start.");
    }

    // min 8 characters, Uppercase, Lowercase, Number and Special character
    static void checkPassword(String s) throws InvalidInputException {
        boolean up = false, low = false, digit = false, special = false;
        for (char c : s.toCharArray()) {
            if (Character.isUpperCase(c)) up = true;
            else if (Character.isLowerCase(c)) low = true;
            else if (Character.isDigit(c)) digit = true;
            else if (!Character.isWhitespace(c)) special = true;
        }
        if (s.length() < 8 || !up || !low || !digit || !special)
            throw new InvalidInputException("Password needs min 8 characters with Uppercase, Lowercase, Number and Special character.");
    }

    static void checkNumber(String s, int min, int max) throws InvalidInputException {
        try {
            int v = Integer.parseInt(s);
            if (v >= min && v <= max) return;
        } catch (NumberFormatException e) { }
        throw new InvalidInputException("Enter a whole number from " + min + " to " + max + ".");
    }

    static void checkAmount(String s) throws InvalidInputException {
        try {
            double v = Double.parseDouble(s);
            if (v >= 0 && v < 1e12) return;
        } catch (NumberFormatException e) { }
        throw new InvalidInputException("Enter an amount (0 or more), e.g. 25 or 25.50");
    }

    static void checkDate(String s) throws InvalidInputException {
        try {
            LocalDate.parse(s);
        } catch (Exception e) {
            throw new InvalidInputException("Use the format yyyy-MM-dd, e.g. 2026-12-25.");
        }
    }

    static void checkTime(String s) throws InvalidInputException {
        if (!s.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) throw new InvalidInputException("Use 24-hour format HH:mm, e.g. 09:30.");
    }

    static void checkOneOf(String s, String[] options) throws InvalidInputException {
        for (String o : options) if (o.equalsIgnoreCase(s)) return;
        throw new InvalidInputException("Choose one of: " + String.join(", ", options));
    }

    // used by the feature classes: kind tells what the value must look like
    static void check(String kind, String s) throws InvalidInputException {
        if (kind.equals("int")) checkNumber(s, 1, 100000);
        else if (kind.equals("amount")) checkAmount(s);
        else if (kind.equals("date")) checkDate(s);
        else if (kind.equals("optdate")) { if (!s.equalsIgnoreCase("none")) checkDate(s); }
        else if (kind.equals("time")) checkTime(s);
        else if (kind.equals("yesno")) checkOneOf(s, new String[]{"yes", "no"});
        else if (kind.equals("category")) checkOneOf(s, CATEGORIES);
        else if (kind.equals("currency")) checkOneOf(s, CURRENCIES);
    }
}

// Our own exception: thrown when the user types a wrong value (email, phone, password, date ...)
class InvalidInputException extends Exception {
    private static final long serialVersionUID = 1L;

    InvalidInputException(String message) {
        super(message);
    }
}
