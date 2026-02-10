package com.crewmeister.cmcodingchallenge.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;

@Configuration
public class WebClientConfig {

	@Value(value = "${bundesbank.base.url}")
	private String bundesBankBaseUrl;

	@Bean
	public WebClient bundesBankWebClient() {
		return WebClient.builder().baseUrl(bundesBankBaseUrl)
				.clientConnector(new ReactorClientHttpConnector(HttpClient.create()
						.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000).responseTimeout(Duration.ofSeconds(5))))
				.build();
	}

}
