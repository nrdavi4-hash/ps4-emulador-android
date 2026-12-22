
#include <cstdint>
#include <vector>
#include <map>
#include <mutex>
#include <algorithm>

namespace PS4 {

class VirtualMemory {
private:
    std::map<uint64_t, std::vector<uint8_t>> regions;
    mutable std::mutex mutex;

public:
    bool map(uint64_t address, size_t size) {
        if (!size || size > 64 * 1024 * 1024)
            return false;

        std::lock_guard<std::mutex> lock(mutex);

        auto next = regions.lower_bound(address);

        if (next != regions.end() &&
            address + size > next->first)
            return false;

        if (next != regions.begin()) {
            auto previous = std::prev(next);

            if (previous->first + previous->second.size() > address)
                return false;
        }

        regions.emplace(address, std::vector<uint8_t>(size));
        return true;
    }

    bool read(uint64_t address, void* output, size_t size) const {
        if (!output)
            return false;

        std::lock_guard<std::mutex> lock(mutex);

        auto it = regions.upper_bound(address);
        if (it == regions.begin())
            return false;

        --it;

        size_t offset = address - it->first;

        if (offset > it->second.size() ||
            size > it->second.size() - offset)
            return false;

        std::copy_n(
            it->second.data() + offset,
            size,
            static_cast<uint8_t*>(output)
        );

        return true;
    }

    bool write(uint64_t address, const void* input, size_t size) {
        if (!input)
            return false;

        std::lock_guard<std::mutex> lock(mutex);

        auto it = regions.upper_bound(address);
        if (it == regions.begin())
            return false;

        --it;

        size_t offset = address - it->first;

        if (offset > it->second.size() ||
            size > it->second.size() - offset)
            return false;

        std::copy_n(
            static_cast<const uint8_t*>(input),
            size,
            it->second.data() + offset
        );

        return true;
    }
};

}
