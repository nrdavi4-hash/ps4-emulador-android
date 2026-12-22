
#include <jni.h>
#include <cstdint>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>

namespace {

uint16_t read16(const uint8_t* p) {
    return static_cast<uint16_t>(p[0]) |
           (static_cast<uint16_t>(p[1]) << 8);
}

uint32_t read32(const uint8_t* p) {
    return static_cast<uint32_t>(p[0]) |
           (static_cast<uint32_t>(p[1]) << 8) |
           (static_cast<uint32_t>(p[2]) << 16) |
           (static_cast<uint32_t>(p[3]) << 24);
}

uint64_t read64(const uint8_t* p) {
    return static_cast<uint64_t>(read32(p)) |
           (static_cast<uint64_t>(read32(p + 4)) << 32);
}

bool validRange(uint64_t offset, uint64_t size, uint64_t total) {
    return offset <= total && size <= total - offset;
}

}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_nativeInspectElfHeader(
    JNIEnv* env,
    jobject,
    jstring javaPath
) {
    if (javaPath == nullptr) {
        return env->NewStringUTF("Caminho invalido.");
    }

    const char* raw = env->GetStringUTFChars(javaPath, nullptr);

    if (raw == nullptr) {
        return env->NewStringUTF("Caminho indisponivel.");
    }

    std::string path(raw);
    env->ReleaseStringUTFChars(javaPath, raw);

    std::ifstream file(path, std::ios::binary | std::ios::ate);

    if (!file) {
        return env->NewStringUTF("Nao foi possivel abrir o arquivo.");
    }

    const std::streamoff end = file.tellg();

    if (end < 64) {
        return env->NewStringUTF("Cabecalho ELF incompleto.");
    }

    const uint64_t fileSize = static_cast<uint64_t>(end);
    file.seekg(0);

    std::vector<uint8_t> header(64);

    file.read(
        reinterpret_cast<char*>(header.data()),
        64
    );

    if (file.gcount() != 64) {
        return env->NewStringUTF("Falha na leitura ELF.");
    }

    if (header[0] != 0x7F ||
        header[1] != 'E' ||
        header[2] != 'L' ||
        header[3] != 'F') {
        return env->NewStringUTF("Arquivo nao e ELF.");
    }

    if (header[4] != 2) {
        return env->NewStringUTF("Esperado ELF64.");
    }

    if (header[5] != 1 || header[6] != 1) {
        return env->NewStringUTF("Formato ELF nao suportado.");
    }

    const uint16_t type = read16(&header[16]);
    const uint16_t machine = read16(&header[18]);

    const uint64_t phoff = read64(&header[32]);

    const uint16_t ehsize = read16(&header[52]);
    const uint16_t phentsize = read16(&header[54]);
    const uint16_t phnum = read16(&header[56]);

    if (ehsize < 64) {
        return env->NewStringUTF("Tamanho ELF invalido.");
    }

    if (phnum > 0 && phentsize < 56) {
        return env->NewStringUTF("Program header invalido.");
    }

    const uint64_t tableSize =
        static_cast<uint64_t>(phentsize) * phnum;

    if (!validRange(phoff, tableSize, fileSize)) {
        return env->NewStringUTF(
            "Tabela ELF fora dos limites do arquivo."
        );
    }

    std::ostringstream result;

    result << "ELF64 validado\n";
    result << "Inspecao, nao execucao.\n";

    result << "Tipo: " << type << "\n";
    result << "Machine: " << machine << "\n";

    if (machine == 0x3E) {
        result << "Arquitetura: x86-64\n";
    } else if (machine == 0xB7) {
        result << "Arquitetura: AArch64\n";
    } else {
        result << "Arquitetura desconhecida.\n";
    }

    result << "Program headers: " << phnum << "\n";

    unsigned loadCount = 0;

    for (uint16_t i = 0; i < phnum; ++i) {

        const uint64_t position =
            phoff + static_cast<uint64_t>(i) * phentsize;

        file.seekg(static_cast<std::streamoff>(position));

        std::vector<uint8_t> program(phentsize);

        file.read(
            reinterpret_cast<char*>(program.data()),
            phentsize
        );

        if (file.gcount() != phentsize) {
            return env->NewStringUTF(
                "Erro lendo program header."
            );
        }

        const uint32_t segmentType = read32(program.data());

        if (segmentType == 1) {

            const uint64_t offset = read64(&program[8]);
            const uint64_t address = read64(&program[16]);
            const uint64_t fileSizeSegment = read64(&program[32]);
            const uint64_t memorySize = read64(&program[40]);

            if (!validRange(offset, fileSizeSegment, fileSize) ||
                fileSizeSegment > memorySize) {

                return env->NewStringUTF(
                    "Segmento PT_LOAD invalido."
                );
            }

            ++loadCount;

            result << "PT_LOAD " << loadCount;
            result << ": endereco=0x" << std::hex << address;
            result << std::dec;
            result << ", arquivo=" << fileSizeSegment;
            result << ", memoria=" << memorySize << "\n";
        }
    }

    result << "Segmentos validos: " << loadCount << "\n";
    result << "Nenhum codigo foi executado.";

    return env->NewStringUTF(result.str().c_str());
}
