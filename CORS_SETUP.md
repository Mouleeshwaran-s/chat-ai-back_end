# CORS Configuration for Zoho Catalyst

This project now includes a comprehensive CORS solution specifically designed for Zoho Catalyst AppSail deployment.

## ✅ What's Implemented

### 1. Enhanced CORS Filter (`CORSHeaderFilter.java`)

The new `CORSHeaderFilter` provides:

- **Dynamic Origin Handling**: Automatically allows requests from:
  - `localhost` and `127.0.0.1` (for local development)
  - `catalystappsail.in` domains (for Catalyst deployment)
  - Common hosting platforms (Vercel, Netlify, GitHub Pages, ngrok)

- **Comprehensive Headers**: Sets all necessary CORS headers:
  - `Access-Control-Allow-Origin`
  - `Access-Control-Allow-Credentials: true`
  - `Access-Control-Allow-Methods`
  - `Access-Control-Allow-Headers`
  - `Access-Control-Expose-Headers`
  - `Access-Control-Max-Age`

- **Preflight Handling**: Properly handles OPTIONS requests

- **Highest Priority**: Runs before security filters with `@Order(Ordered.HIGHEST_PRECEDENCE)`

### 2. Angular Proxy Configuration

For local development, use the Angular proxy to avoid CORS entirely:

**File**: `proxy.conf.json`
```json
{
  "/api/*": {
    "target": "https://chat-ai-50035006918.development.catalystappsail.in",
    "secure": true,
    "changeOrigin": true,
    "logLevel": "debug"
  }
}
```

**Updated**: `angular.json` to use proxy in development configuration.

## 🚀 Usage

### For Local Development

1. **Start Angular with proxy**:
   ```bash
   cd chatAI
   ng serve
   ```

2. **Update your Angular services** to use relative URLs:
   ```typescript
   // Instead of: https://chat-ai-50035006918.development.catalystappsail.in/api/auth/login
   // Use: /api/auth/login
   
   login(credentials: LoginRequest) {
     return this.http.post<LoginResponse>('/api/auth/login', credentials);
   }
   ```

### For Production

The CORS filter automatically handles production requests from any allowed domain.

## 🔧 Configuration

### Backend (Spring Boot)

The CORS filter is automatically configured and doesn't require any additional setup. It will:
- Allow requests from your Angular frontend (localhost during development)
- Allow requests from your deployed Catalyst domain
- Handle all CORS preflight requests properly

### Frontend (Angular)

1. **Development**: Use the proxy configuration (already set up)
2. **Production**: Deploy your frontend to a domain and update the API URLs back to absolute URLs if needed

## 🛠️ Troubleshooting

### If you still get CORS errors:

1. **Check the logs**: The CORS filter logs debug information about each request
2. **Verify Origin**: Make sure your frontend domain is in the allowed list in `determineAllowedOrigin()`
3. **Browser DevTools**: Check Network tab for OPTIONS preflight requests

### Common Issues:

1. **Credentials with wildcard**: If using `*` as origin, you can't set `credentials: true`. The filter handles this by using specific origins.

2. **Missing preflight headers**: The filter includes all commonly needed headers in `Access-Control-Allow-Headers`.

3. **Cache issues**: The filter sets `Access-Control-Max-Age: 3600` to cache preflight responses.

## 📝 Notes

- The filter allows a broad range of origins for development convenience
- For production, consider restricting the `determineAllowedOrigin()` method to only allow your specific domains
- The proxy configuration eliminates CORS during local development entirely
- All changes are compatible with Zoho Catalyst's AppSail proxy system

## 🔒 Security Considerations

For production deployment, consider:
1. Restricting allowed origins to only your specific domains
2. Implementing proper authentication and authorization
3. Using HTTPS for all communications
4. Regularly reviewing and updating the allowed origins list