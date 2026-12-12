package GUIs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

// Adapter pattern: lets a JTable show a list of model objects (Doctor, Patient, MedicalRecord...).
// JTable only understands the TableModel interface, so this class adapts a List<T> to it.
// rowMapper turns one object into the values of its row, one value per column.
public class TableModelAdapter<T> extends AbstractTableModel {
    private final String[] columns;
    private final Function<T, Object[]> rowMapper;
    private List<T> items = new ArrayList<>();

    public TableModelAdapter(String[] columns, Function<T, Object[]> rowMapper) {
        this.columns = columns.clone();
        this.rowMapper = rowMapper;
    }

    // Replaces the objects shown in the table
    public void setItems(List<T> newItems) {
        items = new ArrayList<>(newItems);
        fireTableDataChanged();
    }

    // The object shown in this row, or null if the row doesn't exist (e.g. -1 for no selection)
    public T getItemAt(int row) {
        if (row < 0 || row >= items.size()) {
            return null;
        }
        return items.get(row);
    }

    // Redraws one row after its object changed (keeps the current selection)
    public void refreshRow(int row) {
        if (row >= 0 && row < items.size()) {
            fireTableRowsUpdated(row, row);
        }
    }

    // Redraws every row after the objects changed
    public void refreshAll() {
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        return rowMapper.apply(items.get(row))[column];
    }
}
