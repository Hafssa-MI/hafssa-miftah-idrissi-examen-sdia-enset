package ma.enset.transferservice.query.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.commonapi.enums.TransferState;
import ma.enset.commonapi.enums.TransferType;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    @Column(name = "transfer_date")
    private Date date;
    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_type")
    private TransferType type;
    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_state")
    private TransferState state;
}