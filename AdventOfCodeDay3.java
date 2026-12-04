import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.lang.IO;
import java.util.ArrayList;

record Point(int x, int y) { }

public static final char TREE = '#';

void main() throws IOException {
    char[][] map;

    try (var lines = Files.lines(Path.of("input3.txt"))) {
        map = lines.map(String::toCharArray)
                .toArray(char[][]::new);
    }

    if (map.length == 0) {
        IO.println("Part 1: 0");
        IO.println("Part 2: 0");
        return;
    }

    int height = map.length;
    int width = map[0].length;

    var trees = new ArrayList<Point>();

    for (int x = 0; x < width; x++) {
      for (int y = 0; y < height; y++) {
            if (map[y][x] == TREE) {
                trees.add(new Point(x, y));
            }
        }
    }

    long part1 = 0;
    long part2 = 0;

    for (Point a : trees) {
        for (Point b : trees) {
            int dx = b.x() - a.x();
            int dy = b.y() - a.y();

            if (dx > 0 && dy >= 0) {
                int cx = a.x() - dy;
                int cy = a.y() + dx;

                int ddx = b.x() - dy;
                int ddy = b.y() + dx;

                if (cx >= 0 && ddy < height &&
                        map[cy][cx] == TREE &&
                        map[ddy][ddx] == TREE) {

                    part2++;

                    if (dy == 0) {
                        part1++;
                    }
                }
            }
        }
    }

    IO.println("Part 1: " + part1);
    IO.println("Part 2: " + part2);
}
