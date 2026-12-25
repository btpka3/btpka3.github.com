package com.github.btpka3.qoder;

import com.qoder.sdk.SecretValue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class QoderPat {
    private static final String TOKEN_ENV = "QODER_PERSONAL_ACCESS_TOKEN";
    private static final String TOKEN_FILE_ENV = "QODER_PERSONAL_ACCESS_TOKEN_FILE";
    private static final String DEFAULT_TOKEN_FILE = ".my-qoder-token";
    private static final String CONFIG_HINT = ". Set " + TOKEN_ENV + " or configure " + TOKEN_FILE_ENV;

    private QoderPat() {
    }

    static SecretValue fromEnvironment() {
        return resolve(System.getenv(TOKEN_ENV), System.getenv(TOKEN_FILE_ENV),
                Path.of(System.getProperty("user.home")));
    }

    static SecretValue resolve(String token, String tokenFile, Path home) {
        if (token != null && !token.isBlank()) {
            return SecretValue.of(token.strip());
        }

        Path path;
        if (tokenFile == null || tokenFile.isBlank()) {
            path = home.resolve(DEFAULT_TOKEN_FILE);
        } else if (tokenFile.startsWith("~/")) {
            path = home.resolve(tokenFile.substring(2));
        } else {
            path = Path.of(tokenFile);
        }

        String fileToken;
        try {
            fileToken = Files.readString(path).strip();
        } catch (IOException ignored) {
            throw new IllegalStateException("Could not read Qoder PAT file" + CONFIG_HINT);
        }
        if (fileToken.isEmpty()) {
            throw new IllegalStateException("Qoder PAT file is empty" + CONFIG_HINT);
        }
        return SecretValue.of(fileToken);
    }
}
