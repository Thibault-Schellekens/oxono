package g63491.oxono.model.observer;

import g63491.oxono.model.exception.OxonoException;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an event in the game that can be observed.
 * Contains the event type and associated data.
 */
public class GameEvent {
    private ObservableEvent event;
    private Map<String, Object> data;

    /**
     * Constructs a GameEvent with the specified event type.
     *
     * @param event The type of the event.
     */
    public GameEvent(ObservableEvent event) {
        this.event = event;
        this.data = new HashMap<>();
    }

    /**
     * Adds data to the event.
     *
     * @param key The key for the data.
     * @param value The value of the data.
     * @return The current GameEvent instance.
     */
    public GameEvent addData(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    /**
     * Retrieves the event type.
     *
     * @return The event type.
     */
    public ObservableEvent getEvent() {
        return event;
    }

    /**
     * Retrieves the value associated with the specified key and type.
     *
     * @param key The key for the data.
     * @param type The expected type of the value.
     * @param <T> The type of the value.
     * @return The value associated with the key.
     * @throws OxonoException if no value is found for the key or if the value is not of the expected type.
     */
    public <T> T getValue(String key, Class<T> type) {
        Object value = data.get(key);
        if (type.isInstance(value)) {
            return (T) value;
        }
        throw new OxonoException("No value found for key: " + key + " of type: " + type);
    }
}