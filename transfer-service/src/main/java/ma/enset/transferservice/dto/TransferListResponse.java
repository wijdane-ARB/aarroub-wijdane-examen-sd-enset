package ma.enset.transferservice.dto;

import ma.enset.transferservice.entities.Transfer;
import java.util.List;

public record TransferListResponse(
    List<Transfer> transfers
) {}