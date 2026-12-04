import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.lang.IO;

void main() throws IOException {
    String val = Files.readString(Path.of("input2.txt")).strip();
    int[] lookup = new int[128];

    lookup['r'] = 0;
    lookup['o'] = 5;
    lookup['y'] = 4;
    lookup['g'] = 3;
    lookup['b'] = 2;
    lookup['v'] = 1;

    long part1 = 0;
    int previous = 0;
    int maxLoss = 0;

    int n = val.length();

    for (int i = 0; i < n; i++) {
        int current = lookup[val.charAt(i)];
        int distance = previous - current;
        part1 += (distance > 0) ? distance : distance + 6;
        maxLoss = Math.max(maxLoss, current);
        previous = current;
    }

    long part2 = 6L * n - maxLoss;

    IO.println("Part 1: " + part1);
    IO.println("Part 2: " + part2);

}
