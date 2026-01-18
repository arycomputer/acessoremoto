package com.example.demo;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;

public class FileListRequesterThread extends Thread {
    private final java.util.function.Consumer<String[]> onFileListReceived;

    public FileListRequesterThread(java.util.function.Consumer<String[]> onFileListReceived) {
        this.onFileListReceived = onFileListReceived;
    }

    @Override
    public void run() {
        try (Socket socket = new Socket(ScreenClient.SERVER_ADDRESS, ScreenClient.FILE_LIST_PORT);
             ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {

            String[] fileList = (String[]) ois.readObject();
            onFileListReceived.accept(fileList);

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao solicitar lista de arquivos: " + e.getMessage());
            onFileListReceived.accept(new String[]{"Erro ao carregar arquivos"});
        }
    }
}
