package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Entity
@Data
public class BookTicketsEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long ticketId;

	private LocalDate ticketDate;

	private String ticketDescription;

	private String problemType;

	private String issueType;

	private String priorityType;

	private LocalDate expectedDate;

	private String ticketRaisedBy;
	private LocalDate startedOn;
	private LocalDate completedOn; 
	private String closedNotes;
	private Long  totalTimeSpend;
	

//	private String assignedBy;
	@Column(name = "assigned_to")
	private Long assignedTo;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "assigned_to", insertable = false, updatable = false)
	private ManageEmployeeEntity employee;

	private LocalDate assignedOnDate;

	@Column(name = "customer_id")
	private Long customerId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer_id", insertable = false, updatable = false)
	private ManageCustomerEntity customer;

	@Column(name = "status_id")
	private Long statusId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "status_id", insertable = false, updatable = false)
	private StatusMaster status;
}
