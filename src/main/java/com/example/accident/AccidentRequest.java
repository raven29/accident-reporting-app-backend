package com.example.accident;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AccidentRequest {

    private static final String UK_POSTCODE = "^[A-Za-z]{1,2}\\d[A-Za-z\\d]?\\s?\\d[A-Za-z]{2}$";
    private static final String OPTIONAL_UK_POSTCODE = "^$|" + UK_POSTCODE;

    @NotBlank private String name;
    @NotBlank private String address;
    @NotBlank @Pattern(regexp = UK_POSTCODE, message = "must be a valid UK postcode") private String postcode;
    @NotBlank private String occupation;

    @NotBlank private String fillerName;
    private String fillerAddress;
    @Pattern(regexp = OPTIONAL_UK_POSTCODE, message = "must be a valid UK postcode") private String fillerPostcode;
    private String fillerOccupation;

    @NotNull @PastOrPresent private LocalDate date;
    @NotNull private LocalTime time;
    @NotBlank private String location;
    @NotBlank @Size(min = 10, message = "must be at least 10 characters") private String description;
    private String injury;
    @NotBlank private String signature;
    @NotNull @PastOrPresent private LocalDate signDate;

    private Boolean consent = false;
    private String employeeSignature;
    @PastOrPresent private LocalDate employeeDate;

    private String employerSignature;
    @PastOrPresent private LocalDate employerDate;

    private String actionTaken = "";
    private String reportedBy = "";
}
