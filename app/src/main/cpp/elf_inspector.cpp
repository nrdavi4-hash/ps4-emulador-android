
#include <jni.h>
#include <fstream>
#include <cstdint>
#include <string>
#include <vector>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_nativeInspectElfHeader(
    JNIEnv* env,
    jobject,
    jstring javaPath
) {
    const char* path = env->GetStringUTFChars(javaPath, nullptr);

    if (path == nullptr) {
        return env->NewStringUTF("Caminho invalido.");
    }

    std::ifstream file(path, std::ios::binary);
    env->ReleaseStringUTFChars(javaPath, path);

    if (!file) {
        return env->NewStringUTF("Nao foi possivel abrir o ELF.");
    }

    std::vector<uint8_t> header(64);
    file.read(
        reinterpret_cast<char*>(header.data()),
        static_cast<std::streamsize>(header.size())
    );

    if (file.gcount() != 64) {
        return env->NewStringUTF("Cabecalho ELF incompleto.");
    }

    if (header[0] != 0x7F ||
        header[1] != 'E' ||
        header[2] != 'L' ||
        header[3] != 'F') {
        return env->NewStringUTF("Arquivo nao e ELF.");
    }

    if (header[4] != 2) {
        return env->NewStringUTF("ELF nao e de 64 bits.");
    }

    if (header[5] != 1) {
        return env->NewStringUTF("ELF nao usa little-endian.");
    }

    uint16_t machine =
        static_cast<uint16_t>(header[18]) |
        (static_cast<uint16_t>(header[19]) << 8);

    std::string result =
        "ELF64 valido.\nMachine: " +
        std::to_string(machine);

    if (machine == 0x3E) {
        result += "\nArquitetura: x86-64";
    } else if (machine == 0xB7) {
        result += "\nArquitetura: AArch64";
    } else {
        result += "\nArquitetura desconhecida.";
    }

    return env->NewStringUTF(result.c_str());
}
