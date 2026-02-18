package com.travel.controller;

import com.travel.dto.FlightResponse;
import com.travel.service.FlightService;
import com.travel.service.AmadeusService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

	private final FlightService flightService;
	private final AmadeusService amadeusService;

	public FlightController(FlightService flightService, AmadeusService amadeusService) {
		this.flightService = flightService;
		this.amadeusService = amadeusService;
	}

	@GetMapping("/search")
	public List<FlightResponse> searchFlights(@RequestParam String from, @RequestParam String to,
			@RequestParam String date) {

		return flightService.searchFlights(from, to, date);
	}

	@GetMapping("/token")
	public String getToken() {
		return amadeusService.getAccessToken();
	}
}
