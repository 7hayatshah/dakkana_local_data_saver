package pk.emtts.dispatchbag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ViewArticlesOfBagLogic {
    Connection con;
    DefaultTableModel tableModel;
    int bagId;

    ViewArticlesOfBagLogic(Connection con, DefaultTableModel tableModel, int bagId){
        this.con = con;
        this.tableModel = tableModel;
        this.bagId  = bagId;
    }

    protected void fetchAllArticles(){
        tableModel.setRowCount(0);
        String query = "SELECT article_id, article_img FROM articles WHERE bag_id =?";
        int count = 1;

        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setInt(1, bagId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{count++, rs.getString("article_id"), rs.getString("article_img")});
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch articles\n"+sqle.getMessage(), "",JOptionPane.ERROR_MESSAGE);
        }
    }

    protected void fetchArticlesWithId(){
        tableModel.setRowCount(0);
        String query = "SELECT article_id, article_img FROM articles WHERE bag_id = ? AND article_id IS NOT NULL;";
        int count = 1;

        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setInt(1, bagId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{count++, rs.getString("article_id"), rs.getString("article_img")});
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch articles\n"+sqle.getMessage(), "",JOptionPane.ERROR_MESSAGE);
        }
    }

    protected void fetchArticlesWithoutId(){
        tableModel.setRowCount(0);
        String query = "SELECT article_id, article_img FROM articles WHERE bag_id = ? AND article_id IS NULL;";
        int count = 1;

        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setInt(1, bagId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                tableModel.addRow(new Object[]{count++, rs.getString("article_id"), rs.getString("article_img")});
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch articles\n"+sqle.getMessage(), "",JOptionPane.ERROR_MESSAGE);
        }
    }
}