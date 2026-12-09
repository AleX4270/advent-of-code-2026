void main() throws Exception {
    String filename = "input/day08.txt";
    List<String> lines = Files.readAllLines(Path.of(filename));

    String hash = lines.get(0).split(":")[1].strip();
    int passwordStart = Integer.parseInt(lines.get(1).split(":")[1].strip());
    int passwordLength = Integer.parseInt(lines.get(2).split(":")[1].strip());

    String expandedHash = expandHash(hash, passwordStart + passwordLength, 1);

    String password = expandedHash.substring(passwordStart - 1, (passwordStart - 1) + passwordLength);

    IO.println(password);
}

String expandHash(String hash, int maxLength, int n) {
    if(hash.length() >= maxLength) {
        return hash;
    }

    String subHash = hash.substring(n - 1, (n - 1) + n);
    String reversedSubHash = new StringBuilder(subHash).reverse().toString();
    hash = hash + reversedSubHash;

    return expandHash(hash, maxLength, n + 1);
}