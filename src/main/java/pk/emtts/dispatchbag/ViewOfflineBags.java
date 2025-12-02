package pk.emtts.dispatchbag;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

import pk.emtts.table.*;

public class ViewOfflineBags {
    private JPanel rootPanel;
    private DefaultTableModel tableModel;
    private GridBagConstraints gbc;
    private Connection[] cons;
    private JButton[] buttons;
    private StiffTable table;

    public ViewOfflineBags(Connection[] cons, Color[] colors, Font[] fonts){
        gbc = new GridBagConstraints();
        this.cons = cons;
        rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(colors[0]);

        JPanel[] subPanels = new JPanel[3];             //Setting Sub Panels
        for(int i=0; i<subPanels.length; i++){
            subPanels[i] = new JPanel();
            subPanels[i].setBackground(colors[0]);
            subPanels[i].setLayout(new FlowLayout(FlowLayout.CENTER));
        }
        subPanels[0].setLayout(new BorderLayout());

        gridPositionFunc(0, 0, 1, 1, gbc);
        rootPanel.add(subPanels[0], gbc);

        gridPositionFunc(0, 1, 1, 1, gbc);
        rootPanel.add(subPanels[1], gbc);

        gridPositionFunc(0, 2, 1, 1, gbc);
        rootPanel.add(subPanels[2], gbc);

        JLabel title = new JLabel("View Offline Bags");
        title.setFont(fonts[0]);
        title.setForeground(colors[2]);
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setVerticalAlignment(JLabel.CENTER);
        subPanels[0].add(title);
        
        String[] columnNames = { "Sr#", "Bag Name", "Article Count", "Service", "Destination", "Time Stamp"};
        table = new StiffTable(1100, 400, colors, columnNames, false);
        tableModel = table.getTableModel();
        subPanels[1].add(table.getTableScrollPane());

        buttons = new JButton[2];
        for(int i=0; i<buttons.length; i++){
            buttons[i] = new JButton();
            buttons[i].setBackground(colors[1]);
            buttons[i].setFont(fonts[2]);
            buttons[i].setForeground(colors[2]);
            buttons[i].setFocusable(false);
            subPanels[2].add(buttons[i]);
        }
        buttons[0].setText("Upload Bags");
        buttons[1].setText("Delete Bags");

        buttons[0].addActionListener((e)->{
            new Thread(()->{uploadBags();}).start();
        });

        buttons[1].addActionListener((e)->{
            new Thread(()->{
                JOptionPane.showMessageDialog(null, "Number of Bags deleted: "+String.valueOf(deleteBagsFromDB()), "", JOptionPane.INFORMATION_MESSAGE);
            }).start();
        });

        new Thread(()-> {
            fillTable();
        }).start();
    }

    public JPanel getPanel() {
        return rootPanel;
    }

    private void fillTable(){
        String service = null, destination = null;
        int articleCount = 0;
        int serialNumber = 1;

        String query = "SELECT * FROM bags ORDER BY(bag_name);";
        try(Statement stmt = cons[0].createStatement()){
            ResultSet rs = stmt.executeQuery(query);

            while(rs.next()){
                query = "SELECT COUNT(bag_name) FROM articles WHERE bag_name = ?;";
                try(PreparedStatement pstmt = cons[0].prepareStatement(query)){
                    pstmt.setString(1, rs.getString("bag_name"));
                    ResultSet rs2 = pstmt.executeQuery();
                    if(rs2.next()){
                        articleCount = rs2.getInt(1);
                    }
                }

                query = "SELECT service_name FROM services WHERE service_value = ?;";
                try(PreparedStatement pstmt = cons[0].prepareStatement(query)){
                    pstmt.setString(1, rs.getString("service_value"));
                    ResultSet rs2 = pstmt.executeQuery();
                    if(rs2.next()){
                        service = rs2.getString("service_name");
                    }
                }                

                query = "SELECT destination_name FROM destinations WHERE destination_value = ?;";
                try(PreparedStatement pstmt = cons[0].prepareStatement(query)){
                    pstmt.setString(1, rs.getString("destination_value"));
                    ResultSet rs2 = pstmt.executeQuery();
                    if(rs2.next()){
                        destination = rs2.getString("destination_name");
                    }
                }
                
                tableModel.addRow(new Object[]{serialNumber++, rs.getString("bag_name"), articleCount, service, destination, rs.getTimestamp("creation_time_stamp")});
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch Bags data\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void uploadBags(){
        int largestOnlineBagId;
        Object[] localBagData;

        String query = "SELECT MAX(bag_id) from bags;";
        try(Statement stmt = cons[1].createStatement()){
            ResultSet rs = stmt.executeQuery(query);
            if(rs.next()){
                largestOnlineBagId = rs.getInt(1);
            }else{
                return;
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch Max article Id\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for(int i=(tableModel.getRowCount()-1); i>=0; i--){
            largestOnlineBagId++;
            try(PreparedStatement pstmt = cons[0].prepareStatement("SELECT * FROM bags WHERE bag_name = ?;")){
                pstmt.setString(1, (String) tableModel.getValueAt(i, 1));
                ResultSet rs = pstmt.executeQuery();
                rs.next();
                localBagData = new Object[]{rs.getString("service_value"), rs.getString("destination_value"), rs.getTimestamp("creation_time_stamp")};
            }catch(SQLException sqle){
                JOptionPane.showMessageDialog(null, "Failed to fetch Bag data\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                break;
            }

            try(PreparedStatement pstmt = cons[1].prepareStatement("INSERT INTO bags VALUES(?, ?, ?, ?);")){
                pstmt.setInt(1, largestOnlineBagId);
                pstmt.setString(2, (String) localBagData[0]);
                pstmt.setString(3, (String) localBagData[1]);
                pstmt.setTimestamp(4, (Timestamp) localBagData[2]);
                pstmt.executeUpdate();
            }catch(SQLException sqle){
                JOptionPane.showMessageDialog(null, "Failed to upload Bag data\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                break;
            }

            try(PreparedStatement pstmt = cons[0].prepareStatement("SELECT * FROM articles WHERE bag_name = ?;")){

                pstmt.setString(1, (String) tableModel.getValueAt(i, 1));
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    uploadArticle(largestOnlineBagId, rs.getString("article_id"), rs.getString("article_img"));
                }
            }catch(SQLException sqle){
                JOptionPane.showMessageDialog(null, "Failed to upload articles\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                break;
            }

            try(PreparedStatement pstmt = cons[0].prepareStatement("DELETE from articles WHERE bag_name = ?;")){
                pstmt.setString(1, (String) tableModel.getValueAt(i, 1));
                pstmt.executeUpdate();
            }catch(SQLException sqle){
                JOptionPane.showMessageDialog(null, "Failed to delete articles\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                break;
            }

            try(PreparedStatement pstmt = cons[0].prepareStatement("DELETE from bags WHERE bag_name = ?;")){
                pstmt.setString(1, (String) tableModel.getValueAt(i, 1));
                pstmt.executeUpdate();
            }catch(SQLException sqle){
                JOptionPane.showMessageDialog(null, "Failed to delete bag\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                break;
            }
            tableModel.removeRow(i);
        }

        for(int i=1; i<=tableModel.getRowCount(); i++){
            tableModel.setValueAt(i, (i-1), 0);
        }
    }

    private int deleteBagsFromDB(){
        int bagsDeleted = 0;
        int[] selectedRows = table.getSelectedRows();

        String articleQuery = "DELETE FROM articles WHERE bag_name = ?;";
        String bagQuery = "DELETE FROM bags WHERE bag_name = ?;";

        for (int i : selectedRows) {
            try(PreparedStatement pstmt = cons[0].prepareStatement(articleQuery)){
                pstmt.setString(1, (String) tableModel.getValueAt(i, 1));
                pstmt.executeUpdate();
            }catch(SQLException sqle){
                JOptionPane.showMessageDialog(null, "Failed to delete articles\n"+sqle.getMessage(), "", JOptionPane.ERROR_MESSAGE);
                break;   
            }

            try(PreparedStatement pstmt = cons[0].prepareStatement(bagQuery)){
                pstmt.setString(1, (String) tableModel.getValueAt(i, 1));
                tableModel.removeRow(i);
                bagsDeleted += pstmt.executeUpdate();
            }catch(SQLException sqle){
                JOptionPane.showMessageDialog(null, "Failed to delete bag\n"+sqle.getMessage(), "", JOptionPane.ERROR_MESSAGE);
                break;
            }
        }
        return bagsDeleted;
    }

    private void uploadArticle(int bagId, String articleId, String articleImgPath){
        String imgPathOnline = null;

        if(articleImgPath != null){
            File file = new File(articleImgPath);
            imgPathOnline = new SupabaseImgUploader().uploadFile( Path.of(articleImgPath), file.getName());
        }

        String query = "INSERT INTO articles VALUES(?,?,?);";
        try(PreparedStatement pstmt = cons[1].prepareStatement(query)){
            pstmt.setInt(1, bagId);
            
            if(articleId!=null){
                pstmt.setString(2, articleId);
            }else{
                pstmt.setNull(2, java.sql.Types.VARCHAR);
            }

            if(imgPathOnline!=null){
                pstmt.setString(3, imgPathOnline);
            }else{
                pstmt.setNull(3, java.sql.Types.VARCHAR);
            }

            pstmt.executeUpdate();
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to upload article data\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
        }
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
