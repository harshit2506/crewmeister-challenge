package com.crewmeister.cmcodingchallenge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.crewmeister.cmcodingchallenge.entities.Currencies;

@Repository
public interface CurrencyRepository extends JpaRepository<Currencies, String> {
	
	public boolean existsByCodeIgnoreCase(String code);

}
