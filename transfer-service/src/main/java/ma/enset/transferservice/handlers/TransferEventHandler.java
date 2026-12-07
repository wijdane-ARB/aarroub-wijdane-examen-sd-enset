package ma.enset.transferservice.handlers;

import ma.enset.transferservice.entities.Transfer;
import ma.enset.transferservice.events.*;
import ma.enset.transferservice.repositories.TransferRepository;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("transfer-group")
public class TransferEventHandler {

    private final TransferRepository repository;

    public TransferEventHandler(
            TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {

        repository.save(new Transfer(
            event.id(),
            event.beneficiaryId(),
            event.sourceRib(),
            event.amount(),
            event.description(),
            event.date(),
            event.type(),
            event.status()
        ));
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {

        Transfer transfer = repository.findById(event.id())
            .orElseThrow(() ->
                new IllegalStateException("Transfer not found"));

        transfer.setStatus(event.status());

        repository.save(transfer);
    }
}