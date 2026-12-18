# RoadResQ frontend (React + Vite)

## Run it
```bash
npm install
npm run dev          # opens on http://localhost:5173
```
- Open the app at **http://localhost:5173** (not the 192.168.x.x address): the gateway only allows the
  origins `http://localhost:5173` and `http://localhost:3000`.
- The API address is in `.env` (`VITE_API_BASE_URL=http://localhost:4080`, the gateway).
  Restart `npm run dev` after changing it.
- Backend must be running: registry, user-service, catalogue-service, service-request,
  provider-service, gateway.

## Folder structure
```
src/
  main.jsx                 starts the app (router + toasts + login state)
  App.jsx                  ALL routes in one place

  api/                     one file per backend area, nothing else talks to the server
    axiosClient.js           adds the token, refreshes it on 401, unwraps { data }
    authApi.js               register / login / logout            (user-service)
    userApi.js               customer profile                      (user-service)
    catalogueApi.js          services and prices                   (catalogue-service)
    requestApi.js            customer requests + bill              (service-request)
    providerRequestApi.js    nearby / accept / jobs / progress / complete (service-request)
    providerApi.js           provider profile, services, location  (provider-service)
    adminProviderApi.js      approve / reject / suspend            (provider-service)

  context/
    AuthContext.jsx          who is logged in (id, email, role) + login/logout functions
    ToastContext.jsx         the small success/error messages

  hooks/
    useFetch.js              load data, loading + error state, reload, silent auto-refresh
    useGeolocation.js        "use my current location"

  utils/                   constants (roles, statuses), token storage, jwt reader, formatters, error text

  components/
    common/                  Button, Input, Select, TextArea, Card, Modal, Alert, Spinner,
                             StatusBadge, EmptyState, PageHeader, InfoRow, DataState
    layout/                  Navbar, AppLayout (navbar + page), AuthLayout (login card)
    routing/                 ProtectedRoute (by role), GuestRoute, RootRedirect
    auth/                    LoginForm, RegisterForm  (used for customer AND provider)
    billing/                 BillCard                 (shown to customer and provider)
    customer/                ProfileCard, ActiveRequestBanner, RequestCard, RequestDetailsView,
                             CancelRequestModal, BillSection
      request-wizard/          Stepper, VehicleStep, ServiceStep, ServiceOptionCard,
                               LocationStep, ReviewStep
    provider/                ProfileSummary, AvailabilityCard, RadiusCard, LocationCard, ServicesCard,
                             LocationSharingToggle, NearbyRequestsSection, NearbyRequestCard,
                             ActiveJobCard, CompleteJobModal, JobHistory
    admin/                   ServiceTable, ServiceFormModal, ProviderTable, ProviderDetailsModal,
                             ApprovalModal

  pages/                   one file per screen; a page only arranges components
    auth/      LoginPage, RegisterPage, ProviderLoginPage, ProviderRegisterPage
    customer/  CustomerHomePage, NewRequestPage, MyRequestsPage, RequestDetailsPage
    provider/  ProviderProfilePage, ProviderJobsPage
    admin/     AdminServicesPage, AdminProvidersPage
  styles/global.css        all the styling
```
Rule of thumb: **api/** talks to the server, **components/** are the building blocks,
**pages/** put them together, **App.jsx** decides which page lives at which URL.

## Screens and the API each one uses
| URL | Who | What | API calls |
|---|---|---|---|
| /login, /register | customer, admin | log in / sign up | auth/login, auth/register |
| /provider/login, /provider/register | provider | log in / sign up | auth/provider/login, auth/provider/register |
| /customer | customer | profile + active request | users/me, requests/getMyRequests |
| /customer/new-request | customer | 4-step wizard: vehicle, service, location, review | services/getServices, requests/createRequest |
| /customer/requests | customer | list, filter, cancel | requests/getMyRequests, requests/cancelRequest |
| /customer/requests/:id | customer | details (auto-refresh), bill when completed | requests/getRequest, requests/getBill |
| /provider | provider | profile, services, location, radius, go available | provider/getMyProfile, updateServices, updateLocation, updateRadius, setAvailability |
| /provider/jobs | provider | nearby requests, accept, progress, complete, history | requests/getNearbyRequests, acceptRequest, getMyJobs, updateProgress, completeRequest |
| /admin/services | admin | add / edit / (de)activate services | services/getAllServices, addService, updateService, changeStatus |
| /admin/providers | admin | review, approve, reject, suspend | admin/providers/getProviders, getProvider, changeApprovalStatus |

## Try it end to end (4 browser windows, or log in/out)
1. **Admin** (admin@roadresq.com): *Services* -> add "Puncture Repair" for CAR.
2. **Provider**: register -> *My profile*: tick the service, "Use my current location", save.
3. **Admin**: *Providers* (filter Pending) -> Approve.
4. **Provider**: *My profile* -> Go available -> *Jobs*, tick "Share my location automatically".
5. **Customer**: register -> *New request*: vehicle -> service -> location -> Request help.
6. **Provider**: *Jobs* shows the request within 10 seconds -> Accept -> "I'm on my way" ->
   "Start work" -> "Complete job" (optional extra charges) -> bill shown.
7. **Customer**: request page updates by itself; after completion the bill appears.

## Notes
- Tokens are kept in `localStorage`. That is fine for development; for production consider
  httpOnly cookies set by the backend.
- When the 15-minute access token expires, `axiosClient.js` silently uses the refresh token and
  repeats the call. If that fails too, the user is logged out.
- The role is read from the token only to choose which screens to show; the server checks the
  token and role again on every call.
- Online payment is not built yet: the bill shows "UNPAID" with a note.
- Providers must keep their location fresh (server ignores locations older than 30 minutes):
  tick "Share my location automatically" on the Jobs page.
