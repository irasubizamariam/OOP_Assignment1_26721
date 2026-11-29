package com.auca.individualtaxpayer;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Validatable;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Concrete taxpayer: a natural person (18 fields: 12 inherited + 6 own). */
public class IndividualTaxpayer extends RegisteredTaxpayer {
    private String nationalId;
    private String occupation;
    private String businessName;
    private LocalDate businessStartDate;
    private BigDecimal annualTurnover;
    private boolean resident;

    public IndividualTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber,
                              LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus,
                              String district, String sector, String taxOffice, String nationalId, String occupation,
                              String businessName, LocalDate businessStartDate, BigDecimal annualTurnover, boolean resident) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus,
              district, sector, taxOffice);
        this.nationalId = nationalId == null ? null : nationalId.trim();
        this.occupation = occupation == null ? null : occupation.trim();
        this.businessName = businessName == null ? null : businessName.trim();
        this.businessStartDate = businessStartDate;
        this.annualTurnover = annualTurnover;
        this.resident = resident;
    }

    public String getNationalId() { return nationalId; }
    public String getOccupation() { return occupation; }
    public String getBusinessName() { return businessName; }
    public LocalDate getBusinessStartDate() { return businessStartDate; }
    public boolean isResident() { return resident; }
    public void setOccupation(String o) { this.occupation = o == null ? null : o.trim(); }
    public void setBusinessName(String b) { this.businessName = b == null ? null : b.trim(); }
    public void setAnnualTurnover(BigDecimal t) { this.annualTurnover = t; }
    public void setResident(boolean r) { this.resident = r; }

    @Override public BigDecimal getAnnualTurnover() { return annualTurnover; }
    @Override public String getRoleDescription() { return "Individual taxpayer (" + (resident ? "resident" : "non-resident") + ")"; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        Validatable.digits("National ID", nationalId, 16);
        Validatable.text("Occupation", occupation, 2, 60);
        Validatable.text("Business name", businessName, 2, 120);
        if (businessStartDate == null) throw new ValidationException("Business start date is required.");
        if (!businessStartDate.isBefore(getRegistrationDate()))
            throw new ValidationException("Business start date must precede the registration date.");
        if (!businessStartDate.isAfter(getDateOfBirth()))
            throw new ValidationException("Business start date must be after the date of birth.");
        Validatable.moneyRange("Annual turnover", annualTurnover, false);
    }

    @Override
    public void printDetails() {
        System.out.println("=== INDIVIDUAL TAXPAYER ===");
        super.printDetails();
        System.out.println("  National ID    : " + nationalId);
        System.out.println("  Occupation     : " + occupation);
        System.out.println("  Business name  : " + businessName);
        System.out.println("  Business start : " + businessStartDate);
        System.out.println("  Annual turnover: " + annualTurnover);
        System.out.println("  Resident       : " + (resident ? "YES" : "NO"));
    }

    @Override public String getSummary() { return "[Individual] " + super.getSummary() + " | " + occupation; }
    @Override public String getDisplayName() { return "Mr/Ms " + super.getDisplayName(); }
}
