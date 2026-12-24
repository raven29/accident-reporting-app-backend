package com.example.accident;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "accidents")
@Getter
@Setter
public class Accident {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "record_number", unique = true, nullable = false, updatable = false)
    private Long recordNumber;

    // 1. Person who had the accident
    private String accidentPersonRole;
    private String firstName;
    private String surname;
    private String address;
    private String postcode;
    private String contactNumber;

    // 2. Person logging the accident
    private String fillerFirstName;
    private String fillerSurname;
    private String fillerAddress;
    private String fillerPostcode;
    private String fillerContactNumber;

    // 3. About the accident
    private LocalDate date;
    private LocalTime time;
    private String location;
    private String visitPurpose;
    @Column(length = 4000)
    private String description;
    private String injury;
    private String treatmentType;
    private String actionTaken;
    private String signature;
    private LocalDate signDate;

    // 5. Person/Employee involved
    private String personSignature;
    private LocalDate personDate;

    // 6. Employer
    private String employerSignature;
    private LocalDate employerDate;

    // Other
    private Boolean consent = false;
    private String reportedBy = "";
}
