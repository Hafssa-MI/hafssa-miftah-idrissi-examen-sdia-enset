package ma.enset.beneficiaryservice.query.handlers;

import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import ma.enset.commonapi.events.beneficiary.BeneficiaryCreatedEvent;
import ma.enset.commonapi.events.beneficiary.BeneficiaryUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryEventHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new Beneficiary(event.getId(), event.getLastName(),
                event.getFirstName(), event.getRib(), event.getType()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        repository.save(new Beneficiary(event.getId(), event.getLastName(),
                event.getFirstName(), event.getRib(), event.getType()));
    }
}