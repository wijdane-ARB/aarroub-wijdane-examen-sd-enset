package ma.enset.transferservice.handlers;

import ma.enset.transferservice.entities.Transfer;
import ma.enset.transferservice.dto.TransferListResponse;
import ma.enset.transferservice.repositories.TransferRepository;
import ma.enset.transferservice.queries.*;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class TransferQueryHandler {

    private final TransferRepository repository;

    public TransferQueryHandler(
            TransferRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public TransferListResponse handle(
            GetAllTransfersQuery query) {

        return new TransferListResponse(
            repository.findAll()
        );
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {

        return repository.findById(query.id())
            .orElse(null);
    }
}