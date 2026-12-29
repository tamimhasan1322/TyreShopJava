package tyreshop.ui;

import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;


public class EnumRadioGroup<E extends Enum<E>> extends JPanel {
    private final Map<E, JRadioButton> buttons;
    private final E first;

    public EnumRadioGroup(Class<E> type) {
        super(new GridLayout(0, 2));
        setOpaque(false);
        buttons = new EnumMap<>(type);
        ButtonGroup group = new ButtonGroup();
        for (E value : type.getEnumConstants()) {
            JRadioButton b = new JRadioButton(value.toString());
            b.setOpaque(false);
            group.add(b);
            buttons.put(value, b);
            add(b);
        }
        first = type.getEnumConstants()[0];
        setSelected(first);
    }

    public void setSelected(E value) { buttons.get(value).setSelected(true); }
    public void reset() { setSelected(first); }

    public E getSelected() {
        for (Map.Entry<E, JRadioButton> entry : buttons.entrySet()) {
            if (entry.getValue().isSelected()) return entry.getKey();
        }
        return first;
    }
}
