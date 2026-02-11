package com.crewmeister.cmcodingchallenge.config;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.crewmeister.cmcodingchallenge.constants.Constants;
import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
public class CacheConfig {
	@Bean
	public CacheManager cacheManager() {
		CaffeineCache forexCache = new CaffeineCache(Constants.EXCHANGE_RATE_CACHE,
				Caffeine.newBuilder().expireAfterWrite(24, TimeUnit.HOURS).maximumSize(10000).build());
		SimpleCacheManager manager = new SimpleCacheManager();
		manager.setCaches(List.of(forexCache));
		return manager;
	}
}
