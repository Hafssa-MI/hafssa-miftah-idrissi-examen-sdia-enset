package ma.enset.commonapi.commands.transfer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;
import ma.enset.commonapi.enums.TransferType;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@NoArgsConstructor
public class CreateTransferCommand extends BaseCommand {
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Date date;
    private TransferType type;

    public CreateTransferCommand(String id, String beneficiaryId, String sourceRib,
                                 BigDecimal amount, String description, Date date,
                                 TransferType type) {
        super(id);
        this.beneficiaryId = beneficiaryId;
        this.sourceRib = sourceRib;
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.type = type;
    }
}