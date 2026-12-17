package dev.saifullabaig.rabbitmqdemo;

/**
 * Message payload sent as JSON. No longer {@code Serializable}: the wire format is JSON,
 * not Java serialisation.
 *
 * @param name        short title of the message
 * @param description free-text body
 */
public record SimpleMessage(String name, String description) {
}
