package com.example.demo;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class PasswordManager {

    private static final String PASSWORD_FILE = "password.conf";
    private static String currentPassword;

    public static String getPassword() {
        if (currentPassword == null) {
            loadPassword();
        }
        return currentPassword;
    }

    public static void setPassword(String newPassword) {
        currentPassword = newPassword;
        savePassword(newPassword);
    }

    private static void loadPassword() {
        String envPassword = System.getenv("REMOTE_ACCESS_PASSWORD");
        if (envPassword != null && !envPassword.trim().isEmpty()) {
            currentPassword = envPassword;
            savePassword(currentPassword);
            return;
        }

        try {
            File passwordFile = new File(PASSWORD_FILE);
            if (passwordFile.exists()) {
                currentPassword = new String(Files.readAllBytes(Paths.get(PASSWORD_FILE)));
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de senha: " + e.getMessage());
        }

        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            System.out.println("Nenhuma senha encontrada. Usando senha padrão 'password'.");
            currentPassword = "password";
            savePassword(currentPassword);
        }
    }

    private static void savePassword(String password) {
        try {
            Files.write(Paths.get(PASSWORD_FILE), password.getBytes());
            System.out.println("A senha foi atualizada e salva em " + PASSWORD_FILE);
        } catch (IOException e) {
            System.err.println("Erro ao salvar o arquivo de senha: " + e.getMessage());
        }
    }
}
