package com.auca.abstracts;

import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Validatable;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Abstract level 2: a party registered with the tax administration (has a TIN). */
public abstract class RegisteredTaxpayer extends TaxParty {
    private String tin;
    private LocalDate registrationDate;
    private String taxpayerStatus;
    private String district;
    private String sector;
    private String taxOffice;

    protected RegisteredTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber,
                                 LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus,
                                 String district, String sector, String taxOffice) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);   // constructor chaining
        this.tin = tin == null ? null : tin.trim();
        this.registrationDate = registrationDate;
        this.taxpayerStatus = taxpayerStatus == null ? null : taxpayerStatus.trim().toUpperCase();
        this.district = district == null ? null : district.trim();
        this.sector = sector == null ? null : sector.trim();
        this.taxOffice = taxOffice == null ? null : taxOffice.trim();
    }

    /** Domain extension: yearly turnover of the taxpayer (each concrete type stores it differently). */
    public abstract BigDecimal getAnnualTurnover();

    public String getTin() { return tin; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public String getTaxpayerStatus() { return taxpayerStatus; }
    public String getDistrict() { return district; }
    public String getSector() { return sector; }
    public String getTaxOffice() { return taxOffice; }
    public void setTaxpayerStatus(String s) { this.taxpayerStatus = s == null ? null : s.trim().toUpperCase(); }
    public void setDistrict(String d) { this.district = d == null ? null : d.trim(); }
    public void setSector(String s) { this.sector = s == null ? null : s.trim(); }
    public void setTaxOffice(String o) { this.taxOffice = o == null ? null : o.trim(); }

    @Override public boolean isActive() { return "ACTIVE".equals(taxpayerStatus); }
    @Override public String getDisplayName() { return super.getDisplayName() + " (TIN " + tin + ")"; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        Validatable.digits("TIN", tin, 9);
        Validatable.oneOf("Taxpayer status", taxpayerStatus, "ACTIVE", "INACTIVE", "SUSPENDED");
        Validatable.text("District", district, 2, 60);
        Validatable.text("Sector", sector, 2, 60);
        Validatable.text("Tax office", taxOffice, 2, 60);
        if (registrationDate == null) throw new ValidationException("Registration date is required.");
        if (registrationDate.isAfter(LocalDate.now())) throw new ValidationException("Registration date cannot be in the future.");
        if (!getDateOfBirth().isBefore(registrationDate))
            throw new ValidationException("Date of birth must precede the registration date.");
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("  TIN            : " + tin);
        System.out.println("  Registered on  : " + registrationDate);
        System.out.println("  Status         : " + taxpayerStatus);
        System.out.println("  District       : " + district);
        System.out.println("  Sector         : " + sector);
        System.out.println("  Tax office     : " + taxOffice);
    }

    @Override
    public String getSummary() { return "TIN " + tin + " | " + super.getSummary() + " | " + taxpayerStatus; }
}
