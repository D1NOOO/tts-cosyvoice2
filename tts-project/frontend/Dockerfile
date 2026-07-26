# Build stage
FROM node:20-alpine AS builder

ARG HTTP_PROXY
ARG HTTPS_PROXY
ARG NO_PROXY
ARG NPM_REGISTRY=https://registry.npmmirror.com
ENV http_proxy=$HTTP_PROXY
ENV https_proxy=$HTTPS_PROXY
ENV no_proxy=$NO_PROXY

WORKDIR /app

# Copy package files for better layer caching
COPY package*.json ./

# Install dependencies (including devDependencies for build tools like vite).
# The trailing check guards against npm's "Exit handler never called" bug,
# which can leave node_modules incomplete while still exiting 0.
RUN if [ -n "${NPM_REGISTRY}" ]; then npm config set registry "${NPM_REGISTRY}"; fi \
    && npm ci --no-audit --no-fund \
    && node_modules/.bin/vite --version \
    && npm cache clean --force

# Copy source code
COPY . .

# Build application
RUN npm run build

# Runtime stage
FROM nginx:alpine

# Copy built assets
COPY --from=builder /app/dist /usr/share/nginx/html

# Copy nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Create non-root user
RUN adduser -D -H -u 1000 -s /sbin/nologin nginx-user

# Expose port
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -s http://localhost/ > /dev/null || exit 1

# Run nginx
CMD ["nginx", "-g", "daemon off;"]

