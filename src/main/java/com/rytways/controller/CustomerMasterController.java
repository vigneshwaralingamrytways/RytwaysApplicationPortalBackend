package com.rytways.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.dto.LoadOptionsDto;
import com.rytways.model.CustomerDeliveryAddress;
import com.rytways.model.CustomerMaster;
import com.rytways.model.DealerContactInfo;
import com.rytways.model.KycDocumentList;
import com.rytways.repository.CustomerRepository;
import com.rytways.repository.KycDocumentListRepo;
import com.rytways.service.CustomerMasterService;

@RestController
@RequestMapping("/customerMaster")
public class CustomerMasterController {

	@Autowired
	private CustomerRepository custMasterRepo;

	private final CustomerMasterService custMasterService;

	@Autowired
	private KycDocumentListRepo kycDocumentListRepo;

	@Autowired
	public CustomerMasterController(CustomerMasterService custMasterService) {
		this.custMasterService = custMasterService;
	}

	@GetMapping("/getall")
	public List<CustomerMaster> getall() {
		return custMasterService.getall();
	}
	/*
	 * @PostMapping("/create") public ResponseEntity<CustomerMaster>
	 * createCustomer(@RequestBody CustomerMaster customer){
	 * 
	 * String isSaved = "";
	 * 
	 * customer = custMasterService.saveCustDetails(customer);
	 * 
	 * return new ResponseEntity<>(customer,HttpStatus.OK); }
	 * 
	 */

	@PostMapping("/customerSaveEdit")
	public ResponseEntity<CustomerMaster> createCustomeredit(@RequestBody CustomerMaster customer) {

		String isSaved = "";

		customer = custMasterService.saveCustDetail(customer);

		return new ResponseEntity<>(customer, HttpStatus.OK);
	}

	@PostMapping("/create")
	public ResponseEntity<CustomerMaster> createCustomer(@RequestBody CustomerMaster customer) {
		CustomerMaster saved = custMasterService.saveCustDetails(customer);
		return new ResponseEntity<>(saved, HttpStatus.OK);
	}

	@PostMapping("/verify-otp")
	@Transactional // ensures rollback on any exception
	public ResponseEntity<String> verifyCustomerOtp(@RequestBody CustomerMaster customer) {
		boolean isVerified = custMasterService.verifyCustomerOtp(customer.getEmailId(), customer.getOtp());

		if (isVerified) {
			Optional<CustomerMaster> customerOpt = custMasterRepo.findById(customer.getId());

			if (customerOpt.isPresent()) {
				CustomerMaster existingCustomer = customerOpt.get();
				existingCustomer.setCustStatus("Email Verified"); // assuming this is the correct status field
				custMasterRepo.save(existingCustomer);

				List<String> kycDocuments = kycDocumentListRepo.findByCustomerType(existingCustomer.getCustomerType())
						.stream().map(KycDocumentList::getFileName).collect(Collectors.toList());

				StringBuilder kycListHtml = new StringBuilder("<ol>");
				for (String doc : kycDocuments) {
					kycListHtml.append("<li>").append(doc).append("</li>");
				}
				kycListHtml.append("</ol>");

				String body = "<p>Dear Customer,</p>" + "<p>Your Email Verified Successfully.</p>"
						+ "<p>Please send us the following documents for KYC process completion.</p>" + kycListHtml
						+ "<br/><p>Note: Please send KYC Documents to your SRIPATHI Sales Co-ordinator Email address.<br/> DO NOT REPLY TO THIS EMAIL ID.</p>"
						+ "<br><p>Regards,<br/>Sripathi Team</p>";

				if (existingCustomer.getEmailId() != null && existingCustomer.getEmailId() != "") {
					custMasterService.sendEmail(existingCustomer.getEmailId(), "Email Verified Successfully", body);
				}
			}

			return ResponseEntity.ok("OTP verified successfully. Customer is now marked as verified.");
		} else {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid OTP. Verification failed.");
		}
	}

	@GetMapping("/customerMaster")
	public ResponseEntity<List<CustomerMaster>> listCustomers() {

		List<CustomerMaster> customers = custMasterRepo.findAll();

		return new ResponseEntity<>(customers, HttpStatus.OK);
	}

	@GetMapping("/loadCustomerOptions")
	public ResponseEntity<List<LoadOptionsDto>> loadCustomerOptions() {

		List<LoadOptionsDto> customers = custMasterService.loadCustomerOptions();

		return new ResponseEntity<>(customers, HttpStatus.OK);
	}

	@GetMapping("/loadDirectCustomerOptions")
	public ResponseEntity<List<LoadOptionsDto>> loadDirectCustomerOptions() {

		List<LoadOptionsDto> customers = custMasterService.loadDirectCustomerOptions();

		return new ResponseEntity<>(customers, HttpStatus.OK);
	}

	@GetMapping("/loadDealerOptions")
	public ResponseEntity<List<LoadOptionsDto>> loadConsigneeOptions() {

		List<LoadOptionsDto> consignees = custMasterService.loadConsigneeOptions();

		return new ResponseEntity<>(consignees, HttpStatus.OK);
	}

	@GetMapping("/loadInitialDealerObj")
	public ResponseEntity<List<CustomerMaster>> loadInitialDealerObj() {

		List<CustomerMaster> consignees = custMasterService.loadInitialDealerObj();

		return new ResponseEntity<>(consignees, HttpStatus.OK);
	}

	@GetMapping("/listCustomerByConsignee/{id}")
	public ResponseEntity<List<LoadOptionsDto>> listCustomerByConsigneeID(@PathVariable("id") Long id) {

		String customerType = "'Customer";

		List<LoadOptionsDto> consignees = custMasterService.listCustomerByConsigneeID(id, customerType);

		return new ResponseEntity<>(consignees, HttpStatus.OK);
	}

	@GetMapping("/{id}")
	public ResponseEntity<CustomerMaster> findCustomerById(@PathVariable Long id) {

		Optional<CustomerMaster> findCustomerById = custMasterService.findCustomerById(id);

		return findCustomerById.map(customerMaster -> new ResponseEntity<>(customerMaster, HttpStatus.OK))
				.orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	@GetMapping("/loadDealerAndDirectOptions")
	public ResponseEntity<List<LoadOptionsDto>> loadDealerAndDirectCustOpt() {

		List<LoadOptionsDto> consignees = custMasterService.loadDealerAndDirectCustOptions();

		return new ResponseEntity<>(consignees, HttpStatus.OK);
	}

	@GetMapping("/loadDealerAndDirectOptionsByCustomerCategory/{customerCategory}")
	public ResponseEntity<List<LoadOptionsDto>> loadDealerAndDirectCustOptionsByCustomerCategory(
			@PathVariable String customerCategory) {

		List<LoadOptionsDto> consignees = custMasterService
				.loadDealerAndDirectCustOptionsByCustomerCategory(customerCategory);

		return new ResponseEntity<>(consignees, HttpStatus.OK);
	}

	@PostMapping("/listByDearlerAndDirectId")
	public ResponseEntity<List<LoadOptionsDto>> listBydealer(@RequestBody CustomerMaster customerMaster) {
		Long dealerId = customerMaster.getDealerId();
		List<LoadOptionsDto> customerlsList = custMasterService.findByDealerId(dealerId,
				customerMaster.getCustomerCategory());
		return new ResponseEntity<>(customerlsList, HttpStatus.OK);
	}

	@PostMapping("/listByDearlerAndDirectIdForPriceList/{dealerId}")
	public ResponseEntity<List<LoadOptionsDto>> listBydealer(@PathVariable Long dealerId) {
		List<LoadOptionsDto> customerlsList = custMasterService.listByDearlerAndDirectIdForPriceList(dealerId);
		return new ResponseEntity<>(customerlsList, HttpStatus.OK);
	}

	@PostMapping("/searchCustomers")
	public ResponseEntity<List<CustomerMaster>> searchCustomers(@RequestBody CustomerMaster customerMaster) {
		return new ResponseEntity<List<CustomerMaster>>(custMasterService.searchCustomers(customerMaster),
				HttpStatus.OK);
	}

	@PostMapping("/loadAllCustomers")
	public ResponseEntity<List<CustomerMaster>> loadAllCustomers() {
		return new ResponseEntity<List<CustomerMaster>>(custMasterService.loadAllCustomers(), HttpStatus.OK);
	}

	/*
	 * @GetMapping("/listCustomerByConsignee/{id}") public
	 * ResponseEntity<List<LoadOptionsDto>>
	 * listCustomerByConsigneeID(@PathVariable("id") Long id) { List<String>
	 * customerTypes = Arrays.asList("Consignee", "Direct Customer");
	 * List<LoadOptionsDto> consignees =
	 * custMasterService.listCustomerByConsigneeID(id, customerTypes);
	 * 
	 * if (consignees.isEmpty()) {
	 * System.out.println("No customers found for dealer ID: " + id); } return new
	 * ResponseEntity<>(consignees, HttpStatus.OK); }
	 */

	// -------------------------------------NEWLY
	// ADDED-------------------------------------------

	@PostMapping("/approveKyc")
	public ResponseEntity<CustomerMaster> approveKyc(@RequestBody CustomerMaster customerMaster) {
		return new ResponseEntity<CustomerMaster>(custMasterService.approveKyc(customerMaster), HttpStatus.OK);
	}

	@PostMapping("/addNewOtherContactDetails")
	public ResponseEntity<DealerContactInfo> addNewOtherContactDetails(
			@RequestBody DealerContactInfo dealerContactInfo) {
		return new ResponseEntity<DealerContactInfo>(custMasterService.addNewOtherContactDetails(dealerContactInfo),
				HttpStatus.OK);
	}

	@PostMapping("/deleteContactDetails")
	public ResponseEntity<String> deleteContactDetails(@RequestBody DealerContactInfo dealerContactInfo) {
		return new ResponseEntity<String>(custMasterService.deleteContactDetails(dealerContactInfo), HttpStatus.OK);
	}

	@PostMapping("/getAllOtherContactDetailsByCustomerId/{customerId}")
	public ResponseEntity<List<DealerContactInfo>> getAllOtherContactDetailsByCustomerId(
			@PathVariable Long customerId) {
		return new ResponseEntity<List<DealerContactInfo>>(
				custMasterService.getAllOtherContactDetailsByCustomerId(customerId), HttpStatus.OK);
	}

	// -------------Delivery Address ------------------------

	@PostMapping("/addNewDeliveryAddress")
	public ResponseEntity<CustomerDeliveryAddress> addNewDeliveryAddress(
			@RequestBody CustomerDeliveryAddress customerDeliveryAddress) {
		return new ResponseEntity<CustomerDeliveryAddress>(
				custMasterService.addNewDeliveryAddress(customerDeliveryAddress), HttpStatus.OK);
	}

	@PostMapping("/deleteDeliveryAddress")
	public ResponseEntity<String> deleteDeliveryAddress(@RequestBody CustomerDeliveryAddress customerDeliveryAddress) {
		return new ResponseEntity<String>(custMasterService.deleteDeliveryAddress(customerDeliveryAddress),
				HttpStatus.OK);
	}

	@PostMapping("/getAllDeliveryAddressByCustomerId/{customerId}")
	public ResponseEntity<List<CustomerDeliveryAddress>> getAllDeliveryAddressByCustomerId(
			@PathVariable Long customerId) {
		return new ResponseEntity<List<CustomerDeliveryAddress>>(
				custMasterService.getAllDeliveryAddressByCustomerId(customerId), HttpStatus.OK);
	}

	@PostMapping("/getDealersByCustomerCategory/{customerCategory}")
	public ResponseEntity<List<LoadOptionsDto>> getDealersByCustomerCategory(@PathVariable String customerCategory) {
		return new ResponseEntity<List<LoadOptionsDto>>(
				custMasterService.getDealersByCustomerCategory(customerCategory), HttpStatus.OK);
	}

	@PostMapping("/getKycDocumentsByCustomerType/{customerType}")
	public ResponseEntity<List<KycDocumentList>> getKycDocumentsByCustomerType(@PathVariable String customerType) {
		return new ResponseEntity<List<KycDocumentList>>(custMasterService.getKycDocumentsByCustomerType(customerType),
				HttpStatus.OK);
	}
}

//package com.rytways.controller;
//
//import java.util.List;
//import java.util.Optional;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.rytways.dto.LoadOptionsDto;
//import com.rytways.dto.LoadOptionsStringDto;
//import com.rytways.model.CustomerMaster;
//import com.rytways.model.DispatchDetails;
//import com.rytways.model.OrderMaster;
//import com.rytways.model.ProductMaster;
//import com.rytways.repository.CustomerRepository;
//import com.rytways.service.CustomerMasterService;
//
//
//@RestController
//@RequestMapping("/customerMaster")
//public class CustomerMasterController {
//
//	@Autowired
//	private CustomerRepository custMasterRepo;
//	
//	private final CustomerMasterService custMasterService;
//	
//	@Autowired
//	public CustomerMasterController (CustomerMasterService custMasterService) {
//		this.custMasterService = custMasterService;
//	}
//	
//
//	
//	@PostMapping("/create")
//    public ResponseEntity<CustomerMaster> createCustomer(@RequestBody CustomerMaster customer){
//	 
//	 	String isSaved = "";
//	 
//	 	customer = custMasterService.saveCustDetails(customer);
//       
//        return new ResponseEntity<>(customer,HttpStatus.OK);
//    }
//	
//	
//	
//	@GetMapping("/customerMaster")
//    public ResponseEntity <List<CustomerMaster>> listCustomers(){
//	 
//	 
//	 
//	 	List<CustomerMaster> customers=custMasterRepo.findAll();
//       
//        return new ResponseEntity<>(customers,HttpStatus.OK);
//    }
//
//	 		 	
//		@GetMapping("/loadCustomerOptions")
//	    public ResponseEntity <List<LoadOptionsDto>> loadCustomerOptions(){
//		 		 	
//		 
//		 	List<LoadOptionsDto> customers=custMasterService.loadCustomerOptions();
//	       
//	        return new ResponseEntity<>(customers,HttpStatus.OK);
//	    } 
//		@GetMapping("/loadDirectCustomerOptions")
//	    public ResponseEntity <List<LoadOptionsDto>> loadDirectCustomerOptions(){
//		 		 	
//		 
//		 	List<LoadOptionsDto> customers=custMasterService.loadDirectCustomerOptions();
//	       
//	        return new ResponseEntity<>(customers,HttpStatus.OK);
//	    } 
//		
//		@GetMapping("/loadDealerOptions")
//	    public ResponseEntity <List<LoadOptionsDto>> loadConsigneeOptions(){
//		 		 	
//		 
//		 	List<LoadOptionsDto>consignees=custMasterService.loadConsigneeOptions();
//	       
//	        return new ResponseEntity<>(consignees,HttpStatus.OK);
//	    } 
//		
//
//		
//		@GetMapping("/listCustomerByConsignee/{id}")
//	    public ResponseEntity <List<LoadOptionsDto>> listCustomerByConsigneeID(@PathVariable("id")Long id){
//		 		 	
//		    String customerType="'Customer";
//		 	
//		    List<LoadOptionsDto>consignees=custMasterService.listCustomerByConsigneeID(id,customerType);
//	       
//	        return new ResponseEntity<>(consignees,HttpStatus.OK);
//	    } 
//		
//
//		@GetMapping("/{id}")
//	    public ResponseEntity <CustomerMaster> findCustomerById(@PathVariable Long id){
//		 		 	
//			 Optional<CustomerMaster> findCustomerById = custMasterService.findCustomerById(id);
//
//		        return findCustomerById
//		                .map(customerMaster -> new ResponseEntity<>(customerMaster, HttpStatus.OK))
//		                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
//	    } 
//		
//		
//		@GetMapping("/loadDealerAndDirectOptions")
//	    public ResponseEntity <List<LoadOptionsDto>> loadDealerAndDirectCustOpt(){
//		 		 	
//		 
//		 	List<LoadOptionsDto>consignees=custMasterService.loadDealerAndDirectCustOptions();
//	       
//	        return new ResponseEntity<>(consignees,HttpStatus.OK);
//	    } 
//		
//		 @PostMapping("/listByDearlerAndDirectId")
//		  public ResponseEntity<List<LoadOptionsDto>> listBydealer(@RequestBody CustomerMaster customerMaster) {
//		      Long dealerId = customerMaster.getDealerId();
//		      List<LoadOptionsDto> customerlsList = custMasterService.findByDealerId(dealerId);
//		      return new ResponseEntity<>(customerlsList, HttpStatus.OK);
//		  }
//
//
//	/*	 @GetMapping("/listCustomerByConsignee/{id}") 
//			public ResponseEntity<List<LoadOptionsDto>> listCustomerByConsigneeID(@PathVariable("id") Long id) {
//			    List<String> customerTypes = Arrays.asList("Consignee", "Direct Customer");
//			    List<LoadOptionsDto> consignees = custMasterService.listCustomerByConsigneeID(id, customerTypes);
//			    
//			    if (consignees.isEmpty()) {
//			        System.out.println("No customers found for dealer ID: " + id);
//			    }
//			    return new ResponseEntity<>(consignees, HttpStatus.OK);
//			} */
//
//
//}
