package ma.enset.transferservice.dto;

import ma.enset.transferservice.enums.TransferType;
import java.math.BigDecimal;

public record TransferRequest(
    String beneficiaryId,
    String sourceRib,
    BigDecimal amount,
    String description,
    TransferType type
) {}