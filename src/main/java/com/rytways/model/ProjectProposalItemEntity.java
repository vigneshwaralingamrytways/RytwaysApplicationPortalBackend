package com.rytways.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import lombok.Data;

@Data
@Entity
public class ProjectProposalItemEntity extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)

	private Long projectProposalItemId;
	private String description;
	private double amount;
	
	
	  @Column(name = "project_id")
	    private Long projectId;
	  
	  @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "project_id", insertable = false, updatable = false)
	    private ManageProjectEntity project;

}
