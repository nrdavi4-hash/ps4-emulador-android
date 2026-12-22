#include <jni.h>

#include <algorithm>
#include <cstdint>
#include <cstring>
#include <iomanip>
#include <map>
#include <mutex>
#include <sstream>
#include <vector>

namespace ps4 {

constexpr uint64_t GUEST_PAGE_SIZE = 4096;
constexpr uint64_t MAX_MEMORY = 256ULL * 1024 * 1024;

struct Region {
    uint64_t base;
    uint64_t size;
    bool readable;
    bool writable;
    std::vector<uint8_t> data;
};

class VirtualMemory {
private:
    std::map<uint64_t, Region> regions;
    uint64_t nextAddress = 0x100000000ULL;
    uint64_t usedMemory = 0;
    mutable std::mutex mutex;

public:
    uint64_t allocate(uint64_t requestedSize) {
        std::lock_guard<std::mutex> lock(mutex);

        if (requestedSize == 0 ||
            requestedSize > MAX_MEMORY) {
            return 0;
        }

        if (requestedSize > MAX_MEMORY - usedMemory) {
            return 0;
        }

        if (requestedSize >
            UINT64_MAX - (PAGE_SIZE - 1)) {
            return 0;
        }

        const uint64_t size =
            ((requestedSize + PAGE_SIZE - 1) /
             PAGE_SIZE) * PAGE_SIZE;

        if (size > MAX_MEMORY - usedMemory) {
            return 0;
        }

        Region region;

        region.base = nextAddress;
        region.size = size;
        region.readable = true;
        region.writable = true;

        try {
            region.data.resize(
                static_cast<size_t>(size), 0
            );
        } catch (...) {
            return 0;
        }

        const uint64_t address = nextAddress;

        if (size > UINT64_MAX - nextAddress) {
            return 0;
        }

        nextAddress += size + PAGE_SIZE;

        regions.emplace(address, std::move(region));
        usedMemory += size;

        return address;
    }

    bool write(
        uint64_t address,
        const uint8_t* source,
        uint64_t size
    ) {
        std::lock_guard<std::mutex> lock(mutex);

        if (source == nullptr || size == 0) {
            return false;
        }

        auto it = regions.upper_bound(address);

        if (it == regions.begin()) {
            return false;
        }

        --it;

        Region& region = it->second;

        if (!region.writable ||
            address < region.base) {
            return false;
        }

        const uint64_t offset = address - region.base;

        if (offset > region.size ||
            size > region.size - offset) {
            return false;
        }

        std::memcpy(
            region.data.data() + offset,
            source,
            static_cast<size_t>(size)
        );

        return true;
    }

    bool read(
        uint64_t address,
        uint8_t* destination,
        uint64_t size
    ) const {
        std::lock_guard<std::mutex> lock(mutex);

        if (destination == nullptr || size == 0) {
            return false;
        }

        auto it = regions.upper_bound(address);

        if (it == regions.begin()) {
            return false;
        }

        --it;

        const Region& region = it->second;

        if (!region.readable ||
            address < region.base) {
            return false;
        }

        const uint64_t offset = address - region.base;

        if (offset > region.size ||
            size > region.size - offset) {
            return false;
        }

        std::memcpy(
            destination,
            region.data.data() + offset,
            static_cast<size_t>(size)
        );

        return true;
    }

    bool release(uint64_t address) {
        std::lock_guard<std::mutex> lock(mutex);

        auto it = regions.find(address);

        if (it == regions.end()) {
            return false;
        }

        usedMemory -= it->second.size;
        regions.erase(it);

        return true;
    }

    uint64_t used() const {
        std::lock_guard<std::mutex> lock(mutex);
        return usedMemory;
    }

    size_t count() const {
        std::lock_guard<std::mutex> lock(mutex);
        return regions.size();
    }
};

static VirtualMemory memory;

} // namespace ps4

extern "C"
JNIEXPORT jstring JNICALL
Java_com_exemplo_ps4emu_MainActivity_nativeMemorySelfTest(
    JNIEnv* env,
    jobject
) {
    using namespace ps4;

    const uint64_t address = memory.allocate(8192);

    if (address == 0) {
        return env->NewStringUTF(
            "ERRO: alocacao de memoria falhou."
        );
    }

    const uint8_t expected[] = {
        0x50, 0x53, 0x34, 0x21
    };

    uint8_t received[sizeof(expected)] = {};

    const bool writeOk = memory.write(
        address,
        expected,
        sizeof(expected)
    );

    const bool readOk = memory.read(
        address,
        received,
        sizeof(received)
    );

    const bool dataOk =
        std::memcmp(
            expected,
            received,
            sizeof(expected)
        ) == 0;

    const bool freeOk = memory.release(address);

    std::ostringstream result;

    result << "PS4 Revolution v0.4.0\n";
    result << "Virtual Memory Engine\n\n";

    result << "Pagina: 4096 bytes\n";
    result << "Alocacao: "
           << (address != 0 ? "OK" : "FALHOU")
           << "\n";

    result << "Escrita: "
           << (writeOk ? "OK" : "FALHOU")
           << "\n";

    result << "Leitura: "
           << (readOk ? "OK" : "FALHOU")
           << "\n";

    result << "Integridade: "
           << (dataOk ? "OK" : "FALHOU")
           << "\n";

    result << "Liberacao: "
           << (freeOk ? "OK" : "FALHOU")
           << "\n";

    result << "Regioes restantes: "
           << memory.count() << "\n";

    result << "Memoria usada: "
           << memory.used() << " bytes\n";

    result << "\nResultado: "
           << (writeOk && readOk &&
               dataOk && freeOk
               ? "TODOS OS TESTES PASSARAM"
               : "FALHA NO TESTE");

    return env->NewStringUTF(
        result.str().c_str()
    );
}
