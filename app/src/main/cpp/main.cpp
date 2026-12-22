#include <cstdint>
#include <cstdio>
#include <cstring>

int main() {
    uint8_t V[16] = {0};          // registradores
    uint8_t tela[64 * 32] = {0};  // tela
    // programa: limpa a tela, V0 = 42, V1 = 7
    uint8_t rom[] = {0x00, 0xE0, 0x60, 0x2A, 0x61, 0x07};

    for (size_t pc = 0; pc + 1 < sizeof(rom); pc += 2) {
        uint16_t op = (rom[pc] << 8) | rom[pc + 1];  // ler

        if (op == 0x00E0) {                          // limpar tela
            std::memset(tela, 0, sizeof(tela));
            std::printf("Tela limpa\n");
        } else if ((op & 0xF000) == 0x6000) {        // 6XNN
            int x = (op >> 8) & 0x0F;
            V[x] = op & 0xFF;
            std::printf("V%X = %d\n", x, V[x]);
        } else {
            std::printf("Instrucao desconhecida: %04X\n", op);
        }
    }
}
