package com.travel.dto;

public class FlightResponse {

	private String airlineCode;
	private String airline;
	private String flightNumber;
	private String departureTime;
	private String arrivalTime;
	private String duration;
	private String stops;
	private String price;
	private String deal;

	public FlightResponse() {
	}

	public FlightResponse(String airlineCode, String airline, String flightNumber, String departureTime,
			String arrivalTime, String duration, String stops, String price) {
		this.airlineCode = airlineCode;
		this.airline = airline;
		this.flightNumber = flightNumber;
		this.departureTime = departureTime;
		this.arrivalTime = arrivalTime;
		this.duration = duration;
		this.stops = stops;
		this.price = price;
	}

	public String getAirlineCode() {
		return airlineCode;
	}

	public String getAirline() {
		return airline;
	}

	public String getFlightNumber() {
		return flightNumber;
	}

	public String getDepartureTime() {
		return departureTime;
	}

	public String getArrivalTime() {
		return arrivalTime;
	}

	public String getDuration() {
		return duration;
	}

	public String getStops() {
		return stops;
	}

	public String getPrice() {
		return price;
	}

	public String getDeal() {
		return deal;
	}

	public void setDeal(String deal) {
		this.deal = deal;
	}
}
