package pk.emtts.dispatchbag;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ViewOnlineBagsLogic {
    private Connection con;

    ViewOnlineBagsLogic(Connection con){
        this.con = con;
    } 

    protected void fetchBagsViaDates(String fromDate, String toDate, DefaultTableModel tableModel){
        tableModel.setRowCount(0);
        Timestamp fromTimestamp = null;
        Timestamp toTimestamp = null;
        int serialNum = 0;

        try{
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            LocalDateTime localDateTime = LocalDate.parse( fromDate, formatter).atStartOfDay();
            fromTimestamp = Timestamp.valueOf(localDateTime);

            localDateTime = LocalDate.parse( toDate, formatter).atStartOfDay();
            toTimestamp = Timestamp.valueOf(localDateTime);

        }catch(IllegalArgumentException iae){
            JOptionPane.showMessageDialog(null, "Invalid Date input\nUse Year-Month-Day Format\n"+iae.getMessage(), "", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String query = "SELECT * FROM bags WHERE creation_time_stamp BETWEEN ? AND ?";
        try(PreparedStatement pstmt = con.prepareStatement(query)){
            pstmt.setTimestamp(1, fromTimestamp);
            pstmt.setTimestamp(2, toTimestamp);
            
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                serialNum++;

                String serviceName;
                query = "SELECT service_name FROM services WHERE service_value = ?";
                try(PreparedStatement pStatement = con.prepareStatement(query)){

                    pStatement.setString(1, rs.getString("service_value"));
                    ResultSet rs2 = pStatement.executeQuery();

                    rs2.next();
                    serviceName = rs2.getString("service_name");

                }catch(SQLException sqle){
                    JOptionPane.showMessageDialog(null, "Failed to fetch service name\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String destinationName;
                query = "SELECT destination_name FROM destinations WHERE destination_value = ?";
                try(PreparedStatement pStatement = con.prepareStatement(query)){

                    pStatement.setString(1, rs.getString("destination_value"));
                    ResultSet rs2 = pStatement.executeQuery();

                    rs2.next();
                    destinationName = rs2.getString("destination_name");

                }catch(SQLException sqle){
                    JOptionPane.showMessageDialog(null, "Failed to fetch service name\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                tableModel.addRow(new Object[]{serialNum, rs.getInt("bag_id"), serviceName, destinationName, rs.getTimestamp("creation_time_stamp").toString()});
            }
        }catch(SQLException sqle){
            JOptionPane.showMessageDialog(null, "Failed to fetch Bags Data\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
        }
    }
}
