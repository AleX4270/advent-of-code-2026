record Color(char symbol, int position) {}

void main() throws Exception {
    String filename = "input/day04.txt";
    List<String> barcodes = Files.readAllLines(Path.of(filename));
    String fullBarcode = String.join("", barcodes);

    int instructionLengthSum = 0;
    int fullBarcodeInstructionLength = 0;

    for(var barcode : barcodes.toArray()) {
        instructionLengthSum += getMinimalInstructionLength(barcode.toString());
    }

    /*
    * Time of execution is terrible for the full barcode with this algorithm.
    * Maybe in the future I will try to find a less complex way to achieve better results.
    * */
    fullBarcodeInstructionLength = getMinimalInstructionLength(fullBarcode);

    IO.println("Minimal instruction set sum: " + instructionLengthSum);
    IO.println("Minimal instruction set sum (full barcode): " + fullBarcodeInstructionLength);
}

int getMinimalInstructionLength(String barcode) {
    char[] symbols = barcode.strip().toCharArray();
    List<Color> knownSymbols = new ArrayList<Color>();

    for(int i = 0; i < symbols.length; i++) {
        if(symbols[i] != '?') {
            knownSymbols.add(new Color(symbols[i], i));
        }
    }

    int k = 1;
    boolean isMatch;

    for(; k <= symbols.length; k++) {
        isMatch = true;

        for(int a = 0; a < knownSymbols.size(); a++) {
            for(int b = a+1; b < knownSymbols.size(); b++) {
                Color firstColor = knownSymbols.get(a);
                Color secondColor = knownSymbols.get(b);

                if((secondColor.position - firstColor.position) % k == 0 && firstColor.symbol != secondColor.symbol) {
                    isMatch = false;
                }
            }
        }

        if(isMatch) {
            break;
        }
    }

    return k;
}