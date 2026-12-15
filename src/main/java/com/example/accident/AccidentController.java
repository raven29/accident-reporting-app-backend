package com.example.accident;

import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accidents")
public class AccidentController {

    private final AccidentRepository repository;

    public AccidentController(AccidentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Accident> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Accident get(@PathVariable Long id) {
        return find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Accident create(@Valid @RequestBody AccidentRequest request) {
        Accident accident = new Accident();
        BeanUtils.copyProperties(request, accident);
        return repository.save(accident);
    }

    @PutMapping("/{id}")
    public Accident update(@PathVariable Long id, @Valid @RequestBody AccidentRequest request) {
        Accident accident = find(id);
        BeanUtils.copyProperties(request, accident);
        return repository.save(accident);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(find(id));
        return ResponseEntity.noContent().build();
    }

    private Accident find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Accident " + id + " not found"));
    }
}
