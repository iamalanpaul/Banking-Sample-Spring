package org.spring_boot.banking_system.service;

import java.util.List;
import java.util.Optional;

import org.spring_boot.banking_system.dto.ResponseStructure;
import org.spring_boot.banking_system.entity.Address;
import org.spring_boot.banking_system.entity.Bank;
import org.spring_boot.banking_system.exception.DeleteException;
import org.spring_boot.banking_system.exception.NoResourceFoundException;
import org.spring_boot.banking_system.repository.BankRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;



@Service
public class BankService {

	@Autowired
	private BankRepository bankRepository;
	
	public ResponseEntity<ResponseStructure<Bank>> createBank(Bank bank){
		ResponseStructure<Bank> resp=new ResponseStructure<Bank>();
		if(String.valueOf(bank.getContactNumber()).length()!=10) {
			throw new DataIntegrityViolationException("Contact number must be 10 digit");
		}
		if(String.valueOf(bank.getAddress().getPicode()).length()!=6) {
			throw new DataIntegrityViolationException("Pincode must be 6 digit");
		}
		if(bankRepository.findByIfscCode(bank.getIfscCode()).isPresent()) {
			throw new DataIntegrityViolationException("IFSC code must be unique");
		}
		if(bank.getAddress()!=null) {
			bank.getAddress().setBank(bank);
			resp.setStatusCode(HttpStatus.CREATED.value());
			resp.setMessage("Bank record created");
			resp.setData(bankRepository.save(bank));
			return new ResponseEntity<ResponseStructure<Bank>>(resp, HttpStatus.CREATED);
		}
		throw new NoResourceFoundException("Address field is missing");
	}
	
	public ResponseEntity<ResponseStructure<List<Bank>>> getAllBanks(){
		ResponseStructure<List<Bank>> resp = new ResponseStructure<List<Bank>>();
		List<Bank> banks = bankRepository.findAll();
		if(banks.isEmpty()) {
			throw new NoResourceFoundException("Bank Table has no records");
		}
		
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setMessage("Bank records retrived");
		resp.setData(banks);
		return new ResponseEntity<ResponseStructure<List<Bank>>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<Bank>> getBankById(long id){
		if(bankRepository.existsByBankId(id)) {
			ResponseStructure<Bank> resp = new ResponseStructure<Bank>();
			resp.setMessage("Bank of id: "+id+" found");
			resp.setStatusCode(HttpStatus.FOUND.value());
			resp.setData(bankRepository.findById(id).get());
			return new ResponseEntity<ResponseStructure<Bank>>(resp, HttpStatus.FOUND);
		}
		
		throw new NoResourceFoundException("Bank of id: "+id+" not found");
	}
	
	public ResponseEntity<ResponseStructure<String>> deleteBank(Bank bank){
		if(bank.getAccounts()==null || bank.getAccounts().isEmpty()) {
			ResponseStructure<String> resp = new ResponseStructure<String>();
			bankRepository.delete(bank);
			resp.setData("Bank record deleted");
			resp.setMessage("Operation successfull");
			resp.setStatusCode(HttpStatus.OK.value());
			return new ResponseEntity<ResponseStructure<String>>(resp, HttpStatus.OK);
		}
		
		throw new DeleteException("Accounts still exists");
	}
	
	public ResponseEntity<ResponseStructure<Page<Bank>>> getBankByPaginationAndSorting(int pageNumber, int pageSize, String fieldName){
		ResponseStructure<Page<Bank>> resp=new ResponseStructure<Page<Bank>>();
		Page<Bank> page=bankRepository.findAll(PageRequest.of(pageNumber,pageSize, Sort.by(fieldName)));
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setMessage("sorted pages");
		resp.setData(page);
		return new ResponseEntity<ResponseStructure<Page<Bank>>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<Bank>> getBankByIfscCode(String ifsc){
		if(bankRepository.findByIfscCode(ifsc).isPresent()) {
			ResponseStructure<Bank> resp = new ResponseStructure<Bank>();
			resp.setStatusCode(HttpStatus.FOUND.value());
			resp.setMessage("Bank of IFSC: "+ifsc+" retrived");
			resp.setData(bankRepository.findByIfscCode(ifsc).get());
			return new ResponseEntity<ResponseStructure<Bank>>(resp, HttpStatus.FOUND);
		}
		
		throw new NoResourceFoundException("Bank of IFSC: "+ifsc+" not found");
	}
	
	public ResponseEntity<ResponseStructure<Bank>> getBankByAddress(Address address){
		Optional<Bank> bank=bankRepository.getBankByAddress(address.getAddressId());
		if(!bank.isEmpty()) {
			ResponseStructure<Bank> resp=new ResponseStructure<Bank>();
			resp.setData(bank.get());
			resp.setMessage("Bank with given address found");
			resp.setStatusCode(HttpStatus.FOUND.value());
			return new ResponseEntity<ResponseStructure<Bank>>(resp, HttpStatus.FOUND);
		}
		
		throw new NoResourceFoundException("Bank with given address not found");
	}
	
	public ResponseEntity<ResponseStructure<List<Bank>>> getBankByCity(String city){
		List<Bank> banks=bankRepository.getBankByCity(city);
		if(banks.isEmpty()) {
			throw new NoResourceFoundException("No Banks in "+city);
		}
		ResponseStructure<List<Bank>> resp=new ResponseStructure<List<Bank>>();
		resp.setMessage("Banks found in "+city);
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(banks);
		return new ResponseEntity<ResponseStructure<List<Bank>>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<Bank>> getBankByContactNumber(long contactNumber){
		Optional<Bank> bank=bankRepository.findByContactNumber(contactNumber);
		if(!bank.isEmpty()) {
			ResponseStructure<Bank> resp=new ResponseStructure<Bank>();
			resp.setData(bank.get());
			resp.setMessage("Bank with given contact number: "+contactNumber+" found");
			resp.setStatusCode(HttpStatus.FOUND.value());
			return new ResponseEntity<ResponseStructure<Bank>>(resp, HttpStatus.FOUND);
		}
		
		throw new NoResourceFoundException("Bank with given contact number: "+contactNumber+" not found");
	}
}
