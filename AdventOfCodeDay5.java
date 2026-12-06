import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;

record MicrowaveConstraints(int maxPresses, long maxDisplay) {}

interface MicrowaveButton {
     long press(long displayed);
 }

 interface VisitedCookTimes {
     boolean discover(long cookTime);
 }

 interface CookTimeExplorer {
     long examine(MicrowaveConstraints constraints, VisitedCookTimes visited);
 }

 static final class MicrowaveButtonFactory {

     MicrowaveButton create(String label) {
          return switch (label) {
              case "oct" -> this::octal;
              case "bksp" -> displayed -> displayed / 10;
              case String s when s.startsWith("*") -> multiply(s);
              case String s when s.startsWith("/") -> divide(s);
              case String s when s.contains("->")  -> replace(s);
              case String s -> append(s);
          };
     }

     private MicrowaveButton multiply(String label) {
          long factor = Long.parseLong(label.substring(1));
          return displayed -> Math.multiplyExact(displayed, factor);
     }

     private MicrowaveButton divide(String label) {
      long divisor = Long.parseLong(label.substring(1));
      if (divisor <= 0)
          throw new IllegalArgumentException("Invalid divisor");
      return displayed -> displayed / divisor;
     }

     private MicrowaveButton replace(String label) {
      String[] digits = label.split("->", 2);
      return displayed -> parseDisplay(
       Long.toString(displayed).replace(digits[0], digits[1]));
     }

     private MicrowaveButton append(String label) {
         long number = Long.parseLong(label);
         if (label.length() >= 19) {
             return displayed -> {
                 if (displayed == 0) return number;
                 throw new ArithmeticException("Append overflow");
             };
         }
         long scale = Long.parseLong("1" + "0".repeat(label.length()));
         return displayed -> Math.addExact(
                 Math.multiplyExact(displayed, scale), number);
     }

     private long octal(long displayed) {
        return parseDisplay(Long.toOctalString(displayed));
     }

     private long parseDisplay(String digits) {
         try {
             return Long.parseLong(digits);
         } catch (NumberFormatException e) {
             throw new ArithmeticException("Display overflow");
         }
     }
 }

 static final class BreadthFirstExplorer implements CookTimeExplorer {
     private final List<MicrowaveButton> buttons;

     BreadthFirstExplorer(List<MicrowaveButton> buttons) {
        this.buttons = List.copyOf(buttons);
     }

     @Override
     public long examine(MicrowaveConstraints rules, VisitedCookTimes visited) {
         List<Long> frontier = List.of(0L);
         visited.discover(0);
         long sum = 0;

         for (int depth = 0; depth < rules.maxPresses() && !frontier.isEmpty(); depth++) {
             List<Long> next = new ArrayList<>();
             for (long displayed : frontier) {
                 for (MicrowaveButton button : buttons) {
                     long result = press(button, displayed, rules.maxDisplay());
                     if (visited.discover(result)) {
                         sum = Math.addExact(sum, result);
                         if (depth + 1 < rules.maxPresses()) next.add(result);
                     }
                 }
             }
             frontier = next;
         }
         return sum;
     }

     private long press(MicrowaveButton button, long displayed, long limit) {
         try {
             long result = button.press(displayed);
             return result <= limit ? result : displayed;
         } catch (ArithmeticException e) {
             if (limit == Long.MAX_VALUE) throw e;
             return displayed;
         }
     }
 }

 VisitedCookTimes unrestrictedCookTimes() {
     return new HashSet<Long>()::add;
 }

VisitedCookTimes fourDigitCookTimes() {
    BitSet visited = new BitSet(10_000);
    return cookTime -> {
        int index = Math.toIntExact(cookTime);
        if (visited.get(index)) return false;
        visited.set(index);
        return true;
    };
}

List<MicrowaveButton> convertButtons(String input) {
     var factory = new MicrowaveButtonFactory();
     return Pattern.compile("\\[([^]]+)]").matcher(input)
      .results().map(match -> match.group(1))
      .distinct().map(factory::create).toList();
 }

 void main() {
     String input = Files.readString(Path.of("input5.txt"));
     CookTimeExplorer explorer = new BreadthFirstExplorer(convertButtons(input));

     var part1 = explorer.examine(new MicrowaveConstraints(3, Long.MAX_VALUE), unrestrictedCookTimes());
     var part2 = explorer.examine(new MicrowaveConstraints(9999, 9999), fourDigitCookTimes());
     IO.println("Part 1: " + part1);
     IO.println("Part 2: " + part2);
 }
