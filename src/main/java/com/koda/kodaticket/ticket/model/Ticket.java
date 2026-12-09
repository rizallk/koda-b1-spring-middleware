package com.koda.kodaticket.ticket.model;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record Ticket(
    @Positive(message = "Id harus positif") Long id,

    @NotBlank(message = "Nomor tiket wajib diisi") String ticketNumber,

    @NotBlank(message = "Judul tiket wajib diisi") String title,

    String description,

    @NotBlank(message = "Nama pelapor wajib diisi") String reporterName,

    @NotBlank(message = "Category wajib diisi") String category,

    @NotBlank(message = "Prioritas wajib diisi") String priority,

    @NotBlank(message = "Status wajib diisi") String status,

    Instant createdAt) {

  public Ticket {
    if (status == null || status.isBlank())
      status = "OPEN";
    if (createdAt == null)
      createdAt = Instant.now();
  }

  public Ticket(String ticketNumber, String title, String description, String reporterName, String category,
      String priority, String status) {
    this(null, ticketNumber, title, description, reporterName, category, priority, status, null);
  }
};
