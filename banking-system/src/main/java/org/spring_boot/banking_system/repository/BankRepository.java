package org.spring_boot.banking_system.repository;

import java.util.List;
import java.util.Optional;

import org.spring_boot.banking_system.entity.Bank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BankRepository extends JpaRepository<Bank, Long> {

	boolean existsByBankId(long bankId);
	
	Optional<Bank> findByIfscCode(String ifscCode);
	
	Optional<Bank> findByContactNumber(long contactNumber);
	
	@Query("select a.bank from Address a where a.addressId=?1")
	Optional<Bank> getBankByAddress(long addressId);
	
	@Query("select a.bank from Address a where a.city=?1")
	List<Bank> getBankByCity(String city);
}
