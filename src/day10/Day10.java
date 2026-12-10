record Coordinates(int x, int y) {}
record Point(PointType type, Coordinates position) {}

enum PointType {
    ROBOT('@'),
    SHELTER('S'),
    CRYSTAL('#'),
    PATH('.');

    final char symbol;

    PointType(char symbol) {
        this.symbol = symbol;
    }

    static PointType fromSymbol(char symbol) {
        for (var point : values()) {
            if (point.symbol == symbol) {
                return point;
            }
        }

        return null;
    }
}

void main() throws Exception {
    String filename = "input/day10.txt";
    String content = Files.readString(Path.of(filename));

    Coordinates[] neighborPositionsOffset = {
            new Coordinates(0, -1),
            new Coordinates(1, 0),
            new Coordinates(0, 1),
            new Coordinates(-1, 0)
    };

    long instructionCount = 1;

    List<char[][]> regions = Arrays.stream(content.strip().split("\\R\\R"))
            .map(block -> block.lines()
                    .map(String::toCharArray)
                    .toArray(char[][]::new))
            .toList();

    for(var region : regions) {
        int stepSum = 0;
        List<Point> robots = new ArrayList<Point>();

        for(int y = 0; y < region.length; y++) {
            for(int x = 0; x < region[y].length; x++) {
                if(region[y][x] == PointType.ROBOT.symbol) {
                    robots.add(new Point(PointType.ROBOT, new Coordinates(x, y)));
                }
            }
        }

        for(var robot : robots) {
            Set<Point> shortestRoute = getShortestRoute(robot, new HashSet<Point>(Set.of(robot)), region, neighborPositionsOffset);
            stepSum += shortestRoute.size() - 1;
        }
        instructionCount *= stepSum;
    }

    IO.println(instructionCount);
}

Set<Point> getShortestRoute(Point base, Set<Point> visited, char[][] region, Coordinates[] neighborPositionsOffset) {
    List<Point> neighbors = new ArrayList<Point>();
    for(var offset : neighborPositionsOffset) {
        Coordinates neighborCoordinates = new Coordinates(
                base.position.x + offset.x,
                base.position.y + offset.y
        );
        PointType neighborType = PointType.fromSymbol(region[neighborCoordinates.y][neighborCoordinates.x]);

        if(neighborType == PointType.CRYSTAL) {
            continue;
        }

        if(neighborType == PointType.SHELTER) {
            visited.add(new Point(neighborType, neighborCoordinates));
            return visited;
        }

        if(neighborType == PointType.PATH) {
            Point neighborPoint = new Point(neighborType, neighborCoordinates);
            if(!visited.contains(neighborPoint)) {
                neighbors.add(neighborPoint);
            }
        }
    }

    if(neighbors.isEmpty()) {
        return null;
    }

    List<Set<Point>> eligibleRoutes = new ArrayList<Set<Point>>();
    for(var neighbor : neighbors) {
        Set<Point> branchVisited = new HashSet<>(visited);
        branchVisited.add(neighbor);
        Set<Point> relativeRoute = getShortestRoute(neighbor, branchVisited, region, neighborPositionsOffset);
        if(relativeRoute == null) {
            continue;
        }

        eligibleRoutes.add(relativeRoute);
    }

    Set<Point> shortestRoute = eligibleRoutes.stream()
            .min(Comparator.comparingInt(Set::size))
            .orElse(null);

    if(shortestRoute == null) {
        return null;
    }

    visited.addAll(shortestRoute);
    return visited;
}