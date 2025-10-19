cmake_minimum_required(VERSION 3.15)
project(BookingProcessor)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

include_directories(include)

add_library(bookingprocessor SHARED
    src/BookingProcessor.cpp
)

set_target_properties(bookingprocessor PROPERTIES
    LIBRARY_OUTPUT_DIRECTORY ${CMAKE_BINARY_DIR}/lib
)

install(TARGETS bookingprocessor
    LIBRARY DESTINATION /usr/local/lib
)
