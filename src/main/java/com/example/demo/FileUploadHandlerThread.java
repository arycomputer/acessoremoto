package com.example.demo;

import java.io.DataInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;

public class FileUploadHandlerThread extends Thread {
    private final Socket socket;

    public FileUploadHandlerThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (DataInputStream dis = new DataInputStream(socket.getInputStream())) {
            String fileName = dis.readUTF();
            long fileSize = dis.readLong();

            System.out.println("Recebendo arquivo: " + fileName);

            try (FileOutputStream fos = new FileOutputStream(fileName)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while (fileSize > 0 && (bytesRead = dis.read(buffer, 0, (int) Math.min(buffer.length, fileSize))) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    fileSize -= bytesRead;
                }
            }
            System.out.println("Arquivo " + fileName + " recebido com sucesso.");
        } catch (IOException e) {
            System.err.println("Erro ao receber arquivo: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) { /* Ignorar */ }
        }
    }
}
