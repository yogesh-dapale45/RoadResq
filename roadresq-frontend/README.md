# RoadResQ frontend (React + Vite)

## Run it
```bash
npm install
npm run dev          # opens on http://localhost:5173
npm test             # 44 checks: every screen, map search, live tracking, token expiry, ratings
npm run build        # production build into dist/
```
- Open the app at **http://localhost:5173** (not a 192.168.x.x address): the gateway only allows the
  origins `http://localhost:5173` and `http://localhost:3000` (for the API and for the WebSocket).
- The API address is in `.env` (`VITE_API_BASE_URL=http://localhost:4080`, the gateway).
  Restart `npm run dev` after changing it.
- Backend: registry, user-service, catalogue-service, service-request, provider-service, gateway, and
  **Kafka** (live tracking). See `backend-patches.md` for the gateway/user-service edits.

## Free map tools used (no API keys)
| What | Tool | Notes |
|---|---|---|
| Map display | **Leaflet** + **OpenStreetMap** tiles | free; the tile server is for light use. For heavy traffic use a tile host (MapTiler, Stadia ...) by changing `TILE_URL` in `src/components/map/mapConfig.js` |
| Address search + suggestions, and "what is at this point" | **Photon** (photon.komoot.io, OpenStreetMap data) | free, built for search-as-you-type; fair-use server. For heavy traffic run your own Photon or use a paid geocoder: only `src/api/geocodeApi.js` changes |
| Current position | the browser's own geolocation | works on localhost and https |
Attribution ("© OpenStreetMap contributors") is shown on every map, as the licence requires.

## Folder structure
```
src/
  main.jsx, App.jsx        start-up and ALL routes in one place
  api/                     one file per backend area (the only code that talks to servers)
    axiosClient.js           token handling: renews the access token BEFORE it expires, retries once on 401
    geocodeApi.js            address search / reverse lookup (Photon; plain fetch, never sends our token)
    trackingApi.js           provider location + providers near a point
    authApi, userApi, catalogueApi, requestApi, providerRequestApi, providerApi, adminProviderApi, reviewApi
  context/                 AuthContext (who is logged in + inactivity logout), ToastContext
  hooks/                   useFetch, useGeolocation, useProviderTracking (WebSocket), useDebounce,
                           useNow, useKeepSessionAlive
  utils/                   constants, session rules, token storage, jwt reader, geo maths, formatters
  components/
    common/                Button, Input, Card, Modal, Skeleton, StatTile, StatusBadge, DataState ...
    layout/                Navbar (icons, avatar menu, mobile), AppLayout, AuthLayout (split screen)
    map/                   LocationPicker (search + tap + drag + my location), AddressSearchInput,
                           TrackingMap, leafletIcons, mapConfig
    reviews/               StarRating (show), StarInput (choose), RatingSummary (bars), ReviewList
    customer/              RequestTimeline, LiveTrackingCard, NearbyProvidersPanel, ReviewSection,
                           ProviderProfileModal, request-wizard/ ...
    provider/              LocationCard, LocationSharingToggle, ActiveJobCard, NearbyRequestsSection ...
    admin/                 ServiceTable, ProviderTable, modals
  pages/                   one file per screen (LandingPage, auth/, customer/, provider/, admin/)
  styles/global.css        all styling (design tokens at the top)
tests/                     units.test.js (logic), pages.test.jsx (screens)
```

## What the screens do
| Who | Screen | Highlights |
|---|---|---|
| everyone | `/` landing page, login, register | colourful split login, clear errors, "why you were logged out" notice |
| customer | New request (4 steps) | step 3: search an address (suggestions as you type), tap the map, drag the pin, or "My location"; shows **available providers around that spot** (each provider's own radius is respected) |
| customer | Request details | status timeline; **live map** with the provider moving, distance, arrival estimate, call button; bill when done; then **rate the provider** (1 to 5 stars + feedback) |
| customer | Providers (near-you list, tracking card) | every provider shows **stars and number of reviews** (or "New"); "View profile" opens services, radius, rating bars and recent reviews |
| provider | My profile | choose location on a map with your **service-area circle**, services, radius, availability checklist |
| provider | Ratings | your average, a bar for each star level, and the latest reviews (no customer names) |
| provider | Jobs | nearby requests, accept, progress buttons, map of the customer, **live location sharing** (every 5 s on a job, every 60 s otherwise), complete + bill |
| admin | Services, Providers | tables, forms, approvals |

## How live tracking works (simple)
1. The provider's phone sends its position every 5 s (`POST /api/provider/shareLocation`).
2. The server puts it on **Kafka**; a consumer pushes it over a **WebSocket** (`ws://localhost:4080/ws`, STOMP).
3. The customer's request page is subscribed to `/topic/request/{id}/location` and moves the car on the map.
   The server checks that you own that request before letting you subscribe.
4. If the WebSocket is down, the page asks the server every 10 s instead, so the map still moves.

## Sessions and token expiry
- Access token: 15 minutes. The app renews it automatically (using the refresh token) while you use the site.
- Refresh token: **30 minutes, renewed every time it is used** (needs the user-service change in
  `backend-patches.md`). Leave for longer than that and you must log in again.
- The browser enforces the same rule: no mouse/keyboard activity for 30 minutes, or reopening the site
  after a long break, logs you out with a message.
- Pages that watch for you (live tracking, provider Jobs page) count as activity while open.

## Try it end to end
1. **Admin** (admin@roadresq.com): Services -> add "Puncture Repair" for CAR.
2. **Provider**: register -> My profile: tick the service, pick your location on the map, save.
3. **Admin**: Providers (Pending) -> Approve.
4. **Provider**: My profile -> Go available -> Jobs (keep this page open).
5. **Customer**: New request -> CAR -> service -> search a place: you should see the provider listed
   -> Request help.
6. **Provider**: accept -> "I'm on my way" (location sharing turns on) -> keep moving / sharing.
7. **Customer**: the request page shows the car moving live. Then "Start work", "Complete job", bill.

## Notes
- Tokens are kept in `localStorage` (fine for development; production would prefer httpOnly cookies).
- Payment (Razorpay) is not built yet: the bill shows UNPAID. Rating is open as soon as a job is COMPLETED;
  once payment exists it can be required to be PAID first.
- The WebSocket is authenticated once, when it connects. It reconnects with a fresh token if dropped.
