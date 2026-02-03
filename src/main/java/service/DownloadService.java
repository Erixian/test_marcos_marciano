package service;

import java.io.BufferedInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DownloadService {
    public void downloadFile(String fileUrl, String destinationDir) {
        try {
            Files.createDirectories(Paths.get(destinationDir));
            String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
            String targetPath = destinationDir + "/" + fileName;

            System.out.println("Baixando: " + fileName + "...");

            try (BufferedInputStream in = new BufferedInputStream(new URL(fileUrl).openStream());
                 FileOutputStream fileOutputStream = new FileOutputStream(targetPath)) {
                byte[] dataBuffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(dataBuffer, 0, 1024)) != -1) {
                    fileOutputStream.write(dataBuffer, 0, bytesRead);
                }
            }
            System.out.println("Download concluído: " + targetPath);
        } catch (IOException e) {
            System.err.println("Erro ao baixar arquivo " + fileUrl + ": " + e.getMessage());
        }
    }
}
