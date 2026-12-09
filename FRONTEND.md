# Frontend and Spring Boot API

The frontend is a set of static HTML, CSS, and JavaScript files. The Spring Boot API remains
separate under `backend/`. The frontend defaults to the deployed Railway API configured in
`api-config.js`; serving the frontend locally does not start or select a local backend.

## Run the frontend locally against Railway

1. Serve this repository root over HTTP with VS Code Live Server or another static-file server.
   For example, run `python -m http.server 5500` from the repository root.
2. Open `http://localhost:5500/index.html` (not a `file://` URL).
3. In Railway, make sure the backend service's `CORS_ORIGINS` variable includes
   `http://localhost:5500` and the exact origin hosting the deployed frontend, separated by
   commas. Include the scheme and any port. The production backend requires this setting; if an
   origin is missing, browsers will block frontend API requests even when the API is reachable.
4. Use a test account when registering or signing in locally: requests go to the deployed API and
   create or access data in its database.

The API base URL can be overridden by setting `window.QUIZORA_API_BASE_URL` before `api.js` loads.
The current `api-config.js` value is the default for both local and deployed frontend use.

## Connected API flows

- Student and institutional registration and login use the documented `/api/auth` endpoints.
- The student dashboard and institution portal load their documented dashboard, progress,
  institution, and report-summary DTOs.
- Courses and available years come from `/api/courses`; quizzes save answers and submit through
  `/api/quizzes`. Correct answers are shown only in the result review.
- CSV and PDF institution reports download from the documented report-export endpoint.
- Subscription activation uses `POST /api/subscriptions/subscribe`. This endpoint is documented
  as a mock and activates immediately; it does not collect money or redirect to a payment provider.

The external payment-provider callback remains unimplemented until its endpoint and response
contract are confirmed.
