# provider-service

Provider working profile (approval, services, location, availability) **plus live tracking and
"providers near me"**. Port 8084, Eureka name `provider-service`, schema `roadresq`
(tables: provider_profiles, provider_services).

## Ids (read this once)
| Name | Where | Means |
|---|---|---|
| `userId` | users.user_id (user-service); provider_profiles.user_id | the provider's LOGIN account. It is the `sub` in the access token, and what service-request stores in `service_requests.provider_id` |
| `providerId` | provider_profiles.provider_id (this service's primary key); provider_services.provider_id | the provider's WORKING PROFILE. Admin screens and `provider_services` use it |
Lookups from the token or from service-request use `userId`; everything inside this service uses `providerId`.
`ProviderProfileResponseDto` returns both.

## New: needs Kafka
```bash
docker compose -f docker-compose.kafka.yml up -d     # one-node Kafka on localhost:9092
```
Without Kafka the service still starts and everything works except the live push to customers
(locations are still saved; customers fall back to asking every 10 s).
Other brokers: set `KAFKA_BOOTSTRAP_SERVERS`.

## Gateway
See ../backend-patches.md: one extra path (`/api/tracking/**`) and one WebSocket route (`/ws/**`).

## Start order
registry, user-service, catalogue-service, service-request, provider-service, gateway
(service-request and provider-service call each other at run time; either order works)

## Endpoints (through the gateway)
Provider token:
  GET   /api/provider/getMyProfile
  PUT   /api/provider/updateRadius        {"serviceRadiusKm": 15}
  PUT   /api/provider/updateServices      {"serviceTypeIds": [1,2]}
  PUT   /api/provider/updateLocation      {"latitude": 18.5204, "longitude": 73.8567}
  PATCH /api/provider/setAvailability     {"available": true}
  POST  /api/provider/shareLocation       {"latitude": 18.5204, "longitude": 73.8567}      NEW
        -> {"tracking": true, "requestId": 7}   (tracking = the customer is following you live)
Customer token:
  POST  /api/tracking/getProviderLocation {"requestId": 7}                                  NEW
        -> name, phone, last position of the provider of that request (404 if it is not your request)
  POST  /api/tracking/nearbyProviders     {"latitude": 18.5204, "longitude": 73.8567, "serviceTypeId": 1}   NEW
        -> available providers whose OWN service radius covers that point (serviceTypeId optional),
           each with averageRating (null = no reviews yet) and ratingCount
  POST  /api/provider/getPublicProfile    {"providerId": 3}                                  NEW (ratings)
        -> name, member since, radius, services, average rating, rating bars, latest 10 reviews
           (providerId = the profile id; approved providers only; no phone/email)
Admin token:
  POST  /api/admin/providers/getProviders {"status": "PENDING"}  or {}
  POST  /api/admin/providers/getProvider  {"providerId": 1}
  PATCH /api/admin/providers/changeApprovalStatus
        {"providerId": 1, "status": "APPROVED"}
        {"providerId": 1, "status": "REJECTED", "reason": "ID proof not clear"}

## WebSocket (customer)
  URL        ws://localhost:4080/ws         (through the gateway; STOMP)
  CONNECT    header  Authorization: Bearer <accessToken>
  SUBSCRIBE  /topic/request/{requestId}/location      (only for YOUR request, only while a provider is assigned)
  message    {"requestId":7,"providerId":3,"latitude":18.53,"longitude":73.85,"updatedAt":1765360000000}
