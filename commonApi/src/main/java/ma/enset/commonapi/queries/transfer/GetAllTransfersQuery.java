package ma.enset.commonapi.queries.transfer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.TransferState;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetAllTransfersQuery {
    private TransferState state;
    private String beneficiaryId;
}