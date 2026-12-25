package com.github.btpka3.qoder;

import com.qoder.sdk.DaemonOptions;
import com.qoder.sdk.MessageCursor;
import com.qoder.sdk.OneShotQueryRequest;
import com.qoder.sdk.QoderClient;
import com.qoder.sdk.QoderQuery;
import com.qoder.sdk.SessionOptions;
import com.qoder.sdk.auth.Auth;
import com.qoder.sdk.message.ResultMessage;
import com.qoder.sdk.message.ResultOutcome;
import com.qoder.sdk.model.ModelId;
import com.qoder.sdk.model.ModelSelection;
import com.qoder.sdk.permission.PermissionMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
public class MyQoderApplication {

    public static void main(String[] args) {
        SpringApplication.run(MyQoderApplication.class, args).close();
    }

    @Bean
    CommandLineRunner helloQoder(@Value("${qoder.model:}") String model) {
        return args -> {
            var options = SessionOptions.builder()
                    .maxTurns(1)
                    .tools(List.of())
                    .strictMcpConfig(true)
                    .settingSources(List.of())
                    .persistSession(false)
                    .permissionMode(PermissionMode.DONT_ASK);
            if (!model.isBlank()) {
                options.modelSelection(ModelSelection.staticModel(ModelId.of(model)));
            }
            var request = OneShotQueryRequest.builder()
                    .prompt("Reply with exactly: Hello, world! Do not use any tools.")
                    .options(options.build())
                    .build();

            var daemon = DaemonOptions.builder();
            String cliPath = System.getenv("QODERCLI_PATH");
            if (cliPath != null && !cliPath.isBlank()) {
                daemon.qoderCliPath(Path.of(cliPath));
            }

            try (QoderClient client = QoderClient.builder()
                    .auth(Auth.accessToken(QoderPat.fromEnvironment()))
                    .daemon(daemon.build())
                    .build();
                 QoderQuery query = client.query(request);
                 MessageCursor messages = query.messages().openCursor()) {
                ResultMessage result = null;
                while (messages.hasNext()) {
                    if (messages.next() instanceof ResultMessage terminal) {
                        result = terminal;
                    }
                }

                if (result == null) {
                    throw new IllegalStateException("Qoder returned no result message");
                }
                if (result.outcome() != ResultOutcome.SUCCESS) {
                    throw new IllegalStateException("Qoder query failed: " + result.wireSubtype()
                            + ". Check the Qoder CLI logs and set QODER_MODEL if the default model is unavailable.");
                }
                System.out.println(result.result().filter(text -> !text.isBlank())
                        .orElseThrow(() -> new IllegalStateException("Qoder returned no text")));
            }
        };
    }
}
