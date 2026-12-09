package com.koda.kodaticket.ticket.attachment.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.koda.kodaticket.storage.config.FileStorageProperties;
import com.koda.kodaticket.storage.exception.AttachmentException;
import com.koda.kodaticket.storage.service.FileStorageService;
import com.koda.kodaticket.storage.service.FileValidationService;
import com.koda.kodaticket.ticket.attachment.model.AttachmentDownload;
import com.koda.kodaticket.ticket.attachment.model.TicketAttachment;
import com.koda.kodaticket.ticket.attachment.repository.AttachmentRepository;
import com.koda.kodaticket.ticket.exception.TicketNotFoundException;
import com.koda.kodaticket.ticket.repository.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketAttachmentService {

  private static final Logger log = LoggerFactory.getLogger(
      TicketAttachmentService.class);

  private final TicketRepository ticketRepository;

  private final AttachmentRepository attachmentRepository;

  private final FileValidationService validationService;

  private final FileStorageService storageService;

  private final FileStorageProperties properties;

  // Maksimal 4 proses staging dan validation bersamaan
  // untuk setiap instance aplikasi.
  private final Semaphore processingPermits = new Semaphore(4);

  public TicketAttachment upload(
      long ticketId,
      MultipartFile file) {

    // 1. Memastikan produk tersedia.
    requireTicket(ticketId);

    // 2. Melakukan validasi awal.
    var allowedType = validationService.validateRequest(file);

    // 3. Membatasi concurrent file processing.
    if (!processingPermits.tryAcquire()) {

      throw new AttachmentException(
          HttpStatus.SERVICE_UNAVAILABLE,
          "File processing is busy. Please try again later");
    }

    Path stagedFile = null;

    try {

      // 4. Membuat temporary staging file.
      stagedFile = Files.createTempFile(
          "kodaticket-upload-",
          ".tmp");

      // 5. Menyalin file dengan batas ukuran aktual.
      long actualSize = copyBounded(
          file,
          stagedFile);

      // 6. Memeriksa tipe dan struktur file.
      validationService.validateContent(
          stagedFile,
          allowedType);

      // 7. Membuat identifier dari server.
      UUID fileId = UUID.randomUUID();

      // 8. Menyimpan metadata sebagai immutable object.
      var attachment = new TicketAttachment(
          fileId,
          ticketId,
          file.getOriginalFilename(),
          allowedType.contentType(),
          actualSize,
          Instant.now());

      // 9. Menyimpan file yang sudah divalidasi.
      storageService.store(
          fileId,
          stagedFile);

      // 10. Menyimpan metadata.
      try {

        if (!attachmentRepository
            .insertIfAbsent(attachment)) {

          throw new IllegalStateException(
              "Attachment identifier already exists");
        }

      } catch (RuntimeException e) {

        // Compensation jika metadata gagal disimpan.
        try {

          storageService.delete(fileId);

        } catch (IOException cleanupError) {

          e.addSuppressed(cleanupError);

          log.error(
              "Attachment compensation failed",
              cleanupError);
        }

        throw e;
      }

      log.info(
          "Attachment uploaded: fileId={}, ticketId={}, size={}",
          fileId,
          ticketId,
          actualSize);

      return attachment;

    } catch (IOException e) {

      throw new UncheckedIOException(
          "Unable to process attachment",
          e);

    } finally {

      // 11. Bersihkan temporary file.
      cleanup(stagedFile);

      // 12. Kembalikan permit meskipun proses gagal.
      processingPermits.release();
    }
  }

  public AttachmentDownload download(
      long ticketId,
      UUID fileId) {

    // Memastikan produk masih tersedia.
    requireTicket(ticketId);

    // Mencari metadata dan memastikan file milik produk.
    TicketAttachment attachment = attachmentRepository.findById(fileId)

        .filter(item -> item.ticketId() == ticketId)

        .orElseThrow(() -> new AttachmentException(
            HttpStatus.NOT_FOUND,
            "Attachment not found"));

    try {

      // Mengambil resource file berdasarkan UUID.
      Resource resource = storageService.load(attachment.id());

      return new AttachmentDownload(
          attachment,
          resource);

    } catch (IOException e) {

      throw new UncheckedIOException(
          "Unable to load attachment",
          e);
    }
  }

  private void requireTicket(long ticketId) {
    if (ticketId <= 0) {
      throw new AttachmentException(
          HttpStatus.BAD_REQUEST,
          "Invalid ticket ID");
    }
    ticketRepository.findById(ticketId)
        .orElseThrow(() -> new TicketNotFoundException(ticketId));
  }

  private long copyBounded(
      MultipartFile file,
      Path destination)
      throws IOException {

    long total = 0;

    long maximum = properties.maxFileSizeBytes();

    try (
        InputStream input = file.getInputStream();

        OutputStream output = Files.newOutputStream(destination)) {

      // Tidak membaca seluruh file ke memory.
      byte[] buffer = new byte[8192];

      int bytesRead;

      while ((bytesRead = input.read(buffer)) != -1) {

        // Memastikan byte aktual tidak melebihi limit.
        if (bytesRead > maximum - total) {

          throw new AttachmentException(
              HttpStatus.CONTENT_TOO_LARGE,
              "File exceeds maximum allowed size");
        }

        output.write(
            buffer,
            0,
            bytesRead);

        total += bytesRead;
      }
    }

    if (total == 0) {

      throw new AttachmentException(
          HttpStatus.BAD_REQUEST,
          "File must not be empty");
    }

    return total;
  }

  private void cleanup(Path stagedFile) {

    if (stagedFile == null) {

      return;
    }

    try {

      Files.deleteIfExists(stagedFile);

    } catch (IOException e) {

      log.warn(
          "Unable to clean upload staging file",
          e);
    }
  }
}