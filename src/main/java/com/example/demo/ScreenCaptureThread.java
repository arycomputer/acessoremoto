package com.example.demo;

import javax.swing.ImageIcon;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class ScreenCaptureThread extends Thread {
    private final ObjectOutputStream oos;
    private final Robot robot;

    public ScreenCaptureThread(ObjectOutputStream oos, Robot robot) {
        this.oos = oos;
        this.robot = robot;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Rectangle screenRect = new Rectangle(java.awt.Toolkit.getDefaultToolkit().getScreenSize());
                BufferedImage screenFullImage = robot.createScreenCapture(screenRect);
                ImageIcon imageIcon = new ImageIcon(screenFullImage);

                oos.writeObject(imageIcon);
                oos.flush();
                // Reduz a frequência para não sobrecarregar
                Thread.sleep(100); 
            }
        } catch (IOException | InterruptedException e) {
            // O cliente provavelmente se desconectou
            System.err.println("Erro no ScreenCaptureThread: " + e.getMessage());
        } finally {
            try {
                oos.close();
            } catch (IOException e) {
                 /* Ignorar */
            }
        }
    }
}
