package ma.enset.beneficiaryservice.query.handlers;

import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.entities.BeneficiaryListResponse;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import ma.enset.commonapi.queries.beneficiary.GetAllBeneficiariesQuery;
import ma.enset.commonapi.queries.beneficiary.GetBeneficiaryByIdQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public BeneficiaryListResponse handle(GetAllBeneficiariesQuery query) {
        String filter = query.getFilter();
        if (filter == null || filter.isBlank()) {
            return new BeneficiaryListResponse(repository.findAll());
        }
        return new BeneficiaryListResponse(repository
                .findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(filter, filter));
    }

    @QueryHandler
    public Beneficiary handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.getId()).orElseThrow();
    }
}