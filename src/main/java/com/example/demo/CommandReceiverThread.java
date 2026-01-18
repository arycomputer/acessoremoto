package com.example.demo;

import java.awt.Robot;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.Base64;

public class CommandReceiverThread extends Thread {
    private final ObjectInputStream ois;
    private final Robot robot;

    public CommandReceiverThread(ObjectInputStream ois, Robot robot) {
        this.ois = ois;
        this.robot = robot;
    }

    @Override
    public void run() {
        try {
            while (true) {
                // Lê a string de comando
                Object obj = ois.readObject();
                if (!(obj instanceof String)) continue;

                String command = (String) obj;
                String[] parts = command.split(",");

                switch (parts[0]) {
                    case "MOUSE_MOVE":
                        robot.mouseMove(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                        break;
                    case "MOUSE_PRESS":
                        robot.mousePress(Integer.parseInt(parts[1]));
                        break;
                    case "MOUSE_RELEASE":
                        robot.mouseRelease(Integer.parseInt(parts[1]));
                        break;
                    case "KEY_PRESS":
                        robot.keyPress(Integer.parseInt(parts[1]));
                        break;
                    case "KEY_RELEASE":
                        robot.keyRelease(Integer.parseInt(parts[1]));
                        break;
                    case "CLIPBOARD_UPDATE":
                        if (parts.length > 1) {
                            String decodedText = new String(Base64.getDecoder().decode(parts[1]));
                            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                                    new java.awt.datatransfer.StringSelection(decodedText), null);
                        }
                        break;
                    case "CHANGE_PASSWORD":
                        if (parts.length > 1) {
                            PasswordManager.setPassword(parts[1]);
                        }
                        break;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Cliente de controle desconectado: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erro ao processar comando: " + e.getMessage());
        }
    }
}
