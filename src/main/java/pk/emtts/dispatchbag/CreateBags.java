package pk.emtts.dispatchbag;

import pk.emtts.CameraRelatedClasses.BarcodeScanner;
import pk.emtts.CameraRelatedClasses.NonBarcodePicTaker;
import pk.emtts.table.StiffTable;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;

public class CreateBags implements ActionListener, KeyListener{
    private Connection con;
    private JPanel rootPanel;
    private Color[] colors;
    private Font[] fonts;
    private JTextField articleTrackNoField;
    private JButton deleteArticlesButton;
    private JButton[] bottomPanelButtons;
    private String bagId;
    private StiffTable table;
    private JTextField BagNameField;
    public DefaultTableModel tableModel;
    private ArrayList<JComboBox<String>> comboBoxes;

    public CreateBags(Connection con, Color[] colors, Font[] fonts){
        this.con = con;
        this.colors = colors;
        this.fonts = fonts;

        GridBagConstraints gbc = new GridBagConstraints();

        rootPanel = getMainPanel();
    }

    private JPanel getMainPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(colors[0]);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;

        // --- Left Side (Bag Details + Article Handling)
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0.5;
        mainPanel.add(getLeftSection(), gbc);

        // --- Right Side (Table + Delete Button)
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 0.5;
        mainPanel.add(getRightSection(), gbc);

        // --- Bottom Buttons
        gbc.gridx = 0; gbc.gridy = 1; 
        gbc.gridwidth = 2; 
        gbc.weightx = 1; 
        gbc.weighty = 0;
        mainPanel.add(getBottomPanel(), gbc);

        return mainPanel;
    }

    private JPanel getLeftSection() {
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(colors[0]);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Bag Details Heading
        JLabel bagHeading = new JLabel("Bag Details");
        bagHeading.setFont(fonts[0]);
        bagHeading.setForeground(colors[2]);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        leftPanel.add(bagHeading, gbc);

        // Bag Name
        gbc.gridy++; gbc.gridwidth = 1;
        JLabel bagLabel = new JLabel("Bag Name*:");
        bagLabel.setFont(fonts[1]);
        bagLabel.setForeground(colors[2]);
        leftPanel.add(bagLabel, gbc);

        BagNameField = new JTextField();
        BagNameField.setPreferredSize(new Dimension(280, 30)); // bigger, uniform
        BagNameField.setFont(fonts[2]);
        BagNameField.addKeyListener(this);
        gbc.gridx = 1;
        leftPanel.add(BagNameField, gbc);

        // Service
        gbc.gridx = 0; gbc.gridy++;
        JLabel serviceLabel = new JLabel("Service*:");
        serviceLabel.setFont(fonts[1]);
        serviceLabel.setForeground(colors[2]);
        leftPanel.add(serviceLabel, gbc);

        JComboBox<String> serviceBox = new JComboBox<>();
        serviceBox.setPreferredSize(new Dimension(280, 30));
        serviceBox.setFont(fonts[2]);
        gbc.gridx = 1;
        leftPanel.add(serviceBox, gbc);

        // Destination
        gbc.gridx = 0; gbc.gridy++;
        JLabel destLabel = new JLabel("Destination*:");
        destLabel.setFont(fonts[1]);
        destLabel.setForeground(colors[2]);
        leftPanel.add(destLabel, gbc);

        JComboBox<String> destBox = new JComboBox<>();
        destBox.setPreferredSize(new Dimension(280, 30));
        destBox.setFont(fonts[2]);
        gbc.gridx = 1;
        leftPanel.add(destBox, gbc);

        comboBoxes = new ArrayList<>();
        comboBoxes.add(serviceBox);
        comboBoxes.add(destBox);

        setServices();
        setDestinations();

        // --- Article Handling Heading
        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        JLabel articleHeading = new JLabel("Article Handling");
        articleHeading.setPreferredSize(new Dimension(230, 80));
        articleHeading.setVerticalAlignment(JLabel.BOTTOM);
        articleHeading.setFont(fonts[0]);
        articleHeading.setForeground(colors[2]);
        leftPanel.add(articleHeading, gbc);

        // Article Field
        gbc.gridy++; gbc.gridwidth = 1;
        JLabel articleLabel = new JLabel("Tracking No:");
        articleLabel.setFont(fonts[1]);
        articleLabel.setForeground(colors[2]);
        leftPanel.add(articleLabel, gbc);

        articleTrackNoField = new JTextField();
        articleTrackNoField.setPreferredSize(new Dimension(280, 30));
        articleTrackNoField.setFont(fonts[2]);
        articleTrackNoField.addKeyListener(this);
        gbc.gridx = 1;
        leftPanel.add(articleTrackNoField, gbc);

        // Camera Buttons
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        JPanel camPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        camPanel.setBackground(colors[0]);

        JButton[] cameraButtons = new JButton[2];
        String[] camButtomNames = {"Scanner", "Normal Cam"};
        for (int i = 0; i < cameraButtons.length; i++) {
            cameraButtons[i] = new JButton(camButtomNames[i]);
            cameraButtons[i].setPreferredSize(new Dimension(130, 35)); // consistent width
            cameraButtons[i].setBackground(colors[1]);
            cameraButtons[i].setForeground(colors[2]);
            cameraButtons[i].setFocusable(false);
            cameraButtons[i].setFont(fonts[2]);
            camPanel.add(cameraButtons[i]);
        }
        leftPanel.add(camPanel, gbc);

        cameraButtons[0].addActionListener((e)-> {
            new Thread(
                ()->{
                    new BarcodeScanner(con, this, BagNameField.getText());
                }
            ).start();
        });

        cameraButtons[1].addActionListener((e)-> {
            new Thread(
                ()->{
                    new NonBarcodePicTaker(BagNameField.getText(), con, this, colors);
                }
            ).start();
        });

        return leftPanel;
    }


    private JPanel getRightSection() {
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(colors[0]);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // Table
        String[] columnNames = {"Sr#", "Article Id", "Image"};
        table = new StiffTable(500, 300, colors, columnNames, true);
        tableModel = table.getTableModel();

        tableModel.addTableModelListener((e)->{
            if (e.getType() == TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                int column = e.getColumn();

                if (column == 1) {
                    updateArticleId((String) tableModel.getValueAt(row, column), (String) tableModel.getValueAt(row, 2));
                }
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 1;
        rightPanel.add(table.getTableScrollPane(), gbc);

        // Delete Button
        deleteArticlesButton = new JButton("Delete Selected Article(s)");
        deleteArticlesButton.setPreferredSize(new Dimension(260, 40));
        deleteArticlesButton.setBackground(colors[1]);
        deleteArticlesButton.setForeground(colors[2]);
        deleteArticlesButton.setFocusable(false);
        deleteArticlesButton.addActionListener(this);
        deleteArticlesButton.setFont(fonts[2]);

        gbc.gridy = 1; gbc.weighty = 0; gbc.fill = GridBagConstraints.NONE;
        rightPanel.add(deleteArticlesButton, gbc);

        return rightPanel;
    }

    public int insertBag(){
        String bagName = BagNameField.getText();

        //Validating Bag Name
        if(bagName.contains(" ")){
            JOptionPane.showMessageDialog(null, "Bag Name cannot have spaces\ntry using '_' or '-'", "", JOptionPane.INFORMATION_MESSAGE);
            return 0;
        }
        if(bagName.isEmpty()){
            JOptionPane.showMessageDialog(null, "Bag Name can not be empty", "", JOptionPane.INFORMATION_MESSAGE);
            return 0;
        }
        
        String query = "SELECT EXISTS(SELECT 1 FROM bags WHERE bag_name = ?);";
        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setString(1, bagName);
            ResultSet rs = pstmt.executeQuery();

            rs.next();
            if(rs.getInt(1)==1){return 1;}
        }catch(SQLException sqle){
            return 0;
        }

        query = "INSERT INTO bags(bag_name, service_value, destination_value) VALUES(?,"+
        "(SELECT service_value FROM services WHERE service_name = ?)"+
        ",(SELECT destination_value FROM destinations WHERE destination_name = ?));";
        
        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setString(1, bagName);
            pstmt.setString(2, (String) comboBoxes.get(0).getSelectedItem());
            pstmt.setString(3, (String) comboBoxes.get(1).getSelectedItem());
            
            return pstmt.executeUpdate();
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to add Bag\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
            return 0;
        }
    }

    private void insertArticle(){
        if(insertBag()<1){
            JOptionPane.showMessageDialog(null, "No bag was inserted!\nCan't insert articles", "", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if(articleTrackNoField.getText().isBlank()){
            JOptionPane.showMessageDialog(null, "This field Can't be Empty");
            return;
        }

        String query = "INSERT INTO articles(bag_name, article_id) VALUES(?,?);";
        try(PreparedStatement pstmt = con.prepareStatement(query)) {
            pstmt.setString(1, BagNameField.getText());
            pstmt.setString(2, articleTrackNoField.getText());
            pstmt.executeUpdate();
            rowAdder();
            articleTrackNoField.setText("");
        } catch (SQLException sqle) {
            JOptionPane.showMessageDialog(null, "Failed to insert article\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
            return;
        }
    }

    private int updateArticleId( String articleId, String imageName){
        String query = "UPDATE articles SET article_id = ? WHERE article_img LIKE ?;";
        try(PreparedStatement pstmt = con.prepareStatement(query)){

            pstmt.setString(1, articleId);
            pstmt.setString(2, "%"+imageName);
            return pstmt.executeUpdate();

        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to update article Id in database\n"+sqle.getMessage(), "", JOptionPane.ERROR_MESSAGE);
            return 0;
        }
    }

    private void fetchArticles(){
        tableModel.setRowCount(0);
        String articleImage = null;
        int serialNum = 0;
        File imageFile;

        String query = "SELECT article_id, article_img FROM articles WHERE bag_name = ?";
        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setString(1, BagNameField.getText());
            ResultSet rs = pstmt.executeQuery();
            while(rs.next()){
                serialNum++;
                articleImage = rs.getString("article_img");

                if(articleImage == null){
                    articleImage = "#";
                }else{
                    imageFile = new File(articleImage);
                    articleImage = imageFile.getName();
                }
                tableModel.addRow(new Object[]{
                serialNum,
                rs.getString("article_id")==null?"#":rs.getString("article_id"),
                articleImage
                });
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch articles\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel getBottomPanel(){
        JPanel basePanel = new JPanel();
        basePanel.setBackground(colors[0]);
        basePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 40, 30));

        bottomPanelButtons = new JButton[2];
        for(int i=0; i<bottomPanelButtons.length; i++){
            bottomPanelButtons[i] = new JButton();
            bottomPanelButtons[i].setBackground(colors[1]);
            bottomPanelButtons[i].setForeground(colors[2]);
            bottomPanelButtons[i].setFocusable(false);
            bottomPanelButtons[i].addActionListener(this);
            bottomPanelButtons[i].setFont(fonts[2]);
            bottomPanelButtons[i].setPreferredSize(new Dimension(160, 40));
            basePanel.add(bottomPanelButtons[i]);
        }
        bottomPanelButtons[0].setText("Save & Print");
        bottomPanelButtons[1].setText("Clear");

        return basePanel;
    }

    private void rowAdder(){
        int srValue = 1;
        if(tableModel.getRowCount()>0){
            Object srValueObj = tableModel.getValueAt((tableModel.getRowCount()-1), 0);
            srValue = (int) srValueObj;
            srValue++;
        }
        tableModel.addRow(new Object[] {srValue, articleTrackNoField.getText(), "#"});
    }

    private void setDestinations(){
        String query = "SELECT destination_name FROM destinations ORDER BY destination_name;";
        try(Statement stmt = con.createStatement()){
            ResultSet rs = stmt.executeQuery(query);

            while(rs.next()){
                comboBoxes.get(1).addItem(rs.getString("destination_name"));
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch destination names\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setServices(){
        String query = "SELECT service_name FROM services ORDER BY service_name;";
        try(Statement stmt = con.createStatement()){
            ResultSet rs = stmt.executeQuery(query);

            while(rs.next()){
                comboBoxes.get(0).addItem(rs.getString("service_name"));
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch Service type\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteArticlesFromDB(){
        int[] selectedRows = table.getSelectedRows();
        String query;

        for (int i : selectedRows) {
            if((String) tableModel.getValueAt(i, 1)=="#"){
                query = "DELETE FROM articles WHERE article_img LIKE ?;";

                try(PreparedStatement pstmt = con.prepareStatement(query)){
                    pstmt.setString(1, "%"+(String) tableModel.getValueAt(i, 2));
                    pstmt.executeUpdate();
                }catch(SQLException sqle){
                    JOptionPane.showMessageDialog(null, "Failed to delete saved articles at\nSr#: "+(String) tableModel.getValueAt(i, 0)+"\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                break;
                }

            }else{
                query = "DELETE FROM articles WHERE article_id = ?;";

                try(PreparedStatement pstmt = con.prepareStatement(query)){
                    pstmt.setString(1, (String) tableModel.getValueAt(i, 1));
                    pstmt.executeUpdate();
                }catch(SQLException sqle){
                    JOptionPane.showMessageDialog(null, "Failed to delete saved articles at\nSr#: "+(String) tableModel.getValueAt(i, 0)+"\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                break;
                }
            }
        }
    }

    private void updateTimeStamp(){
        String query = "UPDATE bags_dmo SET sending_time = ? WHERE bag_id = ?;";
        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setTimestamp(1, new java.sql.Timestamp(System.currentTimeMillis()));
            pstmt.setString(2, BagNameField.getText());
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Bag Saved", "", JOptionPane.PLAIN_MESSAGE);
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to save bag", "", JOptionPane.PLAIN_MESSAGE);
        }
    }

    private void resetFunc(){
        BagNameField.setText("");
        tableModel.setRowCount(0);
        bagId = null;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource()==bottomPanelButtons[0]){updateTimeStamp();}
        if(e.getSource()==bottomPanelButtons[1]){resetFunc();}
        if(e.getSource()==deleteArticlesButton){
            deleteArticlesFromDB();
            table.removeRows();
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
        gbc.insets = new Insets(0, 0, 0, 0);
    }

    @Override
    public void keyPressed(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {if(e.getKeyCode()==KeyEvent.VK_ENTER){
        Component focused = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        if(focused==BagNameField){
            fetchArticles();
        }
        if(focused==articleTrackNoField){
            insertArticle();
        }
    }}

    @Override
    public void keyTyped(KeyEvent e) {}

    public JPanel getPanel() {
        return rootPanel;
    }
}