import java.lang.IO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Gatherer;
import java.util.stream.Gatherers;

void main() throws IOException {
    List<Integer> top3;
    try (var lines = Files.lines(Paths.get("input_example.txt"))) {
        top3 = lines
                .map(Integer::parseInt)
                .gather(Gatherers.fold(
                        () -> new HashMap<Integer, Long>(),
                        (map, id) -> {
                            map.merge(id, 1L, Long::sum);
                            return map;
                        }))
                .flatMap(map -> map.entrySet().stream())

//                .gather(topN(Map.Entry.comparingByValue())) //uncomment this line for the first solution
                .gather(topN(Map.Entry.<Integer, Long>comparingByValue().reversed()))
                .map(Map.Entry::getKey)
                .toList();
        IO.println(top3.getFirst() * top3.get(1) * top3.get(2));
    }
}


static <T> Gatherer<T, ?, T> topN(Comparator<? super T> comparator) {

    return Gatherer.ofSequential(() -> new ArrayList<T>(),
            (list, element, _) -> {
                list.add(element);
                list.sort(comparator.reversed());

                if (list.size() > 3) {
                    list.removeLast();
                }

                return true;
            },
            (list, downstream) -> {
                for (var element : list) {
                    if (!downstream.push(element))
                        break;
                }
            });
}
