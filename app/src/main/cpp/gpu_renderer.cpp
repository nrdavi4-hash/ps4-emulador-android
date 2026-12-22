
#include <cstdint>
#include <vector>
#include <algorithm>

namespace PS4 {

struct GPUFrame {
    uint32_t width = 0;
    uint32_t height = 0;
    std::vector<uint32_t> pixels;
};

class GPURenderer {
private:
    GPUFrame frame;

public:
    bool initialize(uint32_t width, uint32_t height) {
        if (!width || !height ||
            static_cast<uint64_t>(width) * height > 4096ULL * 4096)
            return false;

        frame.width = width;
        frame.height = height;
        frame.pixels.assign(
            static_cast<size_t>(width) * height,
            0xFF000000
        );

        return true;
    }

    void clear(uint32_t color) {
        std::fill(
            frame.pixels.begin(),
            frame.pixels.end(),
            color
        );
    }

    const GPUFrame& getFrame() const {
        return frame;
    }
};

}
