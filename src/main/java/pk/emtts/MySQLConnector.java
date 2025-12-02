package pk.emtts;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class MySQLConnector {
    private Connection con;
    private Connection onlineCon;

    MySQLConnector(){
    String url = "jdbc:mysql://localhost:3306/dak_khana_offline";
    String username = "root";
    String password = "@Laptop123";
    
    try{
    con = DriverManager.getConnection(url, username, password);
    }catch(SQLException sqle){
        JOptionPane.showMessageDialog(null, "Failed to establish connection\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
    }

    url = "jdbc:mysql://mysql-soko.alwaysdata.net:3306/soko_dak_khana?useSSL=false&serverTimezone=UTC";
    username = "soko";
    try{
        onlineCon = DriverManager.getConnection(url, username, password);
    }catch(SQLException sqle){
        JOptionPane.showMessageDialog(null, "Failed to establish online connection\n"+sqle, "", JOptionPane.ERROR_MESSAGE);
    }
    }

    public Connection getMySQLConnection() {
        return con;
    }

    public Connection getOnlineCon() {
        return onlineCon;
    }
}