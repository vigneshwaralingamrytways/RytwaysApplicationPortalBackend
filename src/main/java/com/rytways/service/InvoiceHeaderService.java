package com.rytways.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.helper.NumberToWords;
import com.rytways.model.CompanyBankAccountsEntity;
import com.rytways.model.InvoiceDetailsEntity;
import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.MakePaymentEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.repository.CompanyBankAccountsRepository;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.MakePaymentRepo;
import com.rytways.repository.ManageExpenseRepo;
import com.rytways.repository.PaymentDetailsRepo;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
@Transactional
public class InvoiceHeaderService {

	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	ManageExpenseRepo expenseRepo;

	@Autowired
	PaymentDetailsRepo paymentDetailsRepo;
	@Autowired
	PaymentDetailsService paymentDetailsService;
	@Autowired
	MakePaymentRepo makePaymentRepo;

	@Autowired
	NumberToWords numberToWords;

	@Autowired
	CompanyBankAccountsRepository companyBankAccountsRepo;

	public List<InvoiceHeaderEntity> getAllInvoiceHeader() {
		return invoiceHeaderRepo.findAll();
	}

	// getall header,Invoicedetails,paymentDetail,makePayment
	public List<Map<String, Object>> getAllInvoiceHeaderByTypeOfHeader(String typeOfHeader) {
		List<InvoiceHeaderEntity> listOfData = invoiceHeaderRepo.findByTypeOfInvoiceHeader(typeOfHeader);
//
//		System.out.println(listOfData);
//		return listOfData;
		List<Map<String, Object>> resultList = new ArrayList<>();

		for (InvoiceHeaderEntity header : listOfData) {

			Map<String, Object> map = new HashMap<>();
			Long headerId = header.getInvoiceHeaderId();

//		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(headerId)
//	            .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + headerId));
//		
			map.put("invoiceHeader", header);
			map.put("invoiceDetails", header.getInvoiceDetails());
//		PaymentDetailsEntity paymentDetails = paymentDetailsRepo.findByInvoiceHeaderId(headerId)
//	            .orElse(null);
			PaymentDetailsEntity paymentDetails = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(headerId);
//					.orElseThrow(() -> new RuntimeException("Payment Details not found for header id: " + headerId));

//			PaymentDetailsEntity paymentDetails = null;
//
//			if (paymentList != null && !paymentList.isEmpty()) {
//				paymentDetails = paymentList.get(0);
//			}
			map.put("paymentDetails", paymentDetails);
			String type = header.getTypeOfInvoiceHeader();
			List<MakePaymentEntity> paymentHistory = makePaymentRepo.findByReferenceIdAndPaymentType(headerId, type);

//			for(MakePaymentEntity p:paymentHistory) {
//				p.setNetTotal(paymentDetails.getNetTotal());
//			}
//			map.put("makePayment", paymentHistory);
			MakePaymentEntity latestPayment = null;

			if (!paymentHistory.isEmpty()) {
				latestPayment = paymentHistory.get(paymentHistory.size() - 1);
				latestPayment.setNetTotal(paymentDetails.getNetTotal());
			}
			map.put("makePayment", latestPayment);

			String paymentStatus = "Not Received";
			BigDecimal netTotal = paymentDetails.getNetTotal() != null ? paymentDetails.getNetTotal() : BigDecimal.ZERO;
			BigDecimal balance = netTotal;
			if (latestPayment != null && latestPayment.getBalanceAmount() != null) {
				balance = latestPayment.getBalanceAmount();
			}
			if (netTotal.compareTo(BigDecimal.ZERO) > 0) {
				if (balance.compareTo(BigDecimal.ZERO) <= 0) {
					paymentStatus = "Received";
				} else if (balance.compareTo(netTotal) < 0) {
					paymentStatus = "Partly Received";
				}

			}
			map.put("status", paymentStatus);
			resultList.add(map);
		}
		return resultList;
	}

	public InvoiceHeaderEntity createInvoiceHeader(InvoiceHeaderEntity header) {

//		if (header.getInvoiceDetails() != null) {
//			header.getInvoiceDetails().forEach(d -> d.setInvoiceHeader(header));
//		}
//
//		if (header.getPaymentDetails() != null) {
//			header.getPaymentDetails().forEach(p -> p.setInvoiceHeader(header));
//		}

		String type = header.getTypeOfInvoiceHeader();
		if (type != null) {
			if (type.equalsIgnoreCase("SALES")) {
				header.setSupplier(null);
				header.setSupplierId(null);
			} else if (type.equalsIgnoreCase("PURCHASE")) {
				header.setCustomer(null);
				header.setCustomerId(null);
			}
		}
		if (header.getStatusId() == 0) {
			header.setStatusId(13L);
		}

		if (invoiceHeaderRepo.existsByInvoiceNo(header.getInvoiceNo())) {
			throw new RuntimeException("Invoice Number '" + header.getInvoiceNo() + "' already exists.");
		}
		return invoiceHeaderRepo.save(header);

	}

	public String deleteInvoiceHeader(Long invoiceHeaderid) {
//		paymentDetailsRepo.delete
		InvoiceHeaderEntity existing = invoiceHeaderRepo.findById(invoiceHeaderid)
				.orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceHeaderid));

//		existing.getp

//		Optional<PaymentDetailsEntity> payment = paymentDetailsService.getPaymentByInvoiceHeaderId(id);

		PaymentDetailsEntity payments = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(invoiceHeaderid);
//		if (!payments.isEmpty()) {

		paymentDetailsRepo.deleteById(payments.getPaymentDetailsId());
//		}

		invoiceHeaderRepo.deleteById(invoiceHeaderid);
		return "invoice header is deleted id:" + invoiceHeaderid;
	}

	public InvoiceHeaderEntity updateInvoiceHeader(Long invoiceHeaderid, InvoiceHeaderEntity invoiceHeader) {
		InvoiceHeaderEntity existing = invoiceHeaderRepo.findById(invoiceHeaderid)
				.orElseThrow(() -> new RuntimeException("Invoice not found with id: " + invoiceHeaderid));

		existing.setInvoiceNo(invoiceHeader.getInvoiceNo());
		existing.setSupplierId(invoiceHeader.getSupplierId());
		existing.setInvoiceDate(invoiceHeader.getInvoiceDate());
		existing.setPoNo(invoiceHeader.getPoNo());
		existing.setPoDate(invoiceHeader.getPoDate());
		existing.setTermOfDelivery(invoiceHeader.getTermOfDelivery());
		existing.setTypeOfInvoiceHeader(invoiceHeader.getTypeOfInvoiceHeader());

		String type = invoiceHeader.getTypeOfInvoiceHeader();

		if (type != null) {
			if (type.equalsIgnoreCase("SALES")) {
				existing.setSupplier(null);
				existing.setSupplierId(null);
				existing.setCustomerId(invoiceHeader.getCustomerId());

			} else if (type.equalsIgnoreCase("PURCHASE")) {
				existing.setCustomer(null);
				existing.setCustomerId(null);
				existing.setSupplierId(invoiceHeader.getSupplierId());
			}
		}
		return invoiceHeaderRepo.save(existing);

	}

	public byte[] genretaepdf(Long invoiceHeaderId) throws Exception {

		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(invoiceHeaderId)
				.orElseThrow(() -> new RuntimeException("Invoice not found"));

		String gstNo = header.getCustomer().getGstNo();
		String panNo = header.getCustomer().getPanNo();
		String companyName = header.getCustomer().getCustomerName();

		String stateName = "";
		if (header.getCustomer() != null && header.getCustomer().getState() != null) {
			stateName = header.getCustomer().getState().getStateName();
		}
		boolean isSameState = "tamilnadu".equalsIgnoreCase(stateName) || "tn".equalsIgnoreCase(stateName);

		double commonTaxRate = 0.0;
		if (header.getInvoiceDetails() != null && !header.getInvoiceDetails().isEmpty()) {
			Double firstItemTax = header.getInvoiceDetails().get(0).getTax();
			commonTaxRate = (firstItemTax != null) ? firstItemTax : 0.0;
		}

		PaymentDetailsEntity payment = paymentDetailsService.calculateSummary(invoiceHeaderId);

		InputStream reportStream = getClass().getResourceAsStream("/static/Invoice.jrxml");
		InputStream logoStream = getClass().getResourceAsStream("/static/rytways.png");
		InputStream stampStream = getClass().getResourceAsStream("/static/stamp.png");
		JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

		Map<String, Object> parameters = new HashMap<>();
		parameters.put("logoImage", logoStream);

		parameters.put("stampImage", stampStream);

		parameters.put("invoiceNo", header.getInvoiceNo());
//	        parameters.put("date", header.getInvoiceDate());

		if (header.getInvoiceDate() != null) {

			parameters.put("date", java.sql.Date.valueOf(header.getInvoiceDate()));
		} else {
			parameters.put("date", new java.util.Date());
		}
		parameters.put("orderNo", header.getPoNo() != null ? String.valueOf(header.getPoNo()) : "");

		if (header.getCustomer() != null) {
			parameters.put("customerName", header.getCustomer().getCustomerName());
			parameters.put("address", header.getCustomer().getAddress() + ", " + header.getCustomer().getCity());
			parameters.put("phoneNo", header.getCustomer().getContactNo());
			parameters.put("officialEmailId", header.getCustomer().getEmail());
			parameters.put("gstinNo", header.getCustomer().getGstNo());
			parameters.put("panNo", header.getCustomer().getPanNo());

			parameters.put("stateName", stateName);
		}

		if (payment != null) {

			if (isSameState) {

				parameters.put("cgst", (commonTaxRate / 2) + "%");
				parameters.put("sgst", (commonTaxRate / 2) + "%");
				parameters.put("igst", "0%");
			} else {
				parameters.put("cgst", "0%");
				parameters.put("sgst", "0%");
				parameters.put("igst", commonTaxRate + "%");
			}

			parameters.put("sGstAmount", String.valueOf(payment.getSgst()));
			parameters.put("cGstAmount", String.valueOf(payment.getCgst()));
			parameters.put("iGstAmount", String.valueOf(payment.getIgst()));

			parameters.put("totalGstAmount", String.valueOf(payment.getNetTotal()));
			parameters.put("totalGst", String.valueOf(payment.getTotalGst()));
			parameters.put("advance", String.valueOf(payment.getAdvance()));
			parameters.put("balanceAmount", String.valueOf(payment.getBalanceAmount()));
			parameters.put("amountInWords",
					"Rs. " + numberToWords.convertToWords(payment.getNetTotal().longValue()) + " Only");
		}

		List<CompanyBankAccountsEntity> bankAccounts = companyBankAccountsRepo
				.findByCustomer_CustomerId(header.getCustomer().getCustomerId());

		if (!bankAccounts.isEmpty()) {

			CompanyBankAccountsEntity bankDetails = bankAccounts.get(0);
			System.out.println("DEBUG: Bank Name: " + bankDetails.getBankName());
			System.out.println("check all bank details" + bankDetails.getBankName() + bankDetails.getAccountNo()
					+ bankDetails.getIfscCode());
			parameters.put("bankName", bankDetails.getBankName() != null ? bankDetails.getBankName() : "");
			parameters.put("accountNo", bankDetails.getAccountNo() != null ? bankDetails.getAccountNo() : "");
			parameters.put("ifscCode", bankDetails.getIfscCode() != null ? bankDetails.getIfscCode() : "");
//			parameters.put("companyName", header.getCustomer().getCustomerName());

		} else {
			System.out.println("bank account is empty");
		}

		List<Map<String, Object>> tableData = header.getInvoiceDetails().stream().map(detail -> {
			Map<String, Object> map = new HashMap<>();
			map.put("sacCode", detail.getSacCode());
			map.put("description", detail.getItemDescription());
			map.put("amount", String.valueOf(detail.getNetTotal()));
			return map;
		}).collect(Collectors.toList());

		JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(tableData);
//table contensts
		parameters.put("tableData", dataSource);
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
				new net.sf.jasperreports.engine.JREmptyDataSource());

		return JasperExportManager.exportReportToPdf(jasperPrint);

	}

	public ByteArrayInputStream generateExcel() throws IOException {

		List<InvoiceHeaderEntity> salesList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("SALES");

		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet("INVOICE BILL");

			String[] columns = { "S.No", "Invoice Date", "Invoice No.", "Customer Name", "GST No", "Gross", "CGST",
					"SGST", "IGST", "Total GST" };

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < columns.length; i++) {
				headerRow.createCell(i).setCellValue(columns[i]);
			}

			int rowIdx = 1;
			int sNo = 1;

			double totalCGST = 0, totalSGST = 0, totalIGST = 0;
			double totalGross = 0;

			for (InvoiceHeaderEntity invoice : salesList) {

				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(sNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());
				row.createCell(3)
						.setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getCustomerName() : "");
				row.createCell(4).setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getGstNo() : "");

				double gross = 0, gst = 0;
//				double totalGross = 0;

				PaymentDetailsEntity paymentOpt = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());

				gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
				gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);
				totalGross += gross;
				totalCGST += cgst;
				totalSGST += sgst;
				totalIGST += igst;
			}

			Row totalRow = sheet.createRow(rowIdx + 1);
			totalRow.createCell(4).setCellValue("Total");
			totalRow.createCell(5).setCellValue(totalGross);
			totalRow.createCell(6).setCellValue(totalCGST);
			totalRow.createCell(7).setCellValue(totalSGST);
			totalRow.createCell(8).setCellValue(totalIGST);
			totalRow.createCell(9).setCellValue(totalCGST + totalSGST + totalIGST);

			workbook.write(out);
			return new ByteArrayInputStream(out.toByteArray());
		}
	}

	public ByteArrayInputStream generatePurchaseExcel() throws IOException {

		List<InvoiceHeaderEntity> purchaseList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("PURCHASE");

		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet("PURCHASE BILL");

			String[] columns = { "S.No", "Invoice Date", "Invoice No.", "Supplier Name", "GST No", "Gross", "CGST",
					"SGST", "IGST", "Total GST" };

			Row headerRow = sheet.createRow(0);
			for (int i = 0; i < columns.length; i++) {
				headerRow.createCell(i).setCellValue(columns[i]);
			}

			int rowIdx = 1;
			int sNo = 1;

			double totalGross = 0;
			double totalCGST = 0, totalSGST = 0, totalIGST = 0;

			for (InvoiceHeaderEntity invoice : purchaseList) {

				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(sNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());

				String supplierName = invoice.getSupplier() != null ? invoice.getSupplier().getSupplierName() : "";
				String supplierGst = invoice.getSupplier() != null ? invoice.getSupplier().getGstNo() : "";

				row.createCell(3).setCellValue(supplierName);
				row.createCell(4).setCellValue(supplierGst);

				double gross = 0, gst = 0;

//				Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
//						.findByInvoiceHeaderId(invoice.getInvoiceHeaderId());
//
//				if (paymentOpt.isPresent()) {
//					PaymentDetailsEntity p = paymentOpt.get();
//					gross = p.getGrossAmount() != null ? p.getGrossAmount().doubleValue() : 0;
//					gst = p.getTotalGst() != null ? p.getTotalGst().doubleValue() : 0;
//				}

				PaymentDetailsEntity paymentOpt = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());

				gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
				gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);

				totalGross += gross;
				totalCGST += cgst;
				totalSGST += sgst;
				totalIGST += igst;
			}

			Row totalRow = sheet.createRow(rowIdx + 1);
			totalRow.createCell(4).setCellValue("Total");
			totalRow.createCell(5).setCellValue(totalGross);
			totalRow.createCell(6).setCellValue(totalCGST);
			totalRow.createCell(7).setCellValue(totalSGST);
			totalRow.createCell(8).setCellValue(totalIGST);
			totalRow.createCell(9).setCellValue(totalCGST + totalSGST + totalIGST);

			workbook.write(out);
			return new ByteArrayInputStream(out.toByteArray());
		}
	}

	public List<PaymentDetailsEntity> getGstReportSummary() {

		PaymentDetailsEntity totalSales = calculateGstTotal("SALES", "Total Sales");

		PaymentDetailsEntity totalPurchase = calculateGstTotal("PURCHASE", "Total Purchase");

		PaymentDetailsEntity netGst = new PaymentDetailsEntity();
		netGst.setTypeofPaymentDetails("Net GST");

		netGst.setCgst(totalSales.getCgst().subtract(totalPurchase.getCgst()));
		netGst.setSgst(totalSales.getSgst().subtract(totalPurchase.getSgst()));
		netGst.setIgst(totalSales.getIgst().subtract(totalPurchase.getIgst()));

		netGst.setTotalGst(netGst.getCgst().add(netGst.getSgst()).add(netGst.getIgst()));

		List<PaymentDetailsEntity> result = new ArrayList<>();
		result.add(totalSales);
		result.add(totalPurchase);
		result.add(netGst);

		return result;
	}

	private PaymentDetailsEntity calculateGstTotal(String type, String label) {

		List<PaymentDetailsEntity> list = paymentDetailsRepo.findByTypeofPaymentDetails(type);

		BigDecimal cgst = BigDecimal.ZERO;
		BigDecimal sgst = BigDecimal.ZERO;
		BigDecimal igst = BigDecimal.ZERO;

		for (PaymentDetailsEntity p : list) {
			if (p.getCgst() != null)
				cgst = cgst.add(p.getCgst());
			if (p.getSgst() != null)
				sgst = sgst.add(p.getSgst());
			if (p.getIgst() != null)
				igst = igst.add(p.getIgst());
		}

		PaymentDetailsEntity summary = new PaymentDetailsEntity();
		summary.setTypeofPaymentDetails(label);
		summary.setCgst(cgst);
		summary.setSgst(sgst);
		summary.setIgst(igst);
		summary.setTotalGst(cgst.add(sgst).add(igst));

		return summary;
	}

	public ByteArrayInputStream generateCombinedGstExcel() throws IOException {

		List<InvoiceHeaderEntity> salesList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("SALES");
		List<InvoiceHeaderEntity> purchaseList = invoiceHeaderRepo.findByTypeOfInvoiceHeader("PURCHASE");

		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.createSheet("GST REPORT");
			int rowIdx = 0;

			sheet.createRow(rowIdx++).createCell(0).setCellValue("INVOICE BILL");

			String[] columns = { "S.No", "Invoice Date", "Invoice No.", "Customer Name", "GST No", "Gross", "CGST",
					"SGST", "IGST", "Total GST" };

			Row headerRow = sheet.createRow(rowIdx++);
			for (int i = 0; i < columns.length; i++) {
				headerRow.createCell(i).setCellValue(columns[i]);
			}

			int sNo = 1;
			double salesGross = 0, salesCGST = 0, salesSGST = 0, salesIGST = 0, salesTotalGST = 0;

			for (InvoiceHeaderEntity invoice : salesList) {
				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(sNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());
				row.createCell(3)
						.setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getCustomerName() : "");
				row.createCell(4).setCellValue(invoice.getCustomer() != null ? invoice.getCustomer().getGstNo() : "");

				double gross = 0, gst = 0;
//				Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
//						.findByInvoiceHeaderId(invoice.getInvoiceHeaderId());
//
//				if (paymentOpt.isPresent()) {
//					PaymentDetailsEntity p = paymentOpt.get();
//					gross = p.getGrossAmount() != null ? p.getGrossAmount().doubleValue() : 0;
//					gst = p.getTotalGst() != null ? p.getTotalGst().doubleValue() : 0;
//				}
				PaymentDetailsEntity paymentOpt = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());

				gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
				gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);

				salesGross += gross;
				salesCGST += cgst;
				salesSGST += sgst;
				salesIGST += igst;
				salesTotalGST += gst;
			}

			Row salesTotalRow = sheet.createRow(rowIdx++);
			salesTotalRow.createCell(4).setCellValue("Total");
			salesTotalRow.createCell(5).setCellValue(salesGross);
			salesTotalRow.createCell(6).setCellValue(salesCGST);
			salesTotalRow.createCell(7).setCellValue(salesSGST);
			salesTotalRow.createCell(8).setCellValue(salesIGST);
			salesTotalRow.createCell(9).setCellValue(salesTotalGST);

			rowIdx++;

			sheet.createRow(rowIdx++).createCell(0).setCellValue("PURCHASE ORDER");

			int pSNo = 1;
			double purGross = 0, purCGST = 0, purSGST = 0, purIGST = 0, purTotalGST = 0;

			for (InvoiceHeaderEntity invoice : purchaseList) {
				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(pSNo++);
				row.createCell(1)
						.setCellValue(invoice.getInvoiceDate() != null ? invoice.getInvoiceDate().toString() : "");
				row.createCell(2).setCellValue(invoice.getInvoiceNo());
				row.createCell(3)
						.setCellValue(invoice.getSupplier() != null ? invoice.getSupplier().getSupplierName() : "");
				row.createCell(4).setCellValue(invoice.getSupplier() != null ? invoice.getSupplier().getGstNo() : "");

				double gross = 0, gst = 0;
//				Optional<PaymentDetailsEntity> paymentOpt = paymentDetailsRepo
//						.findByInvoiceHeaderId(invoice.getInvoiceHeaderId());
//
//				if (paymentOpt.isPresent()) {
//					PaymentDetailsEntity p = paymentOpt.get();
//					gross = p.getGrossAmount() != null ? p.getGrossAmount().doubleValue() : 0;
//					gst = p.getTotalGst() != null ? p.getTotalGst().doubleValue() : 0;
//				}

				PaymentDetailsEntity paymentOpt = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(invoice.getInvoiceHeaderId());

				gross = paymentOpt.getGrossAmount() != null ? paymentOpt.getGrossAmount().doubleValue() : 0;
				gst = paymentOpt.getTotalGst() != null ? paymentOpt.getTotalGst().doubleValue() : 0;

				double cgst = gst / 2;
				double sgst = gst / 2;
				double igst = 0;

				row.createCell(5).setCellValue(gross);
				row.createCell(6).setCellValue(cgst);
				row.createCell(7).setCellValue(sgst);
				row.createCell(8).setCellValue(igst);
				row.createCell(9).setCellValue(gst);

				purGross += gross;
				purCGST += cgst;
				purSGST += sgst;
				purIGST += igst;
				purTotalGST += gst;
			}

			Row purTotalRow = sheet.createRow(rowIdx++);
			purTotalRow.createCell(4).setCellValue("Total");
			purTotalRow.createCell(5).setCellValue(purGross);
			purTotalRow.createCell(6).setCellValue(purCGST);
			purTotalRow.createCell(7).setCellValue(purSGST);
			purTotalRow.createCell(8).setCellValue(purIGST);
			purTotalRow.createCell(9).setCellValue(purTotalGST);

			rowIdx++;

			sheet.createRow(rowIdx++).createCell(0).setCellValue("GST REPORT");

			Row sumSalesRow = sheet.createRow(rowIdx++);
			sumSalesRow.createCell(3).setCellValue("Total Sales");
			sumSalesRow.createCell(5).setCellValue(salesGross);
			sumSalesRow.createCell(6).setCellValue(salesCGST);
			sumSalesRow.createCell(7).setCellValue(salesSGST);
			sumSalesRow.createCell(8).setCellValue(salesIGST);
			sumSalesRow.createCell(9).setCellValue(salesTotalGST);

			Row sumPurRow = sheet.createRow(rowIdx++);
			sumPurRow.createCell(3).setCellValue("Total Purchase");
			sumPurRow.createCell(5).setCellValue(purGross);
			sumPurRow.createCell(6).setCellValue(purCGST);
			sumPurRow.createCell(7).setCellValue(purSGST);
			sumPurRow.createCell(8).setCellValue(purIGST);
			sumPurRow.createCell(9).setCellValue(purTotalGST);

			Row sumNetRow = sheet.createRow(rowIdx++);
			sumNetRow.createCell(3).setCellValue("Net GST");
			sumNetRow.createCell(6).setCellValue(salesCGST - purCGST);
			sumNetRow.createCell(7).setCellValue(salesSGST - purSGST);
			sumNetRow.createCell(8).setCellValue(salesIGST - purIGST);
			sumNetRow.createCell(9).setCellValue(salesTotalGST - purTotalGST);

			workbook.write(out);
			return new ByteArrayInputStream(out.toByteArray());
		}
	}

	@Transactional
	public InvoiceHeaderEntity copyInvoice(Long sourceHeaderId) {

		InvoiceHeaderEntity oldHeader = invoiceHeaderRepo.findById(sourceHeaderId)
				.orElseThrow(() -> new RuntimeException("Invoice not found"));

		InvoiceHeaderEntity newHeader = new InvoiceHeaderEntity();
		newHeader.setInvoiceNo(oldHeader.getInvoiceNo() + " (copy)");
		newHeader.setStatusId(oldHeader.getStatusId());
		newHeader.setCustomerId(oldHeader.getCustomerId());
		newHeader.setInvoiceDate(oldHeader.getInvoiceDate());
		newHeader.setPoNo(oldHeader.getPoNo());
		newHeader.setPoDate(oldHeader.getPoDate());
		newHeader.setTermOfDelivery(oldHeader.getTermOfDelivery());
		newHeader.setTypeOfInvoiceHeader(oldHeader.getTypeOfInvoiceHeader());
		List<InvoiceDetailsEntity> newItems = new ArrayList<>();
		for (InvoiceDetailsEntity item : oldHeader.getInvoiceDetails()) {
			InvoiceDetailsEntity ni = new InvoiceDetailsEntity();
			ni.setItemDescription(item.getItemDescription());
			ni.setQuantity(item.getQuantity());
			ni.setAmount(item.getAmount());
			ni.setTax(item.getTax());
			ni.setSacCode(item.getSacCode());
			ni.setNetTotal(item.getNetTotal());
			ni.setTypeOfInvoiceDetails(item.getTypeOfInvoiceDetails());
			ni.setManageServiceType(item.getManageServiceType());

			ni.setInvoiceHeader(newHeader);
			newItems.add(ni);
		}
		newHeader.setInvoiceDetails(newItems);

		if (oldHeader.getPaymentDetails() != null) {
			PaymentDetailsEntity p = oldHeader.getPaymentDetails();
			PaymentDetailsEntity np = new PaymentDetailsEntity();

			np.setGrossAmount(p.getGrossAmount());
			np.setCgst(p.getCgst());
			np.setSgst(p.getSgst());
			np.setIgst(p.getIgst());
			np.setTotalGst(p.getTotalGst());
			np.setNetTotal(p.getNetTotal());
			np.setAdvance(p.getAdvance());
			np.setBalanceAmount(p.getBalanceAmount());
			np.setUtilizedAmount(p.getUtilizedAmount());
			np.setTypeofPaymentDetails(p.getTypeofPaymentDetails());

			np.setInvoiceHeader(newHeader);
			newHeader.setPaymentDetails(np);
		}

		return invoiceHeaderRepo.save(newHeader);
	}

	public BigDecimal getAllNetTotal(String type) {
//		paymentDetailsRepo.get
		return invoiceHeaderRepo.getTotalByInvoiceType(type);
	}

	public List<Map<String, Object>> getCategoryMonthWiseGrossAmount() {
		List<InvoiceHeaderEntity> invoices = invoiceHeaderRepo.findByTypeOfInvoiceHeader("SALES");
		Map<String, BigDecimal> salesPerfomance = new HashMap<>();
		for (InvoiceHeaderEntity ih : invoices) {

			if (ih.getInvoiceDate() == null || ih.getCustomer() == null
					|| ih.getCustomer().getCustomerCatagory() == null || ih.getPaymentDetails() == null
					|| ih.getPaymentDetails().getGrossAmount() == null) {
				continue;
			}

			String category = ih.getCustomer().getCustomerCatagory().getCustomerCatagory();

			int year = ih.getInvoiceDate().getYear();
			int month = ih.getInvoiceDate().getMonthValue();
			BigDecimal gross = ih.getPaymentDetails().getGrossAmount();

			String key = category + "|" + year + "|" + month;

			if (salesPerfomance.containsKey(key)) {
				BigDecimal oldValue = salesPerfomance.get(key);
				salesPerfomance.put(key, oldValue.add(gross));
			} else {
				salesPerfomance.put(key, gross);
			}
		}
		List<Map<String, Object>> response = new ArrayList<>();
		for (Map.Entry<String, BigDecimal> entry : salesPerfomance.entrySet()) {

			String[] parts = entry.getKey().split("\\|");

			Map<String, Object> map = new HashMap<>();
			map.put("customerCategory", parts[0]);
			map.put("year", Integer.parseInt(parts[1]));
			map.put("month", Integer.parseInt(parts[2]));
			map.put("grossAmount", entry.getValue());

			response.add(map);
		}
		return response;

	}

	public BigDecimal getNetRevenueTotal() {
		BigDecimal sales = invoiceHeaderRepo.getTotalByInvoiceType("SALES");
		BigDecimal purchase = invoiceHeaderRepo.getTotalByInvoiceType("PURCHASE");
		BigDecimal expense = expenseRepo.getTotalExpenseAmount();
		return sales.subtract(expense.add(purchase));

	}

	public List<Map<String, BigDecimal>> getSalesAgingReport() {

		List<InvoiceHeaderEntity> invoices = invoiceHeaderRepo.findByTypeOfInvoiceHeader("SALES");

		BigDecimal d0_30 = BigDecimal.ZERO;
		BigDecimal d31_60 = BigDecimal.ZERO;
		BigDecimal d61_90 = BigDecimal.ZERO;
		BigDecimal d91_120 = BigDecimal.ZERO;
		BigDecimal d120Above = BigDecimal.ZERO;

		LocalDate today = LocalDate.now();
		for (InvoiceHeaderEntity header : invoices) {

			if (header.getInvoiceDate() == null || header.getPaymentDetails() == null
					|| header.getPaymentDetails().getBalanceAmount() == null) {
				continue;
			}

			BigDecimal balance = header.getPaymentDetails().getBalanceAmount();

			if (balance.compareTo(BigDecimal.ZERO) <= 0) {
				continue;
			}

			LocalDate invoiceDate = header.getInvoiceDate();

			long days = today.toEpochDay() - invoiceDate.toEpochDay();

			if (days <= 30) {
				d0_30 = d0_30.add(balance);
			} else if (days <= 60) {
				d31_60 = d31_60.add(balance);
			} else if (days <= 90) {
				d61_90 = d61_90.add(balance);
			} else if (days <= 120) {
				d91_120 = d91_120.add(balance);
			} else {
				d120Above = d120Above.add(balance);
			}
		}
		List<Map<String, BigDecimal>> result = new ArrayList<>();
		Map<String, BigDecimal> agingMap = new HashMap<>();

		agingMap.put("0-30", d0_30);
		agingMap.put("31-60", d31_60);
		agingMap.put("61-90", d61_90);
		agingMap.put("91-120", d91_120);
		agingMap.put("120+", d120Above);

		result.add(agingMap);

		return result;

	}

}
