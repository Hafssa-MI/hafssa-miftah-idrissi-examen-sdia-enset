package ma.enset.transferservice.query.handlers;

import ma.enset.commonapi.events.transfer.TransferCreatedEvent;
import ma.enset.commonapi.events.transfer.TransferStateChangedEvent;
import ma.enset.commonapi.queries.transfer.GetAllTransfersQuery;
import ma.enset.commonapi.queries.transfer.GetTransferByIdQuery;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.entities.TransferListResponse;
import ma.enset.transferservice.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;

@Component
public class TransferEventHandler {

    private final TransferRepository transferRepository;

    public TransferEventHandler(TransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        transferRepository.save(new Transfer(
                event.getId(), event.getBeneficiaryId(), event.getSourceRib(),
                event.getAmount(), event.getDescription(), event.getDate(),
                event.getType(), event.getState()));
    }

    @EventHandler
    public void on(TransferStateChangedEvent event) {
        Transfer transfer = transferRepository.findById(event.getId()).orElseThrow();
        transfer.setState(event.getState());
        transferRepository.save(transfer);
    }

    @QueryHandler
    public TransferListResponse handle(GetAllTransfersQuery query) {
        return new TransferListResponse(transferRepository.findAllByOrderByDateDesc().stream()
                .filter(t -> query.getState() == null || t.getState() == query.getState())
                .filter(t -> query.getBeneficiaryId() == null
                        || query.getBeneficiaryId().isBlank()
                        || t.getBeneficiaryId().equals(query.getBeneficiaryId()))
                .toList());
    }

    @QueryHandler
    public Transfer handle(GetTransferByIdQuery query) {
        return transferRepository.findById(query.getId())
                .orElseThrow(() -> new NoSuchElementException("Virement introuvable : " + query.getId()));
    }
}