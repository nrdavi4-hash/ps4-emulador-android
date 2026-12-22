
#ifndef SFO_PARSER_H
#define SFO_PARSER_H

#include <string>
#include <map>
#include <cstdint>

struct SFOData {
    std::map<std::string, std::string> entries;
    bool valid = false;
};

class SFOParser {
public:
    static SFOData parse(const std::string& path);
};

#endif
