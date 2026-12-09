package com.koda.kodaticket.ticket.repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

import com.koda.kodaticket.ticket.model.Ticket;

public interface TicketRepository {
  Optional<Ticket> findById(long id);

  ConcurrentMap<Long, Ticket> findAll();

  List<Ticket> findAfter(long afterId, int limit);

  Ticket create(Ticket ticket);

  boolean insertIfAbsent(Ticket ticket);

  Optional<Ticket> update(Ticket ticket);

  boolean deleteById(long id);
}
