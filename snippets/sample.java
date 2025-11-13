void main() throws IOException {
    // #region 1-to-1
    // 1-to-1
    Gatherer<String, Void, Integer> elementLengths =
        Gatherer.of((_, element, downstream) -> {
            downstream.push(element.length());
            return true;
        });
    // #endregion

    // #region 1-to-many
    // 1-to-many
    Gatherer<Integer, Void, String> duplicate =
        Gatherer.of((_, element, downstream) -> {
            if (element <= 2) {
                for (int i = 0; i < element; i++) {
                    downstream.push(element.toString());
                }
            }
            return true;
        });
    // #endregion

    // #region 1-to-1-and-then-some
    // 1-to-1 and then some
    Gatherer<String, Void, String> cherry =
        Gatherer.of((_, element, downstream) -> {
            downstream.push(element);
            return true;
        }, (_, downstream) -> {
            downstream.push("stream ended");
        });
    // #endregion

    // #region stream
    // stream
    var result = Stream.of(
            "hello", "world", "vilnius", "jug", "88", "!"
        )
        .gather(elementLengths.andThen(duplicate))
        .gather(cherry)
        .toList();
    // #endregion

    IO.println(result);
}
