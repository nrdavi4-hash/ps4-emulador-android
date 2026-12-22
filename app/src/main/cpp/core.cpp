
#include <jni.h>
#include <string>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_nativeCoreStatus(
    JNIEnv* env,
    jobject
) {
    const std::string status =
        "PS4 Core v0.3.0\n"
        "Nucleo nativo C++ carregado.\n"
        "Inspetor ELF64 habilitado.\n"
        "CPU x86-64 ainda em desenvolvimento.\n"
        "Emulacao de jogos ainda nao implementada.";

    return env->NewStringUTF(status.c_str());
}
