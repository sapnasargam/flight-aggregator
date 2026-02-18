package com.travel.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.util.Map;

@Service
public class AmadeusService {

	private final WebClient webClient = WebClient.builder().baseUrl("https://test.api.amadeus.com").build();

	@Value("${amadeus.client.id}")
	private String clientId;

	@Value("${amadeus.client.secret}")
	private String clientSecret;

	private String cachedToken;
	private Instant tokenExpiryTime;

	public String getAccessToken() {

		if (cachedToken != null && tokenExpiryTime != null && Instant.now().isBefore(tokenExpiryTime)) {
			return cachedToken;
		}

		Map<String, Object> response = webClient.post().uri("/v1/security/oauth2/token")
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.bodyValue(
						"grant_type=client_credentials" + "&client_id=" + clientId + "&client_secret=" + clientSecret)
				.retrieve().bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
				}).block();

		cachedToken = response.get("access_token").toString();

		int expiresIn = Integer.parseInt(response.get("expires_in").toString());
		tokenExpiryTime = Instant.now().plusSeconds(expiresIn - 60);

		return cachedToken;
	}

	public Map<String, Object> searchFlights(String from, String to, String date) {

		String token = getAccessToken();

		return webClient.get()
				.uri(uriBuilder -> uriBuilder.path("/v2/shopping/flight-offers").queryParam("originLocationCode", from)
						.queryParam("destinationLocationCode", to).queryParam("departureDate", date)
						.queryParam("adults", 1).queryParam("max", 5)
						.queryParam("currencyCode", "INR")// faster response
						.build())
				.headers(headers -> headers.setBearerAuth(token)).retrieve()
				.bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
				}).block();
	}
}
