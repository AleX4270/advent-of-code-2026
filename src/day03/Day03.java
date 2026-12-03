enum Symbol {
    TREE('#'),
    GROUND('.');

    final char symbol;

    Symbol(char symbol) {
        this.symbol = symbol;
    }
}

void main() throws Exception {
    String filename = "input/day03.txt";
    List<String> lines = Files.readAllLines(Path.of(filename));

    long squareCount = 0;

    char[][] forestMap = lines.stream()
            .map(String::toCharArray)
            .toArray(char[][]::new);

    for(int y = 0; y < forestMap.length; y++) {
        for(int x = 0; x < forestMap[y].length; x++) {
            char symbol = forestMap[y][x];

            if(symbol == Symbol.TREE.symbol) {
                squareCount += getSquaresCountForPoint(x, y, forestMap);
            }
        }
    }

    IO.println("Squares count: " + squareCount);
}

int getSquaresCountForPoint(int rootX, int rootY, char[][] map) {
    int squareCount = 0;

    for(int y = rootY; y < map.length; y++) {
        for(int x = rootX + 1; x < map[y].length; x++) {
            char symbol = map[y][x];

            if(symbol != Symbol.TREE.symbol) {
                continue;
            }

            int deltaX = x - rootX;
            int deltaY = y - rootY;
            int s = deltaX >= 0 ? 1 : -1;

            int rootSiblingY = rootY + (s * deltaX);
            int rootSiblingX = rootX - (s * deltaY);

            int candidateSiblingY = y + (s * deltaX);
            int candidateSiblingX = x - (s * deltaY);

            boolean hasBottomTrees = (inBounds(rootSiblingX, rootSiblingY, map) && map[rootSiblingY][rootSiblingX] == Symbol.TREE.symbol)
                    && (inBounds(candidateSiblingX, candidateSiblingY, map) && map[candidateSiblingY][candidateSiblingX] == Symbol.TREE.symbol);

            if(hasBottomTrees) {
                squareCount++;
            }
        }
    }

    return squareCount;
}

boolean inBounds(int x, int y, char[][] map) {
    return (y >= 0 && y < map.length) && (x >= 0 && x < map[y].length);
}