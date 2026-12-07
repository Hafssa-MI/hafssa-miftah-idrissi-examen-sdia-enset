package ma.enset.commonapi.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public abstract class BaseCommand {
    @TargetAggregateIdentifier
    private String id;

    protected BaseCommand() {
    }

    protected BaseCommand(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}