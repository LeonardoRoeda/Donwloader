package org.example;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Unzipper {
  static void Unzip(String zipFile, String destDir) throws IOException {
    File folder = new File(destDir);
    if (!folder.exists()) {
      folder.mkdirs();
      System.out.println("Pasta criada!" + destDir);
    }

    try (FileInputStream fis = new FileInputStream(zipFile);
         BufferedInputStream bis = new BufferedInputStream(fis);
         ZipInputStream zis = new ZipInputStream(bis)) {
      ZipEntry entry;
      byte[] buffer = new byte[1024 * 512];
      long totalBytes = 0;
      long starTime = System.currentTimeMillis();
      long lastCheck = starTime;
      long bytesInLasSecond = 0;

      System.out.println("\n Iniciando a extração do zip...");

      while ((entry = zis.getNextEntry()) != null) {
        File newArchive = new File(destDir, entry.getName());
        if (entry.isDirectory()) {
          newArchive.mkdirs();
          continue;
        }

        File pai = newArchive.getParentFile();
        if (pai != null && !pai.exists()) {
          pai.mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(newArchive);
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
          int bytesRead;
          while ((bytesRead = zis.read(buffer)) > 0) {
            bos.write(buffer, 0, bytesRead);
            totalBytes += bytesRead;
            bytesInLasSecond += bytesRead;

            long currentTime = System.currentTimeMillis();
            if (currentTime - lastCheck >= 1000) {
              double speedByteMB = (double) bytesInLasSecond / 1024 / 1024;
              double totalBytesMB = (double) totalBytes / 1024 / 1024;
              System.out.printf("\r Speed: %.2f MB/s |  Total: %.2f MB", speedByteMB, totalBytesMB);
              lastCheck = currentTime;
              bytesInLasSecond = 0;
            }
          }
          bos.flush();
        }
      }
      System.out.println("\n Extração concluida com sucesso!");
    }
  }
}
