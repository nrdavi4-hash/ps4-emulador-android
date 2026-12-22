
#include <jni.h>
#include <string>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_nativeCoreStatus(
    JNIEnv* env,
    jobject
) {
    std::string status =
        "PS4 Core v0.2.0\n"
        "Nucleo C++ carregado.\n"
        "Emulacao de jogos ainda nao implementada.";

    return env->NewStringUTF(status.c_str());
}
