package com.rytways.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BookTicketsEntity;
import com.rytways.repository.BookTicketRepo;

@Service
public class BookTicketsService {

	@Autowired
	private BookTicketRepo bookTicketRepo;

	@Autowired
	private BookTicketsActivityLogsService activityLogsService;

	public BookTicketsEntity createTicket(BookTicketsEntity ticket) {
		LocalDate today = LocalDate.now();
		ticket.setTicketDate(today);

		if (ticket.getExpectedDate() != null && ticket.getExpectedDate().isBefore(today)) {

			throw new RuntimeException("Expected date cannot be before ticket date");
		}

		return bookTicketRepo.save(ticket);
	}

	public List<BookTicketsEntity> getAllTickets() {
		return bookTicketRepo.findAll();
	}

	public BookTicketsEntity updateTicket(Long id, BookTicketsEntity updatedTicket) {
		Optional<BookTicketsEntity> optionalTicket = bookTicketRepo.findById(id);

		if (optionalTicket.isPresent()) {
			BookTicketsEntity existingTicket = optionalTicket.get();

			existingTicket.setTicketDate(updatedTicket.getTicketDate());
			existingTicket.setTicketDescription(updatedTicket.getTicketDescription());
			existingTicket.setProblemType(updatedTicket.getProblemType());
			existingTicket.setIssueType(updatedTicket.getIssueType());
			existingTicket.setPriorityType(updatedTicket.getPriorityType());
			existingTicket.setExpectedDate(updatedTicket.getExpectedDate());
			existingTicket.setTicketRaisedBy(updatedTicket.getTicketRaisedBy());

//			existingTicket.setAssignedBy(updatedTicket.getAssignedBy());
//			existingTicket.setAssignedOnDate(updatedTicket.getAssignedOnDate());
			existingTicket.setCustomerId(updatedTicket.getCustomerId());
			existingTicket.setStatusId(updatedTicket.getStatusId());

			return bookTicketRepo.save(existingTicket);
		}

		return null;
	}

	public String deleteTicket(Long id) {
		if (bookTicketRepo.existsById(id)) {
			bookTicketRepo.deleteById(id);
			return "Ticket deleted successfully";
		}
		return "Ticket not found";
	}

	public BookTicketsEntity assignTickets(Long ticktetId, Long assignedTo, LocalDate assignedOnDate) {
		BookTicketsEntity entity = bookTicketRepo.findById(ticktetId)
				.orElseThrow(() -> new RuntimeException("Entity not found with id: " + ticktetId));

		entity.setAssignedOnDate(assignedOnDate);
		entity.setAssignedTo(assignedTo);
		return bookTicketRepo.save(entity);
	}

	public List<BookTicketsEntity> getAssignedTicktes() {
		List<BookTicketsEntity> entities = bookTicketRepo.findAll();
		List<BookTicketsEntity> AssignedTickets = new ArrayList<BookTicketsEntity>();
		for (BookTicketsEntity entity : entities) {
			if (entity.getAssignedOnDate() != null && entity.getAssignedOnDate() != null) {
				AssignedTickets.add(entity);
			}

		}
		return AssignedTickets;
	}

	public BookTicketsEntity updateAssignment(Long ticketId, Long assignedTo, LocalDate assignedOnDate) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

		entity.setAssignedTo(assignedTo);
		entity.setAssignedOnDate(assignedOnDate);

		return bookTicketRepo.save(entity);
	}

	public BookTicketsEntity removeAssignment(Long ticketId) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

		entity.setAssignedTo(null);
		entity.setAssignedOnDate(null);

		return bookTicketRepo.save(entity);
	}

	public BookTicketsEntity startedTimeSet(Long ticketId, LocalDate startedOn) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
		entity.setStartedOn(startedOn);
		// opn -19,in prg 20 closed -21
		entity.setStatusId(20L);
		return bookTicketRepo.save(entity);

	}

	public BookTicketsEntity closedNotes(Long ticketId, String closedNotes) {

		BookTicketsEntity entity = bookTicketRepo.findById(ticketId)
				.orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

		entity.setClosedNotes(closedNotes);
		long totaltimeSpend = activityLogsService.CalculateSpenTime(ticketId);
		entity.setTotalTimeSpend(totaltimeSpend);
		return bookTicketRepo.save(entity);
	}

}
