package com.example.accident;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccidentRequest {

    public static final String ROLE_EMPLOYEE = "Employee of Apexon";
    public static final String ROLE_VISITOR = "Visitor";
    public static final String TREATMENT_OTHER = "Other (please specify)";

    private static final String UK_POSTCODE = "^[A-Za-z]{1,2}\\d[A-Za-z\\d]?\\s?\\d[A-Za-z]{2}$";

    // 1
    @NotBlank
    @Pattern(regexp = "Employee of Apexon|Visitor", message = "must be 'Employee of Apexon' or 'Visitor'")
    private String accidentPersonRole = ROLE_EMPLOYEE;
    @NotBlank private String firstName;
    @NotBlank private String surname;
    @NotBlank private String address;
    @NotBlank @Pattern(regexp = UK_POSTCODE, message = "must be a valid UK postcode") private String postcode;
    @NotBlank private String contactNumber;

    // 2
    @NotBlank private String fillerFirstName;
    @NotBlank private String fillerSurname;
    @NotBlank private String fillerAddress;
    @NotBlank @Pattern(regexp = UK_POSTCODE, message = "must be a valid UK postcode") private String fillerPostcode;
    @NotBlank private String fillerContactNumber;

    // 3
    @NotNull @PastOrPresent private LocalDate date;
    @NotNull private LocalTime time;
    @NotBlank private String location;
    private String visitPurpose;
    @NotBlank @Size(min = 10, message = "must be at least 10 characters") private String description;
    private String injury;
    @NotBlank
    @Pattern(regexp = "No treatment required|First aid provided at the workplace"
            + "|Medical advice sought \\(e\\.g\\. GP or NHS 111\\)|Attended hospital or A&E"
            + "|Emergency services contacted|Other \\(please specify\\)",
            message = "invalid treatment type")
    private String treatmentType;
    private String actionTaken;
    @NotBlank private String signature;
    @NotNull @PastOrPresent private LocalDate signDate;

    // 5
    @NotBlank private String personSignature;
    private LocalDate personDate;

    // 6
    private String employerSignature;
    private LocalDate employerDate;

    // Other
    private Boolean consent = false;
    private String reportedBy = "";

    @AssertTrue(message = "visitPurpose is required for visitors")
    public boolean isVisitPurposeValid() {
        return !ROLE_VISITOR.equals(accidentPersonRole) || hasText(visitPurpose);
    }

    @AssertTrue(message = "actionTaken is required when treatment type is 'Other (please specify)'")
    public boolean isActionTakenValid() {
        return !TREATMENT_OTHER.equals(treatmentType) || hasText(actionTaken);
    }

    /** Clears conditional fields that do not apply. */
    public void normalize() {
        if (!ROLE_VISITOR.equals(accidentPersonRole)) visitPurpose = null;
        if (!TREATMENT_OTHER.equals(treatmentType)) actionTaken = null;
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
