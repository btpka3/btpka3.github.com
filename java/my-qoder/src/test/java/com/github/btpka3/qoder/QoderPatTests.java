package com.github.btpka3.qoder;

import com.qoder.sdk.SecretValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class QoderPatTests {

    @TempDir
    Path home;

    @Test
    void prefersDirectTokenEvenWhenConfiguredFileDoesNotExist() {
        assertThat(QoderPat.resolve("  fake-direct-pat\n", home.resolve("missing").toString(), home))
                .isEqualTo(SecretValue.of("fake-direct-pat"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " \t ")
    void readsDefaultFileWhenTokenFileIsNotConfigured(String tokenFile) throws IOException {
        Files.writeString(home.resolve(".my-qoder-token"), "  fake-default-pat\r\n");

        assertThat(QoderPat.resolve(" \t ", tokenFile, home))
                .isEqualTo(SecretValue.of("fake-default-pat"));
    }

    @Test
    void readsConfiguredAbsoluteFileAsUtf8() throws IOException {
        Files.writeString(home.resolve(".my-qoder-token"), "fake-default-pat");
        Path configured = Files.writeString(home.resolve("configured-pat"), "\nfake-pat-示例  ");

        assertThat(QoderPat.resolve(null, configured.toString(), home))
                .isEqualTo(SecretValue.of("fake-pat-示例"));
    }

    @Test
    void expandsTildeUsingSuppliedHome() throws IOException {
        Files.writeString(home.resolve("custom-pat"), "fake-home-pat\n");

        assertThat(QoderPat.resolve(null, "~/custom-pat", home))
                .isEqualTo(SecretValue.of("fake-home-pat"));
    }

    @Test
    void reportsHowToConfigureTokenWhenFileIsBlank() throws IOException {
        Files.writeString(home.resolve(".my-qoder-token"), " \t\r\n");

        assertThatIllegalStateException()
                .isThrownBy(() -> QoderPat.resolve(null, null, home))
                .withMessageContaining("Qoder PAT file is empty")
                .withMessageMatching("(?s).*\\bQODER_PERSONAL_ACCESS_TOKEN\\b.*")
                .withMessageContaining("QODER_PERSONAL_ACCESS_TOKEN_FILE");
    }

    @Test
    void reportsHowToConfigureTokenWhenFileIsMissing() {
        assertThatIllegalStateException()
                .isThrownBy(() -> QoderPat.resolve(null, home.resolve("missing").toString(), home))
                .withMessageContaining("Could not read Qoder PAT file")
                .withMessageMatching("(?s).*\\bQODER_PERSONAL_ACCESS_TOKEN\\b.*")
                .withMessageContaining("QODER_PERSONAL_ACCESS_TOKEN_FILE");
    }
}
