package ma.enset.commonapi.events.transfer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.commonapi.enums.TransferState;
import ma.enset.commonapi.events.BaseEvent;

@Getter
@NoArgsConstructor
public class TransferStateChangedEvent extends BaseEvent {
    private TransferState state;

    public TransferStateChangedEvent(String id, TransferState state) {
        super(id);
        this.state = state;
    }
}