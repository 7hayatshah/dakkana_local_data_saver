package pk.emtts.dispatchbag;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableModel;

public class ImageViewerLogic {
    private int selectedRow;
    private DefaultTableModel tableModel;
    private JLabel imageLabel;
    private String projectURL;

    ImageViewerLogic(DefaultTableModel tableModel, int selectedRow, JLabel imageLabel){
        this.imageLabel = imageLabel;
        this.selectedRow = selectedRow;
        this.tableModel = tableModel;


        projectURL = "https://zuqfvgmngszispoqpvrk.supabase.co/storage/v1/object/public/";
        loadImage();
    }

    protected void loadImage() {
        try {
            BufferedImage img = ImageIO.read(URI.create(projectURL + (String) tableModel.getValueAt(selectedRow, 2)).toURL());
            imageLabel.setIcon(new ImageIcon(img));
        } catch (IOException ioe) {
            imageLabel.setText("Failed to load image, "+ioe.getMessage());
        }
    }

    protected void previousImagesLoader(){
        if(selectedRow==0){
            return;
        }else{
            selectedRow--;
            if((String) tableModel.getValueAt(selectedRow, 2) != null){
                loadImage();
            }else{
                previousImagesLoader();
            }
        }
    }

    protected void nextImageLoader(){
        if((selectedRow+1)==tableModel.getRowCount()){
            return;
        }else{
            selectedRow++;
            if((String) tableModel.getValueAt(selectedRow, 2) != null){
                loadImage();
            }else{
                nextImageLoader();
            }
        }
    }
}