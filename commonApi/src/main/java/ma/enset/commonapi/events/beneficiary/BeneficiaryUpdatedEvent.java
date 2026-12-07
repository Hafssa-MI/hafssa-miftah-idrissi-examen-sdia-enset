package ma.enset.commonapi.events.beneficiary;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.PersonType;
import ma.enset.commonapi.events.BaseEvent;

@Getter
@NoArgsConstructor
public class BeneficiaryUpdatedEvent extends BaseEvent {
    private String lastName;
    private String firstName;
    private String rib;
    private PersonType type;

    public BeneficiaryUpdatedEvent(String id, String lastName, String firstName,
                                   String rib, PersonType type) {
        super(id);
        this.lastName = lastName;
        this.firstName = firstName;
        this.rib = rib;
        this.type = type;
    }
}
