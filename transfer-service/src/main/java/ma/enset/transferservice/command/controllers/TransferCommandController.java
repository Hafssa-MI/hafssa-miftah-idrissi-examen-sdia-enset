package ma.enset.transferservice.command.controllers;

import ma.enset.commonapi.commands.transfer.ChangeTransferStateCommand;
import ma.enset.commonapi.commands.transfer.CreateTransferCommand;
import ma.enset.commonapi.dtos.transfer.TransferRequestDTO;
import ma.enset.commonapi.enums.TransferState;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/transfers/commands")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createTransfer(@RequestBody TransferRequestDTO request) {
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(),
                request.getBeneficiaryId(), request.getSourceRib(),
                request.getAmount(), request.getDescription(),
                new Date(), request.getType()));
    }

    @PutMapping("/change-state/{id}")
    public CompletableFuture<String> changeState(@PathVariable String id,
                                                 @RequestParam TransferState state) {
        return commandGateway.send(new ChangeTransferStateCommand(id, state));
    }
}