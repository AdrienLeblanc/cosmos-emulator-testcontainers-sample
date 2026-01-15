package fr.celld.cosmosdbtestcontainers;

import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.model.ExposedPort;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Ports;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.CosmosDBEmulatorContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.io.FileOutputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.function.Consumer;

@Testcontainers
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("cosmos-it")
public abstract class AbstractCosmosTests {

    @TempDir
    static Path tempFolder;
    private static final String IMAGE_NAME = "mcr.microsoft.com/cosmosdb/linux/azure-cosmos-emulator:latest";

    @Container
    private static final CosmosDBEmulatorContainer emulator;

    static {
        Consumer<CreateContainerCmd> cmd =
                e -> e.withHostConfig(new HostConfig()
                        .withPortBindings(
                                new PortBinding(Ports.Binding.bindPort(8081), new ExposedPort(8081)),
                                new PortBinding(Ports.Binding.bindPort(10251), new ExposedPort(10251)),
                                new PortBinding(Ports.Binding.bindPort(10252), new ExposedPort(10252)),
                                new PortBinding(Ports.Binding.bindPort(10253), new ExposedPort(10253)),
                                new PortBinding(Ports.Binding.bindPort(10254), new ExposedPort(10254))
                        )
                );
        try {
            emulator = new CosmosDBEmulatorContainer(DockerImageName.parse(IMAGE_NAME))
                    .withCreateContainerCmdModifier(cmd)
                    .withExposedPorts(8081, 10251, 10252, 10253, 10254)
                    .withEnv("AZURE_COSMOS_EMULATOR_IP_ADDRESS_OVERRIDE", InetAddress.getLocalHost().getHostAddress())
                    .withEnv("AZURE_COSMOS_EMULATOR_PARTITION_COUNT", "1")
                    .withEnv("AZURE_COSMOS_EMULATOR_ENABLE_DATA_PERSISTENCE", "true")
                    .waitingFor(Wait.forHttps("/_explorer/emulator.pem").forStatusCode(200).allowInsecure())
                    .withStartupTimeout(Duration.ofMinutes(3));
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    @BeforeAll
    static void setUpTrustStore() throws Exception {
        final var keyStoreFile = tempFolder.resolve("azure-cosmos-emulator.keystore");
        final var keyStore = emulator.buildNewKeyStore();
        try (final var out = new FileOutputStream(keyStoreFile.toFile())) {
            keyStore.store(out, emulator.getEmulatorKey().toCharArray());
        }
        System.setProperty("javax.net.ssl.trustStore", keyStoreFile.toString());
        System.setProperty("javax.net.ssl.trustStorePassword", emulator.getEmulatorKey());
        System.setProperty("javax.net.ssl.trustStoreType", "PKCS12");
    }

    @DynamicPropertySource
    static void cosmosProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.azure.cosmos.endpoint", emulator::getEmulatorEndpoint);
        registry.add("spring.cloud.azure.cosmos.key", emulator::getEmulatorKey);
        registry.add("spring.cloud.azure.cosmos.database", () -> "testdb");
    }
}
