package com.vincenzoracca.flociawslocal;

import java.nio.file.Path;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.BindMode;
import org.testcontainers.utility.DockerImageName;

import io.floci.testcontainers.FlociContainer;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    static final FlociContainer FLOCI_CONTAINER = new FlociContainer(DockerImageName.parse("floci/floci:2.2.0-compat"))
            .withFileSystemBind(Path.of("config", "init-aws.sh").toAbsolutePath().toString(),
                    "/etc/localstack/init/ready.d/init-aws.sh", BindMode.READ_ONLY);

    @Bean
    @ServiceConnection
    FlociContainer flociContainer() {
        return FLOCI_CONTAINER;
    }

}
