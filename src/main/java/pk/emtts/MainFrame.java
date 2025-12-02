package pk.emtts;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import pk.emtts.dispatchbag.*;

import java.awt.event.WindowEvent;
import java.awt.event.WindowAdapter;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class MainFrame implements ActionListener{
    JFrame frame;
    private Connection[] cons;
    private ArrayList<JMenuItem> dispatchBagItems;
    private Color[] colors;
    private Font[] fonts;

    MainFrame(Connection[] cons, Color[] colors, Font[] fonts){
        this.cons = cons;
        this.colors = colors;
        this.fonts = fonts;

        JLabel label = new JLabel("Use MenuBar to Navigate!");
        label.setFont(fonts[0]);
        label.setHorizontalAlignment(JLabel.CENTER);
        label.setVerticalAlignment(JLabel.CENTER);
        label.setForeground(colors[2]);

        frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setTitle("Emtts Dak Khana");
        frame.getContentPane().setBackground(colors[0]);
        {
            int height = frame.getInsets().top + frame.getInsets().bottom;  //Frame Sizing
            int width = frame.getInsets().left + frame.getInsets().right;
            frame.setSize((1200+width), (600+height));
        }

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                for(int i=0; i<cons.length; i++){
                    if (cons[i] != null) {
                        try {
                            cons[i].close();
                        } catch (SQLException sqle) {
                            JOptionPane.showMessageDialog(null, "Failed to close Connection\nCall Developer\n"+sqle, null, 0);
                        }
                }
                }
                frame.dispose(); // Dispose the frame
                System.exit(0);   // Close the app
            }
        });     
   
        
        JMenuBar menuBar = new JMenuBar();

        ArrayList<JMenu> menus = new ArrayList<>();       //Creating Menus
        menus.add(new JMenu("Dispatch Bag"));
        for (JMenu i : menus) {
            menuBar.add(i);
        }

        ArrayList<JPanel> dispatchBagPanels = new ArrayList<>();

        dispatchBagItems = new ArrayList<>();
        dispatchBagItems.add(new JMenuItem("Create Bags"));
        dispatchBagItems.add(new JMenuItem("Mailing List"));
        for (int i = 0; i<dispatchBagItems.size(); i++) {
            dispatchBagItems.get(i).addActionListener(this);
            menus.get(0).add(dispatchBagItems.get(i));
        }

        frame.add(new ViewOnlineBags( cons[1], colors, fonts).getScrollPane());
        frame.setJMenuBar(menuBar);
        frame.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource()==dispatchBagItems.get(0)){
            frame.getContentPane().removeAll();
            frame.setTitle("Create Bags For DMO");
            frame.add(new CreateBags(cons[0], colors, fonts).getPanel());
            frame.repaint();                    
            frame.revalidate(); 
        }
        if(e.getSource()==dispatchBagItems.get(1)){
            frame.getContentPane().removeAll();
            frame.setTitle("View Offline Bags");
            frame.add(new ViewOfflineBags(cons, colors, fonts).getPanel());
            frame.repaint();                    
            frame.revalidate(); 
        }
    }
}