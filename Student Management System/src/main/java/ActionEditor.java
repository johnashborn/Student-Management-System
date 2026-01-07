
import java.awt.Color;
import java.awt.Component;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author arant
 */
class ActionEditor extends AbstractCellEditor implements TableCellEditor {
    private final JButton btn = new JButton("View");
    private int row = -1;
    private final JTable table;
    private final Runnable onClick;

    public ActionEditor(JTable table, Runnable onClick) {
        this.table = table;
        this.onClick = onClick;
        btn.setBackground(new Color(64, 160, 43));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);

        btn.addActionListener(e -> {
            onClick.run();
            fireEditingCanceled(); // <-- cancel instead of commit
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable t, Object value, boolean isSelected, int row, int col) {
        this.row = row;
        return btn;
    }

    @Override
    public Object getCellEditorValue() {
        return "View"; // harmless placeholder, never actually written
    }

    public int getRow() {
        return row;
    }
}

