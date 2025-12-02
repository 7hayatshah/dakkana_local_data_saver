package pk.emtts.dispatchbag;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import pk.emtts.table.StiffTable;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

public class ImageViewer {
   JButton[] buttons;
   public ImageViewer(Color[] colors, Font[] fonts, StiffTable table, int row){
    JFrame frame = new JFrame("Camera Preview");
    frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    frame.getContentPane().setBackground(Color.BLACK);
    frame.setLayout(new BorderLayout());

    JPanel[] subPanels = new JPanel[2];
    for (int i = 0; i < subPanels.length; i++) {
        subPanels[i] = new JPanel();
        subPanels[i].setOpaque(false);
    }
    subPanels[0].setLayout(new FlowLayout(FlowLayout.LEADING, 20, 10));
    subPanels[1].setLayout(new FlowLayout(FlowLayout.TRAILING, 14, 12));

    // Put imageLabel in a CENTER panel
    JLabel imageLabel = new JLabel();
    imageLabel.setForeground(Color.WHITE);
    imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

    JPanel centerPanel = new JPanel(new BorderLayout());
    centerPanel.setOpaque(false);
    centerPanel.add(imageLabel, BorderLayout.CENTER);

    frame.add(subPanels[0], BorderLayout.NORTH);
    frame.add(centerPanel, BorderLayout.CENTER); // image in the middle
    frame.add(subPanels[1], BorderLayout.SOUTH);

    frame.setSize(640, 480);
    frame.setResizable(false);
    frame.setVisible(true);

    ImageViewerLogic imageViewerLogic = new ImageViewerLogic(table.getTableModel(), row, imageLabel);

    // Buttons
    buttons = new JButton[2];
    for (int index = 0; index < buttons.length; index++) {
        buttons[index] = new JButton();
        buttons[index].setBackground(colors[1]);
        buttons[index].setForeground(colors[2]);
        buttons[index].setPreferredSize(new Dimension(100, 24));
        buttons[index].setFocusable(false);
        buttons[index].setFont(fonts[3]);
        subPanels[1].add(buttons[index]);
    }
    buttons[0].setText("PREVIOUS");
    buttons[1].setText("NEXT");

    buttons[0].addActionListener((e)->{
        imageViewerLogic.previousImagesLoader();
    });

    buttons[1].addActionListener((e)->{
        imageViewerLogic.nextImageLoader();
    });
}
}