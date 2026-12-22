
#include <jni.h>
#include <cstdint>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>
#include <iomanip>

namespace {

uint32_t readBE32(const uint8_t* p) {
    return (static_cast<uint32_t>(p[0]) << 24) |
           (static_cast<uint32_t>(p[1]) << 16) |
           (static_cast<uint32_t>(p[2]) << 8) |
           static_cast<uint32_t>(p[3]);
}

uint64_t readBE64(const uint8_t* p) {
    return (static_cast<uint64_t>(readBE32(p)) << 32) |
           readBE32(p + 4);
}

bool validRange(
    uint64_t offset,
    uint64_t size,
    uint64_t total
) {
    return offset <= total && size <= total - offset;
}

}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_nativeInspectPkg(
    JNIEnv* env,
    jobject,
    jstring javaPath
) {
    if (javaPath == nullptr) {
        return env->NewStringUTF("Caminho invalido.");
    }

    const char* raw =
        env->GetStringUTFChars(javaPath, nullptr);

    if (raw == nullptr) {
        return env->NewStringUTF("Caminho indisponivel.");
    }

    std::string path(raw);
    env->ReleaseStringUTFChars(javaPath, raw);

    std::ifstream file(
        path,
        std::ios::binary | std::ios::ate
    );

    if (!file) {
        return env->NewStringUTF(
            "Nao foi possivel abrir o PKG."
        );
    }

    const std::streamoff end = file.tellg();

    if (end < 16) {
        return env->NewStringUTF(
            "Arquivo muito pequeno."
        );
    }

    const uint64_t fileSize =
        static_cast<uint64_t>(end);

    file.seekg(0);

    std::vector<uint8_t> header(16);

    file.read(
        reinterpret_cast<char*>(header.data()),
        16
    );

    if (file.gcount() != 16) {
        return env->NewStringUTF(
            "Falha ao ler cabecalho."
        );
    }

    // Reconhecimento básico do formato.
    // Não implica suporte à instalação ou execução.

    if (header[0] != 0x7F ||
        header[1] != 'C' ||
        header[2] != 'N' ||
        header[3] != 'T') {

        return env->NewStringUTF(
            "Assinatura PKG nao reconhecida."
        );
    }

    const uint32_t revision =
        readBE32(&header[4]);

    const uint32_t type =
        readBE32(&header[8]);

    const uint32_t metadata =
        readBE32(&header[12]);

    std::ostringstream result;

    result << "PS4 REVOLUTION - PKG INSPECTOR\n\n";
    result << "Assinatura: reconhecida\n";
    result << "Tamanho: " << fileSize << " bytes\n";

    result << "Revisao: 0x"
           << std::hex << revision << "\n";

    result << "Tipo: 0x"
           << std::hex << type << "\n";

    result << "Metadados: 0x"
           << std::hex << metadata << "\n";

    result << std::dec << "\n";
    result << "Validacao basica concluida.\n";
    result << "Conteudo protegido nao foi aberto.\n";
    result << "Instalacao: nao implementada.\n";
    result << "Execucao: nao implementada.";

    return env->NewStringUTF(
        result.str().c_str()
    );
}
