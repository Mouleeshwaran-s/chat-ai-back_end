#!/bin/bash

# CORS Test Script for Catalyst AppSail API

API_BASE="https://chat-ai-50035006918.development.catalystappsail.in"
FRONTEND_ORIGIN="http://localhost:4200"

echo "🧪 Testing CORS Configuration for Catalyst AppSail"
echo "=================================================="
echo ""

# Test 1: OPTIONS preflight request
echo "1️⃣ Testing OPTIONS preflight request..."
response=$(curl -s -X OPTIONS \
  -H "Origin: $FRONTEND_ORIGIN" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Content-Type" \
  -w "HTTP_CODE:%{http_code}" \
  "$API_BASE/api/auth/login")

http_code=$(echo "$response" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)

if [ "$http_code" = "200" ]; then
    echo "✅ OPTIONS request successful (HTTP $http_code)"
else
    echo "❌ OPTIONS request failed (HTTP $http_code)"
fi

echo ""

# Test 2: Actual POST request with CORS headers
echo "2️⃣ Testing actual POST request with CORS..."
response=$(curl -s -X POST \
  -H "Origin: $FRONTEND_ORIGIN" \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123"}' \
  -w "HTTP_CODE:%{http_code}" \
  "$API_BASE/api/auth/login")

http_code=$(echo "$response" | grep -o "HTTP_CODE:[0-9]*" | cut -d: -f2)

if [ "$http_code" = "200" ] || [ "$http_code" = "401" ] || [ "$http_code" = "400" ]; then
    echo "✅ POST request successful (HTTP $http_code) - CORS headers should be present"
else
    echo "❌ POST request failed (HTTP $http_code)"
fi

echo ""

# Test 3: Check CORS headers in response
echo "3️⃣ Checking CORS headers in response..."
headers=$(curl -s -I -X OPTIONS \
  -H "Origin: $FRONTEND_ORIGIN" \
  -H "Access-Control-Request-Method: POST" \
  "$API_BASE/api/auth/login")

if echo "$headers" | grep -q "Access-Control-Allow-Origin"; then
    echo "✅ Access-Control-Allow-Origin header found"
    origin_header=$(echo "$headers" | grep -i "Access-Control-Allow-Origin" | tr -d '\r')
    echo "   $origin_header"
else
    echo "❌ Access-Control-Allow-Origin header missing"
fi

if echo "$headers" | grep -q "Access-Control-Allow-Methods"; then
    echo "✅ Access-Control-Allow-Methods header found"
    methods_header=$(echo "$headers" | grep -i "Access-Control-Allow-Methods" | tr -d '\r')
    echo "   $methods_header"
else
    echo "❌ Access-Control-Allow-Methods header missing"
fi

if echo "$headers" | grep -q "Access-Control-Allow-Headers"; then
    echo "✅ Access-Control-Allow-Headers header found"
    headers_header=$(echo "$headers" | grep -i "Access-Control-Allow-Headers" | tr -d '\r')
    echo "   $headers_header"
else
    echo "❌ Access-Control-Allow-Headers header missing"
fi

echo ""
echo "🏁 CORS test completed!"
echo ""
echo "💡 If you see ✅ for all tests, CORS is working correctly."
echo "💡 If you see ❌, check the backend CORS filter deployment."