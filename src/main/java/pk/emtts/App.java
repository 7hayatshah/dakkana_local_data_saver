package pk.emtts;

import java.awt.Color;
import java.awt.Font;
import java.sql.Connection;
public class App {
    public static void main(String[] args) throws Exception {

        Color[] colors = new Color[5];          //Creating Theme Colors Array
        colors[0] = new Color(0x00809D);    //BG Color
        colors[1] = new Color(0xD3AF37);    //Component BG Color97
        colors[2] = new Color(0xFCF8DD);    //Text Color
        colors[3] = new Color(0xFF6666);    //TextField Input Missing Color
        colors[4] = new Color(0x77ab59);    //Reset Button

        Font[] fonts = new Font[4];
        fonts[0] = new Font("Arial", Font.BOLD, 28);
        fonts[1] = new Font("Arial", Font.BOLD, 21);
        fonts[2] = new Font("Arial", Font.BOLD, 16);
        fonts[3] = new Font("Arial", Font.BOLD, 12);

        MySQLConnector mySQLConnector = new MySQLConnector();
        
        Connection[] cons = new Connection[2];
        cons[0] = mySQLConnector.getMySQLConnection();
        cons[1] = mySQLConnector.getOnlineCon();

        if (cons[0] != null) {
            new MainFrame(cons, colors, fonts);
        }
    }
}