# Render Deployment Guide

## Overview
This document explains how to deploy the chatAI application to Render.com.

## Prerequisites
- A Render.com account
- Your code pushed to a Git repository (GitHub, GitLab, etc.)

## Deployment Steps

### 1. Create a New Web Service in Render

1. Log in to your Render account
2. Click "New" and select "Web Service"
3. Connect your Git repository that contains the project
4. Configure the service with the following settings:
   - **Name**: chatAI
   - **Environment**: Docker
   - **Region**: Choose the region closest to your users
   - **Branch**: main (or your preferred branch)
   - **Build Command**: (leave blank, Docker will handle this)
   - **Start Command**: (leave blank, defined in Dockerfile)

### 2. Environment Variables

Add the following environment variables in the Render dashboard:

```
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
SPRING_R2DBC_URL=your-production-database-url
SPRING_R2DBC_USERNAME=your-db-username
SPRING_R2DBC_PASSWORD=your-db-password
SPRING_AI_OPENAI_API_KEY=your-api-key
SPRING_AI_VECTORSTORE_QDRANT_HOST=your-qdrant-host
SPRING_AI_VECTORSTORE_QDRANT_API_KEY=your-qdrant-api-key
CORS_ALLOWED_ORIGINS=https://your-frontend-url.com
```

### 3. Database Setup

For PostgreSQL database:

1. Create a new PostgreSQL instance in Render or use an external database
2. Update the environment variables with your database connection details
3. Ensure your database schema is initialized (Spring will handle this if `spring.sql.init.mode=always`)

### 4. Networking

If you're deploying the frontend separately:

1. Update the CORS settings to allow your frontend domain
2. Create an internal Render network if your frontend is also on Render

### 5. Monitoring

1. Access logs through the Render dashboard
2. Set up alerts for any issues

## Troubleshooting

- **Application not starting**: Check logs in the Render dashboard
- **Database connection issues**: Verify database credentials and connection strings
- **CORS errors**: Ensure the `CORS_ALLOWED_ORIGINS` variable is set correctly

## Scaling

To scale your application on Render:

1. Navigate to your web service in the Render dashboard
2. Under "Settings", adjust the service type for more resources
3. Enable auto-scaling if needed for production workloads