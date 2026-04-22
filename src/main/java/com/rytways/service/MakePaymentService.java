package com.rytways.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rytways.model.BankTransactionDetailsEntity;
import com.rytways.model.InvoiceHeaderEntity;
import com.rytways.model.MakePaymentEntity;
import com.rytways.model.ManageExpenseEntity;
import com.rytways.model.PaymentDetailsEntity;
import com.rytways.model.StatusMaster;
import com.rytways.repository.BankTransactionDetailsRepo;
import com.rytways.repository.InvoiceHeaderRepo;
import com.rytways.repository.MakePaymentRepo;
import com.rytways.repository.ManageExpenseRepo;
import com.rytways.repository.PaymentDetailsRepo;

@Service
public class MakePaymentService {

	@Autowired
	MakePaymentRepo makePaymentRepo;

	@Autowired
	PaymentDetailsService paymentDetailsService;
	@Autowired
	ManageExpenseRepo manageExpenseRepo;
	@Autowired
	PaymentDetailsRepo paymentDetailsRepo;
	@Autowired
	InvoiceHeaderRepo invoiceHeaderRepo;
	@Autowired
	BankTransactionDetailsRepo bankTransactionRepo;
	
	
	public Map<String, BigDecimal> getAllReceivableDetails(String type) {
		BigDecimal totalTds = makePaymentRepo.getTotalTdsByType(type);
	    BigDecimal totalPaid = makePaymentRepo.getTotalPaidAmountByType(type);
	    BigDecimal totalBalance = makePaymentRepo.getTotalBalanceByType(type);
	    Map<String, BigDecimal> summary = new HashMap<>();
	    summary.put("totalTds", totalTds != null ? totalTds : BigDecimal.ZERO);
	    summary.put("totalPaidAmount", totalPaid != null ? totalPaid : BigDecimal.ZERO);
	    summary.put("totalBalanceAmount", totalBalance != null ? totalBalance : BigDecimal.ZERO);

	    return summary;
	}

	public List<MakePaymentEntity> getall() {
		return makePaymentRepo.findAll();
	}

	public List<MakePaymentEntity> getAllByType(String type) {
		return makePaymentRepo.findByPaymentType(type);

	}

	public List<MakePaymentEntity> getAllPayment(Long headerId, String paymentType) {
		return makePaymentRepo.findByReferenceIdAndPaymentType(headerId, paymentType);
	}

//	public List<MakePaymentEntity> getallByexpense(long expenseId) {
//		 return repo.findByExpenseId(expenseId);
//		
//	}
	
	

	@Transactional
	public MakePaymentEntity create(MakePaymentEntity makePayment) {
//
//		if (makePayment.getTransactionId() != null) {
//
//			BankTransactionDetailsEntity txn = bankTransactionRepo.findById(makePayment.getTransactionId()).orElseThrow(
//					() -> new RuntimeException("Bank transaction not found: " + makePayment.getTransactionId()));
//
//			BigDecimal currentAmount = makePayment.getAmount() != null ? makePayment.getAmount() : BigDecimal.ZERO;
//			BigDecimal currentTds = makePayment.getTds() != null ? makePayment.getTds() : BigDecimal.ZERO;
//
//			Double totalPaymentToDeduct = currentAmount.add(currentTds).doubleValue();
//
//			Double existingBalance = txn.getBalanceAmount() != null ? txn.getBalanceAmount() : 0.0;
//			Double existingAmount = txn.getAmount() != null ? txn.getAmount() : 0.0;
//
//			txn.setBalanceAmount(existingAmount - (existingBalance + totalPaymentToDeduct));
//
//			bankTransactionRepo.save(txn);
//			makePayment.setPaymentDate(txn.getTransactionDate());
//
//			makePayment.setTransactionId(txn.getTransactionId());
//		}

//		MakePaymentEntity savedPayment = makePaymentRepo.save(makePayment);
		MakePaymentEntity savedPayment = makePayment;

//		if(makePayment.getReferenceId()==null) {
//			
//		}
//for expense-expesnseid,others headerID

		Long RefrenceId = savedPayment.getReferenceId();

		String type = makePayment.getPaymentType();

		if (type != null) {
			if (type.equalsIgnoreCase("EXPENSE")) {

				ManageExpenseEntity expense = manageExpenseRepo.findById(RefrenceId)
						.orElseThrow(() -> new RuntimeException("cant found ManageExpense with this id:" + RefrenceId));

//				savedPayment.setPaymentId(makePayment.getPaymentId());
				BigDecimal currentAmount = savedPayment.getAmount() != null ? savedPayment.getAmount()
						: BigDecimal.ZERO;
				BigDecimal currentTds = savedPayment.getTds() != null ? savedPayment.getTds() : BigDecimal.ZERO;

				BigDecimal currentPaid = currentAmount.add(currentTds);

				savedPayment.setPaidAmount(currentPaid);
				savedPayment.setBalanceAmount(BigDecimal.ZERO);

//				savedPayment.setBalanceAmount(savedPayment.getAmount().subtract(savedPayment.getPaidAmount()));
//				savedPayment.setPaidAmount(
//						savedPayment.getAmount().add(savedPayment.getTds()).add(savedPayment.getPaidAmount()));

				BigDecimal expAmount = expense.getAmount() != null ? expense.getAmount() : BigDecimal.ZERO;
				BigDecimal expOldPaid = expense.getPaid() != null ? expense.getPaid() : BigDecimal.ZERO;

				BigDecimal expNewPaid = expOldPaid.add(currentPaid);

				expense.setPaid(expNewPaid);

				expense.setBalance(expAmount.subtract(expNewPaid));
				savedPayment.setBalanceAmount(expense.getBalance());
				manageExpenseRepo.save(expense);
				makePaymentRepo.save(savedPayment);

//				expense.setBalance(expAmount.subtract(expPaid));
//				expense.setPaid(savedPayment.getPaidAmount());
				return savedPayment;
			} else if ((type.equalsIgnoreCase("PURCHASE") || type.equalsIgnoreCase("SALES"))
					&& makePayment.getTransactionId() != null) {

				BankTransactionDetailsEntity txn = bankTransactionRepo.findById(makePayment.getTransactionId())
						.orElseThrow(() -> new RuntimeException(
								"Bank transaction not found: " + makePayment.getTransactionId()));

				BigDecimal amount = makePayment.getAmount() != null ? makePayment.getAmount() : BigDecimal.ZERO;
				BigDecimal tds = makePayment.getTds() != null ? makePayment.getTds() : BigDecimal.ZERO;
				BigDecimal totalCurrentPayment = amount.add(tds);

				BigDecimal bankBalance = BigDecimal
						.valueOf(txn.getBalanceAmount() != null ? txn.getBalanceAmount() : 0.0);

				if (bankBalance.compareTo(totalCurrentPayment) < 0) {
					throw new RuntimeException("Insufficient bank balance. ");
				}

				txn.setBalanceAmount(bankBalance.subtract(totalCurrentPayment).doubleValue());
				bankTransactionRepo.save(txn);
				makePayment.setPaymentDate(txn.getTransactionDate());

				PaymentDetailsEntity paymentDetails = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(makePayment.getReferenceId());
//						.orElseThrow(() -> new RuntimeException("Payment details not found"));
				if (paymentDetails == null) {
				    throw new RuntimeException("Payment details not found for Invoice ID: " + makePayment.getReferenceId());
				}

				BigDecimal netTotal = paymentDetails.getNetTotal();
				makePayment.setNetTotal(netTotal);
//				 BigDecimal oldPaid =
//				            makePayment.getPaidAmount() != null ? makePayment.getPaidAmount() : BigDecimal.ZERO;
//
//				    BigDecimal newPaid = oldPaid.add(totalPayment);
//				    BigDecimal newBalance = netTotal.subtract(newPaid);
				BigDecimal alreadyPaid = calculateTotalPaid(makePayment.getReferenceId(), makePayment.getPaymentType());
				BigDecimal cumulativePaid = alreadyPaid.add(totalCurrentPayment);
				makePayment.setCumulativePaidAmount(cumulativePaid);

				BigDecimal newTotalPaid = alreadyPaid.add(totalCurrentPayment);

				BigDecimal newBalance = netTotal.subtract(newTotalPaid);

				if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
					throw new RuntimeException("Invoice balance cannot be negative");
				}

				makePayment.setPaidAmount(totalCurrentPayment);
				makePayment.setBalanceAmount(newBalance);
				makePayment.setNetTotal(netTotal);

				if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
					throw new RuntimeException("Invoice balance cannot be negative");
				}

//				makePayment.setPaidAmount(newTotalPaid);
				makePayment.setBalanceAmount(newBalance);
				makePayment.setNetTotal(netTotal);
//				makePayment.setPaymentDate(txn.getTransactionDate());
				InvoiceHeaderEntity header = invoiceHeaderRepo.findById(makePayment.getReferenceId()).orElse(null);

				if (header != null) {
					long statusId = newBalance.compareTo(BigDecimal.ZERO) == 0 ? 14L : 15L;
					StatusMaster status = new StatusMaster();
					status.setStatusId(statusId);
					header.setStatus(status);
					header.setStatusId(statusId);
					invoiceHeaderRepo.save(header);
				}

//				savedPayment.getReferenceId();
//				BigDecimal amount = makePayment.getAmount() != null ? makePayment.getAmount() : BigDecimal.ZERO;
//				BigDecimal tds = makePayment.getTds() != null ? makePayment.getTds() : BigDecimal.ZERO;
//				BigDecimal paidAmount = tds.add(amount);
//				BigDecimal netTotal = paymentDetails.getNetTotal();
//				BigDecimal balanceAmount = netTotal.subtract(paidAmount);
//				makePayment.setPaidAmount(paidAmount);
//				makePayment.setNetTotal(netTotal);
//				makePayment.setBalanceAmount(balanceAmount);
//				InvoiceHeaderEntity header = invoiceHeaderRepo.findById(makePayment.getReferenceId()).orElse(null);
//				if (header != null) {
//					long statusId = 13L;
//					if (balanceAmount.compareTo(BigDecimal.ZERO) <= 0) {
//						statusId = 14L;
//					} else if (balanceAmount.compareTo(netTotal) < 0) {
//						statusId = 15L;
//					}
//					StatusMaster status = new StatusMaster();
//					status.setStatusId(statusId);
//					header.setStatus(status);
//					header.setStatusId(statusId);
//
//					invoiceHeaderRepo.save(header);
//				}
//
				return makePaymentRepo.save(makePayment);

			}
		}
//		updatePaymentSummary(makePayment.getReferenceId(), makePayment.getTypeOfMakePayment());
//		paymentDetailsService.calculateSummary(savedPayment.getReferenceId());
		return savedPayment;
	}

	public MakePaymentEntity updatePayment(Long id, MakePaymentEntity NewPayment) {
		MakePaymentEntity payment = makePaymentRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("payment not found with this Id: " + id));

		payment.setAmount(NewPayment.getAmount());
		payment.setBalanceAmount(NewPayment.getBalanceAmount());
		payment.setPaidAmount(NewPayment.getPaidAmount());
		payment.setPaymentDate(NewPayment.getPaymentDate());
		payment.setPaymentModeId(NewPayment.getPaymentModeId());
		payment.setPaymentType(NewPayment.getPaymentType());
//		payment.setReferenceId(NewPayment.getReferenceId());
		payment.setRemark(NewPayment.getRemark());
		payment.setTds(NewPayment.getTds());
//		payment.setTypeOfMakePayment(NewPayment.getTypeOfMakePayment());

		MakePaymentEntity savedPayment = makePaymentRepo.save(payment);
//		updatePaymentSummary(savedPayment.getReferenceId(), savedPayment.getPaymentType());
		String type = savedPayment.getPaymentType();

		Long RefrenceId = savedPayment.getReferenceId();
		ManageExpenseEntity expense = manageExpenseRepo.findById(RefrenceId)
				.orElseThrow(() -> new RuntimeException("Can't find ManageExpense with this id:" + RefrenceId));
		if (type != null) {
			if (type.equalsIgnoreCase("EXPENSE")) {
				BigDecimal payAmount = savedPayment.getAmount() != null ? savedPayment.getAmount() : BigDecimal.ZERO;
				BigDecimal payTds = savedPayment.getTds() != null ? savedPayment.getTds() : BigDecimal.ZERO;
				BigDecimal totalCurrentPayment = payAmount.add(payTds);
				BigDecimal expenseTotalAmount = expense.getAmount() != null ? expense.getAmount() : BigDecimal.ZERO;
				BigDecimal expenseAlreadyPaid = expense.getPaid() != null ? expense.getPaid() : BigDecimal.ZERO;

				BigDecimal newTotalPaid = expenseAlreadyPaid.add(totalCurrentPayment);
				BigDecimal newBalance = expenseTotalAmount.subtract(newTotalPaid);
				savedPayment.setPaidAmount(totalCurrentPayment);
				expense.setPaid(newTotalPaid);
				expense.setBalance(newBalance);
				manageExpenseRepo.save(expense);

				return savedPayment;
			} else if (type.equalsIgnoreCase("PURCHASE") || type.equalsIgnoreCase("SALES")) {
//				paymentDetailsService.calculateSummary(savedPayment.getReferenceId());
//				BigDecimal amount = savedPayment.getAmount() != null ? savedPayment.getAmount() : BigDecimal.ZERO;
//				BigDecimal tds = savedPayment.getTds() != null ? savedPayment.getTds() : BigDecimal.ZERO;
//				BigDecimal totalAmount = tds.add(amount);
//				savedPayment.setPaidAmount(totalAmount);
//				Optional<PaymentDetailsEntity> paymentDetails = paymentDetailsRepo.findByInvoiceHeaderId(RefrenceId);
//
//				;
//				savedPayment
//						.setBalanceAmount(paymentDetails.get().getNetTotal().subtract(savedPayment.getPaidAmount()));

				PaymentDetailsEntity paymentDetails = paymentDetailsRepo
						.findByInvoiceHeader_InvoiceHeaderId(NewPayment.getReferenceId());
//						.orElseThrow(() -> new RuntimeException("Payment details not found"));

//				savedPayment.getReferenceId();
				BigDecimal amount = NewPayment.getAmount() != null ? NewPayment.getAmount() : BigDecimal.ZERO;
				BigDecimal tds = NewPayment.getTds() != null ? NewPayment.getTds() : BigDecimal.ZERO;
				BigDecimal paidAmount = tds.add(amount);
				BigDecimal netTotal = paymentDetails.getNetTotal();
				BigDecimal balanceAmount = netTotal.subtract(paidAmount);
				NewPayment.setPaidAmount(paidAmount);
				NewPayment.setNetTotal(netTotal);
				NewPayment.setBalanceAmount(balanceAmount);
				return makePaymentRepo.save(NewPayment);
			}
		}

//		paymentDetailsService.calculateSummary(savedPayment.getReferenceId());
		return savedPayment;
	}

	public String deletePayment(Long paymentId) {
//		MakePaymentEntity payment = repo.findByReferenceId(id)
//				.orElseThrow(() -> new RuntimeException("Payment not found with tis id: " + id));
//
//		if (payment.getPaymentType().equals("SALES")) {
//			repo.deleteById(id);
//		} else {
//			return "payment type is Not SALES";
//		}
// repo.deleteb

		MakePaymentEntity payment = makePaymentRepo.findById(paymentId)
				.orElseThrow(() -> new RuntimeException("Payment not found with tis id: " + paymentId));
		makePaymentRepo.deleteById(paymentId);

		BigDecimal paidAmount = payment.getPaidAmount() != null ? payment.getPaidAmount() : BigDecimal.ZERO;

		Long referenceId = payment.getReferenceId();
		String type = payment.getPaymentType();

		if (payment.getTransactionId() != null) {
			BankTransactionDetailsEntity txn = bankTransactionRepo.findById(payment.getTransactionId())
					.orElseThrow(() -> new RuntimeException("Bank transaction not found"));

			BigDecimal bankBalance = BigDecimal.valueOf(txn.getBalanceAmount() != null ? txn.getBalanceAmount() : 0.0);

			txn.setBalanceAmount(bankBalance.add(paidAmount).doubleValue());
			bankTransactionRepo.save(txn);
		}
		makePaymentRepo.delete(payment);
		if ("SALES".equalsIgnoreCase(type) || "PURCHASE".equalsIgnoreCase(type)) {

			PaymentDetailsEntity paymentDetails = paymentDetailsRepo.findByInvoiceHeader_InvoiceHeaderId(referenceId);

			BigDecimal netTotal = paymentDetails.getNetTotal();

			BigDecimal totalPaid = calculateTotalPaid(referenceId, type);

			BigDecimal balance = netTotal.subtract(totalPaid);

			paymentDetails.setBalanceAmount(balance);
			paymentDetailsRepo.save(paymentDetails);

			InvoiceHeaderEntity header = invoiceHeaderRepo.findById(referenceId).orElse(null);
			if (header != null) {
				long statusId = balance.compareTo(BigDecimal.ZERO) == 0 ? 14L : 15L;
				StatusMaster status = new StatusMaster();
				status.setStatusId(statusId);
				header.setStatus(status);
				header.setStatusId(statusId);
				invoiceHeaderRepo.save(header);
			}
		}
		if ("EXPENSE".equalsIgnoreCase(type)) {
			ManageExpenseEntity expense = manageExpenseRepo.findById(referenceId).orElse(null);
			if (expense != null) {
				BigDecimal expenseTotal = expense.getAmount();
				BigDecimal expensePaid = calculateTotalPaid(referenceId, type);

				expense.setPaid(expensePaid);
				expense.setBalance(expenseTotal.subtract(expensePaid));
				manageExpenseRepo.save(expense);
			}
		}

		return "Payment is deleted Id " + paymentId;
	}

//	public void calcultaeSummary(Long headerID) {
//		InvoiceHeaderEntity header = invoiceHeaderRepo.findById(headerID)
//				.orElseThrow(() -> new RuntimeException("Header not found"));
//		String supplierStateName = header.getSupplier().getState().getStateName();
////		header.
//
//		List<InvoiceDetailsEntity> AllInvoiceDetails = header.getInvoiceDetails();
//		List<InvoiceDetailsEntity> items = invoiceDetailsRepo.findByInvoiceHeaderId(headerID);
//
//		BigDecimal grossAmount = BigDecimal.ZERO;
//		BigDecimal cgst = BigDecimal.ZERO;
//		BigDecimal sgst = BigDecimal.ZERO;
//		BigDecimal igst = BigDecimal.ZERO;
////		BigDecimal totalGst = BigDecimal.ZERO;
////		BigDecimal advance = BigDecimal.ZERO;
////		BigDecimal balance = BigDecimal.ZERO;
////		BigDecimal netTotal = BigDecimal.ZERO;
//
//		Boolean isSameState = false;
//
//		if (supplierStateName.equalsIgnoreCase("tamilnadu") || supplierStateName.equalsIgnoreCase("tn")) {
//			isSameState = true;
//		}
//		
//
//		for (InvoiceDetailsEntity invoiceDetail : AllInvoiceDetails) {
//			BigDecimal amount = invoiceDetail.getAmount();
//			Long quantity = invoiceDetail.getQuantity();
//			Double taxPercentage = invoiceDetail.getTax();
////			BigDecimal netTotal = invoiceDetail.getNetTotal();
//
////			grossAmount=quantity*amount;
//
//			BigDecimal oneItemGrossTotal = amount.multiply(BigDecimal.valueOf(quantity));
//			
//
//		}
//
//	}
//

	private BigDecimal calculateTotalPaid(Long referenceId, String paymentType) {

		List<MakePaymentEntity> payments = makePaymentRepo.findByReferenceIdAndPaymentType(referenceId, paymentType);

		BigDecimal totalPaid = BigDecimal.ZERO;

		for (MakePaymentEntity payment : payments) {
			BigDecimal amt = payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO;
			BigDecimal tds = payment.getTds() != null ? payment.getTds() : BigDecimal.ZERO;

			totalPaid = totalPaid.add(amt).add(tds);
		}

		return totalPaid;
	}

}
