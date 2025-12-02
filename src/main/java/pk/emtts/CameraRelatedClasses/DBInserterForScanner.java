package pk.emtts.CameraRelatedClasses;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import pk.emtts.dispatchbag.CreateBags;

public class DBInserterForScanner {
    private Connection con;
    private DefaultTableModel tableModel;
    private CreateBags createBags;

    DBInserterForScanner(Connection con, CreateBags createBags){
        this.tableModel = createBags.tableModel;
        this.createBags = createBags;
        this.con = con;
    }

    protected void insertArticle(String bagName, String articleNumber, String imageAddress, String imageName){
        if(createBags.insertBag()<1){
            JOptionPane.showMessageDialog(null, "No bag was inserted!\nCan't insert articles", "", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String query = "INSERT INTO articles(bag_Name, article_id, article_img) VALUES(?,?,?);";
        try(PreparedStatement pstmt = con.prepareStatement(query)) {
            pstmt.setString(1, bagName);
            pstmt.setString(2, articleNumber);
            pstmt.setString(3, imageAddress);
            pstmt.executeUpdate();
            rowAdder(articleNumber, imageName);
        } catch (SQLException sqle) {
            JOptionPane.showMessageDialog(null, "Failed to insert article\n"+sqle.getMessage(), "", JOptionPane.ERROR_MESSAGE);
            return;
        }
    }

    protected void insertUnNamedArticle(String bagName, String imageAddress, String imageName){
        if(createBags.insertBag()<1){
            JOptionPane.showMessageDialog(null, "No bag was inserted!\nCan't insert articles", "", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String query = "INSERT INTO articles(bag_Name, article_id, article_img) VALUES(?,?,?);";
        try(PreparedStatement pstmt = con.prepareStatement(query)) {
            pstmt.setString(1, bagName);
            pstmt.setNull(2, java.sql.Types.VARCHAR);
            pstmt.setString(3, imageAddress);
            pstmt.executeUpdate();
            rowAdder("#", imageName);
        } catch (SQLException sqle) {
            JOptionPane.showMessageDialog(null, "Failed to insert article\n"+sqle.getMessage(), "", JOptionPane.ERROR_MESSAGE);
            return;
        }
    }

    private void rowAdder(String articleNumber, String imageName){
        int srValue = 1;
        if(tableModel.getRowCount()>0){
            Object srValueObj = tableModel.getValueAt((tableModel.getRowCount()-1), 0);
            srValue = (int) srValueObj;
            srValue++;
        }
        tableModel.addRow(new Object[] {srValue, articleNumber, imageName});
    }
}