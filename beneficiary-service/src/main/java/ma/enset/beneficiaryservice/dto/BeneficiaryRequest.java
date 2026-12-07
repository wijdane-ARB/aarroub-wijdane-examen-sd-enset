package ma.enset.beneficiaryservice.dto;

import ma.enset.beneficiaryservice.enums.PersonType;

public record BeneficiaryRequest(
    String firstName,
    String lastName,
    String rib,
    PersonType type
) {}