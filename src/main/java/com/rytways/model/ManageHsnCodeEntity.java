package com.rytways.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import lombok.Data;

@Data
@Entity
public class ManageHsnCodeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long hsnCodeId;

	private String hsnCode;
}
