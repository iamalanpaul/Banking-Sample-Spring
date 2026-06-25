package org.spring_boot.banking_system.controller;

import java.util.List;

import org.spring_boot.banking_system.dto.ResponseStructure;
import org.spring_boot.banking_system.entity.Address;
import org.spring_boot.banking_system.entity.Bank;
import org.spring_boot.banking_system.repository.BankRepository;
import org.spring_boot.banking_system.service.BankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/bank")
@RestController
public class BankController {
	
	@Autowired
	private BankService bankService;
	
	@PostMapping("/single")
	public ResponseEntity<ResponseStructure<Bank>> createBank(@RequestBody Bank bank){
		return bankService.createBank(bank);
	}
	
	@GetMapping("/all")
	public ResponseEntity<ResponseStructure<List<Bank>>> getAllBanks(){
		return bankService.getAllBanks();
	}
	
	@GetMapping("/id/{id}")
	public ResponseEntity<ResponseStructure<Bank>> getBankById(@PathVariable long id){
		return bankService.getBankById(id);
	}
	
	@DeleteMapping("/single")
	public ResponseEntity<ResponseStructure<String>> deleteBank(@RequestBody Bank bank){
		return bankService.deleteBank(bank);
	}
	
	@GetMapping("/page/sort/{pageNumber}/{pageSize}/{fieldName}")
	public ResponseEntity<ResponseStructure<Page<Bank>>> getBankByPaginationAndSorting(@PathVariable int pageNumber, @PathVariable int pageSize, @PathVariable String fieldName){
		return bankService.getBankByPaginationAndSorting(pageNumber, pageSize, fieldName);
	}
	
	@GetMapping("/ifsc/{ifsc}")
	public ResponseEntity<ResponseStructure<Bank>> getBankByIfscCode(@PathVariable String ifsc){
		return bankService.getBankByIfscCode(ifsc);
	}
	
	@GetMapping("/address")
	public ResponseEntity<ResponseStructure<Bank>> getBankByAddress(@RequestBody Address address){
		return bankService.getBankByAddress(address);
	}
	
	@GetMapping("/city/{city}")
	public ResponseEntity<ResponseStructure<List<Bank>>> getBankByCity(@PathVariable String city){
		return bankService.getBankByCity(city);
	}

	@GetMapping("/contact-number/{contactNumber}")
	public ResponseEntity<ResponseStructure<Bank>> getBankByContactNumber(@PathVariable long contactNumber){
		return bankService.getBankByContactNumber(contactNumber);
	}
}
