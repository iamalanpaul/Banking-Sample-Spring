package org.spring_boot.banking_system.repository;

import java.util.List;

import org.spring_boot.banking_system.dto.AccountType;

//import java.util.Optional;

import org.spring_boot.banking_system.entity.Account;

import org.springframework.data.jpa.repository.JpaRepository;


public interface AccountRepository extends JpaRepository<Account, Integer> {

	boolean existsByAccountNumber(long accountNumber);
	
	List<Account> findByAccountType(AccountType type);
	
	List<Account> findByBalanceGreaterThan(double value);
	
	

}
