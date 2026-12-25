package com.github.btpka3.qoder;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class MyQoderApplicationTests {

    @Test
    void registersHelloRunnerWithoutCallingQoder() {
        new ApplicationContextRunner()
                .withUserConfiguration(MyQoderApplication.class)
                .run(context -> assertThat(context).hasSingleBean(CommandLineRunner.class));
    }
}
