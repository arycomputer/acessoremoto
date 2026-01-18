package com.example.demo;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;

public class FileDownloadHandlerThread extends Thread {
    private final Socket socket;

    public FileDownloadHandlerThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        // O DataInputStream agora está no try-with-resources para ser fechado automaticamente
        try (DataInputStream dis = new DataInputStream(socket.getInputStream());
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {

            String fileName = dis.readUTF();
            File file = new File(fileName);

            if (file.exists() && file.isFile()) {
                dos.writeLong(file.length());

                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        dos.write(buffer, 0, bytesRead);
                    }
                }
                System.out.println("Arquivo " + fileName + " enviado para download.");
            } else {
                dos.writeLong(-1L); // Indica que o arquivo não foi encontrado
                System.err.println("Tentativa de baixar arquivo inexistente: " + fileName);
            }
            dos.flush();
        } catch (IOException e) {
            System.err.println("Erro ao manusear download de arquivo: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) { /* Ignorar */ }
        }
    }
}
