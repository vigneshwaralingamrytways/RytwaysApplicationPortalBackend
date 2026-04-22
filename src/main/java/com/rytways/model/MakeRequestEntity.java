package com.rytways.model;

import java.time.LocalDate;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Entity
@Data
public class MakeRequestEntity   extends BaseEntity{

	 @Id
	    @GeneratedValue(strategy = GenerationType.AUTO)
	    private long requestId;
	 
	 private LocalDate requestDate;

	    private String requestType;

	    private LocalDate fromDate;

	    private LocalDate toDate;

	    private String purpuse;
	    private String requestDesc;

	    private String toPerson;
	    
	    @ManyToOne
	    @JoinColumn(name = "status_id")
	    private StatusMaster status;
	    private String approveRemarks;
}
