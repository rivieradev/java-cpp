FROM ubuntu:22.04

# Install build dependencies
RUN apt-get update && apt-get install -y \
    cmake \
    g++ \
    make \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy source files
COPY include/ /app/include/
COPY src/ /app/src/
COPY CMakeLists.txt /app/

# Build the C++ library
RUN mkdir -p build && cd build && \
    cmake .. && \
    make

# Verify library was built
RUN ls -la /app/build/lib/libbookingprocessor.so

# Create entrypoint script to copy library to shared volume
RUN echo '#!/bin/bash\n\
cp /app/build/lib/libbookingprocessor.so /usr/local/lib/\n\
chmod 755 /usr/local/lib/libbookingprocessor.so\n\
ls -la /usr/local/lib/libbookingprocessor.so\n\
echo "C++ library ready"\n\
tail -f /dev/null' > /entrypoint.sh && chmod +x /entrypoint.sh

CMD ["/entrypoint.sh"]
