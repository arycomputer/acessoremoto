package com.example.demo;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;

public class FileSenderThread extends Thread {
    private final File file;
    private final java.util.function.Consumer<String> onComplete;

    public FileSenderThread(File file, java.util.function.Consumer<String> onComplete) {
        this.file = file;
        this.onComplete = onComplete;
    }

    @Override
    public void run() {
        try (Socket socket = new Socket(ScreenClient.SERVER_ADDRESS, ScreenClient.FILE_UPLOAD_PORT);
             DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
             FileInputStream fis = new FileInputStream(file)) {

            dos.writeUTF(file.getName());
            dos.writeLong(file.length());

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                dos.write(buffer, 0, bytesRead);
            }
            dos.flush();
            onComplete.accept("Arquivo '" + file.getName() + "' enviado com sucesso!");

        } catch (IOException e) {
            onComplete.accept("Erro no envio: " + e.getMessage());
        }
    }
}
