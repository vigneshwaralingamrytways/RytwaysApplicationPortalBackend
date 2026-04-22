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

@Entity
@Data
public class ManageCustomerEntity extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long customerId;

	private String customerName;

	private String address;
	private String city;

	@Column(name = "state_id")
	private long stateId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "state_id", insertable = false, updatable = false)
	private StateMasterEntity state;

	@Column(name = "country_id")
	private long countryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "country_id", insertable = false, updatable = false)
	private CountryNameMasterEntity country;

	@Column(name = "customer_catagory_id")
	private Long customerCatagoryId;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "customer_catagory_id", insertable = false, updatable = false)
	private CustomerCatagoryEntity customerCatagory;

	private String pincode;
	private String contactNo;
	private String email;
	private String contactPerson;
	private String gstNo;
	private String panNo;
}
