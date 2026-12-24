package com.example.accident;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccidentPhotoRepository extends JpaRepository<AccidentPhoto, String> {

    List<AccidentPhoto> findByAccidentIdAndEntryIdIsNull(String accidentId);

    List<AccidentPhoto> findByAccidentIdAndEntryId(String accidentId, String entryId);

    List<AccidentPhoto> findByAccidentId(String accidentId);

    long countByAccidentIdAndEntryIdIsNull(String accidentId);

    Optional<AccidentPhoto> findByIdAndAccidentId(String id, String accidentId);
}
