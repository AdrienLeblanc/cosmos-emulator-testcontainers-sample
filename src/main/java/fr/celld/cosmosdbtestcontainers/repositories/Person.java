package fr.celld.cosmosdbtestcontainers.repositories;

import com.azure.spring.data.cosmos.core.mapping.Container;
import lombok.Builder;
import org.springframework.data.annotation.Id;

@Builder
@Container(containerName = "persons")
public record Person(
        @Id
        String id,
        String name
) {
}

