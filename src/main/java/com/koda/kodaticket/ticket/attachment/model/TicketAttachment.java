package com.koda.kodaticket.ticket.attachment.model;

import java.time.Instant;
import java.util.UUID;

public record TicketAttachment(
    UUID id,
    long ticketId,
    String originalFilename,
    String contentType,
    long fileSize,
    Instant createdAt) {
}
