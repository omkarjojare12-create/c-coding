cmake_minimum_required(VERSION 3.10.2)
project("cppapp")

add_library(code_runner SHARED
    src/main/cpp/code_runner.cpp)

find_library(log-lib log)

target_link_libraries(code_runner ${log-lib})
