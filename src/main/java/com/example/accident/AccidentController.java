package com.example.accident;

import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accidents")
public class AccidentController {

    private final AccidentRepository repository;
    private final AccidentPhotoRepository photoRepository;
    private final AdditionalInformationRepository infoRepository;

    public AccidentController(AccidentRepository repository,
                              AccidentPhotoRepository photoRepository,
                              AdditionalInformationRepository infoRepository) {
        this.repository = repository;
        this.photoRepository = photoRepository;
        this.infoRepository = infoRepository;
    }

    @GetMapping
    public List<Accident> list() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Accident get(@PathVariable String id) {
        return find(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Accident create(@Valid @RequestBody AccidentRequest request) {
        request.normalize();
        Accident accident = new Accident();
        BeanUtils.copyProperties(request, accident);
        accident.setId(UUID.randomUUID().toString());
        accident.setRecordNumber(repository.nextRecordNumber());
        return repository.save(accident);
    }

    @PutMapping("/{id}")
    @Transactional
    public Accident update(@PathVariable String id, @Valid @RequestBody AccidentRequest request) {
        request.normalize();
        Accident accident = find(id);
        BeanUtils.copyProperties(request, accident);
        return repository.save(accident);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable String id) {
        Accident accident = find(id);
        photoRepository.deleteAll(photoRepository.findByAccidentId(id));
        infoRepository.deleteAll(infoRepository.findByAccidentIdOrderBySeqAsc(id));
        repository.delete(accident);
        return ResponseEntity.noContent().build();
    }

    private Accident find(String id) {
        return repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Accident " + id + " not found"));
    }
}
