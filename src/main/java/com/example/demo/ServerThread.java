package com.example.demo;

import java.awt.Robot;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class ServerThread extends Thread {

    private volatile boolean running = true;
    private ServerSocket controlServerSocket;

    @Override
    public void run() {
        try {
            // A senha agora é gerenciada pelo PasswordManager.
            // A chamada a getPassword() inicializa a senha a partir do arquivo ou variável de ambiente.
            PasswordManager.getPassword();

            new FileUploadService().start();
            new FileListService().start();
            new FileDownloadService().start();
            
            System.out.println("Serviços de arquivo iniciados.");

            System.out.println("Iniciando o servidor de acesso remoto na porta " + ScreenServer.CONTROL_PORT);
            controlServerSocket = new ServerSocket(ScreenServer.CONTROL_PORT);

            while (running) {
                Socket clientSocket = null;
                try {
                    clientSocket = controlServerSocket.accept();
                    if (!running) {
                        clientSocket.close();
                        break;
                    }
                    System.out.println("Tentativa de conexão de: " + clientSocket.getInetAddress().getHostAddress());

                    ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream());
                    ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());

                    // Autenticação
                    Object passwordAttempt = ois.readObject();
                    if (PasswordManager.getPassword().equals(passwordAttempt)) {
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
                    if(running) {
                        System.err.println("Erro durante a conexão do cliente ou autenticação: " + e.getMessage());
                    }
                    if (clientSocket != null && !clientSocket.isClosed()) {
                        clientSocket.close();
                    }
                }
            }
        } catch (Exception e) {
            if(running) {
                System.err.println("Erro ao iniciar o servidor: " + e.getMessage());
            }
        } finally {
            shutdown();
        }
    }

    public void shutdown() {
        running = false;
        try {
            if (controlServerSocket != null && !controlServerSocket.isClosed()) {
                controlServerSocket.close();
            }
        } catch (Exception e) {
            System.err.println("Erro ao parar o servidor: " + e.getMessage());
        }
    }
}
