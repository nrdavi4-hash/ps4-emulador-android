
cmake_minimum_required(VERSION 3.22.1)

project(ps4core)

add_library(
    ps4core
    SHARED
    core.cpp
    elf_inspector.cpp
    memory_manager.cpp
    pkg_inspector.cpp
)

target_compile_features(ps4core PRIVATE cxx_std_17)

target_compile_options(
    ps4core
    PRIVATE
    -Wall
    -Wextra
    -Wpedantic
)

find_library(log-lib log)

target_link_libraries(
    ps4core
    ${log-lib}
)
