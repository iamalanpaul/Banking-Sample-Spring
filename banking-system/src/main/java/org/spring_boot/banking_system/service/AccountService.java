package org.spring_boot.banking_system.service;

import java.util.List;
import java.util.Optional;

import org.spring_boot.banking_system.dto.AccountDto;
import org.spring_boot.banking_system.dto.AccountType;
import org.spring_boot.banking_system.dto.ResponseStructure;
import org.spring_boot.banking_system.dto.TransferDto;
import org.spring_boot.banking_system.dto.TransferResponseDto;
import org.spring_boot.banking_system.entity.Account;
import org.spring_boot.banking_system.entity.Bank;
import org.spring_boot.banking_system.exception.NoResourceFoundException;
import org.spring_boot.banking_system.repository.AccountRepository;
import org.spring_boot.banking_system.repository.BankRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

@Service
public class AccountService {
	
	@Autowired
	private AccountRepository accountRepository;
	
	@Autowired
	private BankRepository bankRepository;
	
	public ResponseEntity<ResponseStructure<Account>> createAccount(Account account){
		
		//checks unique account number
		if(accountRepository.existsByAccountNumber(account.getAccountNumber())) {
			throw new DataIntegrityViolationException("Account Number must be unique");
		}

		//checks if bank is present
		if(!bankRepository.existsByBankId(account.getBank().getBankId())) {
			throw new NoResourceFoundException("valid Bank must exist to insert record");
		}
		
		Optional<Bank> bank=bankRepository.findById(account.getBank().getBankId());
		ResponseStructure<Account> resp=new ResponseStructure<Account>();
		account.setBank(bank.get());
		Account saved=accountRepository.save(account);
		resp.setMessage("Account created in bank: "+bank.get().getBankName());
		resp.setStatusCode(HttpStatus.CREATED.value());
		resp.setData(saved);
		return new ResponseEntity<ResponseStructure<Account>>(resp, HttpStatus.CREATED);
		
	}
	
	public ResponseEntity<ResponseStructure<List<Account>>> getAllAccounts(){
		List<Account> accounts=accountRepository.findAll();
		
		if(accounts.isEmpty()) {
			throw new NoResourceFoundException("No accounts found");
		}
		
		ResponseStructure<List<Account>> resp=new ResponseStructure<List<Account>>();
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setMessage("Accounts retrived");
		resp.setData(accounts);
		return new ResponseEntity<ResponseStructure<List<Account>>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<Account>> getAccountById(int id){
		
		Optional<Account> account = accountRepository.findById(id);
		
		if(account.isEmpty()) {
			throw new NoResourceFoundException("Account of id: "+id+" not found");
		}
		
		ResponseStructure<Account> resp = new ResponseStructure<Account>();
		resp.setMessage("Account of id: "+id+" found");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(account.get());
		return new ResponseEntity<ResponseStructure<Account>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<String>> deleteAccount(Account account){
		if(!accountRepository.existsByAccountNumber(account.getAccountNumber())) {
			throw new NoResourceFoundException("Account doesn't exist");
		}
		
		ResponseStructure<String> resp = new ResponseStructure<String>();
		accountRepository.delete(account);
		resp.setMessage("Operation performed");
		resp.setStatusCode(HttpStatus.OK.value());
		resp.setData("Account deleted");
		return new ResponseEntity<ResponseStructure<String>>(resp, HttpStatus.OK);
	}
	
	public ResponseEntity<ResponseStructure<Account>> depositAmount(AccountDto aDto, int id){
		if(aDto.getAmount()<0) {
			throw new DataIntegrityViolationException("deposit amount must be positive");
		}
		
		Optional<Account> account=accountRepository.findById(id);
		if(account.isEmpty()) {
			throw new DataIntegrityViolationException("Account doesnot exist");
		}
		
		account.get().setBalance(account.get().getBalance()+aDto.getAmount());
		Account acc=accountRepository.save(account.get());
		ResponseStructure<Account> resp=new ResponseStructure<Account>();
		resp.setMessage("balance updated");
		resp.setStatusCode(HttpStatus.OK.value());
		resp.setData(acc);
		return new ResponseEntity<ResponseStructure<Account>>(resp, HttpStatus.OK);
	}
	
	public ResponseEntity<ResponseStructure<Account>> withdrawAmount(AccountDto aDto, int id){
		if(aDto.getAmount()<0 ) {
			throw new DataIntegrityViolationException("deposit amount must be positive");
		}
		
		Optional<Account> account=accountRepository.findById(id);
		if(account.isEmpty()) {
			throw new DataIntegrityViolationException("Account doesnot exist ");
		}
		
		if(account.get().getBalance()<aDto.getAmount()) {
			throw new DataIntegrityViolationException("Insufficent balance");
		}
		
		account.get().setBalance(account.get().getBalance()-aDto.getAmount());
		Account acc=accountRepository.save(account.get());
		ResponseStructure<Account> resp=new ResponseStructure<Account>();
		resp.setMessage("balance updated");
		resp.setStatusCode(HttpStatus.OK.value());
		resp.setData(acc);
		return new ResponseEntity<ResponseStructure<Account>>(resp, HttpStatus.OK);
	}
	
	public ResponseEntity<ResponseStructure<TransferResponseDto>> transferAmount(TransferDto tDto, int sid, int rid){
		Optional<Account> senderAcc=accountRepository.findById(sid);
		if(senderAcc.isEmpty()) {
			throw new NoResourceFoundException("Sender's account must exist");
		}
		
		Optional<Account> receiverAcc=accountRepository.findById(rid);
		if(receiverAcc.isEmpty()) {
			throw new NoResourceFoundException("Receiver's account must exist");
		}
		
		if(senderAcc.get().getBalance()<tDto.getAmount()) {
			throw new DataIntegrityViolationException("Insufficent balance in sender's account for transfer");
		}
		
		if(tDto.getAmount()<0) {
			throw new DataIntegrityViolationException("Amount must be positive");
		}
		
		if(senderAcc.get().getAccountNumber()==receiverAcc.get().getAccountNumber()) {
			throw new DataIntegrityViolationException("Sender and Receiver can't be same");
		}
		
		ResponseStructure<TransferResponseDto> resp=new ResponseStructure<TransferResponseDto>();
		senderAcc.get().setBalance(senderAcc.get().getBalance()-tDto.getAmount());
		receiverAcc.get().setBalance(receiverAcc.get().getBalance()+tDto.getAmount());
		Account saveSender=accountRepository.save(senderAcc.get());
		Account saveReceiver=accountRepository.save(receiverAcc.get());
		TransferResponseDto tRDto = new TransferResponseDto();
		tRDto.setAmount(tDto.getAmount());
		tRDto.setSenderId(sid);
		tRDto.setReceiverId(rid);
		tRDto.setSenderBalance(saveSender.getBalance());
		tRDto.setReceiverBalance(saveReceiver.getBalance());
		
		resp.setMessage("Transfer complete");
		resp.setStatusCode(HttpStatus.OK.value());
		resp.setData(tRDto);
		
		return new ResponseEntity<ResponseStructure<TransferResponseDto>>(resp, HttpStatus.OK);
	}
	
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByBank(Bank bank){
		Optional<Bank> b = bankRepository.findById(bank.getBankId());
		List<Account> accounts= b.get().getAccounts();
		if(accounts.isEmpty()) {
			throw new NoResourceFoundException("No accounts exist");
		}
		
		ResponseStructure<List<Account>> resp = new ResponseStructure<>();
		resp.setMessage("Existing account in "+b.get().getBankName()+" found");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(accounts);
		
		return new ResponseEntity<ResponseStructure<List<Account>>>(resp, HttpStatus.FOUND);
		
	}
	
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByType(AccountType type){
		List<Account> accounts = accountRepository.findByAccountType(type);
		
		if(accounts.isEmpty()) {
			throw new NoResourceFoundException("No accounts of "+type+" type found");
		}
		
		ResponseStructure<List<Account>> resp = new ResponseStructure<>();
		resp.setMessage("Accounts of "+type+" type found");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(accounts);
		
		return new ResponseEntity<ResponseStructure<List<Account>>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByBalanceGreaterThan(double value){
		List<Account> accounts = accountRepository.findByBalanceGreaterThan(value);
		
		if(accounts.isEmpty()) {
			throw new NoResourceFoundException("No Account record with balance greater than "+value+" exists");
		}
		
		ResponseStructure<List<Account>> resp = new ResponseStructure<>();
		resp.setMessage("Account record with balance greater than "+value+" exists");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(accounts);
		
		return new ResponseEntity<ResponseStructure<List<Account>>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<Page<Account>>> getAccountByPagination(int pageNumber, int pageSize){
		Page<Account> page=accountRepository.findAll(PageRequest.of(pageNumber, pageSize));
		if(page.isEmpty()) {
			throw new NoResourceFoundException("page doesnot exist");
		}
		
		ResponseStructure<Page<Account>> resp=new ResponseStructure<Page<Account>>();
		resp.setMessage("page: "+pageNumber);
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(page);
		
		return new ResponseEntity<ResponseStructure<Page<Account>>>(resp, HttpStatus.FOUND);
	}
}

