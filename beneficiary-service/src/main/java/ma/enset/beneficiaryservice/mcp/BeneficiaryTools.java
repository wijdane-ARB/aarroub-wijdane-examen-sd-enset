package ma.enset.beneficiaryservice.mcp;

import ma.enset.beneficiaryservice.entities.Beneficiary;
import ma.enset.beneficiaryservice.dto.BeneficiaryListResponse;
import ma.enset.beneficiaryservice.queries.*;

import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BeneficiaryTools {

    private final QueryGateway queryGateway;

    public BeneficiaryTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retrieve all bank beneficiaries")
    public List<Beneficiary> getBeneficiaries() {

        return queryGateway.query(
            new GetAllBeneficiariesQuery(),
            ResponseTypes.instanceOf(
                BeneficiaryListResponse.class)
        ).join().beneficiaries();
    }

    @Tool(description = "Retrieve a beneficiary by ID")
    public Beneficiary getBeneficiaryById(String id) {

        return queryGateway.query(
            new GetBeneficiaryByIdQuery(id),
            ResponseTypes.instanceOf(Beneficiary.class)
        ).join();
    }
}