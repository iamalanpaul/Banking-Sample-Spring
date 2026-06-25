package org.spring_boot.banking_system.service;

import java.util.List;
import java.util.Optional;

import org.spring_boot.banking_system.dto.ResponseStructure;
import org.spring_boot.banking_system.entity.Address;
import org.spring_boot.banking_system.entity.Bank;
import org.spring_boot.banking_system.exception.NoResourceFoundException;
import org.spring_boot.banking_system.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class AddressService {
	
	@Autowired
	private AddressRepository addressRepository;
	
	public ResponseEntity<ResponseStructure<Address>> getAddressById(long id){
		
		Optional<Address> address=addressRepository.findById(id);
		if(address.isEmpty()) {
			throw new NoResourceFoundException("No address found");
		}
		ResponseStructure<Address> resp=new ResponseStructure<Address>();
		resp.setMessage("Address with id: "+id+" found");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(address.get());
		return new ResponseEntity<ResponseStructure<Address>>(resp, HttpStatus.FOUND);	
	}
	
	public ResponseEntity<ResponseStructure<Address>> updateAddress(Address address){
		//case:1
		if(address.getAddressId()==null) {
			throw new NoResourceFoundException("address id not added");
		}
		if(!addressRepository.existsByAddressId(address.getAddressId())) {
			throw new NoResourceFoundException("address of id: "+address.getAddressId()+"found");
		}
		
		ResponseStructure<Address> resp=new ResponseStructure<Address>();
		resp.setMessage("Address updated");
		resp.setStatusCode(HttpStatus.OK.value());
		resp.setData(addressRepository.save(address));
		return new ResponseEntity<ResponseStructure<Address>>(resp, HttpStatus.OK);
	}
	
	public ResponseEntity<ResponseStructure<Address>> getAddressByBank(Bank bank){
		Optional<Address> add= addressRepository.getAddressByBank(bank.getBankId());
		if(add.isEmpty()) {
			throw new NoResourceFoundException("Address belonging to bank doesn't exist");
		}
		
		ResponseStructure<Address> resp=new ResponseStructure<Address>();
		resp.setMessage("Address found");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(add.get());
		return new ResponseEntity<ResponseStructure<Address>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<Address>> getAddressByCity(String city){
		Optional<Address> res=addressRepository.findByCity(city);
		if(res.isEmpty()) {
			throw new NoResourceFoundException("No record found");
		}
		
		ResponseStructure<Address> resp=new ResponseStructure<Address>();
		resp.setMessage("Address record found");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(res.get());
		return new ResponseEntity<ResponseStructure<Address>>(resp, HttpStatus.FOUND);
	}
	
	public ResponseEntity<ResponseStructure<List<Address>>> getAddressByCityAndStreet(String city, String street){
		List<Address> address=addressRepository.findByCityAndStreet(city, street);
		if(address.isEmpty()) {
			throw new NoResourceFoundException("No record matching city: "+city+" street:"+street+" found");
		}
		ResponseStructure<List<Address>> resp=new ResponseStructure<>();
		resp.setMessage("Address record found");
		resp.setStatusCode(HttpStatus.FOUND.value());
		resp.setData(address);
		return new ResponseEntity<ResponseStructure<List<Address>>>(resp, HttpStatus.FOUND);
	}
	
	
}
