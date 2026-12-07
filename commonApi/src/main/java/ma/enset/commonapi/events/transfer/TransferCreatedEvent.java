package ma.enset.commonapi.events.transfer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.TransferState;
import ma.enset.commonapi.enums.TransferType;
import ma.enset.commonapi.events.BaseEvent;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@NoArgsConstructor
public class TransferCreatedEvent extends BaseEvent {
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Date date;
    private TransferType type;
    private TransferState state;

    public TransferCreatedEvent(String id, String beneficiaryId, String sourceRib,
                                BigDecimal amount, String description, Date date,
                                TransferType type, TransferState state) {
        super(id);
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
        this.state = state;
    }
}