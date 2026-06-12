# Use official Node.js secure runtime environment
FROM node:18-alpine

# Create app directory
WORKDIR /usr/src/app

# Install app dependencies
COPY package*.json ./
RUN npm ci --only=production

# Bundle app source
COPY . .

# Expose port
EXPOSE 5000

# Environment Defaults
ENV PORT=5000
ENV NODE_ENV=production

# Run command
CMD [ "node", "server.js" ]
