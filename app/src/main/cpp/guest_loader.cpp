
#include <iostream>
#include <fstream>
#include <vector>
#include <cstdint>
#include <cstring>
#include <string>

namespace PS4 {

struct ExecutableInfo {
    bool valid = false;
    uint8_t elfClass = 0;
    uint16_t machine = 0;
    uint64_t entryPoint = 0;
    std::string error;
};

class GuestLoader {
public:

    static ExecutableInfo inspect(const std::string& path) {
        ExecutableInfo info;

        std::ifstream file(path, std::ios::binary);

        if (!file) {
            info.error = "Cannot open executable";
            return info;
        }

        uint8_t header[64] = {};

        file.read(reinterpret_cast<char*>(header), sizeof(header));

        if (file.gcount() < 64) {
            info.error = "Invalid ELF header size";
            return info;
        }

        if (header[0] != 0x7F ||
            header[1] != 'E' ||
            header[2] != 'L' ||
            header[3] != 'F') {
            info.error = "Invalid ELF magic";
            return info;
        }

        if (header[4] != 2 || header[5] != 1) {
            info.error = "Expected ELF64 little-endian";
            return info;
        }

        auto read16 = [](const uint8_t* p) {
            return static_cast<uint16_t>(
                p[0] | (p[1] << 8)
            );
        };

        auto read64 = [](const uint8_t* p) {
            uint64_t value = 0;
            for (int i = 0; i < 8; i++)
                value |= static_cast<uint64_t>(p[i]) << (i * 8);
            return value;
        };

        info.elfClass = header[4];
        info.machine = read16(header + 18);
        info.entryPoint = read64(header + 24);

        info.valid = true;

        return info;
    }
};

}
