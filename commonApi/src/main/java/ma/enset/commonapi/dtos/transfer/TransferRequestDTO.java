package ma.enset.commonapi.dtos.transfer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.commonapi.enums.TransferType;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequestDTO {
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private TransferType type;
}