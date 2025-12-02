package pk.emtts.dispatchbag;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.sql.Connection;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import pk.emtts.table.StiffTable;

public class ViewOnlineBags {
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    private GridBagConstraints gbc;
    // New UI elements
    private JTextField fromField, toField;
    private JButton enterButton;

    public ViewOnlineBags(Connection con, Color[] colors, Font[] fonts) {
        gbc = new GridBagConstraints();

        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(colors[0]);

        scrollPane = new JScrollPane(rootPanel);

        JPanel[] subPanels = new JPanel[4];
        for (int i = 0; i < subPanels.length; i++) {
            subPanels[i] = new JPanel();
            subPanels[i].setBackground(colors[0]);
        }
        subPanels[0].setLayout(new BorderLayout());
        subPanels[1].setLayout(new FlowLayout(FlowLayout.LEADING, 14, 0));
        subPanels[2].setLayout(new FlowLayout(FlowLayout.CENTER));

        subPanels[0].setBorder(BorderFactory.createEmptyBorder(24, 10, 24, 10));
        subPanels[1].setBorder(BorderFactory.createEmptyBorder(10, 80, 10, 10));
        subPanels[2].setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title row
        gridPositionFunc(0, 0, 1, 1, gbc);
        gbc.weighty = 0.05;  
        rootPanel.add(subPanels[0], gbc);

        // Date filter
        gridPositionFunc(0, 1, 1, 1, gbc);
        gbc.weighty = 0.05;
        rootPanel.add(subPanels[1], gbc);

        // Search filter
        gridPositionFunc(0, 2, 1, 1, gbc);
        gbc.weighty = 1;
        rootPanel.add(subPanels[2], gbc);

        // ---- Table section ----
        String[] columnNames = { "Sr#", "Bag Id", "Service", "Destination", "Time Stamp" };
        StiffTable table = new StiffTable(1100, 470, colors, columnNames, false);
        tableModel = table.getTableModel();
        subPanels[2].add(table.getTableScrollPane());

        table.getTable().addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            int row = table.getTable().getSelectedRow();  // clicked row index
            if (row != -1) {
                
                int bagId = (int) table.getTable().getValueAt(row, 1);
                new ViewArticlesOfBagGUI(con, colors, fonts, bagId);
            }
        }
    });


        // ---- Title ----
        JLabel title = new JLabel("View Online Bags");
        title.setFont(fonts[0]);
        title.setForeground(colors[2]);
        title.setHorizontalAlignment(JLabel.CENTER);
        subPanels[0].add(title, BorderLayout.CENTER);

        // ---- Date filter section ----
        JLabel fromLabel = new JLabel("FROM:");
        fromLabel.setFont(fonts[1]);
        fromLabel.setForeground(colors[2]);

        fromField = new JTextField(10);
        fromField.setPreferredSize(new Dimension(200, 30));
        fromField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        fromField.setFont(fonts[2]);

        JLabel toLabel = new JLabel("TO:");
        toLabel.setFont(fonts[1]);
        toLabel.setForeground(colors[2]);

        toField = new JTextField(10);
        toField.setPreferredSize(new Dimension(200, 30));
        toField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        toField.setFont(fonts[2]);

        enterButton = new JButton("ENTER");
        enterButton.setBackground(colors[1]);
        enterButton.setFont(fonts[2]);
        enterButton.setForeground(colors[2]);
        enterButton.setFocusable(false);
        
        enterButton.addActionListener((e)->{
            new Thread(()->{
                new ViewOnlineBagsLogic(con).fetchBagsViaDates(fromField.getText(), toField.getText(), tableModel);
            }).start();
        });

        subPanels[1].add(fromLabel);
        subPanels[1].add(fromField);
        subPanels[1].add(toLabel);
        subPanels[1].add(toField);
        subPanels[1].add(enterButton);
    }

    public JScrollPane getScrollPane() {
        return scrollPane;
    }

    private void gridPositionFunc(int x, int y, int width, int height, GridBagConstraints gbc){
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = width;
        gbc.gridheight = height;

        gbc.weightx = width;
        gbc.weighty = height;
        gbc.fill = GridBagConstraints.BOTH;
    }
}