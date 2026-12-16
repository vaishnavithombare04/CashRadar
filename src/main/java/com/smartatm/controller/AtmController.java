package com.smartatm.controller;
import java.util.List;

import org.springframework.web.bind.annotation.RestController;

import com.smartatm.entity.Atm;
import com.smartatm.service.AtmService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/atms")
public class AtmController {
	private final AtmService atmService;
	
	public AtmController(AtmService atmService) {//Spring automatically injects the AtmService bean into the controller. Since it has one constructor, @Autowired is not required.
		
		this.atmService=atmService;
	}
	
	//method for get for all atms
	@GetMapping
	public List<Atm> getAllAtms(){
		return atmService.getAllAtms();//It sends the returned List<Atm> back to Spring.
		
	}
	@GetMapping("/{id}")
	public Atm getAtmById(@PathVariable Long id) {
		return atmService.getAtmById(id);
	}
	
	@PostMapping
	public Atm createAtm(@RequestBody Atm atm) {//@RequestBody converts incoming JSON into an Atm object.
	    return atmService.createAtm(atm);
	}
	@PutMapping("/{id}")
	public Atm updateAtm(
	        @PathVariable Long id,
	        @RequestBody Atm updatedAtm) {

	    return atmService.updateAtm(id, updatedAtm);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Atm> deactivateAtm(@PathVariable Long id) {
	    return ResponseEntity.ok(atmService.deactivateAtm(id));
	}

}