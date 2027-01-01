# Builds the website, then serves it with a small web server.

# --- Step 1: build the website ---
FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci
COPY . .
ENV NG_CLI_ANALYTICS=false
RUN npm run build

# --- Step 2: serve it. This image does not run as root ---
FROM nginxinc/nginx-unprivileged:stable-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/frontend/browser /usr/share/nginx/html
EXPOSE 8080
