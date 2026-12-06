import java.util.Random;

// Feature 1: Registration, Login, Forgot password (with OTP)
public class Auth {

    // ---------------- logic ----------------

    // finds a user by email or phone number
    static User find(String idText) {
        String s = idText.trim();
        for (User u : Data.users) {
            if (s.contains("@") ? u.getEmail().equalsIgnoreCase(s) : u.getPhone().equals(Util.cleanPhone(s))) return u;
        }
        return null;
    }

    static boolean passwordMatches(User u, String pass) {
        return u.getPassHash().equals(Util.hash(pass));
    }

    static String newOtp() {
        return String.format("%06d", new Random().nextInt(1000000));
    }

    // ---------------- questions (each repeats until the answer is valid) ----------------

    static String askName(String cur) {
        while (true) {
            String s = Console.text("Full name", cur);
            if (s.equals("0")) return s;            // 0 = back (the caller checks it)
            try {
                Util.checkName(s);
                return s;
            } catch (InvalidInputException e) {
                Console.say("  " + e.getMessage());
            }
        }
    }

    // asks the email (isEmail = true) or the phone until it is valid and not used by another user.
    // self = the user who is editing (so his own email is not "taken")
    static String askContact(boolean isEmail, String cur, User self) {
        while (true) {
            String s = Console.text(isEmail ? "Email" : "Phone (with country code, e.g. +8801712345678)", cur);
            if (s.equals("0")) throw new BackException();          // 0 = back
            try {
                if (isEmail) Util.checkEmail(s);
                else Util.checkPhone(s);
                User other = find(s);
                if (other != null && other != self) throw new InvalidInputException("This " + (isEmail ? "email" : "phone") + " is already registered.");
                return isEmail ? s.toLowerCase() : Util.cleanPhone(s);
            } catch (InvalidInputException e) {
                Console.say("  " + e.getMessage());
            }
        }
    }

    static String askPassword() {
        while (true) {
            String p = Console.input("Password: ");
            try {
                Util.checkPassword(p);
                if (!Console.input("Confirm password: ").equals(p)) throw new InvalidInputException("Passwords do not match.");
                return p;
            } catch (InvalidInputException e) {
                Console.say("  " + e.getMessage());
            }
        }
    }

    // Demo OTP: a real app sends it by SMS / email. Here it is printed on the screen.
    static boolean verifyOtp(String sentTo) {
        String otp = newOtp();
        Console.say("(Demo) OTP sent to " + sentTo + " : " + otp);
        for (int i = 1; i <= 3; i++) {
            if (Console.input("Enter OTP: ").equals(otp)) return true;
            Console.say("  Wrong OTP. (Attempt " + i + "/3)");
        }
        return false;
    }

    // ---------------- screens ----------------

    static void register() {
        Console.say("\n========== Register ==========  (type back or 0 at any question to go back)");
        try {
            registerSteps();
        } catch (BackException e) {
            Console.say("Back to the home page.");
        }
    }

    static void registerSteps() {
        String name = askName(null);
        if (name.equals("0")) return;
        String email = askContact(true, null, null);
        String phone = askContact(false, null, null);
        String pass = askPassword();
        if (!verifyOtp(email + " / " + phone)) {
            Console.say("Registration cancelled (OTP failed).");
            return;
        }
        Data.users.add(new User(Data.nextId(), name, email, phone, Util.hash(pass)));
        Data.save();
        Console.say("Registration successful! Now please login.");
    }

    static User login() {
        Console.say("\n========== Login ==========  (type back or 0 at any question to go back)");
        try {
            for (int i = 1; i <= 3; i++) {
                String id = Console.input("Email or phone: ");
                if (id.equals("0")) return null;
                String pass = Console.input("Password: ");
                User u = find(id);
                if (u != null && passwordMatches(u, pass)) return u;
                Console.say("  Wrong email/phone or password. (Attempt " + i + "/3)");
            }
            Console.say("Too many wrong attempts. You can use 'Forgot password'.");
        } catch (BackException e) {
            Console.say("Back to the home page.");
        }
        return null;
    }

    static void forgotPassword() {
        Console.say("\n========== Forgot Password ==========  (type back or 0 at any question to go back)");
        try {
            forgotSteps();
        } catch (BackException e) {
            Console.say("Back to the home page.");
        }
    }

    static void forgotSteps() {
        String id = Console.input("Registered email or phone: ");
        if (id.equals("0")) return;
        User u = find(id);
        if (u == null) {
            Console.say("No account found.");
            return;
        }
        if (!verifyOtp(id)) {
            Console.say("OTP failed. Try again later.");
            return;
        }
        Console.say("OTP verified. Set a new password.");
        u.setPassHash(Util.hash(askPassword()));
        Data.save();
        Console.say("Password changed. You can login now.");
    }
}
