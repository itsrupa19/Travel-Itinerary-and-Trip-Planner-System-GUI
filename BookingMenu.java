// Feature 7: Accommodation & Transport Details. One class, used two times:
//   new BookingMenu("Accommodation")  and  new BookingMenu("Transport")
public class BookingMenu extends Feature {
    static final String[] STAY_TYPES = {"Hotel", "Hostel", "Resort", "Guest house", "Apartment", "Other"};
    static final String[] MOVE_TYPES = {"Flight", "Train", "Bus", "Car rental", "Taxi", "Ferry", "Other"};

    private String kind;                  // Accommodation or Transport

    BookingMenu(String kind) {
        this.kind = kind;
    }

    @Override String title() { return kind; }
    @Override String type() { return kind.toLowerCase(); }
    @Override String[] labels() { return new String[]{"Type", "Name", "Details (address / route)", "Date (yyyy-MM-dd)", "Cost"}; }
    @Override String[] kinds() { return new String[]{"text", "text", "text", "date", "amount"}; }

    @Override
    void check(int i, String value) throws InvalidInputException {
        if (i == 0) Util.checkOneOf(value, kind.equals("Accommodation") ? STAY_TYPES : MOVE_TYPES);
        else super.check(i, value);
    }
}
