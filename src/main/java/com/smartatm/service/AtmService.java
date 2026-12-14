package com.smartatm.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;
import com.smartatm.repository.AtmRepository;

/*
 * Our service needs access to AtmRepository because it must check duplicate codes 
 * and save ATM records.*/

@Service
public class AtmService {
	private final AtmRepository atmRepository;//To store the repository object so service methods can use it
	
	/*Spring sees that your AtmService constructor requires an AtmRepository.

Spring already masnages the repository bean because it extends JpaRepository.

So Spring provides that repository object when creating AtmService.*/
	public AtmService(AtmRepository atmRepository){
		this.atmRepository=atmRepository;//"Take the repository object Spring gives to my constructor and store it in my class-level variable."
	}
	
	public  Atm createAtm(Atm atm) {
		if(atmRepository.existsByAtmCode(atm.getAtmCode())) {
			throw new RuntimeException("ATM code already exists!");
		}
		
		return atmRepository.save(atm);
	}
	
	public List<Atm> getAllAtms(){
		
		return atmRepository.findAll();
		
	}
	public Atm getAtmById(Long id) {
	   return atmRepository.findById(id).orElseThrow(()-> new RuntimeException("atm not found"));//With orElseThrow(), you're extracting the actual ATM object.
	}
	
	public Atm updateAtm(Long id, Atm updatedAtm) {

	    // 1. Find the existing ATM
	    Atm existingAtm = atmRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("ATM not found"));

	  if(atmRepository.existsByAtmCodeAndAtmIdNot(updatedAtm.getAtmCode(),existingAtm.getAtmId())) {
		  throw new RuntimeException("Atm code already exists!");
		  
	  }
	 
	    // 2. Update editable fields
	    existingAtm.setBranchName(updatedAtm.getBranchName());
	    if (updatedAtm.getCity() != null) {
	        existingAtm.setCity(updatedAtm.getCity());
	    }
	    existingAtm.setAtmCode(updatedAtm.getAtmCode());
	    existingAtm.setAddressLine(updatedAtm.getAddressLine());
	    
	    existingAtm.setState(updatedAtm.getState());

	    existingAtm.setPinCode(updatedAtm.getPinCode());
	    existingAtm.setContactDetails(updatedAtm.getContactDetails());
	    
	    existingAtm.setArea(updatedAtm.getArea());
	    // 3. Save and return updated ATM
	    return atmRepository.save(existingAtm);
	}
	
	public Atm updateOperationalStatus(Long id, OperationalStatus newStatus) {

	    Atm existingAtm = atmRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("ATM not found"));

	    existingAtm.setOperationalStatus(newStatus);

	    return atmRepository.save(existingAtm);
	}
	public Atm deactivateAtm(Long id) {
		 Atm existingAtm = atmRepository.findById(id)
		            .orElseThrow(() -> new RuntimeException("ATM not found"));

		  if (Boolean.FALSE.equals(existingAtm.getActive())) {
		        throw new RuntimeException("ATM is already deactivated!");
		    }
		 existingAtm.setActive(false);

		return atmRepository.save(existingAtm);
	}
	
	public Atm activateAtm(Long id) {

	    // 1. Find the existing ATM
	    Atm existingAtm = atmRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("ATM not found"));

	    // 2. Check whether ATM is already active
	    if (Boolean.TRUE.equals(existingAtm.getActive())) {
	        throw new RuntimeException("ATM is already active!");
	    }

	    // 3. Activate the ATM
	    existingAtm.setActive(true);

	    // 4. Save and return the updated ATM
	    return atmRepository.save(existingAtm);
	}
	public List<Atm> getAllActiveAtms() {
	    return atmRepository.findByActiveTrue();
	}
	public List<Atm> getAtmsByStatus(OperationalStatus status) {
	    return atmRepository.findByOperationalStatus(status);
	}
}
