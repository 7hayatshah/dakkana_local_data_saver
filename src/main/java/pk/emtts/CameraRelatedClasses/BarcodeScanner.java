package pk.emtts.CameraRelatedClasses;

import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import pk.emtts.dispatchbag.CreateBags;

import org.opencv.videoio.VideoCapture;

import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

public class BarcodeScanner {
    static {nu.pattern.OpenCV.loadLocally();}

    private static String lastBarcode = null;
    private static int confirmationCount = 0;
    private static final int REQUIRED_CONFIRMATIONS = 3;
    private boolean skipframe;
    private DBInserterForScanner dbInserterForScanner;


    public BarcodeScanner(Connection con, CreateBags createBags, String BagName){
        dbInserterForScanner = new DBInserterForScanner(con, createBags);

        String previousBarcode = "";
        String filename;

        VideoCapture camera = new VideoCapture(0); // 0 = default webcam

        if (!camera.isOpened()) {
            System.err.println("Error: Cannot open camera");
            return;
        }

        Mat frame = new Mat();
        skipframe = false;

        // Create Swing window
        JFrame window = new JFrame("Camera Preview");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setResizable(false);

        JLabel imageLabel = new JLabel();
        window.add(imageLabel, BorderLayout.CENTER);
        window.setSize(640, 480);
        window.setVisible(true);

        Clip clip = null;
        AudioInputStream audioStream;
        try{
            File soundFile = new File("resources\\confirmation_beep.wav");

            audioStream = AudioSystem.getAudioInputStream(soundFile);

            clip = AudioSystem.getClip();
            clip.open(audioStream);
        }catch(IOException | UnsupportedAudioFileException | LineUnavailableException e){
            JOptionPane.showMessageDialog(null, "Failed to load sound\n"+e.getMessage(), "", JOptionPane.ERROR_MESSAGE);
        }


        while (window.isDisplayable()) {
            if (!camera.read(frame) || frame.empty()) {
                continue;
            }

            Core.flip(frame, frame, +1);
            BufferedImage img = matToBufferedImage(frame);

            imageLabel.setIcon(new ImageIcon(img));
            window.repaint();

            skipframe = !skipframe;
            if (skipframe) {
                continue; // skip this frame
            }

            String result = readBarcode(frame);

            if (result != null) {
                if (result.equals(lastBarcode)) {
                    confirmationCount++;
                } else {
                    lastBarcode = result;
                    confirmationCount = 1;
                }

                if (confirmationCount == REQUIRED_CONFIRMATIONS) {
                    if(!result.equals(previousBarcode)){

                        if(clip!=null){
                            clip.setFramePosition(0);
                            clip.start();
                        }
                        
                        try {
                            filename = "images\\"+result+".png";
                            ImageIO.write(img, "png", new File(filename));
                        } catch (IOException e) {
                            JOptionPane.showMessageDialog(null, "Failed to save image\n"+e.getMessage(), "", JOptionPane.ERROR_MESSAGE);
                            continue;
                        }
                        dbInserterForScanner.insertArticle(BagName, result, filename, result+".png");
                        previousBarcode = result;
                    }
                }
            } else {
                // reset if nothing found
                lastBarcode = null;
                confirmationCount = 0;
            }
        }

        camera.release();
    }

    public static String readBarcode(Mat frame) {
        Mat originalImage = frame;

        // Try multiple preprocessing techniques
        List<Mat> processedImages = preprocessImage(originalImage);

        // Try to decode from each processed version
        for (Mat processedMat : processedImages) {
            try {
                BufferedImage bufferedImage = matToBufferedImage(processedMat);
                String result = decodeBarcode(bufferedImage);
                if (result != null) {
                    return result;
                }
            } catch (Exception e) {
                // Continue to next processing method
            }
        }

        // If all preprocessing methods fail, try the original image
        try {
            BufferedImage bufferedImage = matToBufferedImage(originalImage);
            return decodeBarcode(bufferedImage);
        } catch (Exception e) {
            return null;
        }
    }

    private static List<Mat> preprocessImage(Mat originalImage) {
        List<Mat> processedImages = new ArrayList<>();

        // 1. Basic grayscale
        Mat gray = new Mat();
        Imgproc.cvtColor(originalImage, gray, Imgproc.COLOR_BGR2GRAY);
        processedImages.add(gray.clone());

        // 2. Adaptive threshold
        Mat adaptiveThresh = new Mat();
        Imgproc.adaptiveThreshold(gray, adaptiveThresh, 255,
                Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C, Imgproc.THRESH_BINARY, 11, 2);
        processedImages.add(adaptiveThresh.clone());

        // // 3. Bilateral filter
        // Mat bilateral = new Mat();
        // Imgproc.bilateralFilter(gray, bilateral, 9, 75, 75);
        // processedImages.add(bilateral.clone());

        // // 4. Sharpened
        // Mat sharpened = sharpenImage(gray);
        // processedImages.add(sharpened.clone());

        // // 5. Blurred
        // Mat blurred = new Mat();
        // Imgproc.GaussianBlur(gray, blurred, new Size(3, 3), 0);
        // processedImages.add(blurred.clone());

        // 6. High contrast
        Mat highContrast = enhanceContrast(gray);
        processedImages.add(highContrast.clone());

        return processedImages;
    }

    private static Mat sharpenImage(Mat input) {
        Mat sharpened = new Mat();
        Mat kernel = new Mat(3, 3, CvType.CV_32F) {
            {
                put(0, 0, 0); put(0, 1, -1); put(0, 2, 0);
                put(1, 0, -1); put(1, 1, 5); put(1, 2, -1);
                put(2, 0, 0); put(2, 1, -1); put(2, 2, 0);
            }
        };
        Imgproc.filter2D(input, sharpened, -1, kernel);
        return sharpened;
    }

    private static Mat enhanceContrast(Mat gray) {
        Mat enhanced = new Mat();
        Imgproc.equalizeHist(gray, enhanced);
        return enhanced;
    }

    private static BufferedImage matToBufferedImage(Mat mat) {
        int type = BufferedImage.TYPE_BYTE_GRAY;
        if (mat.channels() > 1) {
            type = BufferedImage.TYPE_3BYTE_BGR;
        }
        BufferedImage image = new BufferedImage(mat.cols(), mat.rows(), type);
        mat.get(0, 0, ((DataBufferByte) image.getRaster().getDataBuffer()).getData());
        return image;
    }

    private static String decodeBarcode(BufferedImage bufferedImage) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

            // Configure reader
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS,
                    List.of(BarcodeFormat.UPC_A, BarcodeFormat.UPC_E, BarcodeFormat.EAN_13,
                            BarcodeFormat.EAN_8, BarcodeFormat.CODE_39, BarcodeFormat.CODE_128,
                            BarcodeFormat.ITF, BarcodeFormat.QR_CODE));

            Result result = new MultiFormatReader().decode(bitmap, hints);
            return result.getText();
        } catch (NotFoundException e) {
            return null;
        }
    }
}