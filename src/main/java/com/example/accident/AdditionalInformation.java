package com.example.accident;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "accident_additional_information")
@Getter
@Setter
public class AdditionalInformation {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "accident_id", length = 36, nullable = false)
    private String accidentId;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(insertable = false, updatable = false)
    private Long seq;

    @Column(length = 4000)
    private String information;
    private String signature;
    private LocalDate date;
}
