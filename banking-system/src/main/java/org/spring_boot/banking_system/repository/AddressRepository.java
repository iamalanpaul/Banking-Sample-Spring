package org.spring_boot.banking_system.repository;

import java.util.List;
import java.util.Optional;

import org.spring_boot.banking_system.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AddressRepository extends JpaRepository<Address, Long> {

	boolean existsByAddressId(long id);
	
	@Query("select b.address from Bank b where b.bankId=?1")
	Optional<Address> getAddressByBank(long bankId);
	
	Optional<Address> findByCity(String city);
	
	List<Address> findByCityAndStreet(String city, String street);
}
