package com.rytways.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.rytways.helper.NumberToWords;
import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.ManageProjectEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.model.ProjectProposalItemEntity;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.ManageProjectRepo;
import com.rytways.repository.PaymentDetailsRepo;
import com.rytways.repository.ProjectProposalItemRepo;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;

@Service
public class ManageProjectService {

	@Autowired
	ManageProjectRepo repo;
	@Autowired
	NumberToWords numberToWords;
	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	private InvoiceHeaderService invoiceHeaderService;
	@Autowired
	PaymentDetailsRepo paymentRepo;
	@Autowired
	private ProjectProposalItemRepo itemRepo;
	@Value("${upload.path}")
	private String uploadPath;

	public List<ManageProjectEntity> getall() {

		return repo.findAll();
	}

	public ManageProjectEntity create(ManageProjectEntity project) {
		if (project.getProjectEnquiryDate() != null) {
			project.setQuatationReferenceNo(generateQuotationReference(project.getProjectEnquiryDate()));
		}

		return repo.save(project);
	}

	public void delete(long id) {
		repo.deleteById(id);
	}

	public PaymentDetailsEntity createBill(Long projectId, Long invoiceHeaderId, BigDecimal utilizedAmount) {
//		invoiceHeaderRepo.findById(invoiceHeaderId).get().get;

		ManageProjectEntity project = repo.findById(projectId)
				.orElseThrow(() -> new RuntimeException("Project not found with this id:" + projectId));

		project.setInvoiceHeaderId(invoiceHeaderId);
		repo.save(project);
		PaymentDetailsEntity payment = paymentRepo.findByInvoiceHeader_InvoiceHeaderId(invoiceHeaderId);

//		a.compareTo(b) >= 0----a>=b...==0,,,a=b...<0..a<b

		BigDecimal currentUtilized = (payment.getUtilizedAmount() != null) ? payment.getUtilizedAmount()
				: BigDecimal.ZERO;
		BigDecimal newTotalUtilized = currentUtilized.add(utilizedAmount);

		if (newTotalUtilized.compareTo(payment.getGrossAmount()) <= 0) {
			payment.setUtilizedAmount(newTotalUtilized);
			paymentRepo.save(payment);
		} else {
			System.out.println("utilized amount is greter than gross amount");
			throw new RuntimeException("Utilized amount exceeds Gross Amount!");
		}
		return payment;
	}

	public List<Map<String, Object>> getBill(Long projectId) {
		InvoiceHeaderEntity invoiceHeader = repo.findById(projectId).get().getInvoiceHeader();
		PaymentDetailsEntity payment = paymentRepo
				.findByInvoiceHeader_InvoiceHeaderId(invoiceHeader.getInvoiceHeaderId());
		Map<String, Object> map = new HashMap<>();
		map.put("invoiceHeader", invoiceHeader);
		map.put("paymentDetails", payment);
		List listBill = new ArrayList<>();
		listBill.add(map);
		return listBill;

	}

	public ManageProjectEntity renewalProjectAmc(Long projectId, LocalDate amcStartDate, LocalDate renewalDate,
			LocalDate amcEndDate, Double projectValueNew) {
		ManageProjectEntity project = repo.findById(projectId)
				.orElseThrow(() -> new RuntimeException("Project not found with this id:" + projectId));
		project.setProjectStartDate(amcStartDate);
		project.setProjectEndDate(amcEndDate);
		project.setProjectValue(projectValueNew);
		project.setRenewalDate(renewalDate);

		if (renewalDate != null) {
			String newQuotationRef = generateQuotationReference(renewalDate);

			project.setQuatationReferenceNo(newQuotationRef);
		}
		return repo.save(project);
	}

	public ManageProjectEntity update(Long id, ManageProjectEntity req) {

		ManageProjectEntity existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Project not found"));

		existing.setProjectEnquiryDate(req.getProjectEnquiryDate());
		existing.setProjectName(req.getProjectName());
		existing.setProjectDescription(req.getProjectDescription());
		existing.setProjectValue(req.getProjectValue());
		existing.setInvoicedAmount(req.getInvoicedAmount());
		existing.setProjectStartDate(req.getProjectStartDate());
		existing.setProjectEndDate(req.getProjectEndDate());

		existing.setCustomerId(req.getCustomerId());
		existing.setProjectCategoryId(req.getProjectCategoryId());
		existing.setProjectTypeId(req.getProjectTypeId());
		existing.setStatusId(req.getStatusId());

		return repo.save(existing);
	}

	public ManageProjectEntity addScopeOfWork(Long id, String scopeOfWork) {

		ManageProjectEntity project = repo.findById(id)
				.orElseThrow(() -> new RuntimeException("Project not found with id: " + id));

		project.setScopeOfWork(scopeOfWork);

		return repo.save(project);
	}

	public ManageProjectEntity addPaymentTerms(Long id, String paymentTerms) {

		ManageProjectEntity project = repo.findById(id)
				.orElseThrow(() -> new RuntimeException("Project not found with id: " + id));

		project.setPaymentTerms(paymentTerms);

		return repo.save(project);
	}

	public ManageProjectEntity addNotes(Long id, String notes) {

		ManageProjectEntity project = repo.findById(id)
				.orElseThrow(() -> new RuntimeException("Project not found with id: " + id));

		project.setNotes(notes);

		return repo.save(project);
	}

//	public ResponseEntity<byte[]> generateProposalPdf(@PathVariable Long projectId) {
//		try {
//			ManageProjectEntity project = repo.findById(projectId)
//					.orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));
//
//			List<ProjectProposalItemEntity> items = itemRepo.getItemsByProjectId(projectId);
//
//			Map<String, Object> parameters = new HashMap<>();
//			parameters.put("projectName", project.getProjectName());
//			parameters.put("customerName", project.getCustomer().getCustomerName());
//			parameters.put("emailId", "lakshmie@rytways.com");
//			parameters.put("url", "www.rytways.com");
//			parameters.put("proposalDate", new Date());
//			parameters.put("scopeOfWork", project.getScopeOfWork());
//
//			JRBeanCollectionDataSource itemDataSource = new JRBeanCollectionDataSource(items);
//			
//			
//			parameters.put("ItemDataSource", itemDataSource);
//			InputStream report1 = getClass().getResourceAsStream("static/project_proposal_1.jrxml");
//			InputStream report2 = getClass().getResourceAsStream("static/project_proposal_2.jrxml");
//			InputStream report3 = getClass().getResourceAsStream("static/project_proposal_3.jrxml");
//
//			JasperReport jasperReport1 = JasperCompileManager.compileReport(report1);
//			JasperReport jasperReport2 = JasperCompileManager.compileReport(report2);
//			JasperReport jasperReport3 = JasperCompileManager.compileReport(report3);
//
//			JasperPrint print1 = JasperFillManager.fillReport(jasperReport1, parameters, new JREmptyDataSource());
//			JasperPrint print2 = JasperFillManager.fillReport(jasperReport2, parameters, new JREmptyDataSource());
//			JasperPrint print3 = JasperFillManager.fillReport(jasperReport3, parameters, itemDataSource);
//
//			List<JasperPrint> prints = Arrays.asList(print1, print2, print3);
//
//			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//			JRPdfExporter exporter = new JRPdfExporter();
//			exporter.setExporterInput(SimpleExporterInput.getInstance(prints));
//			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
//			exporter.exportReport();
//
//			return ResponseEntity.ok()
//					.header(HttpHeaders.CONTENT_DISPOSITION,
//							"attachment; filename=Proposal_" + project.getProjectName() + ".pdf")
//					.contentType(MediaType.APPLICATION_PDF).body(outputStream.toByteArray());
//
//		} catch (Exception e) {
//			return ResponseEntity.internalServerError().build();
//		}
//	}

	public ResponseEntity<byte[]> generateProposalPdf(Long projectId) {
		try {
			ManageProjectEntity project = repo.findById(projectId)
					.orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));

			List<ProjectProposalItemEntity> items = itemRepo.findAll().stream()
					.filter(i -> i.getProjectId().equals(projectId)).collect(Collectors.toList());

			Map<String, Object> parameters = new HashMap<>();
			parameters.put("projectName", project.getProjectName().toUpperCase());
			parameters.put("customerName",
					project.getCustomer() != null ? project.getCustomer().getCustomerName().toUpperCase() : "");
			parameters.put("emailId", "lakshmie@rytways.com");
			parameters.put("url", "www.rytways.com");
			parameters.put("proposalDate", new Date());
			parameters.put("scopeOfWork", project.getScopeOfWork());
//			parameters.put("paymentTerms", " Payment");
			parameters.put("quotationRefNo", project.getQuatationReferenceNo());
			parameters.put("taxesTerms", project.getTaxesAndDuties());
			parameters.put("orderTerms", project.getOrders());
			parameters.put("paymentTerms", project.getPaymentTerms());
			parameters.put("cancellationTerms", project.getCancellation());
			parameters.put("notes", project.getNotes());

			double totalAmount = items.stream().mapToDouble(ProjectProposalItemEntity::getAmount).sum();

			String totalInWords = NumberToWords.convertAmount(totalAmount);

			parameters.put("totalInWords", totalInWords);
			byte[] logoBytes = null;

			InputStream logoStream = getClass().getResourceAsStream("/static/logo.png");
			InputStream logoStream2 = getClass().getResourceAsStream("/static/logo.png");
			InputStream logoStream3 = getClass().getResourceAsStream("/static/logo.png");
			InputStream logoStream4 = getClass().getResourceAsStream("/static/logo.png");

			parameters.put("logo1", logoStream2);
			parameters.put("logo2", logoStream3);
			parameters.put("logo3", logoStream4);
//			InputStream logoStream2 = getClass().getResourceAsStream("/static/logo.png");
//			parameters.put("logoImage1", logoStream2);
			if (logoStream != null) {
				parameters.put("logoImage", logoStream);
			} else {

				System.out.println("  logo.png not found in /static/");
			}

			JRBeanCollectionDataSource itemDataSource = new JRBeanCollectionDataSource(items);
			parameters.put("ItemDataSource", itemDataSource);

			InputStream report1 = getClass().getResourceAsStream("/static/project_proposal_1.jrxml");
			InputStream report2 = getClass().getResourceAsStream("/static/project_proposal_2.jrxml");
			InputStream report3 = getClass().getResourceAsStream("/static/project_proposal_3.jrxml");

			JasperReport jasperReport1 = JasperCompileManager.compileReport(report1);
			JasperReport jasperReport2 = JasperCompileManager.compileReport(report2);
			JasperReport jasperReport3 = JasperCompileManager.compileReport(report3);

			JasperPrint print1 = JasperFillManager.fillReport(jasperReport1, parameters, new JREmptyDataSource());
			JasperPrint print2 = JasperFillManager.fillReport(jasperReport2, parameters, new JREmptyDataSource());
			JasperPrint print3 = JasperFillManager.fillReport(jasperReport3, parameters, new JREmptyDataSource());

			List<JasperPrint> prints = Arrays.asList(print1, print2, print3);

			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			JRPdfExporter exporter = new JRPdfExporter();
			exporter.setExporterInput(SimpleExporterInput.getInstance(prints));
			exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));
			exporter.exportReport();

			byte[] pdfBytes = outputStream.toByteArray();

			File directory = new File(uploadPath);
			if (!directory.exists()) {
				directory.mkdirs();
			}

			String safeProjectName = project.getProjectName().replaceAll("\\s+", "_");
			String fileName = "Proposal_" + safeProjectName + ".pdf";
			File serverFile = new File(directory, fileName);

			try (FileOutputStream fos = new FileOutputStream(serverFile)) {
				fos.write(pdfBytes);
			}

			return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
					.contentType(MediaType.APPLICATION_PDF).body(pdfBytes);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.internalServerError().build();
		}
	}

	public String generateQuotationReference(LocalDate enquiryDate) {

		int year = enquiryDate.getYear();
		int month = enquiryDate.getMonthValue();

		int startYear;
		int endYear;

		if (month >= 4) {
			startYear = year;
			endYear = year + 1;
		} else {
			startYear = year - 1;
			endYear = year;
		}

		String financialYear = "" + startYear + endYear;

		ManageProjectEntity lastProject = repo
				.findTopByQuatationReferenceNoStartingWithOrderByQuatationReferenceNoDesc(financialYear);

		int nextSeq = 1;

		if (lastProject != null && lastProject.getQuatationReferenceNo() != null) {
			String lastRef = lastProject.getQuatationReferenceNo();

			String seq = lastRef.substring(lastRef.lastIndexOf("-") + 1);
			nextSeq = Integer.parseInt(seq) + 1;
		}

		return financialYear + "-" + String.format("%03d", nextSeq);
	}

}
