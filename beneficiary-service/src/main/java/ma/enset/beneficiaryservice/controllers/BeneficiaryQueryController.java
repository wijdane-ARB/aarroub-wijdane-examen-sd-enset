package ma.enset.beneficiaryservice.controllers;

import ma.enset.beneficiaryservice.entities.Beneficiary;
import ma.enset.beneficiaryservice.queries.*;
import ma.enset.beneficiaryservice.dto.BeneficiaryListResponse;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(
            QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public List<Beneficiary> findAll() {

        BeneficiaryListResponse response = queryGateway.query(
            new GetAllBeneficiariesQuery(),
            ResponseTypes.instanceOf(BeneficiaryListResponse.class)
        ).join();

        return response.beneficiaries();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Beneficiary> findById(
            @PathVariable String id) {

        Beneficiary beneficiary = queryGateway.query(
            new GetBeneficiaryByIdQuery(id),
            ResponseTypes.instanceOf(Beneficiary.class)
        ).join();

        return ResponseEntity.ofNullable(beneficiary);
    }
}