package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.View;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AudioFetchService {

    private final View error;
    @Value("${tts.python-command:python}")
    private String pythonCommand;

    @Value("${tts.script-path:src/main/resources/scripts/tts.py}")
    private String scriptPath;

    public byte[] fetchAudioBytes(String word) throws Exception {

        // Tạo file tạm lưu audio
        Path tempFile = Files.createTempFile("tts_" + word + "_", ".mp3");

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(
                    pythonCommand,
                    scriptPath,
                    word,
                    tempFile.toString()
            );

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

//            String output = new String(
//                    process.getInputStream().readAllBytes()
//            );

            boolean finished = process.waitFor(30, TimeUnit.SECONDS);

            if(!finished) {
                process.destroyForcibly();
                throw new RuntimeException(
                        "TTS timeout for word: " + word
                );
            }

            if(process.exitValue() != 0) {
                throw new RuntimeException(
                        "TTS failed for word: '" + word + "': " + error
                );
            }

            return Files.readAllBytes(tempFile);
        } finally {

            Files.deleteIfExists(tempFile);
        }
    }
}
