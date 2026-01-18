package com.example.demo;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;

public class FileDownloaderThread extends Thread {
    private final String fileName;
    private final java.util.function.Consumer<String> onComplete;

    public FileDownloaderThread(String fileName, java.util.function.Consumer<String> onComplete) {
        this.fileName = fileName;
        this.onComplete = onComplete;
    }

    @Override
    public void run() {
        try (Socket socket = new Socket(ScreenClient.SERVER_ADDRESS, ScreenClient.FILE_DOWNLOAD_PORT);
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
             DataInputStream dis = new DataInputStream(socket.getInputStream())) {

            dos.writeUTF(fileName);
            dos.flush();

            long fileSize = dis.readLong();
            if (fileSize == -1) {
                onComplete.accept("Erro: Arquivo não encontrado no servidor.");
                return;
            }

            try (FileOutputStream fos = new FileOutputStream(fileName)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while (fileSize > 0 && (bytesRead = dis.read(buffer, 0, (int) Math.min(buffer.length, fileSize))) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    fileSize -= bytesRead;
                }
            }
            onComplete.accept("Download do arquivo '" + fileName + "' concluído!");

        } catch (IOException e) {
            onComplete.accept("Erro no download: " + e.getMessage());
        }
    }
}
