cmake_minimum_required(VERSION 3.22.1)
project(daw_native VERSION 1.0.0)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Download and setup JUCE if not present
if(NOT EXISTS "${CMAKE_SOURCE_DIR}/JUCE")
    message(STATUS "Downloading JUCE 7.0.5...")
    file(DOWNLOAD
        "https://github.com/juce-framework/JUCE/archive/refs/tags/7.0.5.tar.gz"
        "${CMAKE_SOURCE_DIR}/JUCE.tar.gz"
        TIMEOUT 120
        STATUS download_status
    )
    
    list(GET download_status 0 status_code)
    if(NOT status_code EQUAL 0)
        list(GET download_status 1 error_msg)
        message(FATAL_ERROR "Failed to download JUCE: ${error_msg}")
    endif()
    
    execute_process(
        COMMAND tar -xzf JUCE.tar.gz -C ${CMAKE_SOURCE_DIR}
        WORKING_DIRECTORY ${CMAKE_SOURCE_DIR}
    )
    file(REMOVE JUCE.tar.gz)
    file(RENAME ${CMAKE_SOURCE_DIR}/JUCE-7.0.5 ${CMAKE_SOURCE_DIR}/JUCE)
endif()

# Include JUCE
add_subdirectory(${CMAKE_SOURCE_DIR}/JUCE ${CMAKE_BINARY_DIR}/JUCE-build)

# Create shared library
add_library(daw_native SHARED jni_audio.cpp)

# Link with JUCE modules
target_link_libraries(daw_native PRIVATE
    juce::juce_audio_utils
    juce::juce_dsp
)

# Include paths
target_include_directories(daw_native PRIVATE
    ${CMAKE_SOURCE_DIR}/JUCE/modules
)

# Android specific
target_compile_definitions(daw_native PRIVATE
    JUCE_ANDROID=1
)

target_link_libraries(daw_native PRIVATE log android)
