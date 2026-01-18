package com.example.demo;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.Base64;

public class ClipboardMonitorThread extends Thread {
    private final ObjectOutputStream oos;
    private String lastClipboardContent = "";

    public ClipboardMonitorThread(ObjectOutputStream oos) {
        this.oos = oos;
    }

    @Override
    public void run() {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        while (true) {
            try {
                Transferable contents = clipboard.getContents(null);
                if (contents != null && contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                    String currentContent = (String) contents.getTransferData(DataFlavor.stringFlavor);
                    if (!currentContent.equals(lastClipboardContent)) {
                        lastClipboardContent = currentContent;
                        // Codifica em Base64 para evitar problemas com caracteres especiais
                        String encodedContent = Base64.getEncoder().encodeToString(currentContent.getBytes());
                        sendCommand("CLIPBOARD_UPDATE," + encodedContent);
                    }
                }
                Thread.sleep(1000); // Verifica a cada segundo
            } catch (Exception e) {
                // Ignorar erros de acesso ao clipboard
            }
        }
    }

    private void sendCommand(String command) {
        try {
            oos.writeObject(command);
            oos.flush();
        } catch (IOException e) {
            System.err.println("Erro ao enviar atualização do clipboard: " + e.getMessage());
        }
    }
}
