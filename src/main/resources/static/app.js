// 🌍 GLOBAL AIRPORT DATABASE
const airports = [
    // India
    { code: "DEL", city: "New Delhi" },
    { code: "BOM", city: "Mumbai" },
    { code: "BLR", city: "Bengaluru" },
    { code: "HYD", city: "Hyderabad" },
    { code: "MAA", city: "Chennai" },
    { code: "CCU", city: "Kolkata" },

    // Middle East
    { code: "DXB", city: "Dubai" },
    { code: "AUH", city: "Abu Dhabi" },
    { code: "DOH", city: "Doha" },

    // Asia
    { code: "SIN", city: "Singapore" },
    { code: "BKK", city: "Bangkok" },
    { code: "KUL", city: "Kuala Lumpur" },
    { code: "HKG", city: "Hong Kong" },

    // Europe
    { code: "LHR", city: "London Heathrow" },
    { code: "CDG", city: "Paris" },
    { code: "FRA", city: "Frankfurt" },
    { code: "AMS", city: "Amsterdam" },

    // USA
    { code: "JFK", city: "New York" },
    { code: "LAX", city: "Los Angeles" },
    { code: "ORD", city: "Chicago" },

    // Australia
    { code: "SYD", city: "Sydney" }
];

setupAutocomplete("from", "fromSuggestions");
setupAutocomplete("to", "toSuggestions");

function setupAutocomplete(inputId, suggestionId) {
    const input = document.getElementById(inputId);
    const box = document.getElementById(suggestionId);

    input.addEventListener("input", () => {
        const value = input.value.toLowerCase();
        box.innerHTML = "";

        if (!value) {
            box.style.display = "none";
            return;
        }

        const matches = airports.filter(a =>
            a.city.toLowerCase().includes(value) ||
            a.code.toLowerCase().includes(value)
        );

        matches.forEach(a => {
            const item = document.createElement("div");
            item.className = "suggestion-item";
            item.innerHTML = `<strong>${a.code}</strong> - ${a.city}`;

            item.onclick = () => {
                input.value = a.code;
                box.style.display = "none";
            };

            box.appendChild(item);
        });

        box.style.display = matches.length ? "block" : "none";
    });
}

async function searchFlights() {

    const from = document.getElementById("from").value.toUpperCase();
    const to = document.getElementById("to").value.toUpperCase();
    const date = document.getElementById("date").value;

    if (!from || !to || !date) {
        alert("Enter all fields");
        return;
    }

    document.getElementById("loading").style.display = "block";
    document.getElementById("results").innerHTML = "";

    const response = await fetch(`/api/flights/search?from=${from}&to=${to}&date=${date}`);
    const flights = await response.json();

    document.getElementById("loading").style.display = "none";

    flights.sort((a, b) => a.price - b.price);

    const highestPrice = flights[flights.length - 1].price;

    flights.forEach((f, index) => {

        const savings = Math.round(highestPrice - f.price);

        const card = document.createElement("div");
        card.className = "card result-card p-3 mb-3";

        if (f.deal === "CHEAPEST") card.classList.add("best-deal");

        card.innerHTML = `
        <div class="row align-items-center">

            <div class="col-md-3 d-flex align-items-center">
                <div class="airline-icon">✈</div>
                <div>
                    <div class="airline-name">
                        ${f.airline}
                        ${f.deal === "CHEAPEST"
                ? '<span class="badge bg-success ms-2">BEST PRICE</span>'
                : ''}
                    </div>

                    <div class="flight-number">${f.airlineCode} ${f.flightNumber}</div>
                    <div class="route">${from} → ${to}</div>
                </div>
            </div>

            <div class="col-md-3">
                <strong>${formatTime(f.departureTime)}</strong> ✈
                <strong>${formatTime(f.arrivalTime)}</strong>
                <div class="text-muted">${f.duration} • ${f.stops}</div>
            </div>

            <div class="col-md-3">
                <div class="price">₹ ${f.price}</div>

                ${savings > 0
                ? `<small class="text-danger">Save ₹ ${savings}</small>`
                : ''}

                ${f.deal === "CHEAPEST"
                ? `<div class="text-success fw-semibold" style="font-size:12px">
                         Lowest price today
                       </div>`
                : ''}
            </div>

            <div class="col-md-3">
			<button class="btn btn-success w-100"
			onclick="bookFlight('${from}','${to}','${date}')">
			    Select
			</button>
			
			


                ${f.deal === "CHEAPEST"
                ? '<small class="text-danger fw-semibold">Only few seats left</small>'
                : ''}
            </div>

        </div>`;
        document.getElementById("results").appendChild(card);
    });
}

function bookFlight(from, to, date){

    const d = new Date(date);
    const day = String(d.getDate()).padStart(2,'0');
    const month = String(d.getMonth()+1).padStart(2,'0');

    const searchCode = `${from}${day}${month}${to}1`;

    const url =
    "https://tp.media/r?marker=704297&p=4114&trs=499600&u=" +
    encodeURIComponent("https://www.aviasales.com/search/" + searchCode);

    window.open(url, "_blank");
}


function formatTime(dt) {
    return new Date(dt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}
