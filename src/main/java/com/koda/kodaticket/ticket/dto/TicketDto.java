package com.koda.kodaticket.ticket.dto;

import java.time.Instant;
import java.util.List;

import com.koda.kodaticket.ticket.model.Ticket;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public interface TicketDto {
  @Schema(name = "TicketPage")
  record page(
      List<Ticket> items,
      Long nextCursor) {
    public page {
      items = items == null ? List.of() : List.copyOf(items);
    }

    public boolean hasMore() {
      return nextCursor != null;
    }
  }

  @Schema(name = "TicketPageResponse")
  record pageResponse(
      List<response> items,
      Long nextCursor,
      boolean hasMore) {
    public static pageResponse from(page p) {
      List<response> items = p.items().stream().map(response::from).toList();

      return new pageResponse(items, p.nextCursor(), p.hasMore());
    }
  }

  @Schema(name = "TicketRequest")
  record request(
      @NotBlank(message = "Nomor tiket wajib diisi") String ticketNumber,

      @NotBlank(message = "Judul tiket wajib diisi") String title,

      String description,

      @NotBlank(message = "Nama pelapor wajib diisi") String reporterName,

      @NotBlank(message = "Category wajib diisi") String category,

      @NotBlank(message = "Prioritas wajib diisi") String priority,

      String status) {

    public Ticket toTicket() {
      return new Ticket(
          ticketNumber,
          title,
          description,
          reporterName,
          category,
          priority,
          status);
    }
  }

  @Schema(name = "TicketResponse")
  record response(
      Long id,
      String ticketNumber,
      String title,
      String description,
      String reporterName,
      String category,
      String priority,
      String status,
      Instant createdAt) {

    public static response from(Ticket ticket) {
      return new response(
          ticket.id(),
          ticket.ticketNumber(),
          ticket.title(),
          ticket.description(),
          ticket.reporterName(),
          ticket.category(),
          ticket.priority(),
          ticket.status(),
          ticket.createdAt());
    }
  }

  @Schema(name = "UpdateTicketRequest")
  record updateRequest(
      @NotBlank(message = "Nomor tiket wajib diisi") String ticketNumber,

      @NotBlank(message = "Judul tiket wajib diisi") String title,

      String description,

      @NotBlank(message = "Nama pelapor wajib diisi") String reporterName,

      @NotBlank(message = "Category wajib diisi") String category,

      @NotBlank(message = "Prioritas wajib diisi") String priority,

      @NotBlank(message = "Status wajib diisi") String status) {
  }

  @Schema(name = "TicketFilterRequest")
  record filterRequest(
      @Schema(description = "Cursor ID terakhir", defaultValue = "0") @PositiveOrZero Long afterId,

      @Schema(description = "Jumlah data per halaman", defaultValue = "10") @Min(1) @Max(100) Integer size,

      @Schema(description = "Pencarian berdasarkan judul") String search,

      @Schema(description = "Filter / Sort berdasarkan field tertentu") String sortBy,

      @Schema(description = "Diurutkan secara menaik (ASC) atau menurun (DESC)") String orderBy) {
    public filterRequest {
      afterId = afterId == null ? 0L : afterId;
      size = size == null ? 10 : size;

      search = (search == null || search.isBlank()) ? null : search.strip();

      sortBy = (sortBy == null || sortBy.isBlank()) ? null : sortBy.strip();

      orderBy = (orderBy == null || orderBy.isBlank()) ? null : orderBy.strip();
    }
  }
}
