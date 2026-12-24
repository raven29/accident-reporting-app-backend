package com.example.accident;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdditionalInformationRepository extends JpaRepository<AdditionalInformation, String> {

    List<AdditionalInformation> findByAccidentIdOrderBySeqAsc(String accidentId);
}
