package pk.emtts.dispatchbag;

import javax.swing.JRadioButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ButtonGroup;
import javax.swing.SwingConstants;

import javax.swing.table.DefaultTableModel;
import pk.emtts.table.StiffTable;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;

public class ViewArticlesOfBagGUI extends JFrame {
    private JRadioButton allRadio, withIdRadio, withoutIdRadio;
    private ViewArticlesOfBagLogic viewArticlesOfBagLogic;

    public ViewArticlesOfBagGUI(Connection con, Color[] colors, Font[] fonts, int bagId) {
        // ---- Table section ----
        String[] columnNames = { "Sr#", "Article Id", "Article Img"};
        StiffTable table = new StiffTable(1100, 400, colors, columnNames, false);
        DefaultTableModel tableModel = table.getTableModel();

        table.getTable().addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            int row = table.getTable().getSelectedRow();  // clicked row index
            if (row != -1) {
                if((String) tableModel.getValueAt(row, 2) != null){
                    new ImageViewer(colors, fonts, table, row);
                }
            }
        }
        });

        viewArticlesOfBagLogic = new ViewArticlesOfBagLogic(con, tableModel, bagId);
        viewArticlesOfBagLogic.fetchAllArticles();

        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Use GridBagLayout for flexible rows
        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(colors[0]);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10); // padding around components

        // ---- Heading row ----
        JLabel headingLabel = new JLabel("View Articles of Bag# "+String.valueOf(bagId));
        headingLabel.setFont(fonts[0]); // bigger font for heading
        headingLabel.setForeground(colors[2]);
        headingLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setBackground(colors[0]);
        headingPanel.add(headingLabel, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        rootPanel.add(headingPanel, gbc);

        // ---- Radio buttons row ----
        allRadio = new JRadioButton("All");
        withIdRadio = new JRadioButton("With IDs");
        withoutIdRadio = new JRadioButton("Without IDs");

        // Put in a ButtonGroup for mutual exclusivity
        ButtonGroup group = new ButtonGroup();
        group.add(allRadio);
        group.add(withIdRadio);
        group.add(withoutIdRadio);

        // Default selection
        allRadio.setSelected(true);

        // Style
        allRadio.setBackground(colors[0]);
        withIdRadio.setBackground(colors[0]);
        withoutIdRadio.setBackground(colors[0]);

        allRadio.setForeground(colors[2]);
        withIdRadio.setForeground(colors[2]);
        withoutIdRadio.setForeground(colors[2]);

        allRadio.setFont(fonts[2]);
        withIdRadio.setFont(fonts[2]);
        withoutIdRadio.setFont(fonts[2]);

        allRadio.setFocusable(false);
        withIdRadio.setFocusable(false);
        withoutIdRadio.setFocusable(false);

        // Listeners
        allRadio.addActionListener((e) -> new Thread(viewArticlesOfBagLogic::fetchAllArticles).start());
        withIdRadio.addActionListener((e) -> new Thread(viewArticlesOfBagLogic::fetchArticlesWithId).start());
        withoutIdRadio.addActionListener((e) -> new Thread(viewArticlesOfBagLogic::fetchArticlesWithoutId).start());

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        radioPanel.setBackground(colors[0]);
        radioPanel.add(allRadio);
        radioPanel.add(withIdRadio);
        radioPanel.add(withoutIdRadio);

        gbc.gridy = 1;
        rootPanel.add(radioPanel, gbc);

        // ---- Table row ----
        gbc.gridy = 2;
        gbc.weighty = 1.0; // table takes remaining space
        gbc.fill = GridBagConstraints.BOTH;
        rootPanel.add(table.getTableScrollPane(), gbc);

        add(rootPanel);

        this.setResizable(false);
        this.setVisible(true);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }
}