package org.example;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ZipExtractor {
  private static final String BASE_URL = "https://github.com/CodesdaLu/Programming-Books/archive/refs/heads/main.zip";
  private static final String DOWNLOAD_DIR = "downloads/";
  private static final String fullPath = DOWNLOAD_DIR + File.separator + "books.zip";

  public static void main(String[] args) throws IOException {
    CriarDiretorio(DOWNLOAD_DIR);
    downloadWithRedirects(BASE_URL, fullPath);
    Unzipper.Unzip(fullPath, DOWNLOAD_DIR);
  }


  private static void CriarDiretorio(String dir) throws IOException {
    Files.createDirectories(Paths.get(dir));
  }

  private static void downloadWithRedirects(String fileUrl, String savePath) throws IOException {
    URL url = new URL(fileUrl);
    HttpURLConnection con = (HttpURLConnection) url.openConnection();
    con.setRequestProperty("User-Agent", "Mozilla/5.0");
    int respondeCode = con.getResponseCode();

    if (respondeCode == HttpURLConnection.HTTP_MOVED_PERM || respondeCode == HttpURLConnection.HTTP_MOVED_TEMP || respondeCode == 307 || respondeCode == 308) {
      String newUrl = con.getHeaderField("Location");
      downloadWithRedirects(newUrl, savePath);
      return;
    }

    if (respondeCode == HttpURLConnection.HTTP_OK) {
      System.out.print(String.format(" \r iniciando o download..."));
      try (ReadableByteChannel rc = Channels.newChannel(con.getInputStream());
           FileOutputStream fos = new FileOutputStream(savePath);
           FileChannel fc = fos.getChannel()) {
        ByteBuffer buffer = ByteBuffer.allocate(1024 * 64);

        long downloaded = 0;
        long bytesPerSecond = 0;
        long startTime = System.currentTimeMillis();
        long lastTime = System.currentTimeMillis();

        int bytesRead = 0;
        while ((bytesRead = rc.read(buffer)) != -1) {
          buffer.flip();
          fc.write(buffer);
          buffer.clear();
          downloaded += bytesRead;
          bytesPerSecond += bytesRead;

          long timeNow = System.currentTimeMillis();
          long currentTime = timeNow - lastTime;

          if (currentTime >= 1000) {
            double speedMB = (double) bytesPerSecond / 1024 / 1024;
            double totalMB = (double) downloaded / 1024 / 1024;
            long totalSeconds = (timeNow - startTime) / 1000;
            double avgSpeedMB = 0.0;
            long seconds = (timeNow - startTime) / 1000;
            if (totalSeconds > 0) {
              double totalDownloaded = (double) downloaded / 1024 / 1024;
              avgSpeedMB = totalDownloaded / totalSeconds;
            }
            System.out.printf("\r Download: %.2f MB | Speed: %.2f MB/s | Time: %ds | Avg: %.2f MB/s", totalMB, speedMB, seconds, avgSpeedMB);
            bytesPerSecond = 0;
            lastTime = timeNow;
          }
        }
      }
    }
  }
}