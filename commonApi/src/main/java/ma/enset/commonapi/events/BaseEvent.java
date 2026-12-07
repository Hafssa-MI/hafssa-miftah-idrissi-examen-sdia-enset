package ma.enset.commonapi.events;

public abstract class BaseEvent {
    private String id;

    protected BaseEvent() {
    }

    protected BaseEvent(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
}