FROM node:24-alpine AS build
WORKDIR /src
COPY package*.json ./
RUN npm ci
COPY src src
COPY index.html vite.config.ts tsconfig.json ./
RUN NODE_OPTIONS=--max-old-space-size=512 npm run build
FROM nginx:alpine
RUN sed -i 's|^pid .*|pid /tmp/nginx.pid;|g; /^user /d' /etc/nginx/nginx.conf && chown -R nginx:nginx /var/cache/nginx
COPY nginx.conf /etc/nginx/conf.d/default.conf
USER nginx
HEALTHCHECK --interval=10s --timeout=3s --retries=6 CMD wget -q -O /dev/null http://127.0.0.1:8080/ || exit 1
COPY --from=build /src/dist /usr/share/nginx/html