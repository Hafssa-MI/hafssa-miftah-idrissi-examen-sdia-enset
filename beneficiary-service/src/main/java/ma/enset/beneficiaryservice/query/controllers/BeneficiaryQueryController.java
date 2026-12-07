package ma.enset.beneficiaryservice.query.controllers;

import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.entities.BeneficiaryListResponse;
import ma.enset.commonapi.queries.beneficiary.GetAllBeneficiariesQuery;
import ma.enset.commonapi.queries.beneficiary.GetBeneficiaryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries/queries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Beneficiary>> all(@RequestParam(required = false) String filter) {
        return queryGateway.query(new GetAllBeneficiariesQuery(filter),
                        ResponseTypes.instanceOf(BeneficiaryListResponse.class))
                .thenApply(BeneficiaryListResponse::getBeneficiaries);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class));
    }
}