package ma.enset.transferservice.dto;

import ma.enset.transferservice.enums.TransferStatus;

public record UpdateStatusRequest(
    TransferStatus status
) {}