package tyreshop.ui;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import tyreshop.model.Date;


public class DatePicker extends JPanel {
    private final JTextField field = new JTextField(10);
    private Date date;

    public DatePicker() {
        super(new BorderLayout(4, 0));
        setOpaque(false);
        field.setEditable(false);
        field.setBackground(Color.WHITE);
        JButton open = new JButton("Pick...");
        open.addActionListener(e -> createDialog().setVisible(true));
        add(field, BorderLayout.CENTER);
        add(open, BorderLayout.EAST);
        setDate(Date.today());
    }

    public Date getDate() { return date; }

    public void setDate(Date date) {
        this.date = date;
        field.setText(date.toString());
    }

    JDialog createDialog() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Select date",
                Dialog.ModalityType.APPLICATION_MODAL);
        JLabel heading = new JLabel("", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 14f));
        JPanel days = new JPanel(new GridLayout(7, 7, 2, 2));
        LocalDate[] shown = { LocalDate.of(date.getYear(), date.getMonth(), 1) };

        Runnable draw = () -> {
            LocalDate first = shown[0];
            heading.setText(first.getMonth().getDisplayName(java.time.format.TextStyle.FULL,
                    java.util.Locale.ENGLISH) + " " + first.getYear());
            days.removeAll();
            for (String d : new String[] {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"}) {
                days.add(new JLabel(d, SwingConstants.CENTER));
            }
            int blanks = first.getDayOfWeek().getValue() % 7; // Sunday first
            int length = Date.daysInMonth(first.getMonthValue(), first.getYear());
            for (int cell = 0; cell < 42; cell++) {
                int day = cell - blanks + 1;
                if (day < 1 || day > length) {
                    days.add(new JLabel());
                    continue;
                }
                JButton b = new JButton(String.valueOf(day));
                b.setMargin(new Insets(2, 2, 2, 2));
                Date value = new Date(day, first.getMonthValue(), first.getYear());
                if (value.equals(date)) {
                    b.setBackground(Theme.BLUE);
                    b.setForeground(Color.WHITE);
                }
                b.addActionListener(e -> {
                    setDate(value);
                    dialog.dispose();
                });
                days.add(b);
            }
            days.revalidate();
            days.repaint();
        };

        JPanel west = new JPanel(new GridLayout(1, 2));
        JPanel east = new JPanel(new GridLayout(1, 2));
        String[] texts = {"<<", "<", ">", ">>"};
        int[] months = {-12, -1, 1, 12};
        for (int i = 0; i < 4; i++) {
            int step = months[i];
            JButton b = new JButton(texts[i]);
            b.addActionListener(e -> {
                LocalDate next = shown[0].plusMonths(step);
                if (next.getYear() >= 1900 && next.getYear() <= 2100) {
                    shown[0] = next;
                    draw.run();
                }
            });
            (i < 2 ? west : east).add(b);
        }
        JPanel top = new JPanel(new BorderLayout());
        top.add(west, BorderLayout.WEST);
        top.add(heading, BorderLayout.CENTER);
        top.add(east, BorderLayout.EAST);

        draw.run();
        dialog.add(top, BorderLayout.NORTH);
        dialog.add(days, BorderLayout.CENTER);
        dialog.setSize(360, 300);
        dialog.setLocationRelativeTo(this);
        return dialog;
    }
}
