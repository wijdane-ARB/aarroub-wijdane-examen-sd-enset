package ma.enset.beneficiaryservice.dto;

import ma.enset.beneficiaryservice.entities.Beneficiary;
import java.util.List;

public record BeneficiaryListResponse(
    List<Beneficiary> beneficiaries
) {}