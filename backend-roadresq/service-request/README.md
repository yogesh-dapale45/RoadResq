# service-request

Requests, matching, progress, bill, and (new) ratings and feedback.
Port 8083, Eureka name `service-request`. Tables: service_requests, request_details, request_bills, request_reviews.

## Ratings and feedback (all new)
Customer token:
  POST /api/requests/rateRequest   {"requestId": 7, "rating": 4, "comment": "Quick and friendly"}   -> 201
       rating 1 to 5 (required), comment optional (max 500). Only for YOUR request, only when it is COMPLETED,
       only once (409 "You have already rated this request").
  POST /api/requests/getReview     {"id": 7}      -> your review, or data = null if you have not rated yet
  POST /api/requests/getProviderRatings  {"providerIds": [3, 4]}   (used by provider-service)
       -> [{"providerId": 3, "average": 4.6, "reviewCount": 23}]   providers without reviews are left out
  POST /api/requests/getProviderReviews  {"providerId": 3, "limit": 10}   (used by provider-service)
       -> {"average", "reviewCount", "distribution": {"1":0,...,"5":13}, "reviews": [...]}
Provider token:
  GET  /api/requests/getMyRatings        -> same summary and the latest 20 reviews, for the logged-in provider
Note: in this service "providerId" always means the provider's USER id (the id in their login token).

## Everything else
See roadresq-flow.md (matching, accept, progress, completion and bill).
