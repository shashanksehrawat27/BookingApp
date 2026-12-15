# Showtime local client

A small browser UI for exercising the BookingApp REST API. It uses plain HTML, CSS, and JavaScript.

## Run locally

1. Start the API from the repository root: `./mvnw spring-boot:run`
2. In another terminal, serve this folder: `python3 -m http.server 5500 --directory client`
3. Open `http://localhost:5500`.

The API must be available at `http://localhost:8081` (or change the API base URL in the page). The server stores data in memory, so shows and bookings reset when it restarts.
