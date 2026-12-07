package ma.enset.beneficiaryservice.query.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.commonapi.enums.PersonType;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Beneficiary {
    @Id
    private String id;
    private String lastName;
    private String firstName;
    private String rib;
    @Enumerated(EnumType.STRING)
    @Column(name = "person_type")
    private PersonType type;
}