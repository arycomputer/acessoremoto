package com.example.demo;

import java.awt.Robot;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ScreenServer {

    public static final int CONTROL_PORT = 12345;
    public static final int FILE_UPLOAD_PORT = 12346;
    public static final int FILE_LIST_PORT = 12347;
    public static final int FILE_DOWNLOAD_PORT = 12348;

    private static final String PASSWORD = System.getenv("REMOTE_ACCESS_PASSWORD");

    public static void main(String[] args) throws Exception {
        if (PASSWORD == null || PASSWORD.trim().isEmpty()) {
            System.err.println("Erro: A variável de ambiente REMOTE_ACCESS_PASSWORD não está definida.");
            System.err.println("Por favor, configure a variável de ambiente com uma senha segura antes de iniciar o servidor.");
            System.exit(1); // Encerra a aplicação
        }

        new FileUploadService().start();
        new FileListService().start();
        new FileDownloadService().start();
        
        System.out.println("Serviços de arquivo iniciados.");

        System.out.println("Iniciando o servidor de acesso remoto na porta " + CONTROL_PORT);
        try (ServerSocket controlServerSocket = new ServerSocket(CONTROL_PORT)) {
            while (true) {
                Socket clientSocket = null;
                try {
                    clientSocket = controlServerSocket.accept();
                    System.out.println("Tentativa de conexão de: " + clientSocket.getInetAddress().getHostAddress());

                    ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream());
                    ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());

                    // Autenticação
                    Object passwordAttempt = ois.readObject();
                    if (PASSWORD.equals(passwordAttempt)) {
                        oos.writeObject("AUTH_SUCCESS");
                        System.out.println("Autenticação bem-sucedida para: " + clientSocket.getInetAddress().getHostAddress());

                        Robot robot = new Robot();
                        new ScreenCaptureThread(oos, robot).start();
                        new CommandReceiverThread(ois, robot).start();
                    } else {
                        oos.writeObject("AUTH_FAIL");
                        System.out.println("Falha na autenticação para: " + clientSocket.getInetAddress().getHostAddress());
                        clientSocket.close();
                    }
                } catch (Exception e) {
                    System.err.println("Erro durante a conexão do cliente ou autenticação: " + e.getMessage());
                    if (clientSocket != null && !clientSocket.isClosed()) {
                        clientSocket.close();
                    }
                }
            }
        }
    }
}
