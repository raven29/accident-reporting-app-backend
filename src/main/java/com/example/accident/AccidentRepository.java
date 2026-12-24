package com.example.accident;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AccidentRepository extends JpaRepository<Accident, String> {

    @Query(value = "SELECT nextval('accident_record_seq')", nativeQuery = true)
    Long nextRecordNumber();
}
