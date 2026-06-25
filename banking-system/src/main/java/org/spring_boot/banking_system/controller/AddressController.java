package org.spring_boot.banking_system.controller;

import java.util.List;

import org.spring_boot.banking_system.dto.ResponseStructure;
import org.spring_boot.banking_system.entity.Address;
import org.spring_boot.banking_system.entity.Bank;
import org.spring_boot.banking_system.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/address")
@RestController
public class AddressController {
	
	@Autowired
	private AddressService addressService;
	
	@GetMapping("/id/{id}")
	public ResponseEntity<ResponseStructure<Address>> getAddressById(@PathVariable long id){
		return addressService.getAddressById(id);
	}
	
	@PutMapping("/single")
	public ResponseEntity<ResponseStructure<Address>> updateAddress(@RequestBody Address address){
		return addressService.updateAddress(address);
	}
	
	@GetMapping("/bank")
	public ResponseEntity<ResponseStructure<Address>> getAddressByBank(@RequestBody Bank bank){
		return addressService.getAddressByBank(bank);
	}
	
	@GetMapping("/city/{city}")
	public ResponseEntity<ResponseStructure<Address>> getAddressByCity(@PathVariable String city){
		return addressService.getAddressByCity(city);
	}
	
	@GetMapping("/city/{city}/street/{street}")
	public ResponseEntity<ResponseStructure<List<Address>>> getAddressByCityAndStreet(@PathVariable String city, @PathVariable String street){
		return addressService.getAddressByCityAndStreet(city, street);
	}
}
