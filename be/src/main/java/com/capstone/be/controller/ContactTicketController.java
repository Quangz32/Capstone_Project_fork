package com.capstone.be.controller;

import com.capstone.be.domain.enums.ContactStatus;
import com.capstone.be.dto.common.PagedResponse;
import com.capstone.be.dto.request.admin.CreateContactTicketRequest;
import com.capstone.be.dto.response.admin.ContactTicketResponse;
import com.capstone.be.service.ContactTicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for contact ticket operations
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Contact Tickets", description = "APIs for contact ticket management")
public class ContactTicketController {

  private final ContactTicketService contactTicketService;

  /**
   * Create a new contact ticket (public endpoint)
   * POST /api/contact-admin
   *
   * @param request     Ticket creation request
   * @param httpRequest HTTP request to extract IP address
   * @return Created ticket response
   */
  @PostMapping("/contact-admin")
  @Operation(summary = "Create a contact ticket", description = "Submit a support ticket to admin (public endpoint)")
  public ResponseEntity<ContactTicketResponse> createTicket(
      @Valid @RequestBody CreateContactTicketRequest request,
      HttpServletRequest httpRequest) {

    String ipAddress = extractIpAddress(httpRequest);
    log.info("Creating contact ticket from IP: {}", ipAddress);

    ContactTicketResponse response = contactTicketService.createTicket(request, ipAddress);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  /**
   * Get ticket by ID (admin only)
   * GET /api/v1/admin/contact-tickets/{ticketId}
   *
   * @param ticketId Ticket ID
   * @return Ticket details
   */
  @GetMapping("/v1/admin/contact-tickets/{ticketId}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Get ticket by ID", description = "Get contact ticket details (admin only)")
  public ResponseEntity<ContactTicketResponse> getTicketById(
      @Parameter(description = "Ticket ID") @PathVariable UUID ticketId) {

    log.info("Admin fetching ticket: {}", ticketId);

    ContactTicketResponse response = contactTicketService.getTicketById(ticketId);

    return ResponseEntity.ok(response);
  }

  /**
   * Get ticket by ticket code
   * GET /api/v1/contact-tickets/code/{ticketCode}
   *
   * @param ticketCode Ticket code
   * @return Ticket details
   */
  @GetMapping("/v1/contact-tickets/code/{ticketCode}")
  @Operation(summary = "Get ticket by code", description = "Get contact ticket details by ticket code")
  public ResponseEntity<ContactTicketResponse> getTicketByCode(
      @Parameter(description = "Ticket code") @PathVariable String ticketCode) {

    log.info("Fetching ticket by code: {}", ticketCode);

    ContactTicketResponse response = contactTicketService.getTicketByCode(ticketCode);

    return ResponseEntity.ok(response);
  }

  /**
   * Get all tickets with pagination (admin only)
   * GET /api/v1/admin/contact-tickets
   *
   * @param pageable Pagination parameters
   * @return Page of tickets
   */
  @GetMapping("/v1/admin/contact-tickets")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Get all tickets", description = "Get all contact tickets with pagination (admin only)")
  public ResponseEntity<PagedResponse<ContactTicketResponse>> getAllTickets(
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

    log.info("Admin fetching all tickets with pagination: {}", pageable);

    Page<ContactTicketResponse> page = contactTicketService.getAllTickets(pageable);

    return ResponseEntity.ok(PagedResponse.of(page));
  }

  /**
   * Get tickets by status (admin only)
   * GET /api/v1/admin/contact-tickets/status/{status}
   *
   * @param status   Ticket status
   * @param pageable Pagination parameters
   * @return Page of tickets
   */
  @GetMapping("/v1/admin/contact-tickets/status/{status}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Get tickets by status", description = "Get contact tickets by status (admin only)")
  public ResponseEntity<PagedResponse<ContactTicketResponse>> getTicketsByStatus(
      @Parameter(description = "Ticket status") @PathVariable ContactStatus status,
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

    log.info("Admin fetching tickets by status: {} with pagination: {}", status, pageable);

    Page<ContactTicketResponse> page = contactTicketService.getTicketsByStatus(status, pageable);

    return ResponseEntity.ok(PagedResponse.of(page));
  }

  /**
   * Get tickets by email
   * GET /api/v1/contact-tickets/email
   *
   * @param email    User email
   * @param pageable Pagination parameters
   * @return Page of tickets
   */
  @GetMapping("/v1/contact-tickets/email")
  @Operation(summary = "Get tickets by email", description = "Get contact tickets by user email")
  public ResponseEntity<PagedResponse<ContactTicketResponse>> getTicketsByEmail(
      @Parameter(description = "User email") @RequestParam String email,
      @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

    log.info("Fetching tickets by email: {} with pagination: {}", email, pageable);

    Page<ContactTicketResponse> page = contactTicketService.getTicketsByEmail(email, pageable);

    return ResponseEntity.ok(PagedResponse.of(page));
  }

  /**
   * Update ticket status (admin only)
   * PATCH /api/v1/admin/contact-tickets/{ticketId}/status
   *
   * @param ticketId Ticket ID
   * @param status   New status
   * @return Updated ticket
   */
  @PatchMapping("/v1/admin/contact-tickets/{ticketId}/status")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Update ticket status", description = "Update contact ticket status (admin only)")
  public ResponseEntity<ContactTicketResponse> updateTicketStatus(
      @Parameter(description = "Ticket ID") @PathVariable UUID ticketId,
      @Parameter(description = "New status") @RequestParam ContactStatus status) {

    log.info("Admin updating ticket {} status to: {}", ticketId, status);

    ContactTicketResponse response = contactTicketService.updateTicketStatus(ticketId, status);

    return ResponseEntity.ok(response);
  }

  /**
   * Add admin notes to ticket (admin only)
   * PATCH /api/v1/admin/contact-tickets/{ticketId}/notes
   *
   * @param ticketId   Ticket ID
   * @param adminNotes Admin notes
   * @return Updated ticket
   */
  @PatchMapping("/v1/admin/contact-tickets/{ticketId}/notes")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Add admin notes", description = "Add admin notes to contact ticket (admin only)")
  public ResponseEntity<ContactTicketResponse> addAdminNotes(
      @Parameter(description = "Ticket ID") @PathVariable UUID ticketId,
      @Parameter(description = "Admin notes") @RequestBody String adminNotes) {

    log.info("Admin adding notes to ticket: {}", ticketId);

    ContactTicketResponse response = contactTicketService.addAdminNotes(ticketId, adminNotes);

    return ResponseEntity.ok(response);
  }

  /**
   * Delete ticket (admin only)
   * DELETE /api/v1/admin/contact-tickets/{ticketId}
   *
   * @param ticketId Ticket ID
   * @return No content
   */
  @DeleteMapping("/v1/admin/contact-tickets/{ticketId}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Delete ticket", description = "Delete contact ticket (admin only)")
  public ResponseEntity<Void> deleteTicket(
      @Parameter(description = "Ticket ID") @PathVariable UUID ticketId) {

    log.info("Admin deleting ticket: {}", ticketId);

    contactTicketService.deleteTicket(ticketId);

    return ResponseEntity.noContent().build();
  }

  /**
   * Extract IP address from HTTP request
   */
  private String extractIpAddress(HttpServletRequest request) {
    String ipAddress = request.getHeader("X-Forwarded-For");
    if (ipAddress == null || ipAddress.isEmpty()) {
      ipAddress = request.getHeader("X-Real-IP");
    }
    if (ipAddress == null || ipAddress.isEmpty()) {
      ipAddress = request.getRemoteAddr();
    }
    // Take first IP if there are multiple (proxy chain)
    if (ipAddress != null && ipAddress.contains(",")) {
      ipAddress = ipAddress.split(",")[0].trim();
    }
    return ipAddress;
  }
}
