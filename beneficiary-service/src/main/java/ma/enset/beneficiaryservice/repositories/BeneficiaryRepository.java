package ma.enset.beneficiaryservice.repositories;

import ma.enset.beneficiaryservice.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository
        extends JpaRepository<Beneficiary, String> {
}