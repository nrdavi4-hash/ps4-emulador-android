
#include <cstdint>
#include <cstddef>

namespace PS4 {

enum class Opcode {
    NOP,
    RET,
    CALL_REL32,
    JMP_REL32,
    UNKNOWN
};

struct DecodedInstruction {
    Opcode opcode = Opcode::UNKNOWN;
    size_t length = 0;
    int32_t displacement = 0;
};

class X86Decoder {
public:
    static DecodedInstruction decode(
        const uint8_t* code,
        size_t size
    ) {
        if (!code || size == 0)
            return {};

        switch (code[0]) {
            case 0x90:
                return {Opcode::NOP, 1, 0};

            case 0xC3:
                return {Opcode::RET, 1, 0};

            case 0xE8:
                return relative(code, size, Opcode::CALL_REL32);

            case 0xE9:
                return relative(code, size, Opcode::JMP_REL32);

            default:
                return {};
        }
    }

private:
    static DecodedInstruction relative(
        const uint8_t* code,
        size_t size,
        Opcode opcode
    ) {
        if (size < 5)
            return {};

        uint32_t raw =
            static_cast<uint32_t>(code[1]) |
            (static_cast<uint32_t>(code[2]) << 8) |
            (static_cast<uint32_t>(code[3]) << 16) |
            (static_cast<uint32_t>(code[4]) << 24);

        return {
            opcode,
            5,
            static_cast<int32_t>(raw)
        };
    }
};

}
