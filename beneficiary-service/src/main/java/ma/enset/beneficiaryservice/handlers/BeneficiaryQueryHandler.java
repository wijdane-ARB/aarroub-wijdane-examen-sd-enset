package ma.enset.beneficiaryservice.handlers;

import ma.enset.beneficiaryservice.entities.Beneficiary;
import ma.enset.beneficiaryservice.repositories.BeneficiaryRepository;
import ma.enset.beneficiaryservice.queries.*;
import ma.enset.beneficiaryservice.dto.BeneficiaryListResponse;

import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(
            BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public BeneficiaryListResponse handle(
            GetAllBeneficiariesQuery query) {

        return new BeneficiaryListResponse(
            repository.findAll()
        );
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id()).orElse(null);
    }
}