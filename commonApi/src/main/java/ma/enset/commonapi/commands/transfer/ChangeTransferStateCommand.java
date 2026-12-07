package ma.enset.commonapi.commands.transfer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.BaseCommand;
import ma.enset.commonapi.enums.TransferState;

@Getter
@NoArgsConstructor
public class ChangeTransferStateCommand extends BaseCommand {
    private TransferState state;

    public ChangeTransferStateCommand(String id, TransferState state) {
        super(id);
        this.state = state;
    }
}