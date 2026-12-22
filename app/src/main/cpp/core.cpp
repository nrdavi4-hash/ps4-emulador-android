#include <jni.h>
#include <string>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_nativeCoreStatus(
    JNIEnv* env,
    jobject
) {
    const std::string status =
        "PS4 Revolution v0.4.0\n"
        "Native C++ Core: LOADED\n"
        "ELF64 Inspector: ENABLED\n"
        "Virtual Memory Engine: ENABLED\n"
        "Page Size: 4096 bytes\n"
        "Guest Memory Limit: 256 MB\n"
        "x86-64 Interpreter: NOT IMPLEMENTED\n"
        "Game Execution: NOT IMPLEMENTED";

    return env->NewStringUTF(status.c_str());
}
