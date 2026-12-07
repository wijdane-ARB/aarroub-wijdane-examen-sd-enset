package ma.enset.transferservice.events;

import ma.enset.transferservice.enums.*;
import java.math.BigDecimal;
import java.time.Instant;

public record TransferCreatedEvent(
    String id,
    String beneficiaryId,
    String sourceRib,
    BigDecimal amount,
    String description,
    Instant date,
    TransferType type,
    TransferStatus status
) {}