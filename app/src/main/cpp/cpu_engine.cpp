
#include <cstdint>
#include <string>

namespace PS4 {

struct CPUContext {
    uint64_t rax = 0, rbx = 0;
    uint64_t rcx = 0, rdx = 0;
    uint64_t rsi = 0, rdi = 0;
    uint64_t rsp = 0, rbp = 0;
    uint64_t rip = 0;
    uint64_t rflags = 2;
};

class CPUEngine {
private:
    CPUContext context{};
    bool initialized = false;

public:
    bool initialize(uint64_t entry) {
        context = CPUContext{};
        context.rip = entry;
        initialized = true;
        return true;
    }

    CPUContext getContext() const {
        return context;
    }

    void setContext(const CPUContext& value) {
        context = value;
    }

    bool isInitialized() const {
        return initialized;
    }

    void reset() {
        context = CPUContext{};
        initialized = false;
    }
};

}
