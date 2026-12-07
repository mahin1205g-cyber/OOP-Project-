# SERMS Frontend

Responsive React + Vite workspace for citizens, administrators, and rescue teams. It uses the Spring Boot API for authentication, map search/reverse geocoding, emergency reports, assignments, progress history, and notifications. English/Bengali and light/dark preferences remain stored in the browser.

## Run locally

From this `frontend` directory:

```bash
npm install
npm run dev
```

The API defaults to `http://localhost:8080`. Set `VITE_API_BASE_URL` before starting Vite if the backend runs elsewhere. Start the backend with its environment variables set; map tiles and location search need internet access.

The project uses React Leaflet and Leaflet with OpenStreetMap tiles. The map shows OpenStreetMap attribution; location search is relayed through the backend so Nominatim throttling, caching, and Bangladesh boundary checks remain server-side.
