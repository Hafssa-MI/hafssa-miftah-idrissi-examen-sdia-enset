package ma.enset.beneficiaryservice.command.controllers;

import ma.enset.commonapi.commands.beneficiary.CreateBeneficiaryCommand;
import ma.enset.commonapi.commands.beneficiary.UpdateBeneficiaryCommand;
import ma.enset.commonapi.dtos.beneficiary.BeneficiaryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaries/commands")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody BeneficiaryRequestDTO request) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(), request.getLastName(),
                request.getFirstName(), request.getRib(), request.getType()));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<String> update(@PathVariable String id,
                                            @RequestBody BeneficiaryRequestDTO request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(
                id, request.getLastName(), request.getFirstName(),
                request.getRib(), request.getType()));
    }
}