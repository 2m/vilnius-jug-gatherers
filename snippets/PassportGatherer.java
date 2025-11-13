// https://adventofcode.com/2020/day/4

record Property(String key, String value) {
    public static Property create(String full) {
        var contents = full.split(":");
        return new Property(contents[0], contents[1]);
    }

    public boolean isValid() {
        switch (key) {
            case "byr":
                var byr = Integer.parseInt(value);
                return byr >= 1920 && byr <= 2002;
            case "iyr":
                var iyr = Integer.parseInt(value);
                return iyr >= 2010 && iyr <= 2020;
            case "eyr":
                var eyr = Integer.parseInt(value);
                return eyr >= 2020 && eyr <= 2030;
            case String s when (s.equals("hgt") && value.contains("cm")):
                var hgtCm = Integer.parseInt(value.replace("cm", ""));
                return hgtCm >= 150 && hgtCm <= 193;
            case String s when (s.equals("hgt") && value.contains("in")):
                var hgtIn = Integer.parseInt(value.replace("in", ""));
                return hgtIn >= 59 && hgtIn <= 76;
            case "hcl":
                var hcl = value.replace("#", "");
                return hcl.length() == 6 && hcl.codePoints().allMatch(Character::isLetterOrDigit);
            case "ecl":
                return List.of("amb", "blu", "brn", "gry", "grn", "hzl", "oth").contains(value);
            case "pid":
                return value.length() == 9 && value.codePoints().allMatch(Character::isDigit);
            default: return false;
        }
    }
}

// #region gatherer
public class PassportGatherer implements Gatherer<String, List<Property>, List<Property>> {

    @Override
    public Supplier<List<Property>> initializer() {
        return ArrayList::new;
    }

    @Override
    public Integrator<List<Property>, String, List<Property>> integrator() {
        return (state, element, downstream) -> {
            if (element.isBlank()) {
                downstream.push(new ArrayList<>(state));
                state.clear();
            }
            else {
                var props = List.of(element.split(" ")).stream().map(Property::create).toList();
                state.addAll(props);
            }
            return true;
        };
    }

    @Override
    public BiConsumer<List<Property>, Downstream<? super List<Property>>> finisher() {
        return (state, downstream) -> {
            downstream.push(new ArrayList<>(state));
        };
    }
}
// #endregion

void main() throws IOException {
    IO.println("Hello, World!");

    // #region stream
    var result = Files
        .lines(Path.of("day4.txt"))
        .gather(new PassportGatherer())
        .map(passport -> passport.stream().filter(Property::isValid).toList())
        .filter(passport -> passport.size() == 7)
        .toList();
    // #endregion

    IO.println(result.size());
}
