package com.rytways.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BookTicketsActivityLogsEntity;
import com.rytways.repository.BookTicketsActivityLogsRepo;

@Service
public class BookTicketsActivityLogsService {
	@Autowired
	BookTicketsActivityLogsRepo bookTicketsActivityLogsRepo;

	public List<BookTicketsActivityLogsEntity> getAll() {
		return bookTicketsActivityLogsRepo.findAll();
	}

	public BookTicketsActivityLogsEntity saveStartTime(Long ticketId) {
		BookTicketsActivityLogsEntity log = new BookTicketsActivityLogsEntity();
		log.setTicketId(ticketId);
		System.out.println(LocalDateTime.now());

		log.setStartTime(LocalDateTime.now());
//		log.setEndTime(null);

		return bookTicketsActivityLogsRepo.save(log);

	}

	public BookTicketsActivityLogsEntity saveEndTime(Long ticketId) {

		BookTicketsActivityLogsEntity log = bookTicketsActivityLogsRepo
				.findTopByTicketIdAndEndTimeIsNullOrderByStartTimeDesc(ticketId);

		if (log == null) {
			throw new RuntimeException("No running activity found");
		}

		log.setEndTime(LocalDateTime.now());

		return bookTicketsActivityLogsRepo.save(log);
	}

	public BookTicketsActivityLogsEntity saveActivityLog(BookTicketsActivityLogsEntity activityLog) {
		return bookTicketsActivityLogsRepo.save(activityLog);
	}

	public long CalculateSpenTime(Long ticketId) {
		List<BookTicketsActivityLogsEntity> activityLogs = bookTicketsActivityLogsRepo.findByTicketId(ticketId);
		long totalMinutes = 0;

		for (BookTicketsActivityLogsEntity log : activityLogs) {

			if (log.getStartTime() != null && log.getEndTime() != null) {

				Duration duration = Duration.between(log.getStartTime(), log.getEndTime());

				totalMinutes += duration.toMinutes();
			}
		}

		return totalMinutes;

	}

	public List<BookTicketsActivityLogsEntity> getLogsByTicketId(Long ticketId) {

		return bookTicketsActivityLogsRepo.findByTicketId(ticketId);
	}

}
