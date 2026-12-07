package ma.enset.transferservice.controllers;

import ma.enset.transferservice.entities.Transfer;
import ma.enset.transferservice.dto.TransferListResponse;
import ma.enset.transferservice.queries.*;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(
            QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<Transfer> findAll() {

        TransferListResponse response = queryGateway.query(
            new GetAllTransfersQuery(),
            ResponseTypes.instanceOf(TransferListResponse.class)
        ).join();

        return response.transfers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transfer> findById(
            @PathVariable String id) {

        Transfer transfer = queryGateway.query(
            new GetTransferByIdQuery(id),
            ResponseTypes.instanceOf(Transfer.class)
        ).join();

        return ResponseEntity.ofNullable(transfer);
    }
}