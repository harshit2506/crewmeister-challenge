package com.crewmeister.cmcodingchallenge.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.crewmeister.cmcodingchallenge.entities.ExchangeRates;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRates, Long> {

	Optional<ExchangeRates> findTopByBaseCurrencyAndTargetCurrencyAndRateDateLessThanEqualOrderByRateDateDesc(
			String baseCurrency, String targetCurrency, LocalDate requestedDate);

	List<ExchangeRates> findByBaseCurrencyOrderByTargetCurrencyAscRateDateAscIdAsc(String baseCurrency, Pageable pageable);

	@Query("""
			    select f
			    from ExchangeRates f
			    where f.baseCurrency = :baseCurrency
			      and (
			            f.targetCurrency > :lastTargetCurrency
			         or (f.targetCurrency = :lastTargetCurrency
			             and f.rateDate > :lastRateDate)
			      )
			    order by f.targetCurrency asc,
			             f.rateDate asc
			""")
	List<ExchangeRates> findNextPage(@Param("baseCurrency") String baseCurrency,
			@Param("lastTargetCurrency") String lastTargetCurrency, @Param("lastRateDate") LocalDate lastRateDate,
			Pageable pageable);

	boolean existsByBaseCurrencyAndTargetCurrencyAndRateDate(String baseCurrency, String targetCurrency,
			LocalDate rateDate);

}
