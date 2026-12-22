
#include "sfo_parser.h"

#include <fstream>
#include <vector>
#include <cstring>

SFOData SFOParser::parse(const std::string& path) {
    SFOData result;

    std::ifstream file(path, std::ios::binary);

    if (!file.is_open())
        return result;

    std::vector<uint8_t> data(
        (std::istreambuf_iterator<char>(file)),
        std::istreambuf_iterator<char>()
    );

    if (data.size() < 20)
        return result;

    // Magic PSF: 00 50 53 46
    if (data[0] != 0x00 ||
        data[1] != 0x50 ||
        data[2] != 0x53 ||
        data[3] != 0x46) {
        return result;
    }

    auto read32 = [&](size_t pos) -> uint32_t {
        if (pos + 4 > data.size())
            return 0;

        return static_cast<uint32_t>(data[pos]) |
            (static_cast<uint32_t>(data[pos + 1]) << 8) |
            (static_cast<uint32_t>(data[pos + 2]) << 16) |
            (static_cast<uint32_t>(data[pos + 3]) << 24);
    };

    uint32_t keyOffset = read32(8);
    uint32_t dataOffset = read32(12);
    uint32_t count = read32(16);

    if (count > 10000)
        return result;

    if (keyOffset > data.size() ||
        dataOffset > data.size())
        return result;

    if (count > (data.size() - 20) / 16)
        return result;

    for (uint32_t i = 0; i < count; i++) {
        size_t entry = 20 + i * 16;

        uint16_t keyPos =
            data[entry] | (data[entry + 1] << 8);

        uint32_t valueLength = read32(entry + 8);
        uint32_t valueOffset = read32(entry + 12);

        size_t keyStart = keyOffset + keyPos;

        if (keyStart >= data.size())
            continue;

        size_t keyEnd = keyStart;

        while (keyEnd < data.size() &&
               data[keyEnd] != 0)
            keyEnd++;

        if (keyEnd == data.size())
            continue;

        if (valueOffset > data.size() - dataOffset)
            continue;

        size_t valueStart = dataOffset + valueOffset;

        if (valueLength > data.size() - valueStart)
            continue;

        std::string key(
            reinterpret_cast<const char*>(&data[keyStart]),
            keyEnd - keyStart
        );

        std::string value(
            reinterpret_cast<const char*>(&data[valueStart]),
            valueLength
        );

        while (!value.empty() && value.back() == '\0')
            value.pop_back();

        result.entries[key] = value;
    }

    result.valid = true;
    return result;
}
