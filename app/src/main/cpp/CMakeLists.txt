
cmake_minimum_required(VERSION 3.22.1)

project(PS4_REVOLUTION LANGUAGES C CXX)

# C++17
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

# Biblioteca nativa principal
add_library(
    ps4revolution
    SHARED

    pkg_inspector.cpp
    sfo_parser.cpp
    guest_loader.cpp
    guest_cpu.cpp

    cpu_engine.cpp
    x86_decoder.cpp
    arm64_backend.cpp
    virtual_memory.cpp

    elf_loader.cpp
    syscall_table.cpp
    ps4_kernel.cpp

    gpu_renderer.cpp
    game_manager.cpp
    game_runner.cpp
)

# Configurações de compilação
target_compile_options(
    ps4revolution
    PRIVATE
    -O2
    -Wall
    -Wextra
)

# Bibliotecas Android
find_library(
    android_log
    log
)

find_library(
    android_native
    android
)

target_link_libraries(
    ps4revolution
    PRIVATE
    ${android_log}
    ${android_native}
)
