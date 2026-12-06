import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.stream.IntStream;
import java.util.stream.Collectors;

interface BarcodePosition {
    int index();
    char color();
}

record ReadableColor(int index, char color)  implements BarcodePosition {}

interface BarcodePrinter {
    boolean canReprint(BarcodePosition[] barcode, int instructionCount);
}

static final class RepeatingBarcodePrinter implements BarcodePrinter {

    private final char[] instructions;
    private final int[] lastPrintAttempt;

    private int printAttempt;

    RepeatingBarcodePrinter(int barcodeLength) {
        instructions = new char[barcodeLength];
        lastPrintAttempt = new int[barcodeLength];
    }

    @Override
    public boolean canReprint(BarcodePosition[] barcode, int instructionCount) {
        printAttempt++;

        for (BarcodePosition position : barcode) {
            if (!isCompatible(position, instructionCount)) {
                return false;
            }
        }

        return true;
    }

    private boolean isCompatible(BarcodePosition position, int instructionCount) {
        int slot = position.index() % instructionCount;
        char color = position.color();

        if (lastPrintAttempt[slot] != printAttempt) {
            instructions[slot] = color;
            lastPrintAttempt[slot] = printAttempt;
        }

        return instructions[slot] == color;
    }
}

void main() throws IOException {
    String document = Files.readString(Path.of("input4.txt"));

    long part1 = document.lines()
            .map(String::strip)
            .mapToLong(this::minimumInstructions)
            .sum();

    String giantBarcode = document.lines()
            .map(String::strip)
            .collect(Collectors.joining());

    int part2 = minimumInstructions(giantBarcode);

    IO.println("Part 1: " + part1);
    IO.println("Part 2: " + part2);
}

int minimumInstructions(String barcode) {
    if (barcode.isEmpty()) return 0;

    BarcodePosition[] readable = readableColors(barcode);
    if (readable.length <= 1) return 1;

    BarcodePrinter printer = new RepeatingBarcodePrinter(barcode.length());

    for (int count = 1; count < barcode.length(); count++) {
        if (printer.canReprint(readable, count)) {
            return count;
        }
    }

    return barcode.length();
}

BarcodePosition[] readableColors(String barcode) {
    return IntStream.range(0, barcode.length())
            .filter(i -> barcode.charAt(i) != '?')
            .mapToObj(i -> new ReadableColor(i, barcode.charAt(i)))
            .toArray(BarcodePosition[]::new);
}
