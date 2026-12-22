
#include <cstdint>
#include <fstream>
#include <string>

namespace PS4 {

struct ELFInfo {
    bool valid = false;
    uint16_t machine = 0;
    uint64_t entry = 0;
    std::string error;
};

class ELFLoader {
public:
    static ELFInfo inspect(const std::string& path) {
        ELFInfo result;

        std::ifstream file(path, std::ios::binary);

        if (!file) {
            result.error = "File not found";
            return result;
        }

        uint8_t header[64]{};
        file.read(reinterpret_cast<char*>(header), 64);

        if (file.gcount() != 64) {
            result.error = "Invalid ELF header";
            return result;
        }

        if (header[0] != 0x7F ||
            header[1] != 'E' ||
            header[2] != 'L' ||
            header[3] != 'F') {
            result.error = "Not an ELF file";
            return result;
        }

        if (header[4] != 2 || header[5] != 1) {
            result.error = "Not ELF64 little-endian";
            return result;
        }

        result.machine =
            header[18] | (header[19] << 8);

        for (int i = 0; i < 8; i++) {
            result.entry |=
                static_cast<uint64_t>(header[24 + i]) << (i * 8);
        }

        result.valid = true;
        return result;
    }
};

}
