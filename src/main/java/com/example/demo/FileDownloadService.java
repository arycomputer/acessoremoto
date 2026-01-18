package com.example.demo;

import java.io.IOException;
import java.net.ServerSocket;

public class FileDownloadService extends Thread {
    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(ScreenServer.FILE_DOWNLOAD_PORT)) {
            System.out.println("Serviço de download de arquivos iniciado na porta " + ScreenServer.FILE_DOWNLOAD_PORT);
            while (true) {
                new FileDownloadHandlerThread(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            System.err.println("Erro no serviço de download de arquivos: " + e.getMessage());
        }
    }
}
