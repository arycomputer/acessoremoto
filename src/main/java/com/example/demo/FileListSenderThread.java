package com.example.demo;

import java.io.File;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class FileListSenderThread extends Thread {
    private final Socket socket;

    public FileListSenderThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
            File currentDir = new File(".");
            String[] fileList = currentDir.list();
            oos.writeObject(fileList);
            oos.flush();
        } catch (IOException e) {
            System.err.println("Erro ao enviar lista de arquivos: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) { /* Ignorar */ }
        }
    }
}
