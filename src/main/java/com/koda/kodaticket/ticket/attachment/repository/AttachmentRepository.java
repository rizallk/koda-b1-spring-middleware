package com.koda.kodaticket.ticket.attachment.repository;

import java.util.Optional;
import java.util.UUID;

import com.koda.kodaticket.ticket.attachment.model.TicketAttachment;

public interface AttachmentRepository {
  boolean insertIfAbsent(TicketAttachment attachment);

  Optional<TicketAttachment> findById(UUID fileId);
}
