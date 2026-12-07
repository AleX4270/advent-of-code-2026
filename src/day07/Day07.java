record Coordinates(int x, int y) {}

static final Pattern EXACT = Pattern.compile("([A-Z]+) is at (-?\\d+),(-?\\d+)");
static final Pattern RELATIVE = Pattern.compile("([A-Z]+) is ([+-]\\d+),([+-]\\d+) from ([A-Z]+)");
static final Pattern BETWEEN  = Pattern.compile("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)");

void main() throws Exception {
    String filename = "input/day07.txt";
    List<String> lines = Files.readAllLines(Path.of(filename));
    Coordinates shovelCoordinates = getCoordinates("SHOVEL", lines, new HashMap<String, Coordinates>());

    IO.println("SHOVEL Coordinates: x = " + shovelCoordinates.x + "; y = " + shovelCoordinates.y);
}

Coordinates getCoordinates(String point, List<String> instructions, Map<String, Coordinates> knownPoints) {
    if(knownPoints.containsKey(point)) {
        return knownPoints.get(point);
    }

    Coordinates pointCoordinates;

    String pointInstruction = instructions.stream()
            .filter(l -> l.startsWith(point + " "))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Brak definicji punktu: " + point));

    Matcher exact = EXACT.matcher(pointInstruction);
    Matcher relative = RELATIVE.matcher(pointInstruction);
    Matcher between = BETWEEN.matcher(pointInstruction);

    if(exact.matches()) {
        int x = Integer.parseInt(exact.group(2));
        int y = Integer.parseInt(exact.group(3));

        pointCoordinates = new Coordinates(x, y);
    }
    else if(relative.matches()) {
        int dx = Integer.parseInt(relative.group(2));
        int dy = Integer.parseInt(relative.group(3));
        String basePointName = relative.group(4);

        Coordinates basePointCoordinates = getCoordinates(basePointName, instructions, knownPoints);
        pointCoordinates = new Coordinates(dx + basePointCoordinates.x, dy + basePointCoordinates.y);
    }
    else if(between.matches()) {
        String firstPointName = between.group(2);
        String secondPointName = between.group(3);

        Coordinates firstPointCoordinates = getCoordinates(firstPointName, instructions, knownPoints);
        Coordinates secondPointCoordinates = getCoordinates(secondPointName, instructions, knownPoints);
        pointCoordinates = new Coordinates((firstPointCoordinates.x + secondPointCoordinates.x) / 2, (firstPointCoordinates.y + secondPointCoordinates.y) / 2);
    }
    else {
        throw new IllegalArgumentException("Nieznany format linii: " + pointInstruction);
    }

    knownPoints.put(point, pointCoordinates);
    return pointCoordinates;
}