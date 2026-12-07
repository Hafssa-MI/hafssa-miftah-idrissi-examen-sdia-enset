package ma.enset.beneficiaryservice.command.aggregates;

import ma.enset.commonapi.commands.beneficiary.CreateBeneficiaryCommand;
import ma.enset.commonapi.commands.beneficiary.UpdateBeneficiaryCommand;
import ma.enset.commonapi.enums.PersonType;
import ma.enset.commonapi.events.beneficiary.BeneficiaryCreatedEvent;
import ma.enset.commonapi.events.beneficiary.BeneficiaryUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validate(command.getLastName(), command.getFirstName(), command.getRib(), command.getType());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.getId(), command.getLastName(), command.getFirstName(),
                command.getRib(), command.getType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
    }

    @CommandHandler
    public String handle(UpdateBeneficiaryCommand command) {
        validate(command.getLastName(), command.getFirstName(), command.getRib(), command.getType());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                command.getId(), command.getLastName(), command.getFirstName(),
                command.getRib(), command.getType()));
        return command.getId();
    }

    // ---------- Règles métier ----------

    private static void validate(String lastName, String firstName, String rib, PersonType type) {
        if (isBlank(lastName) || isBlank(firstName)) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type de personne est obligatoire");
        }
        if (!callRibValidationService(rib)) {
            throw new IllegalArgumentException("RIB invalide : " + rib);
        }
    }

    // Simule la réponse d'un service REST externe de validation du RIB :
    // 24 chiffres, avec une clé de contrôle modulo 97.
    private static boolean callRibValidationService(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        return new BigInteger(rib).mod(BigInteger.valueOf(97)).equals(BigInteger.ZERO);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}