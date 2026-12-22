
#include <cstdint>

namespace PS4 {

struct ARM64Result {
    bool supported = false;
    uint32_t instruction = 0;
};

class ARM64Backend {
public:
    static ARM64Result translateNop() {
        return {true, 0xD503201F};
    }

    static ARM64Result translateRet() {
        return {true, 0xD65F03C0};
    }

    static ARM64Result translateHalt() {
        return {true, 0xD4200000};
    }

    static const char* architecture() {
        return "AArch64";
    }
};

}
