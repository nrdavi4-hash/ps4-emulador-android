
cmake_minimum_required(VERSION 3.22.1)

project(PS4_REVOLUTION)

# C++ configuration
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

# Native emulator library
add_library(
    ps4revolution
    SHARED

    # Package system
    pkg_inspector.cpp

    # SFO parser
    sfo_parser.cpp

    # CPU engine
    cpu_engine.cpp
    guest_cpu.cpp
    x86_decoder.cpp
    arm64_backend.cpp

    # Memory system
    virtual_memory.cpp

    # Executable loader
    guest_loader.cpp
    elf_loader.cpp

    # Kernel
    syscall_table.cpp
    ps4_kernel.cpp

    # Graphics
    gpu_renderer.cpp

    # Game management
    game_manager.cpp
    game_runner.cpp
)

# Include native headers
target_include_directories(
    ps4revolution
    PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
)

# Compiler options
target_compile_options(
    ps4revolution
    PRIVATE
    -O2
    -Wall
    -Wextra
)

# Android system libraries
find_library(
    log-lib
    log
)

find_library(
    android-lib
    android
)

target_link_libraries(
    ps4revolution
    PRIVATE
    ${log-lib}
    ${android-lib}
)
