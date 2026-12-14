package com.smartatm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartatm.entity.Atm;
import com.smartatm.enums.OperationalStatus;

public interface AtmRepository 
	extends JpaRepository<Atm,Long>{
	
	boolean existsByAtmCode(String atmCode);
	boolean existsByAtmCodeAndAtmIdNot(String atmCode, Long atmId);
	List<Atm> findByActiveTrue();
	List<Atm> findByOperationalStatus(OperationalStatus status);
}
