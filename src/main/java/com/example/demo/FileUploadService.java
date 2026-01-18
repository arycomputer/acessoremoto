package com.example.demo;

import java.io.IOException;
import java.net.ServerSocket;

public class FileUploadService extends Thread {
    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(ScreenServer.FILE_UPLOAD_PORT)) {
            System.out.println("Serviço de upload de arquivos iniciado na porta " + ScreenServer.FILE_UPLOAD_PORT);
            while (true) {
                new FileUploadHandlerThread(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            System.err.println("Erro no serviço de upload de arquivos: " + e.getMessage());
        }
    }
}
