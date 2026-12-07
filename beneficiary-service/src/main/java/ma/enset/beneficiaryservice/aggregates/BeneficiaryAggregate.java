package ma.enset.beneficiaryservice.aggregates;

import ma.enset.beneficiaryservice.commands.*;
import ma.enset.beneficiaryservice.events.*;
import ma.enset.beneficiaryservice.enums.PersonType;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;

    private String firstName;
    private String lastName;
    private String rib;
    private PersonType type;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {

        if (!validateRib(command.rib())) {
            throw new IllegalArgumentException(
                "Invalid RIB: exactly 24 digits required"
            );
        }

        if (command.firstName() == null ||
            command.firstName().isBlank() ||
            command.lastName() == null ||
            command.lastName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (command.type() == null) {
            throw new IllegalArgumentException("Person type is required");
        }

        apply(new BeneficiaryCreatedEvent(
            command.id(),
            command.firstName(),
            command.lastName(),
            command.rib(),
            command.type()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.id();
        this.firstName = event.firstName();
        this.lastName = event.lastName();
        this.rib = event.rib();
        this.type = event.type();
    }

    private boolean validateRib(String rib) {
        return rib != null && rib.matches("[0-9]{24}");
    }
}