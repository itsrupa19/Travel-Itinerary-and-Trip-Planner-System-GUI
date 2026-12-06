// User data. Encapsulation: fields are private, other classes use getters and setters.
public class User {
    private int id;                 // id 0 = guest
    private String name, email, phone, passHash;

    User(int id, String name, String email, String phone, String passHash) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passHash = passHash;
    }

    // overloading: second constructor makes a guest
    User() {
        this(0, "Guest", "", "", "");
    }

    int getId() { return id; }
    String getName() { return name; }
    void setName(String name) { this.name = name; }
    String getEmail() { return email; }
    void setEmail(String email) { this.email = email; }
    String getPhone() { return phone; }
    void setPhone(String phone) { this.phone = phone; }
    String getPassHash() { return passHash; }
    void setPassHash(String passHash) { this.passHash = passHash; }

    boolean isGuest() { return id == 0; }

    // one line in users.txt
    String toLine() {
        return id + "|" + Util.clean(name) + "|" + email + "|" + phone + "|" + passHash;
    }

    static User parse(String[] p) {
        return new User(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4]);
    }
}
