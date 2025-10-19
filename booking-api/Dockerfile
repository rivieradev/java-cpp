FROM eclipse-temurin:21-jdk-jammy AS builder

# Install Maven and C++ build tools
RUN apt-get update && apt-get install -y maven cmake g++ make && rm -rf /var/lib/apt/lists/*

# Build C++ library first
WORKDIR /cpp
COPY cpp-service/include ./include
COPY cpp-service/src ./src
COPY cpp-service/CMakeLists.txt ./
RUN mkdir -p build && cd build && cmake .. && make

# Build Java application
WORKDIR /app
COPY booking-api/pom.xml ./
RUN mvn dependency:go-offline -B

COPY booking-api/src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Install required runtime libraries
RUN apt-get update && apt-get install -y \
    libstdc++6 \
    && rm -rf /var/lib/apt/lists/*

# Copy jar from builder
COPY --from=builder /app/target/*.jar app.jar

# Copy C++ library from builder
COPY --from=builder /cpp/build/lib/libbookingprocessor.so /usr/local/lib/

# Update dynamic linker cache
RUN ldconfig

# Set library path environment variable
ENV LD_LIBRARY_PATH=/usr/local/lib:$LD_LIBRARY_PATH

# Expose port
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-Djava.library.path=/usr/local/lib", "-jar", "app.jar"]
