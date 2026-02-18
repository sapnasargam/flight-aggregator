//package com.travel.service;
//
//import com.travel.dto.FlightResponse;
//
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class FlightService {
//
//	private static final Logger log = LoggerFactory.getLogger(FlightService.class);
//
//	private final AmadeusService amadeusService;
//	private final FlightSearchService flightSearchService;
//	private final FlightSearchHistoryRepository historyRepository;
//
//	public FlightService(AmadeusService amadeusService, FlightSearchService flightSearchService,
//			FlightSearchHistoryRepository historyRepository) {
//		this.amadeusService = amadeusService;
//		this.flightSearchService = flightSearchService;
//		this.historyRepository = historyRepository;
//	}
//
//	public List<FlightResponse> searchFlights(String from, String to, String date) {
//
//		// backend validation
//		if (from == null || from.isBlank() || to == null || to.isBlank() || date == null || date.isBlank()) {
//
//			throw new IllegalArgumentException("Invalid search parameters");
//		}
//
//		from = from.trim().toUpperCase();
//		to = to.trim().toUpperCase();
//
//		try {
//			FlightSearchHistory history = new FlightSearchHistory();
//			history.setOrigin(from);
//			history.setDestination(to);
//			history.setTravelDate(LocalDate.parse(date));
//
//			historyRepository.save(history);
//
//			log.info("Search saved: {} -> {} {}", from, to, date);
//		} catch (Exception e) {
//			log.error("DB save failed", e);
//		}
//
//		Map<String, Object> apiResponse = amadeusService.searchFlights(from, to, date);
//
//		return flightSearchService.mapFlightOffers(apiResponse);
//	}
//}



package com.travel.service;

import com.travel.dto.FlightResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FlightService {

    private static final Logger log = LoggerFactory.getLogger(FlightService.class);

    private final AmadeusService amadeusService;
    private final FlightSearchService flightSearchService;

    public FlightService(AmadeusService amadeusService,
                         FlightSearchService flightSearchService) {
        this.amadeusService = amadeusService;
        this.flightSearchService = flightSearchService;
    }

    public List<FlightResponse> searchFlights(String from, String to, String date) {

        if (from == null || from.isBlank() ||
            to == null || to.isBlank() ||
            date == null || date.isBlank()) {

            throw new IllegalArgumentException("Invalid search parameters");
        }

        from = from.trim().toUpperCase();
        to = to.trim().toUpperCase();

        log.info("Flight search: {} -> {} {}", from, to, date);

        Map<String, Object> apiResponse =
                amadeusService.searchFlights(from, to, date);

        return flightSearchService.mapFlightOffers(apiResponse);
    }
}

