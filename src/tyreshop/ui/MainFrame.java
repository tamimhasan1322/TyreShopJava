package tyreshop.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.*;
import tyreshop.data.DataStore;

public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    public MainFrame(DataStore store) {
        super("Tyre Business Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 700);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        JLabel banner = new JLabel("  TYRE BUSINESS MANAGER");
        banner.setOpaque(true);
        banner.setBackground(Theme.NAVY);
        banner.setForeground(Color.WHITE);
        banner.setFont(Theme.HEADING);
        banner.setPreferredSize(new Dimension(0, 50));
        add(banner, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        TyreForm tyres = new TyreForm(store);
        CustomerForm customers = new CustomerForm(store);
        SaleForm sales = new SaleForm(store);
        ReportForm reports = new ReportForm(store);
        content.add(tyres, "Tyres");
        content.add(customers, "Customers");
        content.add(sales, "Sales");
        content.add(reports, "Reports");

        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        file.setMnemonic('F');
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(exit);

        JMenu forms = new JMenu("Forms");
        forms.setMnemonic('M');
        forms.add(item("Tyres", KeyEvent.VK_1, tyres::refresh));
        forms.add(item("Customers", KeyEvent.VK_2, customers::refresh));
        forms.add(item("Sales", KeyEvent.VK_3, sales::refresh));
        forms.addSeparator();
        forms.add(item("Reports", KeyEvent.VK_4, reports::refresh));

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Tyre Business Manager\nJava Swing with object serialization"));
        help.add(about);

        bar.add(file);
        bar.add(forms);
        bar.add(help);
        setJMenuBar(bar);
    }

    private JMenuItem item(String name, int key, Runnable refresh) {
        JMenuItem item = new JMenuItem(name);
        item.setAccelerator(KeyStroke.getKeyStroke(key, KeyEvent.CTRL_DOWN_MASK));
        item.addActionListener(e -> {
            refresh.run();
            cards.show(content, name);
        });
        return item;
    }
}
