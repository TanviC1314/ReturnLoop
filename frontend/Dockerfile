# Vite dev server, for local Docker Compose use. A production image (static
# build served behind a web server) is a deployment concern for later.
FROM node:22-alpine
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
EXPOSE 5173
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
