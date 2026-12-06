void main() throws Exception {
    String filename = "input/day05.txt";
    String fileContent = Files.readString(Path.of(filename));

    Set<Long> uniqueNumbers = new HashSet<Long>();

    String[] specialSymbols = {"*", "/", "->", "oct", "bksp"};
    String[] buttons = fileContent.replaceAll("[\\[\\]]", "").split(" ");

    uniqueNumbers.addAll(getCombinationNumbers(buttons, "0"));

    long sum = uniqueNumbers.stream()
            .mapToLong(Long::longValue)
            .sum();

    IO.println(sum);
}

Set<Long> getCombinationNumbers(String[] buttons, String value) {
    return getCombinationNumbers(buttons, value, 1, new HashSet<Long>(Set.of(Long.parseLong(value))));
}

Set<Long> getCombinationNumbers(String[] buttons, String value, int level, Set<Long> result) {
//    if(level > 3) {
//        return result;
//    }

    for(var btn : buttons) {
        String newValue = getNewValue(value, btn);

        if(!result.contains(Long.parseLong(newValue))) {
            result.add(Long.parseLong(newValue));
            result.addAll(getCombinationNumbers(buttons, newValue, level + 1, result));
        }
    }

    return result;
}

String getNewValue(String currentValue, String button) {
    String result;

    if(button.contains("*")) {
        long operatorValue = Long.parseLong(button.substring(1));
        result = String.valueOf(Long.parseLong(currentValue) * operatorValue);
    }
    else if(button.contains("/")) {
        long operatorValue = Long.parseLong(button.substring(1));
        result = String.valueOf(Long.parseLong(currentValue) / operatorValue);
    }
    else if(button.contains("->")) {
        String[] replacements = button.split("->");
        result = currentValue.replaceAll(replacements[0], replacements[1]);
    }
    else if(button.contains("oct")) {
        result = Long.toOctalString(Long.parseLong(currentValue));
    }
    else if(button.contains("bksp")) {
        String newValue = currentValue.substring(0, currentValue.length() - 1);
        result = newValue.isEmpty() ? "0" : newValue;
    }
    else {
        result = currentValue + button;
    }

    return result.length() > 4 ? currentValue : result;
}