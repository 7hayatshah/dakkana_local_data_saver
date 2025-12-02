package pk.emtts.CameraRelatedClasses;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;

import pk.emtts.dispatchbag.CreateBags;

import org.opencv.imgproc.Imgproc;
import org.opencv.highgui.HighGui;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NonBarcodePicTaker {
    static { nu.pattern.OpenCV.loadLocally(); } // Loads OpenCV native libs

    private boolean takePicture = false;

    public NonBarcodePicTaker( String bagName, Connection con, CreateBags createBags, Color[] colors) {
        VideoCapture camera = new VideoCapture(0);

        DBInserterForScanner dbInserterForScanner = new DBInserterForScanner(con, createBags);

        if (!camera.isOpened()) {
            JOptionPane.showMessageDialog(null, "Failed to open camera", "", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Clip clip = null;
        AudioInputStream audioStream;
        try{
            File soundFile = new File("resources\\cam_shutter.wav");
            audioStream = AudioSystem.getAudioInputStream(soundFile);

            clip = AudioSystem.getClip();
            clip.open(audioStream);
        }catch(IOException | UnsupportedAudioFileException | LineUnavailableException e){
            JOptionPane.showMessageDialog(null, "Failed to load sound\n"+e.getMessage(), "", JOptionPane.ERROR_MESSAGE);
        }

        JFrame window = new JFrame("Camera Preview");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setSize(640, 480);
        window.setResizable(false);

        JLabel label = new JLabel();
        window.add(label);
        window.setVisible(true);

        // Instruction message
        JLabel messageLabel = new JLabel("Press [SPACE] to take a picture", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 18));
        messageLabel.setOpaque(true);
        messageLabel.setBackground(colors[1]);
        messageLabel.setForeground(colors[2]);
        window.add(messageLabel, BorderLayout.SOUTH);

        // Key listener for spacebar
        window.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    takePicture = true;
                }
            }
        });

        Mat frame = new Mat();

        while (window.isDisplayable()) {
            if (!camera.read(frame) || frame.empty()) continue;

            // Convert to Java image and show in Swing
            Core.flip(frame, frame, +1);
            ImageIcon image = new ImageIcon(HighGui.toBufferedImage(frame));
            label.setIcon(image);
            window.repaint();

            if (takePicture) {
                if(clip!=null){
                    clip.setFramePosition(0);
                    clip.start();
                }

                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String filename = "images\\"+timestamp+".png";
                Imgcodecs.imwrite(filename, frame);

                dbInserterForScanner.insertUnNamedArticle(bagName, filename, timestamp+".png");
                takePicture = false;
            }

            try { Thread.sleep(30); } catch (Exception ignored) {}
        }
    }
}