package org.spring_boot.banking_system.controller;

import java.util.List;

import org.spring_boot.banking_system.dto.AccountDto;
import org.spring_boot.banking_system.dto.AccountType;
import org.spring_boot.banking_system.dto.ResponseStructure;
import org.spring_boot.banking_system.dto.TransferDto;
import org.spring_boot.banking_system.dto.TransferResponseDto;
import org.spring_boot.banking_system.entity.Account;
import org.spring_boot.banking_system.entity.Bank;
import org.spring_boot.banking_system.service.AccountService;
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

@RequestMapping("/api/account")
@RestController
public class AccountController {
	
	@Autowired
	private AccountService accountService;

	@PostMapping("/single")
	public ResponseEntity<ResponseStructure<Account>> createAccount(@RequestBody Account account){
		return accountService.createAccount(account);
	}
	
	@GetMapping("/all")
	public ResponseEntity<ResponseStructure<List<Account>>> getAllAccounts(){
		return accountService.getAllAccounts();
	}
	
	@GetMapping("/id/{id}")
	public ResponseEntity<ResponseStructure<Account>> getAccountById(@PathVariable int id){
		return accountService.getAccountById(id);
	}
	
	@DeleteMapping("/single")
	public ResponseEntity<ResponseStructure<String>> deleteAccount(@RequestBody Account account){
		return accountService.deleteAccount(account);
	}
	
	@PostMapping("/deposit/id/{id}")
	public ResponseEntity<ResponseStructure<Account>> depositAmount(@RequestBody AccountDto aDto, @PathVariable int id){
		return accountService.depositAmount(aDto, id);
	}
	
	@PostMapping("/withdraw/id/{id}")
	public ResponseEntity<ResponseStructure<Account>> withdrawAmount(@RequestBody AccountDto aDto, @PathVariable int id){
		return accountService.withdrawAmount(aDto, id);
	}
	
	@PostMapping("transfer/sid/{sid}/rid/{rid}")
	public ResponseEntity<ResponseStructure<TransferResponseDto>> transferAmount(@RequestBody TransferDto tDto, @PathVariable int sid, @PathVariable int rid){
		return accountService.transferAmount(tDto, sid, rid);
	}
	
	@GetMapping("/bank")
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByBank(@RequestBody Bank bank){
		return accountService.getAccountByBank(bank);
	}
	
	@GetMapping("/type/{type}")
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByType(@PathVariable AccountType type){
		return accountService.getAccountByType(type);
	}
	
	@GetMapping("/balance/value/{value}")
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByBalanceGreaterThan(@PathVariable double value){
		return accountService.getAccountByBalanceGreaterThan(value);
	}
	
	@GetMapping("/page/{pageNumber}/{pageSize}")
	public ResponseEntity<ResponseStructure<Page<Account>>> getAccountByPagination(@PathVariable int pageNumber, @PathVariable int pageSize){
		return accountService.getAccountByPagination(pageNumber, pageSize);
	}
}
