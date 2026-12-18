# RoadResQ – Phase 2 (registry, gateway, user-service)

Requirements: Java 17, Maven, MySQL running on localhost:3306.

Start order (each in its own terminal, `mvn spring-boot:run`):
1. registry      -> http://localhost:8761
2. user-service  -> :8081  (creates DB `roadresq_user`, seeds admin)
3. gateway       -> :8080  (the only URL the React app should call)

Test through the gateway (port 8080):

# customer register
curl -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' \
  -d '{"name":"Asha","email":"asha@test.com","phone":"9876543210","password":"Passw0rd!"}'

# customer/admin login
curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@roadresq.com","password":"Admin@12345"}'

# provider register / login
curl -X POST localhost:8080/api/auth/provider/register -H 'Content-Type: application/json' \
  -d '{"name":"Ravi Garage","email":"ravi@test.com","phone":"9123456780","password":"Passw0rd!"}'
curl -X POST localhost:8080/api/auth/provider/login -H 'Content-Type: application/json' \
  -d '{"email":"ravi@test.com","password":"Passw0rd!"}'

# protected endpoints
curl localhost:8080/api/users/me     -H "Authorization: Bearer <accessToken>"
curl localhost:8080/api/providers/me -H "Authorization: Bearer <providerAccessToken>"

# refresh (rotates) / logout
curl -X POST localhost:8080/api/auth/refresh -H 'Content-Type: application/json' -d '{"refreshToken":"<refreshToken>"}'
curl -X POST localhost:8080/api/auth/logout  -H 'Content-Type: application/json' -d '{"refreshToken":"<refreshToken>"}'
