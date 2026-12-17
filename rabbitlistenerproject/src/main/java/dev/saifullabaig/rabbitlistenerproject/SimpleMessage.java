package dev.saifullabaig.rabbitlistenerproject;

/**
 * Consumer-side view of the JSON payload published by rabbitmqDemo. Only the JSON field names
 * have to match the producer; the class name and package may differ.
 *
 * @param name        short title of the message
 * @param description free-text body
 */
public record SimpleMessage(String name, String description) {
}
