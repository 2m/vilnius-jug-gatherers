---
theme: neversink
title: Composable Stream Processing with Gatherers
class: text-center
drawings:
  persist: false
transition: slide-left
mdc: true
duration: 35min
colorSchema: light
---

# Composable Stream Processing with Gatherers

Martynas Mickevičius

ex-Lightbend, currently @ Argyle

2m.lt

<div @click="$slidev.nav.next" class="mt-12 py-1" hover:bg="white op-10">
  Press Space for next page <carbon:arrow-right />
</div>

<!-- Open the following to enable CORS proxy: https://cors-anywhere.herokuapp.com/https://openjdk.org/projects/jdk/22/ -->
<!--
motivation: previous stream experience,

following the rapid iteration cycles of JDK
-->

---
layout: xframe-right
url: https://openjdk.org/projects/jdk/22/
---

# JEP 461

JDK 22

19 March 2024

Preview

<!--
a bit of history

how it all started

unnamed variables

implicitly declared classes and main methods

more preview features
-->

---
layout: xframe-right
url: https://openjdk.org/projects/jdk/23/
---

# JEP 473

JDK 23

17 September 2024

Second Preview

<!--
ctd. from JDK 22

markdown documentation comments

another preview of gatherers but without change to collect more feedback
-->

---
layout: xframe-right
url: https://openjdk.org/projects/jdk/24/
---

# JEP 485

JDK 24

18 March 2025

Stable

<!--
big release

Synchronize virtual threads without pinning

gatherers in stable without change
-->

---
layout: xframe-right
url: https://openjdk.org/jeps/485
---

# JEP 485

"A gatherer represents a
<span v-mark="{ at: 1, color: '#932', type: 'circle' }">transform</span>
of the elements of a stream"

"Gatherers can transform elements in a
<span v-mark="{ at: 2, color: '#932', type: 'underline' }">one-to-one</span>,
<span v-mark="{ at: 2, color: '#932', type: 'underline' }">one-to-many</span>,
<span v-mark="{ at: 2, color: '#932', type: 'underline' }">many-to-one</span>,
<span v-mark="{ at: 2, color: '#932', type: 'underline' }">many-to-many</span>
fashion"

"Gatherers can
<span v-mark="{ at: 3, color: '#932', type: 'underline' }">track</span>
previously seen elements"

<!--
look around jep

motivation is custom intermediate transformations

with gatherers its possible:
* transform
* M:N mappings
* stateful
-->

---
layout: center
title: Stream anatomy
---

```java {*}{class:'!children:text-3xl'}
var result = Stream.of(...)
    .filter(...)
    .collect(
        Collectors.toList()
    );
```

<v-click>
  <SpeechBubble position="r" shape="round" animation="float" color='sky' v-drag="[43,190,274,84]">
  I want custom intermediate transformation steps!
  </SpeechBubble>
</v-click>

<!--
we can already write custom collectors

lets extend that to custom intermediate transformations
-->

---
layout: two-cols-title
---

:: title ::

# Collector

### terminal operation that reduces/collects stream elements into a final result

:: left ::

<AdmonitionType type='note' custom="text-lg" customTitle="font-size-6" title="Processing Model">
  <ul>
    <li>many-to-one</li>
    <li>consumes all elements</li>
  </ul>
</AdmonitionType>

<Admonition title="Example" color='teal-light' customTitle="font-size-6">
```java {*}{class:'!children:text-xl'}
var result = stream
  .collect(
    Collectors.toList()
  );
```
</Admonition>

:: right ::

<AdmonitionType type='note' custom="text-lg" customTitle="font-size-6" title="Common Use Cases">
  <ul>
    <li>toList(), toSet(), toMap()</li>
    <li>groupingBy(), partitioningBy()</li>
    <li>joining(), counting()</li>
    <li>summarizing statistics</li>
  </ul>
</AdmonitionType>

<!--
quite a lot of built-in collectors
-->

---
layout: two-cols-title
---

:: title ::

# Gatherer

### intermediate operation that transforms stream elements in custom ways

:: left ::

<AdmonitionType type='note' custom="text-lg" customTitle="font-size-6" title="Processing Model">
  <ul>
    <li>one-to-many</li>
    <li>many-to-one</li>
    <li>many-to-many</li>
  </ul>
</AdmonitionType>

<Admonition title="Example" color='teal-light' customTitle="font-size-6">
```java {*}{class:'!children:text-xl'}
var result = stream
  .gather(
    Gatherers.windowFixed(3)
  )
  .toList();
```
</Admonition>

:: right ::

<AdmonitionType type='note' custom="text-lg" customTitle="font-size-6" title="Common Use Cases">
  <ul>
    <li>Sliding/fixed windows</li>
    <li>Custom filtering logic</li>
    <li>Stateful transformations</li>
    <li>Element deduplication</li>
  </ul>
</AdmonitionType>

---
layout: center
title: Comparison
---

|  | Collector | Gatherer |
|-----|-----|-----|
| Operation Type | Terminal | Intermediate |
| Returns | Final result | New Stream |
| Element Mapping | Many → One | Many → Many |
| Can be chained? | No (ends stream) | Yes (returns stream) |
| State Management | Accumulator pattern | Integrator with state |

<!--
contrast between collector and gatherer
-->

---
layout: center
title: Gatherer Interface
---

```java {*}{class:'!children:text-xl'}
interface Gatherer<Input, State, Output> {

    Supplier<State> initializer()

    Integrator<State, Input, Output> integrator()

    BiConsumer<State, Downstream<Output>> finisher()

    BinaryOperator<State> combiner() // for parallel processing
}
```

<!--
features of a gatherer that it could have, but not necessarily all of them

integrator uses Downstream to push elements

returns boolean to indicate whether more elements are wanted

finisher takes state and can access downstream to push final elements
-->

---
layout: two-cols-title
title: Gatherer Example
---

:: left ::

<<< @/snippets/sample.java#1-to-1

<v-click>
<<< @/snippets/sample.java#1-to-many
</v-click>

:: right ::

<v-click>
<<< @/snippets/sample.java#1-to-1-and-then-some
</v-click>

<v-click>
<<< @/snippets/sample.java#stream
</v-click>

<v-click>
  <code>
  [2, 2, 1, stream ended]
  </code>
</v-click>

<!--
Let's define some gatherers.

Instead of implementing the interface directly, we can use `Gatherer.of`

There is `Gatherer.of` for quickly creating simple gatherers

return value indicates whether we want to get more elmenets

gatherers can be chained with `andThen`

whats the result of the above stream?
-->

---
layout: xframe-right
url: https://adventofcode.com/2020/day/4
color: blue
---

### Real life example

Advent of Code 2020 - Day 4

<AdmonitionType type='note'>
  okay, maybe not that reaaaalllyy real life
</AdmonitionType>

<!--
closer to real use-case example

10 years of puzzles, this year 12 puzzles

every puzzle has two parts, tests refactoring/good design skills as well

this was solved with Scala and using stream libraries

input is a list of properties

we want to read data in and deal with it as a stream

validate the data

filter only valid entries
-->

---
layout: side-title
title: Gatherer Example
color: emerald-light
align: lm-lm
titlewidth: is-1
---

:: title ::

eyr:1972&nbsp;cid:100
hcl:#18171d&nbsp;ecl:amb
hgt:170&nbsp;pid:186cm
iyr:2018&nbsp;byr:1926

iyr:2019&nbsp;hcl:#602927
eyr:1967&nbsp;hgt:170cm
ecl:grn&nbsp;pid:012533040
byr:1946

:: content ::

````md magic-move
```java {*}
public class PassportGatherer implements Gatherer<String, List<Property>, List<Property>> {
}
```

```java {3-5}
public class PassportGatherer implements Gatherer<String, List<Property>, List<Property>> {
    @Override
    public Supplier<List<Property>> initializer() {
        return ArrayList::new;
    }
}
```

```java {8-12}
public class PassportGatherer implements Gatherer<String, List<Property>, List<Property>> {
    @Override
    public Supplier<List<Property>> initializer() {
        return ArrayList::new;
    }

    @Override
    public Integrator<List<Property>, String, List<Property>> integrator() {
        return (state, element, downstream) -> {
            return true;
        };
    }
}
```

```java {10-13}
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
            return true;
      };
    }
}
```

```java {14-17}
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
                var p = List.of(element.split(" ")).stream().map(Property::create).toList();
                state.addAll(p);
            }
            return true;
        }
    }
}
```

```java {24-28}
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
                var p = List.of(element.split(" ")).stream().map(Property::create).toList();
                state.addAll(p);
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
```
````


---
layout: center
title: Gatherer Example
---

<<< @/snippets/PassportGatherer.java#stream {*}{class:'!children:text-xl'}

<!--
final stream separated into distinct processing steps
-->

---
layout: side-title
color: amber
---

:: title ::

# JRE included gatherers

:: content ::

```java
fold(Supplier<Output> initial, BiFunction<Output, Input, Output> folder)
```

folds `Input` elements into a single `Output` value using `folder` function

<br>

```java
scan(Supplier<Output> initial, BiFunction<Output, Input, Output> scanner)
```

like `fold`, but emits intermediate `Output` values as well

<br>

```java
mapConcurrent(int maxConcurrency, Function<Input, Output> mapper)
```

maps `Input` elements to `Output` elements concurrently with a maximum of `maxConcurrency`

<br>

```java
windowFixed(int windowSize)
windowSliding(int windowSize)
```

creates fixed/sliding windows of elements as Lists

<!--
5 gatherers included in JRE

fold - like a terminal operation, but intermediate

mapConcurrent - uses virtual threads. Cancels operations if downstream signals completion
-->

---
layout: xframe-right
url: https://tginsberg.github.io/gatherers4j/gatherers/
---

### More Gatherers

[tginsberg/gatherers4j](https://github.com/tginsberg/gatherers4j)

[jhspetersson/packrat](https://github.com/jhspetersson/packrat)

[pivovarit/more-gatherers](https://github.com/pivovarit/more-gatherers)

<!--
libraries of gatherer collections

moving/running sums/averages
-->

---
layout: credits
title: Credits
---

<div class="grid text-size-4 grid-cols-3 w-3/4 gap-y-10 auto-rows-min ml-auto mr-auto">
<div class="grid-item text-center mr-0- col-span-3">
  <strong>References</strong><br>
</div>

<div class="grid-item text-right mr-4 col-span-1"><strong>Teaching old Streams new tricks By Viktor Klang</strong></div>
<div class="grid-item col-span-2">https://www.youtube.com/watch?v=8fMFa6OqlY8</div>

<div class="grid-item text-right mr-4 col-span-1"><strong>Stream Gatherers - Deep Dive with the Expert</strong></div>
<div class="grid-item col-span-2">https://www.youtube.com/watch?v=v_5SKpfkI2U</div>

<div class="grid-item text-right mr-4 col-span-1"><strong>Level Up Your Java Streams with Gatherers by Hinse ter Schuur</strong></div>
<div class="grid-item col-span-2">https://www.youtube.com/watch?v=1CT57yPixAc</div>

<div class="grid-item text-right mr-4 col-span-1"><strong>slidev neversink theme</strong></div>
<div class="grid-item col-span-2">https://github.com/gureckis/slidev-theme-neversink</div>

<div class="grid-item col-span-3 text-center mt-380px mb-auto font-size-1.5rem"><strong>Questions?</strong></div>
</div>

<!--
videos from Devoxx, javaone

Marshalling 2.0
-->
