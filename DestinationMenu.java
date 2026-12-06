// Feature 3: Add Multiple Destinations
public class DestinationMenu extends Feature {
    @Override String title() { return "Destinations"; }
    @Override String type() { return "destination"; }
    @Override String[] labels() { return new String[]{"City", "Country", "Nights"}; }
    @Override String[] kinds() { return new String[]{"text", "text", "int"}; }
}
