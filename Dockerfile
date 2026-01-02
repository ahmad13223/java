# Use a lightweight Node.js image with Debian (so we can install Java)
FROM node:18-slim

# 1. Install Java JDK (Compiler + Runtime)
RUN apt-get update && \
    apt-get install -y default-jdk && \
    apt-get clean

# Set working directory
WORKDIR /app

# 2. Copy Source Code and Compile it
# We copy 'src' and compile it ourselves so you don't need to upload 'out'
COPY src ./src
RUN mkdir out
RUN javac -d out src/guessinggame/*.java

# 3. Copy Player Data (Optional: persistence needs a volume in production)
COPY players.txt ./

# 4. Copy the Web Interface
COPY web-interface ./web-interface

# 5. Install Node.js Dependencies
WORKDIR /app/web-interface
RUN npm install

# 6. Expose the port (Standard for web hosts)
ENV PORT=3000
EXPOSE 3000

# 7. Start the server
CMD ["node", "server.js"]
