package fr.celld.cosmosdbtestcontainers.services;

import fr.celld.cosmosdbtestcontainers.repositories.Person;
import fr.celld.cosmosdbtestcontainers.repositories.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;

    public void createPerson(String id, String name) {
        final var person = Person.builder()
                .id(id)
                .name(name)
                .build();
        personRepository.save(person);
    }
}
