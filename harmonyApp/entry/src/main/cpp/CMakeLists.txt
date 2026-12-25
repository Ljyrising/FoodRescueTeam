# the minimum version of CMake.
cmake_minimum_required(VERSION 3.5.0)
project(harmonyApp)

set(NATIVERENDER_ROOT_PATH ${CMAKE_CURRENT_SOURCE_DIR})

if(DEFINED PACKAGE_FIND_FILE)
    include(${PACKAGE_FIND_FILE})
endif()

# 按 ABI 选 libkn.so / libkn_api.h（须与 libs/<abi>/libkn.so 来自同一次 K/N link）
# hvigor 调用 CMake 时会注入 OHOS_ARCH（arm64-v8a / x86_64）
if(DEFINED OHOS_ARCH AND NOT OHOS_ARCH STREQUAL "")
    set(LIBKN_ABI_DIR "${OHOS_ARCH}")
else()
    set(LIBKN_ABI_DIR "arm64-v8a")
endif()
 	 

 include_directories(${NATIVERENDER_ROOT_PATH}
 	                     ${NATIVERENDER_ROOT_PATH}/include
 	                     ${NATIVERENDER_ROOT_PATH}/include/${LIBKN_ABI_DIR})

# compose::skikobridge 由 hvigor 根据 entry/libs/compose.har 注入（上面的 PACKAGE_FIND_FILE）

add_library(entry SHARED napi_init.cpp)

# Link against ComposeApp shared library to resolve exported symbols
#add_library(ComposeApp SHARED IMPORTED)
target_link_libraries(entry PUBLIC libace_napi.z.so)
target_link_libraries(entry PUBLIC libhilog_ndk.z.so)
target_link_libraries(entry PUBLIC libdeviceinfo_ndk.z.so)
target_link_libraries(entry PUBLIC librawfile.z.so)
#target_link_libraries(entry PUBLIC libicu.so)

target_link_libraries(entry PUBLIC ${NATIVERENDER_ROOT_PATH}/../../../libs/${LIBKN_ABI_DIR}/libkn.so)
# 先链接 libkn.so，再链接 compose里面的skikobridge
target_link_libraries(entry PUBLIC compose::skikobridge)
target_link_libraries(entry PUBLIC ${EGL-lib} ${GLES-lib} ${hilog-lib} ${libace-lib} ${libnapi-lib} ${libuv-lib} libc++_shared.so)


