package com.example.demo;

import java.io.IOException;
import java.net.ServerSocket;

public class FileListService extends Thread {
    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(ScreenServer.FILE_LIST_PORT)) {
            System.out.println("Serviço de lista de arquivos iniciado na porta " + ScreenServer.FILE_LIST_PORT);
            while (true) {
                new FileListSenderThread(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            System.err.println("Erro no serviço de lista de arquivos: " + e.getMessage());
        }
    }
}
