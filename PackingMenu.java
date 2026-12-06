// Feature 8: Packing Checklist
public class PackingMenu extends Feature {
    @Override String title() { return "Packing checklist"; }
    @Override String type() { return "packing"; }
    @Override String[] labels() { return new String[]{"Item", "Packed (yes/no)"}; }
    @Override String[] kinds() { return new String[]{"text", "yesno"}; }
    @Override String[] extras() { return new String[]{"Tick / untick an item"}; }

    @Override
    String defaultValue(int i) {
        return i == 1 ? "no" : null;
    }

    @Override
    void extra(int n) {
        String[] r = pick("tick / untick");
        if (r != null) {
            r[4] = r[4].equalsIgnoreCase("yes") ? "no" : "yes";
            Console.say("  " + show(r));
        }
    }
}
