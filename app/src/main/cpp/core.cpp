#include <jni.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_coreStatus(JNIEnv* env, jobject) {
    return env->NewStringUTF("Nucleo carregado. Emulacao ainda nao implementada.");
}
