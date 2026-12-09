package com.koda.kodaticket.ticket.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;

import com.koda.kodaticket.common.aspect.TrackExecutionTime;
import com.koda.kodaticket.ticket.config.TicketProperties;
import com.koda.kodaticket.ticket.dto.TicketDto;
import com.koda.kodaticket.ticket.exception.InvalidTicketRequestException;
import com.koda.kodaticket.ticket.model.Ticket;
import com.koda.kodaticket.ticket.repository.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
  private final TicketRepository repository;
  private final TicketProperties properties;

  public Optional<Ticket> findByIdViaSelfInvocation(long id) {
    return this.findById(id);
  }

  @TrackExecutionTime
  public Optional<Ticket> findById(long id) {
    validateId(id);
    return repository.findById(id);
  }

  // Get all with pagination
  @TrackExecutionTime
  public TicketDto.page findPage(TicketDto.filterRequest filters) {
    if (filters.afterId() < 0) {
      throw new InvalidTicketRequestException("afterId tidak boleh negatif");
    }

    if (filters.size() < 1 || filters.size() > properties.maxPageSize()) {
      throw new InvalidTicketRequestException("Page size must be between 1 and 100");
    }

    List<Ticket> results = repository.findAfter(filters.afterId(), filters.size() + 1);

    boolean hasMore = results.size() > filters.size();
    List<Ticket> items = hasMore ? results.subList(0, filters.size()) : results;

    Long nextCursor = hasMore ? items.getLast().id() : null;

    return new TicketDto.page(items, nextCursor);
  }

  @TrackExecutionTime
  public Ticket create(Ticket ticket) {
    Objects.requireNonNull(ticket, "Ticket tidak boleh null");
    validateTicketFields(
        ticket.ticketNumber(),
        ticket.title(),
        ticket.reporterName(),
        ticket.category(),
        ticket.priority());

    Ticket normalizedTicket = new Ticket(
        ticket.id(),
        normalize(ticket.ticketNumber()),
        normalize(ticket.title()),
        normalize(ticket.description()),
        normalize(ticket.reporterName()),
        normalize(ticket.category()),
        normalize(ticket.priority()),
        normalize(ticket.status()),
        ticket.createdAt());

    return repository.create(normalizedTicket);
  }

  @TrackExecutionTime
  public ConcurrentMap<Long, Ticket> findAll() {
    return repository.findAll();
  }

  @TrackExecutionTime
  public Optional<Ticket> update(
      long id,
      String ticketNumber,
      String title,
      String description,
      String reporterName,
      String category,
      String priority,
      String status) {
    validateId(id);
    validateTicketFields(ticketNumber, title, reporterName, category, priority);

    return repository.findById(id).flatMap(existing -> {
      Ticket replacement = new Ticket(
          id,
          normalize(ticketNumber),
          normalize(title),
          normalize(description),
          normalize(reporterName),
          normalize(category),
          normalize(priority),
          normalize(status),
          existing.createdAt());

      return repository.update(replacement);
    });
  }

  @TrackExecutionTime
  public boolean deleteById(long id) {
    validateId(id);
    return repository.deleteById(id);
  }

  // ======== Helper methods
  private void validateTicketFields(
      String ticketNumber,
      String title,
      String reporterName,
      String category,
      String priority) {
    if (isBlank(ticketNumber)) {
      throw new IllegalArgumentException("Nomor tiket wajib diisi");
    }
    if (isBlank(title)) {
      throw new IllegalArgumentException("Judul tiket wajib diisi");
    }
    if (isBlank(reporterName)) {
      throw new IllegalArgumentException("Nama pelapor wajib diisi");
    }
    if (isBlank(category)) {
      throw new IllegalArgumentException("Category wajib diisi");
    }
    if (isBlank(priority)) {
      throw new IllegalArgumentException("Prioritas wajib diisi");
    }
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private String normalize(String value) {
    return value == null ? null : value.strip();
  }

  private void validateId(long id) {
    if (id <= 0) {
      throw new InvalidTicketRequestException("Ticket ID <= 0");
    }
  }
}