package ma.enset.commonapi.dtos.beneficiary;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.commonapi.enums.PersonType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryRequestDTO {
    private String lastName;
    private String firstName;
    private String rib;
    private PersonType type;
}