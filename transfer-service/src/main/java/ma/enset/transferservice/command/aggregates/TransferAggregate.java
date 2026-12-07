package ma.enset.transferservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.transfer.ChangeTransferStateCommand;
import ma.enset.commonapi.commands.transfer.CreateTransferCommand;
import ma.enset.commonapi.enums.TransferState;
import ma.enset.commonapi.events.transfer.TransferCreatedEvent;
import ma.enset.commonapi.events.transfer.TransferStateChangedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Aggregate
@NoArgsConstructor
public class TransferAggregate {

    private static final BigDecimal MIN_AMOUNT = new BigDecimal("100");

    // Transitions autorisées : seul PENDING peut évoluer, les autres états sont finaux
    private static final Map<TransferState, Set<TransferState>> ALLOWED_TRANSITIONS = Map.of(
            TransferState.PENDING, EnumSet.of(TransferState.EXECUTED,
                    TransferState.REJECTED, TransferState.CANCELED),
            TransferState.EXECUTED, EnumSet.noneOf(TransferState.class),
            TransferState.REJECTED, EnumSet.noneOf(TransferState.class),
            TransferState.CANCELED, EnumSet.noneOf(TransferState.class));

    @AggregateIdentifier
    private String id;
    private TransferState state;

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getBeneficiaryId() == null || command.getBeneficiaryId().isBlank()) {
            throw new IllegalArgumentException("Le bénéficiaire est obligatoire");
        }
        if (command.getSourceRib() == null || !command.getSourceRib().matches("\\d{24}")) {
            throw new IllegalArgumentException("Le RIB du compte débité doit contenir 24 chiffres");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Le type de virement est obligatoire");
        }
        if (command.getAmount() == null || command.getAmount().compareTo(MIN_AMOUNT) <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH");
        }
        if (!hasSufficientBalance(command.getSourceRib(), command.getAmount())) {
            throw new IllegalStateException("Solde insuffisant sur le compte " + command.getSourceRib());
        }
        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.getId(), command.getBeneficiaryId(), command.getSourceRib(),
                command.getAmount(), command.getDescription(), command.getDate(),
                command.getType(), TransferState.PENDING));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.state = event.getState();
    }

    @CommandHandler
    public void handle(ChangeTransferStateCommand command) {
        if (command.getState() == null) {
            throw new IllegalArgumentException("Le nouvel état est obligatoire");
        }
        if (!ALLOWED_TRANSITIONS.get(this.state).contains(command.getState())) {
            throw new IllegalStateException(
                    "Transition interdite : " + this.state + " -> " + command.getState());
        }
        AggregateLifecycle.apply(new TransferStateChangedEvent(command.getId(), command.getState()));
    }

    @EventSourcingHandler
    public void on(TransferStateChangedEvent event) {
        this.state = event.getState();
    }

    // Simule un appel REST au service de comptes : le solde du compte débité est déduit du
    // dernier chiffre du RIB, (dernier chiffre + 1) x 10 000 DH, pour des tests reproductibles.
    private static boolean hasSufficientBalance(String rib, BigDecimal amount) {
        int lastDigit = Character.getNumericValue(rib.charAt(rib.length() - 1));
        BigDecimal balance = BigDecimal.valueOf((lastDigit + 1) * 10_000L);
        return balance.compareTo(amount) >= 0;
    }
}