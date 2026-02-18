package com.travel.service;

import com.travel.dto.FlightResponse;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FlightSearchService {

	@SuppressWarnings("unchecked")
	public List<FlightResponse> mapFlightOffers(Map<String, Object> apiResponse) {

	    List<FlightResponse> responseList = new ArrayList<>();

	    if (apiResponse == null || apiResponse.get("data") == null)
	        return responseList;

	    Map<String, Object> dictionaries =
	            (Map<String, Object>) apiResponse.get("dictionaries");

	    Map<String, String> carriers =
	            dictionaries != null
	                    ? (Map<String, String>) dictionaries.get("carriers")
	                    : new HashMap<>();

	    List<?> data = (List<?>) apiResponse.get("data");

	    for (Object obj : data) {

	        Map<String, Object> offer = (Map<String, Object>) obj;
	        Map<String, Object> itinerary =
	                ((List<Map<String, Object>>) offer.get("itineraries")).get(0);

	        String duration = formatDuration(itinerary.get("duration").toString());

	        List<Map<String, Object>> segments =
	                (List<Map<String, Object>>) itinerary.get("segments");

	        String stops = segments.size() == 1
	                ? "Non-stop"
	                : (segments.size() - 1) + " Stop";

	        // airline code
	        String airlineCode = segments.get(0).get("carrierCode").toString();

	        // airline full name
	        String airline = carriers.getOrDefault(airlineCode, airlineCode);

	        // ✅ flight number added
	        String flightNumber = segments.get(0).get("number").toString();

	        String departureTime =
	                ((Map<String, Object>) segments.get(0).get("departure"))
	                        .get("at").toString();

	        String arrivalTime =
	                ((Map<String, Object>) segments.get(segments.size() - 1).get("arrival"))
	                        .get("at").toString();

	        String price =
	                ((Map<String, Object>) offer.get("price")).get("total").toString();

	        responseList.add(new FlightResponse(
	                airlineCode,
	                airline,
	                flightNumber,
	                departureTime,
	                arrivalTime,
	                duration,
	                stops,
	                price
	        ));
	    }

	    double minPrice = responseList.stream()
	            .mapToDouble(f -> Double.parseDouble(f.getPrice()))
	            .min().orElse(0);

	    boolean marked = false;
	    for (FlightResponse f : responseList) {
	        if (!marked && Double.parseDouble(f.getPrice()) == minPrice) {
	            f.setDeal("CHEAPEST");
	            marked = true;
	        }
	    }

	    return responseList;
	}

    private String formatDuration(String d) {
        d = d.replace("PT", "");
        return d.replace("H", "h ").replace("M", "m");
    }
	
	 

}
