package tyreshop.ui;

import java.awt.*;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import tyreshop.model.Record;

public abstract class RecordForm<T extends Record> extends JPanel {
    private final DefaultTableModel model = Tables.model();
    final JTable table = Tables.create(model);
    private final JPanel fields = new JPanel(new GridBagLayout());
    private int rows;
    private Integer selectedId;
    private String filterText = "";

    @SuppressWarnings("unchecked")
    private void applyFilter() {
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) table.getRowSorter();
        sorter.setRowFilter(filterText.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(filterText)));
    }

    RecordForm(String title) {
        super(new BorderLayout(10, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel heading = new JLabel(title);
        heading.setFont(Theme.HEADING);
        JTextField search = new JTextField(22);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search"));
        searchBar.add(search);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(searchBar, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        search.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                filterText = search.getText().trim();
                applyFilter();
            }
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        fields.setOpaque(false);
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.BACKGROUND);
        side.setBorder(BorderFactory.createTitledBorder("Record details"));
        side.add(fields, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JButton addButton = Theme.button("Add", Theme.GREEN);
        JButton update = Theme.button("Update", Theme.BLUE);
        JButton delete = Theme.button("Delete", Theme.RED);
        JButton clear = Theme.button("Clear", Theme.AMBER);
        addButton.addActionListener(e -> save(false));
        update.addActionListener(e -> save(true));
        delete.addActionListener(e -> delete());
        clear.addActionListener(e -> clear());
        for (JButton b : new JButton[] {addButton, update, delete, clear}) buttons.add(b);
        side.add(buttons, BorderLayout.SOUTH);
        side.setPreferredSize(new Dimension(360, 0));
        add(side, BorderLayout.EAST);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0) return;
            selectedId = (Integer) model.getValueAt(table.convertRowIndexToModel(row), 0);
            show(find(selectedId));
        });
    }

    final void addField(String label, JComponent input) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = rows++;
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        fields.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        fields.add(input, c);
    }

    public void refresh() {
        refreshLookups();
        model.setDataVector(new Object[0][0], columns());
        for (T record : records()) model.addRow(row(record));
        model.fireTableStructureChanged(); // re-read column types now that rows exist
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        applyFilter();
        clear();
    }

    private void save(boolean updating) {
        if (updating && selectedId == null) {
            warn("Select a row in the table first.");
            return;
        }
        try {
            T record = readForm();
            if (updating) update(selectedId, record);
            else insert(record);
            refresh();
        } catch (IllegalArgumentException | UncheckedIOException e) {
            warn(e.getMessage());
        }
    }

    private void delete() {
        if (selectedId == null) {
            warn("Select a row in the table first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete the selected record?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            erase(selectedId);
            refresh();
        } catch (IllegalArgumentException | UncheckedIOException e) {
            warn(e.getMessage());
        }
    }

    private void clear() {
        selectedId = null;
        table.clearSelection();
        clearFields();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Cannot continue", JOptionPane.WARNING_MESSAGE);
    }

    static String required(JTextField field, String label) {
        String text = field.getText().trim();
        if (text.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return text;
    }

    static double amount(JTextField field, String label) {
        try {
            double value = Double.parseDouble(required(field, label));
            if (value >= 0 && Double.isFinite(value)) return value;
        } catch (NumberFormatException ignored) {
            // reported below
        }
        throw new IllegalArgumentException(label + " must be a number, 0 or more.");
    }

    static int count(JTextField field, String label) {
        try {
            int value = Integer.parseInt(required(field, label));
            if (value >= 0) return value;
        } catch (NumberFormatException ignored) {
            // reported below
        }
        throw new IllegalArgumentException(label + " must be a whole number, 0 or more.");
    }

    void refreshLookups() { }
    abstract String[] columns();
    abstract List<T> records();
    abstract T find(int id);
    abstract Object[] row(T record);
    abstract void show(T record);
    abstract T readForm();
    abstract void insert(T record);
    abstract void update(int id, T record);
    abstract void erase(int id);
    abstract void clearFields();
}
