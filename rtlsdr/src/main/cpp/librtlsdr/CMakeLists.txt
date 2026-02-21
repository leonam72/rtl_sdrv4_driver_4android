cmake_minimum_required(VERSION 3.3.1)

PROJECT( "librtlsdr" C )

ADD_SUBDIRECTORY(libusb)

SET ( SOURCES_LIB
    src/librtlsdr.c
    src/tuner_e4k.c
    src/tuner_fc0012.c
    src/tuner_fc0013.c
    src/tuner_fc2580.c
    src/tuner_r82xx.c
)

SET ( CMAKE_C_FLAGS         "-Wall" )
SET ( CMAKE_C_FLAGS_DEBUG   "-g -DDEBUG")
SET ( CMAKE_C_FLAGS_RELEASE "-O3 -DNDEBUG" )

FIND_LIBRARY( LOG_LIB log )

ADD_LIBRARY( ${PROJECT_NAME} SHARED ${SOURCES_LIB} )
TARGET_INCLUDE_DIRECTORIES( ${PROJECT_NAME} PUBLIC "${CMAKE_CURRENT_SOURCE_DIR}/include" )
TARGET_LINK_LIBRARIES( ${PROJECT_NAME} ${LOG_LIB} libusb )
