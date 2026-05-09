# HR Onboarding System — Frontend

React 18 + Vite 5 SPA for the [HR Onboarding System](../../README.md). Talks
to the Spring Boot backend through the API Gateway and individual services.

## Stack

- **React 18** with React Router v6
- **Vite 5** + `@vitejs/plugin-react-swc`
- **Axios** with a JWT-injecting interceptor
- **jwt-decode** for client-side claim inspection
- **ESLint** (flat config in `eslint.config.js`)

## Scripts

```bash
npm install
npm run dev       # start dev server at http://localhost:5173
npm run build     # production build → dist/
npm run preview   # serve the production build locally
npm run lint      # run ESLint
```

## Project Layout

```
src/
├── apis/
│   └── axiosClient.js      # axios instances per backend service + JWT interceptor
├── services/               # service-specific API wrappers
│   ├── authService.js
│   ├── applicationService.js
│   ├── documentService.js
│   ├── emailService.js
│   ├── employeeService.js
│   └── houseService.js
├── pages/
│   ├── Login.jsx
│   ├── Register.jsx
│   ├── Onboarding.jsx
│   ├── Pending.jsx
│   ├── employee/           # employee-facing pages
│   │   ├── Home.jsx
│   │   ├── PersonalInformation.jsx
│   │   ├── DocumentationPage.jsx
│   │   ├── VisaStatusManagement.jsx
│   │   └── Housing.jsx
│   └── hr/                 # HR-facing pages
│       ├── HrHome.jsx
│       ├── Hire.jsx
│       ├── EmployeeProfiles.jsx
│       ├── HrVisaStatusManagement.jsx
│       └── HouseManagement.jsx
├── components/
├── context/                # React context (auth, etc.)
├── guards/                 # route guards (auth / role)
├── utils/
├── App.jsx
└── main.jsx
```

## Backend URLs

[`src/apis/axiosClient.js`](src/apis/axiosClient.js) exports one axios client
per service:

| Client | URL |
| --- | --- |
| `axiosGatewayClient` | `http://localhost:9000` (recommended) |
| `axiosAuthClient` | `http://localhost:9005` |
| `axiosEmployeeClient` | `http://localhost:9001` |
| `axiosHousingClient` | `http://localhost:9003` |
| `axiosEmailClient` | `http://localhost:9004` |

Going through the gateway is preferred — direct clients exist mostly for
local debugging. **Don't enable CORS in downstream services** when going
through the gateway; CORS is handled there.

## Authentication

On login the JWT is stored in `localStorage` under the key `token`. The axios
interceptor in `axiosClient.js` attaches it to every outbound request as
`Authorization: Bearer <token>`.

## Configuration

Backend URLs are currently hard-coded in `axiosClient.js`. To point at a
different environment, replace those literals or refactor to read from
`import.meta.env.VITE_*` variables and add a `.env.local` (already
git-ignored).
