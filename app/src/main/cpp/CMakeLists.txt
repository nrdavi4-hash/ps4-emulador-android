
cmake_minimum_required(VERSION 3.22.1)

project(PS4_REVOLUTION LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

# Diretório dos códigos nativos
set(CPP_DIR "${CMAKE_CURRENT_SOURCE_DIR}")

# Arquivos existentes no projeto
file(GLOB_RECURSE CPP_SOURCES CONFIGURE_DEPENDS
    "${CPP_DIR}/*.cpp"
    "${CPP_DIR}/*.cc"
    "${CPP_DIR}/*.c"
)

# Criar biblioteca somente se houver código-fonte
if(NOT CPP_SOURCES)
    message(FATAL_ERROR "Nenhum arquivo C/C++ encontrado em app/src/main/cpp")
endif()

add_library(
    ps4revolution
    SHARED
    ${CPP_SOURCES}
)

target_compile_options(
    ps4revolution
    PRIVATE
    -O2
    -Wall
    -Wextra
)

find_library(ANDROID_LOG_LIB log REQUIRED)
find_library(ANDROID_LIB android REQUIRED)

target_link_libraries(
    ps4revolution
    PRIVATE
    ${ANDROID_LOG_LIB}
    ${ANDROID_LIB}
)
