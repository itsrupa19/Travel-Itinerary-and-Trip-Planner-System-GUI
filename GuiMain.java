import javax.swing.*;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.function.Consumer;

// GUI version (Swing). Compile: javac *.java    Run: java GuiMain
// It uses the SAME classes as the terminal version (Data, Auth, Util, Trip, Feature ...). Only the screens are new.
//   GuiMain.java      : window, Home, Register, Login, Forgot password  (+ small helper methods)
//   GuiDashboard.java : trips table, create / edit / delete / search, profile
//   GuiFeature.java   : one tab inside a trip (works for ALL features)
public class GuiMain {
    static JFrame frame;

    // a form check: throws InvalidInputException when a value is wrong
    interface Checker {
        void check(String[] values) throws InvalidInputException;
    }

    public static void main(String[] args) {
        Data.load();
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("Travel Itinerary & Trip Planner System");
            frame.setSize(1000, 650);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override public void windowClosing(java.awt.event.WindowEvent e) { Data.save(); }
            });
            home();
            frame.setVisible(true);
        });
    }

    // ---------------- helpers ----------------

    // shows a new screen (data is saved every time, like the terminal menus do)
    static void show(JPanel p) {
        Data.save();
        frame.setContentPane(p);
        frame.revalidate();
        frame.repaint();
    }

    // an empty screen with a big title on top
    static JPanel page(String title) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel l = new JLabel(title, JLabel.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 22));
        p.add(l, BorderLayout.NORTH);
        return p;
    }

    static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    // puts a component in the middle of the screen
    static JPanel center(JComponent c) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(c);
        return p;
    }

    static void message(String s) {
        JOptionPane.showMessageDialog(frame, s);
    }

    static boolean confirm(String s) {
        return JOptionPane.showConfirmDialog(frame, s, "Please confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // a big message with a scroll bar (reports, plans ...)
    static void showText(String title, String text) {
        JTextArea a = new JTextArea(text, 18, 65);
        a.setEditable(false);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(frame, new JScrollPane(a), title, JOptionPane.PLAIN_MESSAGE);
    }

    // the feature classes print with Console.say(...). This catches that text so the GUI can show it.
    static String capture(Runnable r) {
        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buf));
        try {
            r.run();
        } finally {
            System.setOut(old);
        }
        return buf.toString().trim();
    }

    // a text box. A label with the word "password" gets a hidden password box.
    static JTextField field(String label, String value) {
        return label.toLowerCase().contains("password") ? new JPasswordField(value, 20) : new JTextField(value, 20);
    }

    static String text(JTextField f) {
        return f instanceof JPasswordField ? new String(((JPasswordField) f).getPassword()) : f.getText().trim();
    }

    // A small window (dialog) with one text box for every label. Asks again until the values are valid.
    // Returns the values, or null when the user presses Cancel (= back).
    static String[] form(String title, String[] labels, String[] values, Checker checker) {
        while (true) {
            JPanel p = new JPanel(new GridLayout(labels.length, 2, 8, 8));
            JTextField[] f = new JTextField[labels.length];
            for (int i = 0; i < labels.length; i++) {
                f[i] = field(labels[i], values[i]);
                p.add(new JLabel(labels[i]));
                p.add(f[i]);
            }
            if (JOptionPane.showConfirmDialog(frame, p, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return null;
            for (int i = 0; i < labels.length; i++) values[i] = text(f[i]);
            try {
                checker.check(values);
                return values;
            } catch (InvalidInputException e) {
                message(e.getMessage());
            }
        }
    }

    // A whole screen with text boxes, an OK button and a Back button.
    static void formPage(String title, String[] labels, String okText, Runnable back, Consumer<String[]> ok) {
        JPanel p = page(title);
        JPanel grid = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        JTextField[] f = new JTextField[labels.length];
        for (int i = 0; i < labels.length; i++) {
            f[i] = field(labels[i], "");
            grid.add(new JLabel(labels[i]));
            grid.add(f[i]);
        }
        JPanel buttons = new JPanel();
        buttons.add(button(okText, () -> {
            String[] v = new String[labels.length];
            for (int i = 0; i < v.length; i++) v[i] = text(f[i]);
            ok.accept(v);
        }));
        buttons.add(button("Back", back));
        p.add(center(grid), BorderLayout.CENTER);
        p.add(buttons, BorderLayout.SOUTH);
        show(p);
    }

    // Demo OTP: a real app sends it by SMS / email. Here it is shown in the box.
    static boolean otp(String sentTo) {
        String code = Auth.newOtp();
        for (int i = 1; i <= 3; i++) {
            String s = JOptionPane.showInputDialog(frame, "(Demo) OTP sent to " + sentTo + " : " + code + "\nEnter OTP (attempt " + i + "/3):");
            if (s == null) return false;                    // Cancel
            if (s.trim().equals(code)) return true;
        }
        return false;
    }

    // ---------------- screens ----------------

    static void home() {
        JPanel p = page("TRAVEL ITINERARY & TRIP PLANNER SYSTEM");
        JPanel b = new JPanel(new GridLayout(0, 1, 10, 10));
        b.add(button("Register", GuiMain::register));
        b.add(button("Login", GuiMain::login));
        b.add(button("Forgot password", GuiMain::forgotPassword));
        b.add(button("Login as Guest", () -> GuiDashboard.show(new User())));
        b.add(button("Explore popular destinations", GuiMain::popular));
        b.add(button("Exit", () -> { Data.save(); System.exit(0); }));
        p.add(center(b), BorderLayout.CENTER);
        show(p);
    }

    static void register() {
        formPage("Register", new String[]{"Full name", "Email", "Phone (e.g. +8801712345678)", "Password", "Confirm password"}, "Register", GuiMain::home, v -> {
            try {
                Util.checkName(v[0]);
                Util.checkEmail(v[1]);
                Util.checkPhone(v[2]);
                if (Auth.find(v[1]) != null) throw new InvalidInputException("This email is already registered.");
                if (Auth.find(v[2]) != null) throw new InvalidInputException("This phone is already registered.");
                Util.checkPassword(v[3]);
                if (!v[3].equals(v[4])) throw new InvalidInputException("Passwords do not match.");
            } catch (InvalidInputException e) {
                message(e.getMessage());
                return;
            }
            if (!otp(v[1] + " / " + v[2])) {
                message("Registration cancelled (OTP failed).");
                return;
            }
            Data.users.add(new User(Data.nextId(), v[0], v[1].toLowerCase(), Util.cleanPhone(v[2]), Util.hash(v[3])));
            message("Registration successful! Now please login.");
            home();
        });
    }

    static int tries;

    static void login() {
        tries = 0;
        formPage("Login", new String[]{"Email or phone", "Password"}, "Login", GuiMain::home, v -> {
            User u = Auth.find(v[0]);
            if (u != null && Auth.passwordMatches(u, v[1])) {
                GuiDashboard.show(u);
                return;
            }
            tries++;
            if (tries >= 3) {
                message("Too many wrong attempts. You can use 'Forgot password'.");
                home();
            } else {
                message("Wrong email/phone or password. (Attempt " + tries + "/3)");
            }
        });
    }

    static void forgotPassword() {
        formPage("Forgot Password", new String[]{"Registered email or phone"}, "Send OTP", GuiMain::home, v -> {
            User u = Auth.find(v[0]);
            if (u == null) {
                message("No account found.");
                return;
            }
            if (!otp(v[0])) {
                message("OTP failed. Try again later.");
                return;
            }
            String[] pw = form("Set a new password", new String[]{"New password", "Confirm password"}, new String[]{"", ""}, x -> {
                Util.checkPassword(x[0]);
                if (!x[0].equals(x[1])) throw new InvalidInputException("Passwords do not match.");
            });
            if (pw == null) return;
            u.setPassHash(Util.hash(pw[0]));
            message("Password changed. You can login now.");
            home();
        });
    }

    static void popular() {
        String s = "";
        for (String[] d : Main.POPULAR) s += String.format("%-12s %-13s Best time: %-17s %s%n", d[0], d[1], d[2], d[3]);
        showText("Popular destinations around the world", s + "\nLogin or continue as Guest to plan a trip to any of them (or anywhere else!).");
    }
}
