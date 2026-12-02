void main() throws Exception {
    String filename = "input/day02.txt";
    String content = Files.readString(Path.of(filename));

    Map<Character, Integer> positions = Map.ofEntries(
            Map.entry('r', 1),
            Map.entry('o', 2),
            Map.entry('y', 3),
            Map.entry('g', 4),
            Map.entry('b', 5),
            Map.entry('v', 6)
    );

    //TODO: Probably should think of a nicer way to achieve this
    Map<Character, Integer> positionSortOrder = Map.ofEntries(
            Map.entry('r', 1),
            Map.entry('o', 6),
            Map.entry('y', 5),
            Map.entry('g', 4),
            Map.entry('b', 3),
            Map.entry('v', 2)
    );

    Character[] waypoints = content.strip().chars()
            .mapToObj(c -> (char) c)
            .toArray(Character[]::new);

    Character[] sortedWaypoints = waypoints.clone();
    Arrays.sort(sortedWaypoints, Comparator.comparing(positionSortOrder::get));

    IO.println("Total distance (normal) = " + sumDistance(waypoints, positions));
    IO.println("Total distance (longest) = " + sumDistance(sortedWaypoints, positions));
}

long sumDistance(Character[] input, Map<Character, Integer> positions) {
    long totalDistance = 0;
    int currentPosition = 1;
    int nextPosition = 0;

    for (var c : input) {
        nextPosition = positions.get(c);

        totalDistance += (currentPosition >= nextPosition)
                ? (6 - currentPosition) + nextPosition
                : nextPosition - currentPosition;

        currentPosition = nextPosition;
    }

    return totalDistance;
}