package ma.enset.commonapi.commands.beneficiary;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;
import ma.enset.commonapi.enums.PersonType;

@Getter
@NoArgsConstructor
public class CreateBeneficiaryCommand extends BaseCommand {
    private String lastName;
    private String firstName;
    private String rib;
    private PersonType type;

    public CreateBeneficiaryCommand(String id, String lastName, String firstName,
                                    String rib, PersonType type) {
        super(id);
        this.lastName = lastName;
        this.firstName = firstName;
        this.rib = rib;
        this.type = type;
    }
}