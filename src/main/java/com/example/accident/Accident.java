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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1. Person who had the accident
    private String name;
    private String address;
    private String postcode;
    private String occupation;

    // 2. Person filling in the record
    private String fillerName;
    private String fillerAddress;
    private String fillerPostcode;
    private String fillerOccupation;

    // 3. About the accident
    private LocalDate date;
    private LocalTime time;
    private String location;
    @Column(length = 4000)
    private String description;
    private String injury;
    private String signature;
    private LocalDate signDate;

    // 4. Employee only
    private Boolean consent = false;
    private String employeeSignature;
    private LocalDate employeeDate;

    // 5. Employer only
    private String employerSignature;
    private LocalDate employerDate;

    // Unused by form
    private String actionTaken = "";
    private String reportedBy = "";
}
