package ma.enset.transferservice.query.controllers;

import ma.enset.commonapi.enums.TransferState;
import ma.enset.commonapi.queries.transfer.GetAllTransfersQuery;
import ma.enset.commonapi.queries.transfer.GetTransferByIdQuery;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.entities.TransferListResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transfers/queries")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Transfer>> getAllTransfers(
            @RequestParam(required = false) TransferState state,
            @RequestParam(required = false) String beneficiaryId) {
        return queryGateway.query(new GetAllTransfersQuery(state, beneficiaryId),
                        ResponseTypes.instanceOf(TransferListResponse.class))
                .thenApply(TransferListResponse::getTransfers);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> getTransferById(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class));
    }
}