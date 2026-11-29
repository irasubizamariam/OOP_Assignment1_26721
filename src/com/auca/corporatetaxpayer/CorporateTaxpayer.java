package com.auca.corporatetaxpayer;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Validatable;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Concrete taxpayer: a company (18 fields). First/last name = contact person. */
public class CorporateTaxpayer extends RegisteredTaxpayer {
    private String companyRegistrationNo;
    private String legalName;
    private LocalDate incorporationDate;
    private String businessSector;
    private String authorizedRepresentative;
    private BigDecimal annualTurnover;

    public CorporateTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber,
                             LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus,
                             String district, String sector, String taxOffice, String companyRegistrationNo,
                             String legalName, LocalDate incorporationDate, String businessSector,
                             String authorizedRepresentative, BigDecimal annualTurnover) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus,
              district, sector, taxOffice);
        this.companyRegistrationNo = companyRegistrationNo == null ? null : companyRegistrationNo.trim();
        this.legalName = legalName == null ? null : legalName.trim();
        this.incorporationDate = incorporationDate;
        this.businessSector = businessSector == null ? null : businessSector.trim();
        this.authorizedRepresentative = authorizedRepresentative == null ? null : authorizedRepresentative.trim();
        this.annualTurnover = annualTurnover;
    }

    public String getCompanyRegistrationNo() { return companyRegistrationNo; }
    public String getLegalName() { return legalName; }
    public LocalDate getIncorporationDate() { return incorporationDate; }
    public String getBusinessSector() { return businessSector; }
    public String getAuthorizedRepresentative() { return authorizedRepresentative; }
    public void setBusinessSector(String s) { this.businessSector = s == null ? null : s.trim(); }
    public void setAuthorizedRepresentative(String r) { this.authorizedRepresentative = r == null ? null : r.trim(); }
    public void setAnnualTurnover(BigDecimal t) { this.annualTurnover = t; }

    @Override public BigDecimal getAnnualTurnover() { return annualTurnover; }
    @Override public String getRoleDescription() { return "Corporate taxpayer in sector " + businessSector; }
    @Override public String getDisplayName() { return legalName + " (TIN " + getTin() + ")"; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        Validatable.code("Company registration number", companyRegistrationNo, 5, 30);
        Validatable.text("Legal name", legalName, 3, 120);
        if (incorporationDate == null) throw new ValidationException("Incorporation date is required.");
        if (!incorporationDate.isBefore(getRegistrationDate()))
            throw new ValidationException("Incorporation date must precede the registration date.");
        Validatable.text("Business sector", businessSector, 2, 60);
        Validatable.text("Authorized representative", authorizedRepresentative, 2, 120);
        Validatable.moneyRange("Annual turnover", annualTurnover, false);
    }

    @Override
    public void printDetails() {
        System.out.println("=== CORPORATE TAXPAYER ===");
        super.printDetails();
        System.out.println("  Company reg no : " + companyRegistrationNo);
        System.out.println("  Legal name     : " + legalName);
        System.out.println("  Incorporated   : " + incorporationDate);
        System.out.println("  Sector         : " + businessSector);
        System.out.println("  Representative : " + authorizedRepresentative);
        System.out.println("  Annual turnover: " + annualTurnover);
    }

    @Override public String getSummary() { return "[Corporate] " + legalName + " | " + super.getSummary(); }
}
