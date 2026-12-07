package ma.enset.transferservice.mcp;

import ma.enset.transferservice.entities.Transfer;
import ma.enset.transferservice.dto.TransferListResponse;
import ma.enset.transferservice.queries.*;
import ma.enset.transferservice.enums.TransferStatus;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;
import java.math.BigDecimal;

@Service
public class TransferTools {

    private final QueryGateway queryGateway;

    public TransferTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retrieve all bank transfers")
    public List<Transfer> getTransfers() {

        return queryGateway.query(
            new GetAllTransfersQuery(),
            ResponseTypes.instanceOf(
                TransferListResponse.class)
        ).join().transfers();
    }

    @Tool(description = "Retrieve a bank transfer by ID")
    public Transfer getTransferById(String id) {

        return queryGateway.query(
            new GetTransferByIdQuery(id),
            ResponseTypes.instanceOf(Transfer.class)
        ).join();
    }

    @Tool(description = "Calculate total executed transfers in DH")
    public BigDecimal getTotalExecutedTransfers() {

        return getTransfers().stream()
            .filter(t -> t.getStatus() == TransferStatus.EXECUTED)
            .map(Transfer::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}