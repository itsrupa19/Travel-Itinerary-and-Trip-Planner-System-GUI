import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

// GUI: one tab of a trip. ONE class works for ALL features (Destinations, Budget, Expense ...),
// because every Feature class tells its labels() and kinds(). Add / Edit / Delete use the same checks as the terminal version.
public class GuiFeature extends JPanel {
    Feature f;
    Trip trip;
    DefaultTableModel model;
    JTable table;
    JTextArea area;                          // only used by the report tab
    ArrayList<String[]> rows;                // the rows that are in the table now (same order)

    GuiFeature(Feature f, Trip trip) {
        this.f = f;
        this.trip = trip;
        f.trip = trip;
        setLayout(new BorderLayout(8, 8));
        JPanel buttons = new JPanel();

        if (f instanceof ReportMenu) {
            area = new JTextArea();
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            add(new JScrollPane(area), BorderLayout.CENTER);
            buttons.add(GuiMain.button("Save as a text file", this::saveReport));
        } else {
            model = new DefaultTableModel(f.labels(), 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            add(new JLabel("Currency: " + trip.currency), BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);
            buttons.add(GuiMain.button("Add", this::addRow));
            buttons.add(GuiMain.button("Edit", this::editRow));
            buttons.add(GuiMain.button("Delete", this::deleteRow));
            for (int i = 0; i < f.extras().length; i++) {
                int n = i + 1;
                buttons.add(GuiMain.button(f.extras()[i], () -> extra(n)));
            }
        }
        add(buttons, BorderLayout.SOUTH);
        reload();
    }

    // shows the newest data
    void reload() {
        if (area != null) {
            area.setText(ReportMenu.build(trip));
            area.setCaretPosition(0);
            return;
        }
        rows = f.rows();
        model.setRowCount(0);
        for (String[] r : rows) model.addRow(Arrays.copyOfRange(r, 3, r.length));
        Data.save();
    }

    // the row selected in the table (null + message if none)
    String[] selectedRow() {
        int i = table.getSelectedRow();
        if (i < 0) {
            GuiMain.message("Select a row in the table first.");
            return null;
        }
        return rows.get(i);
    }

    // the same checks as the terminal version
    void checkAll(String[] v) throws InvalidInputException {
        for (int i = 0; i < v.length; i++) {
            if (v[i].isEmpty()) throw new InvalidInputException(f.labels()[i] + " is required.");
            f.check(i, Util.clean(v[i]));
        }
    }

    // called after every add / edit / delete (Expense shows the budget warning here)
    void changed() {
        reload();
        String s = GuiMain.capture(f::changed);
        if (!s.isEmpty()) GuiMain.message(s);
    }

    // CREATE
    void addRow() {
        String[] start = new String[f.labels().length];
        for (int i = 0; i < start.length; i++) start[i] = f.defaultValue(i) == null ? "" : f.defaultValue(i);
        String[] v = GuiMain.form("Add - " + f.title(), f.labels(), start, this::checkAll);
        if (v == null) return;
        String[] r = new String[3 + v.length];
        r[0] = f.type();
        r[1] = "" + Data.nextId();
        r[2] = "" + trip.id;
        for (int i = 0; i < v.length; i++) r[3 + i] = Util.clean(v[i]);
        Data.items.add(r);
        changed();
    }

    // UPDATE
    void editRow() {
        String[] r = selectedRow();
        if (r == null) return;
        String[] v = GuiMain.form("Edit - " + f.title(), f.labels(), Arrays.copyOfRange(r, 3, r.length), this::checkAll);
        if (v == null) return;
        for (int i = 0; i < v.length; i++) r[3 + i] = Util.clean(v[i]);
        changed();
    }

    // DELETE
    void deleteRow() {
        String[] r = selectedRow();
        if (r != null && GuiMain.confirm("Delete: " + Feature.show(r) + " ?")) {
            Data.items.remove(r);
            changed();
        }
    }

    // the extra buttons of a feature (they call the same extra(n) method as the terminal menu)
    void extra(int n) {
        if (f instanceof BudgetMenu && n == 1) {                 // "Change total budget" needs a box, not the keyboard
            String[] v = GuiMain.form("Change total budget", new String[]{"Total budget (" + trip.currency + ")"},
                    new String[]{"" + trip.budget}, x -> Util.checkAmount(x[0]));
            if (v != null) trip.budget = Double.parseDouble(v[0]);
            return;
        }
        boolean onRow = f instanceof PackingMenu || f instanceof NoteMenu;      // these two work on the selected row
        if (onRow) {
            f.selected = selectedRow();
            if (f.selected == null) return;
        }
        String out = GuiMain.capture(() -> f.extra(n));
        f.selected = null;
        reload();
        if (!onRow && !out.isEmpty()) GuiMain.showText(f.title(), out);
    }

    // report tab
    void saveReport() {
        try {
            Files.createDirectories(Path.of(Data.DIR));
            String file = Data.DIR + "/report_" + trip.id + "_" + trip.name.replaceAll("[^A-Za-z0-9]", "_") + ".txt";
            Files.writeString(Path.of(file), area.getText());
            GuiMain.message("Report saved: " + file);
        } catch (IOException e) {
            GuiMain.message("Could not save the report: " + e.getMessage());
        }
    }
}
