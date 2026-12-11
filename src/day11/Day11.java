static final Pattern PROBLEM = Pattern.compile("acc = (acc \\+ (-?\\d+)|(-?\\d+) - acc)(?: if acc ([<>]) (-?\\d+))?");

void main() throws Exception {
    String filename = "input/day11.txt";
    List<String> lines = Files.readAllLines(Path.of(filename));

    long acc = 2026;

    for(var line : lines) {
        Matcher problemMatcher = PROBLEM.matcher(line);

        if(!problemMatcher.matches()) {
            continue;
        }

        if(problemMatcher.group(4) != null) {
            Long conditionValue = Long.parseLong(problemMatcher.group(5));
            boolean isValid = problemMatcher.group(4).equals("<") ? acc < conditionValue : acc > conditionValue;
            if(!isValid) {
                continue;
            }
        }

        if(problemMatcher.group(2) != null) {
            acc += Long.parseLong(problemMatcher.group(2));
            continue;
        }

        if(problemMatcher.group(3) != null) {
            acc = Long.parseLong(problemMatcher.group(3)) - acc;
        }
    }

    IO.println(acc);
}