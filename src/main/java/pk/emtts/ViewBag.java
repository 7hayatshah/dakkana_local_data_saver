package pk.emtts;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import pk.emtts.table.Table;

public class ViewBag {
    private JScrollPane scrollPane;
    private Connection con;
    private Color[] colors;
    private GridBagConstraints gbc;
    private JTextField textField;
    private JButton searchButton;
    private DefaultTableModel[] tableModels;
    ViewBag(Connection con, Color[] colors, Font[] fonts){
        this.con = con;
        this.colors = colors;

        gbc = new GridBagConstraints();

        JPanel rootPanel = new JPanel(new GridBagLayout());
        scrollPane = new JScrollPane(rootPanel);

        JPanel[] subPanels = new JPanel[4];             //Setting Sub Panels
        for(int i=0; i<subPanels.length; i++){
            subPanels[i] = new JPanel();
            subPanels[i].setBackground(colors[0]);
        }
        subPanels[0].setLayout(new BorderLayout());
        subPanels[1].setLayout(new FlowLayout(FlowLayout.CENTER, 12, 6));
        subPanels[2].setLayout(new FlowLayout(FlowLayout.CENTER, 8, 20));

        gridPositionFunc(0,0,1,1, gbc);
        rootPanel.add(subPanels[0], gbc);

        gridPositionFunc(0,1,1,1, gbc);
        rootPanel.add(subPanels[1], gbc);

        gridPositionFunc(0,2,1,1, gbc);
        rootPanel.add(subPanels[2], gbc);

        gridPositionFunc(0,3,1,7, gbc);
        rootPanel.add(subPanels[3], gbc);

        JLabel title = new JLabel("View Bag");
        title.setFont(fonts[0]);
        title.setForeground(colors[2]);
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setPreferredSize(new Dimension(300, 90));
        subPanels[0].add(title);

        JLabel label = new JLabel("Bag id:");
        label.setFont(fonts[1]);
        label.setForeground(colors[2]);
        subPanels[1].add(label);

        textField = new JTextField();
        textField.setPreferredSize((new Dimension(200, 30)));
        textField.setBorder(new EmptyBorder(3,12,3,3));
        textField.setFont(fonts[2]);
        subPanels[1].add(textField);

        tableModels = new DefaultTableModel[2];

        String[] columnNames = {"Bag Id", "Service", "Destination", "Location Type", "Article Count", "Bag Weight"};
        Table bagDetails = new Table(1000, 80, colors, columnNames);
        tableModels[0] = bagDetails.getTableModel();
        subPanels[2].add(bagDetails.getTableScrollPane());

        String[] columnNames2 = {"Sr#", "Article Id", "Weight", "Status", "Tariff"};
        Table articlesTable = new Table(800, 350, colors, columnNames2);
        tableModels[0] = articlesTable.getTableModel();
        subPanels[3].add(articlesTable.getTableScrollPane());

        searchButton = new JButton("SEARCH");
        searchButton.setBackground(colors[1]);
        searchButton.setForeground(colors[2]);
        searchButton.setFont(fonts[2]);
        searchButton.setPreferredSize(new Dimension(120, 30));
        subPanels[1].add(searchButton);
    }



    private void gridPositionFunc(int x, int y, int width, int height, GridBagConstraints gbc){
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.gridwidth = width;
        gbc.gridheight = height;

        gbc.weightx = width;
        gbc.weighty = height;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);
    }

    public JScrollPane getScrollPane(){
        return scrollPane;
    }
}
