
#include <cstdint>
#include <string>
#include <unordered_map>
#include <functional>

namespace PS4 {

struct SyscallResult {
    bool success = false;
    int64_t value = -1;
    std::string message;
};

class SyscallTable {
public:

    using Handler = std::function<SyscallResult(
        uint64_t, uint64_t, uint64_t, uint64_t
    )>;

private:

    std::unordered_map<uint32_t, Handler> handlers;

public:

    SyscallTable() {
        registerDefaults();
    }

    void registerSyscall(uint32_t id, Handler handler) {
        handlers[id] = handler;
    }

    SyscallResult invoke(
        uint32_t id,
        uint64_t a0 = 0,
        uint64_t a1 = 0,
        uint64_t a2 = 0,
        uint64_t a3 = 0
    ) {
        auto it = handlers.find(id);

        if (it == handlers.end()) {
            return {
                false,
                -1,
                "Unsupported syscall"
            };
        }

        return it->second(a0, a1, a2, a3);
    }

private:

    void registerDefaults() {

        // Diagnostic syscall placeholder
        registerSyscall(0, [](uint64_t, uint64_t,
                              uint64_t, uint64_t) {
            return SyscallResult{
                true, 0, "Diagnostic syscall"
            };
        });

        // Unsupported calls remain safely blocked.
    }
};

}
