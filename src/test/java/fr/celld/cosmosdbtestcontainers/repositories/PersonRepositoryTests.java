package fr.celld.cosmosdbtestcontainers.repositories;

import fr.celld.cosmosdbtestcontainers.AbstractCosmosTests;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

class PersonRepositoryTests extends AbstractCosmosTests {

    @Autowired
    private PersonRepository personRepository;

    @Test
    void should_create_and_search_person() {
        // GIVEN
        final var person = new Person("1", "Adrien");
        personRepository.save(person);

        // WHEN
        final var result = personRepository.findById("1");

        // THEN
        assertThat(result).isPresent();
        assertThat(result).hasValueSatisfying(p -> assertThat(p.name()).isEqualTo("Adrien"));
    }

}
