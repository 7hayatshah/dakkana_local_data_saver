package pk.emtts.table;

import java.awt.Component;
import java.awt.Dimension;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JTextArea;
import javax.swing.table.TableCellRenderer;
import javax.swing.UIManager;
import javax.swing.table.TableColumn;
import javax.swing.SwingUtilities; // Import for invokeLater

public class Table {
    private JScrollPane tableScrollPane;
    private JTable table; // Store the JTable instance
    private TableColumnModel columnModel;
    private DefaultTableModel tableModel;

    public Table(int width, int height, Color[] colors, String[] columnNames){
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel); // Assign to instance variable

        // Set the custom cell renderer for table content
        table.setDefaultRenderer(Object.class, new MultiLineTableCellRenderer());

        tableScrollPane = new JScrollPane(table);
        tableScrollPane.setPreferredSize(new Dimension(width, height));

        // Customize table appearance
        table.setFont(new Font("Arial", Font.PLAIN, 15));

        // Custom header renderer
        MultiLineTableHeaderRenderer headerRenderer = new MultiLineTableHeaderRenderer();
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(colors[1]); // header background Color
        table.getTableHeader().setForeground(colors[2]);

        // Apply the custom header renderer to each column
        columnModel = table.getColumnModel();
        for (int i = 0; i < columnModel.getColumnCount(); i++) {
            TableColumn column = columnModel.getColumn(i);
            column.setHeaderRenderer(headerRenderer);
        }

        // It's a good idea to set an initial preferred header height,
        // although the renderer will adjust it dynamically.
        table.getTableHeader().setPreferredSize(
            new Dimension(table.getTableHeader().getWidth(), table.getFontMetrics(table.getTableHeader().getFont()).getHeight() + 10) // +10 for a bit of padding
        );

        // Add a listener to adjust header and row heights when columns are resized
        // This is important for multi-line headers and cells to re-wrap correctly
        table.getColumnModel().addColumnModelListener(new javax.swing.event.TableColumnModelListener() {
            @Override
            public void columnAdded(javax.swing.event.TableColumnModelEvent e) { adjustTableHeights(); }
            @Override
            public void columnRemoved(javax.swing.event.TableColumnModelEvent e) { adjustTableHeights(); }
            @Override
            public void columnMoved(javax.swing.event.TableColumnModelEvent e) { /* No action needed */ }
            @Override
            public void columnMarginChanged(javax.swing.event.ChangeEvent e) {
                // This is crucial for dynamic resizing of multi-line cells/headers
                // It should be invoked later to allow layout to settle
                SwingUtilities.invokeLater(() -> adjustTableHeights());
            }
            @Override
            public void columnSelectionChanged(javax.swing.event.ListSelectionEvent e) { /* No action needed */ }
        });


        // Add a listener to adjust row heights when data changes (e.g., rows are added)
        tableModel.addTableModelListener(new javax.swing.event.TableModelListener() {
            @Override
            public void tableChanged(javax.swing.event.TableModelEvent e) {
                // Adjust heights after data has potentially changed
                SwingUtilities.invokeLater(() -> adjustTableHeights());
            }
        });

    }

    // New method to adjust all row heights and header height
    public void adjustTableHeights() {
        // Adjust row heights
        for (int row = 0; row < table.getRowCount(); row++) {
            int rowHeight = table.getRowHeight(); // Get current default or previously set height
            for (int column = 0; column < table.getColumnCount(); column++) {
                Component comp = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
                rowHeight = Math.max(rowHeight, comp.getPreferredSize().height);
            }
            // Only set if height actually needs to change to prevent unnecessary re-layouts
            if (table.getRowHeight(row) != rowHeight) {
                table.setRowHeight(row, rowHeight);
            }
        }

        // Adjust header height
        int headerHeight = 0;
        for (int column = 0; column < table.getColumnCount(); column++) {
            TableCellRenderer renderer = table.getTableHeader().getDefaultRenderer(); // Or your custom header renderer if set universally
            if (table.getColumnModel().getColumn(column).getHeaderRenderer() != null) {
                renderer = table.getColumnModel().getColumn(column).getHeaderRenderer();
            }

            // Create a temporary JTextArea to get preferred height
            JTextArea headerComp = new JTextArea();
            headerComp.setLineWrap(true);
            headerComp.setWrapStyleWord(true);
            headerComp.setText(table.getColumnModel().getColumn(column).getHeaderValue().toString());
            headerComp.setFont(table.getTableHeader().getFont());
            
            // Set size to column width to get accurate preferred height for wrapping
            int columnWidth = table.getColumnModel().getColumn(column).getWidth();
            // Ensure a minimum width to prevent infinite horizontal scrolling if column is too narrow
            if (columnWidth <= 0) {
                 columnWidth = table.getFontMetrics(table.getTableHeader().getFont()).stringWidth(headerComp.getText()) + 10; // estimate based on text
                 if (columnWidth <= 0) columnWidth = 100; // Fallback
            }
            headerComp.setSize(columnWidth, Integer.MAX_VALUE); // Set width, height unbounded
            
            headerHeight = Math.max(headerHeight, headerComp.getPreferredSize().height);
        }
        
        // Add some padding to the header height
        headerHeight += 10; // Or whatever padding you desire

        Dimension currentHeaderSize = table.getTableHeader().getPreferredSize();
        if (currentHeaderSize.height != headerHeight) {
            table.getTableHeader().setPreferredSize(
                new Dimension(currentHeaderSize.width, headerHeight)
            );
            // Revalidate and repaint the header to ensure it updates
            table.getTableHeader().revalidate();
            table.getTableHeader().repaint();
        }
    }


    public JScrollPane getTableScrollPane() {
        return tableScrollPane;
    }
    public TableColumnModel getColumnModel() {
        return columnModel;
    }
    public DefaultTableModel getTableModel() {
        return tableModel;
    }
    public JTable getTable() { // Added getter for the JTable instance
        return table;
    }
}

// ... (MultiLineTableCellRenderer and MultiLineTableHeaderRenderer as modified above,
//     without internal calls to setRowHeight or setPreferredSize) ...

// Custom TableCellRenderer for multi-line text (for table content)
class MultiLineTableCellRenderer extends JTextArea implements TableCellRenderer {

    public MultiLineTableCellRenderer() {
        setLineWrap(true);
        setWrapStyleWord(true);
        setOpaque(true);
        // Set default border for cells to match JTable default
        setBorder(UIManager.getBorder("Table.focusCellHighlightBorder"));
        setMargin(new java.awt.Insets(2, 5, 2, 5)); // Add some padding
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        setText((value == null) ? "" : value.toString());

        if (isSelected) {
            setForeground(table.getSelectionForeground());
            setBackground(table.getSelectionBackground());
        } else {
            setForeground(table.getForeground());
            setBackground(table.getBackground());
        }

        setFont(table.getFont());

        return this;
    }
}

// Custom TableCellRenderer for multi-line text (for table HEADER)
class MultiLineTableHeaderRenderer extends JTextArea implements TableCellRenderer {

    public MultiLineTableHeaderRenderer() {
        setLineWrap(true);
        setWrapStyleWord(true);
        setOpaque(true);
        setEditable(false); // Header should not be editable
        setFocusable(false); // Header should not be focusable
        // Set default header colors and border
        setBackground(UIManager.getColor("TableHeader.background"));
        setForeground(UIManager.getColor("TableHeader.foreground"));
        setBorder(UIManager.getBorder("TableHeader.cellBorder"));
        setMargin(new java.awt.Insets(2, 5, 2, 5)); // Add some padding
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        setText((value == null) ? "" : value.toString());

        // Important: Set the font from the table header
        setFont(table.getTableHeader().getFont());
        setBackground(table.getTableHeader().getBackground());
        setForeground(table.getTableHeader().getForeground());

        return this;
    }

class MultiLineTableCellRenderer extends JTextArea implements TableCellRenderer {

    public MultiLineTableCellRenderer() {
        setLineWrap(true);
        setWrapStyleWord(true);
        setOpaque(true);
        // Set default border for cells to match JTable default
        setBorder(UIManager.getBorder("Table.focusCellHighlightBorder"));
        setMargin(new java.awt.Insets(2, 5, 2, 5)); // Add some padding
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        setText((value == null) ? "" : value.toString());

        if (isSelected) {
            setForeground(table.getSelectionForeground());
            setBackground(table.getSelectionBackground());
        } else {
            setForeground(table.getForeground());
            setBackground(table.getBackground());
        }

        setFont(table.getFont());

        // *** REMOVE THIS LINE: table.setRowHeight(row, preferredHeight); ***
        // Row height adjustment will be handled externally.

        return this;
    }
}
}