
#include <cstdint>
#include <vector>
#include <string>

namespace PS4 {

struct CPUState {
    uint64_t rax = 0;
    uint64_t rbx = 0;
    uint64_t rcx = 0;
    uint64_t rdx = 0;

    uint64_t rip = 0;

    bool zeroFlag = false;
    bool running = false;
};

enum class Instruction {
    NOP,
    MOV_RAX_IMM,
    ADD_RAX_IMM,
    HALT,
    UNKNOWN
};

class GuestCPU {
private:
    CPUState state;

public:

    GuestCPU() {
        reset();
    }

    void reset() {
        state = CPUState{};
        state.running = true;
    }

    void setEntryPoint(uint64_t entry) {
        state.rip = entry;
    }

    void stop() {
        state.running = false;
    }

    bool isRunning() const {
        return state.running;
    }

    CPUState getState() const {
        return state;
    }

    bool executeTestInstruction(Instruction instruction,
                                uint64_t value = 0) {

        if (!state.running)
            return false;

        switch (instruction) {

            case Instruction::NOP:
                state.rip++;
                break;

            case Instruction::MOV_RAX_IMM:
                state.rax = value;
                state.rip++;
                break;

            case Instruction::ADD_RAX_IMM:
                state.rax += value;
                state.rip++;
                state.zeroFlag = (state.rax == 0);
                break;

            case Instruction::HALT:
                state.running = false;
                break;

            default:
                state.running = false;
                return false;
        }

        return true;
    }
};

}
