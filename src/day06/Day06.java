void main() throws Exception {
    String filename = "input/day06.txt";
    List<String> lines = Files.readAllLines(Path.of(filename));

    Map<Integer, Set<Integer>> nodes = new HashMap<Integer, Set<Integer>>();

    for(var line : lines.toArray()) {
        String[] elements = line.toString().split("-");

        int node = Integer.parseInt(elements[0]);
        Set<Integer> relations = Arrays.stream(elements[1].split(","))
                .map(Integer::valueOf)
                .collect(Collectors.toSet());

        nodes.merge(node, relations, (a, b) -> {
            a.addAll(b);
            return a;
        });

        for(var relation : relations) {
            nodes.merge(relation, new HashSet<Integer>(Set.of(node)), (a, b) -> {
                a.addAll(b);
                return a;
            });
        }
    }

    int centerNode = getHighestDegreeNodeValue(nodes);
    IO.println("Center node: " + centerNode);
}

Integer getHighestDegreeNodeValue(Map<Integer, Set<Integer>> nodes) {
    int maxDegree = nodes.values().stream()
            .mapToInt(Set::size)
            .max()
            .orElse(0);

    Map<Integer, Set<Integer>> highestDegreeNodes = nodes.entrySet().stream()
            .filter(e -> e.getValue().size() == maxDegree)
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

    if(highestDegreeNodes.size() == 1) {
        return highestDegreeNodes.keySet().stream().findFirst().orElseThrow();
    }

    var remainingNodes = highestDegreeNodes.keySet();
    highestDegreeNodes.replaceAll((k, v) -> v.stream()
            .filter(remainingNodes::contains)
            .collect(Collectors.toSet()));

    return getHighestDegreeNodeValue(highestDegreeNodes);
}