
#include <string>
#include <vector>
#include <fstream>
#include <cstdint>

namespace PS4 {

struct GameEntry {
    std::string path;
    std::string filename;
    bool detected = false;
};

class GameManager {
private:
    std::vector<GameEntry> games;

public:
    bool addGame(const std::string& path) {
        std::ifstream file(path, std::ios::binary);

        if (!file)
            return false;

        GameEntry game;
        game.path = path;

        size_t pos = path.find_last_of("/\\");

        game.filename = pos == std::string::npos
            ? path
            : path.substr(pos + 1);

        uint8_t header[4]{};
        file.read(reinterpret_cast<char*>(header), 4);

        game.detected =
            file.gcount() == 4 &&
            ((header[0] == 0x7F &&
              header[1] == 'E' &&
              header[2] == 'L' &&
              header[3] == 'F') ||
             (header[0] == 'P' &&
              header[1] == 'K' &&
              header[2] == 'G'));

        games.push_back(game);
        return true;
    }

    const std::vector<GameEntry>& getGames() const {
        return games;
    }

    size_t count() const {
        return games.size();
    }
};

}
