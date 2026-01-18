package com.example.demo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.Socket;

public class ScreenClient {

    static final String SERVER_ADDRESS = "localhost";
    public static final int CONTROL_PORT = 12345;
    public static final int FILE_UPLOAD_PORT = 12346;
    public static final int FILE_LIST_PORT = 12347;
    public static final int FILE_DOWNLOAD_PORT = 12348;

    public static void main(String[] args) {
        String password = JOptionPane.showInputDialog(null, "Digite a senha de acesso:", "Autenticação", JOptionPane.PLAIN_MESSAGE);
        if (password == null) {
            return; // Usuário cancelou
        }

        try (Socket controlSocket = new Socket(SERVER_ADDRESS, CONTROL_PORT);
             ObjectOutputStream oos = new ObjectOutputStream(controlSocket.getOutputStream());
             ObjectInputStream ois = new ObjectInputStream(controlSocket.getInputStream())) {

            // Enviar senha e aguardar resposta
            oos.writeObject(password);
            Object response = ois.readObject();

            if (!"AUTH_SUCCESS".equals(response)) {
                JOptionPane.showMessageDialog(null, "Senha incorreta.", "Erro de Autenticação", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            System.out.println("Autenticação bem-sucedida.");

            // Inicia o monitor de clipboard em uma nova thread
            new ClipboardMonitorThread(oos).start();

            // Configuração da UI
            JFrame frame = new JFrame("Tela Remota");
            JLabel imageLabel = new JLabel();
            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton sendFileButton = new JButton("Enviar Arquivo");
            JButton downloadFileButton = new JButton("Baixar Arquivo");
            JButton changePasswordButton = new JButton("Alterar Senha");
            buttonPanel.add(sendFileButton);
            buttonPanel.add(downloadFileButton);
            buttonPanel.add(changePasswordButton);

            frame.setLayout(new BorderLayout());
            frame.add(imageLabel, BorderLayout.CENTER);
            frame.add(buttonPanel, BorderLayout.SOUTH);

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setVisible(true);

            addSendFileAction(frame, sendFileButton);
            addDownloadFileAction(frame, downloadFileButton);
            addChangePasswordAction(frame, changePasswordButton, oos);

            setupEventListeners(frame, imageLabel, oos);

            frame.setFocusable(true);
            frame.requestFocusInWindow();

            // Loop de recebimento de imagem
            while (true) {
                ImageIcon imageIcon = (ImageIcon) ois.readObject();
                imageLabel.setIcon(imageIcon);
                frame.repaint();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro de conexão ou o servidor foi encerrado: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static void addSendFileAction(JFrame frame, JButton sendFileButton) {
        sendFileButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                new FileSenderThread(selectedFile, (message) -> SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(frame, message);
                })).start();
            }
        });
    }

    private static void addDownloadFileAction(JFrame frame, JButton downloadButton) {
        downloadButton.addActionListener(e -> {
            new FileListRequesterThread((fileList) -> SwingUtilities.invokeLater(() -> {
                if (fileList.length == 0 || (fileList.length == 1 && fileList[0].startsWith("Erro"))) {
                     JOptionPane.showMessageDialog(frame, fileList.length > 0 ? fileList[0] : "Nenhum arquivo encontrado no servidor.", "Arquivos no Servidor", JOptionPane.INFORMATION_MESSAGE);
                     return;
                }

                String selectedFile = (String) JOptionPane.showInputDialog(
                        frame, 
                        "Selecione um arquivo para baixar:",
                        "Arquivos no Servidor", 
                        JOptionPane.PLAIN_MESSAGE, 
                        null, 
                        fileList, 
                        fileList[0]);

                if (selectedFile != null && !selectedFile.isEmpty()) {
                    new FileDownloaderThread(selectedFile, (message) -> SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(frame, message);
                    })).start();
                }
            })).start();
        });
    }
    
    private static void addChangePasswordAction(JFrame frame, JButton changePasswordButton, ObjectOutputStream oos) {
        changePasswordButton.addActionListener(e -> {
            String newPassword = JOptionPane.showInputDialog(frame, "Digite a nova senha:", "Alterar Senha", JOptionPane.PLAIN_MESSAGE);
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                sendCommand(oos, "CHANGE_PASSWORD," + newPassword);
                JOptionPane.showMessageDialog(frame, "A senha foi enviada para alteração no servidor.");
            }
        });
    }

    private static void setupEventListeners(JFrame frame, JLabel label, ObjectOutputStream out) {
        MouseAdapter mouseListener = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                sendCommand(out, "MOUSE_MOVE," + e.getX() + "," + e.getY());
            }
            @Override
            public void mousePressed(MouseEvent e) {
                sendCommand(out, "MOUSE_PRESS," + e.getButton());
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                sendCommand(out, "MOUSE_RELEASE," + e.getButton());
            }
        };
        label.addMouseMotionListener(mouseListener);
        label.addMouseListener(mouseListener);

        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                sendCommand(out, "KEY_PRESS," + e.getKeyCode());
            }
            @Override
            public void keyReleased(KeyEvent e) {
                sendCommand(out, "KEY_RELEASE," + e.getKeyCode());
            }
        });
    }

    private static void sendCommand(ObjectOutputStream out, String command) {
        try {
            out.writeObject(command);
            out.flush();
        } catch (IOException e) {
            System.err.println("Erro ao enviar comando: " + e.getMessage());
        }
    }
}
