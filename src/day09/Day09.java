record Coordinates(int x, int y) {}
record Trace(TraceSymbol symbol, Coordinates position, RelativePosition relativePosition) {}

enum RelativePosition {
    TOP(0, -1),
    RIGHT(1, 0),
    BOTTOM(0, 1),
    LEFT(-1, 0);

    final int x;
    final int y;

    RelativePosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    static RelativePosition fromOffset(int x, int y) {
        for (var position : values()) {
            if (position.x == x && position.y == y) {
                return position;
            }
        }

        return null;
    }
}

enum TraceSymbol {
    OBSTRUCTION('#'),
    VERTICAL('|', new int[]{1, 0, 1, 0}, 2),
    HORIZONTAL('-', new int[]{0, 1, 0, 1}, 3),
    BELOW_RIGHT('F', new int[]{0, 1, 1, 0}, 5),
    BELOW_LEFT('7', new int[]{0, 0, 1, 1}, 7),
    ABOVE_RIGHT('L', new int[]{1, 1, 0, 0}, 11),
    ABOVE_LEFT('J', new int[]{1, 0, 0, 1}, 13),
    DAMAGED('.');

    final char symbol;
    final int[] code;
    final int printTime;

    TraceSymbol(char symbol) {
        this(symbol, null, 0);
    }

    TraceSymbol(char symbol, int[] code, int printTime) {
        this.symbol = symbol;
        this.code = code;
        this.printTime = printTime;
    }

    static TraceSymbol fromSymbol(char symbol) {
        for (var trace : values()) {
            if (trace.symbol == symbol) {
                return trace;
            }
        }

        return null;
    }

    static TraceSymbol fromCode(int[] code) {
        for(var trace : values()) {
            if(Arrays.equals(trace.code, code)) {
                return trace;
            }
        }

        return null;
    }
}

void main(String[] args) throws Exception {
    String filename = args.length > 0 ? args[0] : "input/day09.txt";
    List<String> lines = Files.readAllLines(Path.of(filename));

    Coordinates[] neighborPositionsOffset = {
            new Coordinates(0, -1),
            new Coordinates(1, 0),
            new Coordinates(0, 1),
            new Coordinates(-1, 0)
    };

    long totalMicroseconds = 0;

    char[][] board = lines.stream()
            .map(String::toCharArray)
            .toArray(char[][]::new);

    int changeCount;

    do {
        changeCount = 0;

        for(int y = 0; y < board.length; y++) {
            for(int x = 0; x < board[y].length; x++) {
                Trace currentTrace = new Trace(TraceSymbol.fromSymbol(board[y][x]), new Coordinates(x, y), RelativePosition.TOP);

                if(currentTrace.symbol.symbol != TraceSymbol.DAMAGED.symbol) {
                    continue;
                }

                List<Trace> requiredNeighbors = new ArrayList<Trace>();
                List<Trace> optionalNeighbors = new ArrayList<Trace>();

                for(var nPositionOffset : neighborPositionsOffset) {
                    RelativePosition relativePosition = RelativePosition.fromOffset(nPositionOffset.x, nPositionOffset.y);

                    Coordinates neighborCoordinates = new Coordinates(
                            currentTrace.position.x + nPositionOffset.x,
                            currentTrace.position.y + nPositionOffset.y
                    );

                    if(!inBounds(neighborCoordinates.x, neighborCoordinates.y, board)) {
                        continue;
                    }

                    Trace neighborTrace = new Trace(
                            TraceSymbol.fromSymbol(board[neighborCoordinates.y][neighborCoordinates.x]),
                            neighborCoordinates,
                            relativePosition
                    );

                    if(neighborTrace.symbol.symbol == TraceSymbol.OBSTRUCTION.symbol) {
                        continue;
                    }

                    if(neighborTrace.symbol.symbol == TraceSymbol.DAMAGED.symbol) {
                        optionalNeighbors.add(neighborTrace);
                    }
                    else {
                        int back = (relativePosition.ordinal() + 2) % 4;

                        if(neighborTrace.symbol.code[back] == 1) {
                            requiredNeighbors.add(neighborTrace);
                        }
                    }
                }

                TraceSymbol newTraceSymbol = TraceSymbol.DAMAGED;

                if(requiredNeighbors.size() == 2) {
                    newTraceSymbol = getRestoredTraceSymbol(currentTrace, requiredNeighbors);
                }
                else if(requiredNeighbors.size() + optionalNeighbors.size() == 2) {
                    List<Trace> allNeighbors = new ArrayList<Trace>(requiredNeighbors);
                    allNeighbors.addAll(optionalNeighbors);

                    newTraceSymbol = getRestoredTraceSymbol(currentTrace, allNeighbors);
                }

                if(newTraceSymbol != null && newTraceSymbol != TraceSymbol.DAMAGED) {
                    board[y][x] = newTraceSymbol.symbol;
                    changeCount++;
                }
            }
        }
    } while(changeCount > 0);

    for(int y = 0; y < board.length; y++) {
        for (int x = 0; x < board[y].length; x++) {
            TraceSymbol symbol = TraceSymbol.fromSymbol(board[y][x]);
            totalMicroseconds += (long) symbol.printTime * (1 + y + 1000L * x);
        }
    }

    IO.println("Total microseconds: " + totalMicroseconds);
}

TraceSymbol getRestoredTraceSymbol(Trace baseTrace, List<Trace> neighbors) {
    int[] code = {0,0,0,0};

    for(var neighbor : neighbors) {
        code[neighbor.relativePosition.ordinal()] = 1;
    }

    return TraceSymbol.fromCode(code);
}

boolean inBounds(int x, int y, char[][] map) {
    return (y >= 0 && y < map.length) && (x >= 0 && x < map[y].length);
}