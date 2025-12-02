package pk.emtts.table;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class StiffTable {
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;
    private JTable table;

    public StiffTable(int width, int height, Color[] colors, String[] columnNames, boolean editable){
        if(editable){
            tableModel = new DefaultTableModel(columnNames, 0);
        }else{
            tableModel = new DefaultTableModel(columnNames, 0){
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // All cells non-editable
                }
            };
        }
        table = new JTable(tableModel);

        tableScrollPane = new JScrollPane(table);
        tableScrollPane.setBounds(20, 70, 740, 250);
        tableScrollPane.setPreferredSize(new Dimension(width, height));

        // Customize table appearance
        table.setFont(new Font("Arial", Font.PLAIN, 15));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(colors[1]);
        table.getTableHeader().setForeground(colors[2]);
    }

    public int removeRows(){
        int[] selectedRows = table.getSelectedRows();
        for (int i = (selectedRows.length-1); i>=0 ; i--){
            tableModel.removeRow(selectedRows[i]);
        }

        for (int i = 0; i<tableModel.getRowCount(); i++){
            tableModel.setValueAt((i+1), i, 0);
        }

        return selectedRows.length;
    }

    public int[] getSelectedRows(){
        return table.getSelectedRows();
    }

    public JTable getTable(){
        return table;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JScrollPane getTableScrollPane() {
        return tableScrollPane;
    }
}