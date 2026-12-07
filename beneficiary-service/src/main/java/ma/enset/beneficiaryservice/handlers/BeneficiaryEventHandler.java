package ma.enset.beneficiaryservice.handlers;

import ma.enset.beneficiaryservice.events.*;
import ma.enset.beneficiaryservice.entities.Beneficiary;
import ma.enset.beneficiaryservice.repositories.BeneficiaryRepository;

import org.axonframework.eventhandling.EventHandler;
import org.axonframework.config.ProcessingGroup;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("beneficiary-group")
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryEventHandler(
            BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {

        repository.save(new Beneficiary(
            event.id(),
            event.firstName(),
            event.lastName(),
            event.rib(),
            event.type()
        ));
    }
}