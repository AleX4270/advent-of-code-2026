void main() throws Exception {
    String fileName = "input/day01.txt";
    List<String> lines = Files.readAllLines(Path.of(fileName));

    int mostPopularNumbersResult = 1;
    int leastPopularNumbersResult = 1;

    HashMap<String, Integer> numbers = new HashMap<String, Integer>();

    for(var number : lines) {
        numbers.merge(number, 1, Integer::sum);
    }

    Map<String, Integer> mostPopularNumbers = selectPopularValues(numbers, true, 3);
    Map<String, Integer> leastPopularNumbers = selectPopularValues(numbers, false, 3);

    for(var key : mostPopularNumbers.keySet()) {
        mostPopularNumbersResult *= Integer.parseInt(key);
    }

    for(var key : leastPopularNumbers.keySet()) {
        leastPopularNumbersResult *= Integer.parseInt(key);
    }

    IO.println("Most popular numbers multiplication result = " + mostPopularNumbersResult);
    IO.println("Least popular numbers multiplication result = " + leastPopularNumbersResult);
}

Map<String, Integer> selectPopularValues(HashMap<String, Integer> input, boolean isReversed, int limit) {
    return input.entrySet().stream()
            .sorted(Map.Entry.comparingByValue(isReversed ? Comparator.<Integer>reverseOrder() : Comparator.<Integer>naturalOrder()))
            .limit(limit)
            .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue,
                    (e1, e2) -> e1,
                    LinkedHashMap::new
            ));
}