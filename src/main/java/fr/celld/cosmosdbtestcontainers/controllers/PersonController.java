package fr.celld.cosmosdbtestcontainers.controllers;

import fr.celld.cosmosdbtestcontainers.repositories.Person;
import fr.celld.cosmosdbtestcontainers.services.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;

    @PostMapping("/v1/persons")
    public ResponseEntity<?> create(@RequestBody Person person) {
        personService.createPerson(person.id(), person.name());
        return ResponseEntity.ok().build();
    }
}
