# Progress log

Commit-by-commit walk-through of the Oracle course practice code. History is linear;
each branch (`main`, `practice_8.1`, `practice_9.1`, `practice_9.2`, `practice_10`,
`practice_11`) is just a tag on a point in that line.

The evolving code lives almost entirely in
`practice_7/src/_4_implement_inheritance_and_use_records/Practice/`. Everything else
(`practice_6-1/`, `oracle_course/`, `_2_*`, `_3_*`) was dumped in the initial commit
and has not been touched since.

Inline `// [tag]` comments in the source point back to the tags below.

| Tag | Commit | Branch | Message |
|---|---|---|---|
| — | `6f8e7f6` | | initial import (practices 1→5, practice_6, practice_7) |
| `[7.1]` | `7bec88c` | | Practice 7.1 → Design Rateable interface |
| `[7.2]` | `93c2fbf` | `main` | Practice 7.2 → Process Products Review and Rating |
| `[8.1]` | `6c82d9f` | `practice_8.1` | Practice 8.1 → multiple reviews with arrays |
| `[9.1]` | `82a1a6a` | `practice_9.1` | Practice 9-1 → Products & Reviews into a HashMap |
| `[9.2]` | `c1b90a9` | | Practice 9-2 → Review sort and Product search |
| `[9.2b]` | `6026f29` | `practice_9.2` | drop the `p1 = pm.reviewProduct(...)` reassignments |
| `[10]` | `614f2a7` | `practice_10`, `practice_11` | "man this is just exhausting" — ResourceFormatter + Comparator sorting |
| `[11]` | `e49551c` | `practice_11` | Streams: pipelines replace the imperative loops, plus filtering and grouping |
| `[12]` | `9b71ded` | `practice_12` | Exceptions, logging, and text parsing |
| `[13]` | *uncommitted* | `practice_13` | java.io / NIO.2: file reports, CSV loading, serialized dumps |

---

## `[7.1]` 7bec88c — Rateable interface

The first real refactor: rating behaviour comes out of `Product`.

- **new** `Rateable.java` — generic `@FunctionalInterface`. One abstract method
  `T applyRating(Rating)`, plus a `DEFAULT_RATING` constant, a default `getRating()`,
  a default `applyRating(int stars)`, and the static `convertToRating(int)` switch.
- `Product` now `implements Rateable<Product>`.

`convertToRating(int)` looks pointless here, but it's the hinge every later commit
depends on: once ratings get averaged, you need a way back from an `int` to a `Rating`.

## `[7.2]` 93c2fbf — localized reporting

`ProductManager` learns i18n; `Shop` gets cleaned out.

- `ProductManager` gains `Locale`, `ResourceBundle`, `DateTimeFormatter`, `NumberFormat`
  and a `ProductManager(Locale)` constructor.
- `printProductReport()` stops calling `toString()` and builds output from
  `MessageFormat` + bundle keys (`product`, `review`, `no.reviews`, `food`, `drink`).
  Product type is resolved with a pattern-matching `switch` over the sealed hierarchy.
- **new** `resources.properties`.
- `Shop` loses ~30 lines of commented-out experiments.

State at this point: the manager holds exactly **one** `Product` and **one** `Review`.

## `[8.1]` 6c82d9f — multiple reviews, via array

- `private Review review` → `private Review[] reviews = new Review[5]`.
- `reviewProduct` grows the array with `Arrays.copyOf(reviews, reviews.length + 5)`
  when the last slot is taken, scans for the first `null` to insert into, sums all
  ordinals, and applies the **average** rating via `Rateable.convertToRating`.
- `printProductReport` loops the array and `break`s at the first `null`.
- `Shop` fires five reviews at one product.

Known wart introduced here: the `if (reviews == null)` no-reviews check can never fire —
the array is always allocated. Fixed in `[9.1]` as `reviews.isEmpty()`.

## `[9.1]` 82a1a6a — everything into a HashMap

The biggest structural change in the log.

- `Product product` + `Review[] reviews` → `Map<Product, List<Review>> products`.
  The manager stops having a "current product"; it holds the whole catalogue.
- `createProduct` overloads: local variable + `products.putIfAbsent(product, new ArrayList<>())`.
- `reviewProduct`: fetch the list, `products.remove(product)`, add the review, average,
  re-`put` under the newly rated `Product`. The remove/put dance is needed because
  `applyRating` returns a *new* object.
- `printProductReport(Product)` now takes the product as a parameter.
- `Product` import widened to `java.util.*`.
- **new** `_9_collections/Theory/{Product,Food,Drink,Main}.java` — empty stubs.

## `[9.2]` c1b90a9 — sorting and lookup by id

- `Review implements Comparable<Review>` (compares by rating); `reviewProduct` calls
  `Collections.sort(reviews)`.
- **new** `findProduct(int)` — linear scan of `products.keySet()`.
- **new** overloads `reviewProduct(int, Rating, String)` and `printProductReport(int)`.
- `Product.equals` drops the name comparison: `id == product.id` only. Required so the
  map lookup matches on identity-by-id, and so `equals` lines up with `hashCode(id)`.
- `Shop` switches every call from `Product` references to ids.
- `_9_collections/Theory/*` stubs filled in: `Product` gets a name, `Food`/`Drink` extend
  it, `Main` becomes a Collections API sandbox (List/Set/Deque construction forms,
  `LinkedList` index gaps, read-only `Set.of`).

## `[9.2b]` 6026f29 — cleanup

`Shop` only: `p1 = pm.reviewProduct(101, ...)` → `pm.reviewProduct(101, ...)`.
Once the manager owned the map, the returned `Product` was dead weight. Side effect:
the `p1`..`p6` locals are now write-only and just document which id is which.

## `[10]` 614f2a7 — ResourceFormatter and Comparator sorting

- **new** `private static class ResourceFormatter` — wraps locale + bundle + date/number
  formatters and exposes `formatProduct`, `formatReview`, `getText`. The four raw
  formatting fields leave `ProductManager`.
- **new** `static Map<String, ResourceFormatter> formatters` — pre-built for
  `en-UK`, `en-US`, `fr-FR`, `ru-RU`, `zh-CH`.
- **new** `ProductManager(String languageTag)`; the `Locale` constructor becomes a
  delegate. **new** `changeLocale(String)` makes locale switchable at runtime;
  **new** `getSupportedLocals()`.
- `printProductReport` collapses from inline `MessageFormat` calls to
  `formatter.formatProduct` / `formatReview`.
- **new** `printProducts(Comparator<Product>)` — sorting policy handed to the caller.
- `Shop` uses inline comparator lambdas, then named comparators chained with
  `thenComparing` (rating desc → price desc → name asc). Per-product reports commented out.
- **new** `resources_ru_RU.properties`.

Two things quietly broke here (both since fixed, uncommitted):

1. `printProductReport` called `formatter.getText("no.reviews")` and threw the result
   away — the append was lost in the refactor, so the no-reviews line stopped printing.
   Fixed: `txt.append(formatter.getText("no.reviews"))` + newline, matching `[9.1]`.
2. The formatter map keyed on `"en-UK"`, but `Locale.UK.toLanguageTag()` returns
   `"en-GB"`. `new ProductManager(Locale.UK)` missed and fell through to the
   `getOrDefault` fallback — which happened to be `en-UK`, so it worked by accident.
   `Shop` passes the string `"en-GB"`, which also missed. Fixed: key renamed to
   `"en-GB"` and the fallback updated to match.

## `[11]` e49551c — Streams

Every imperative loop left in `ProductManager` becomes a stream pipeline. The old versions
are kept in block comments right above each rewrite, which makes this the easiest commit
to read side by side.

- `findProduct`: `for` + `result` + `break` → `.filter(...).findFirst().orElse(null)`.
- `reviewProduct`: manual `sum` accumulation → `.mapToInt(...).average()`. Because
  `average()` returns an `OptionalDouble`, the empty-list case is now `orElse(0)` rather
  than a divide-by-`reviews.size()`.
- `printProductReport`: review loop → `.map(...).collect(Collectors.joining())`, and the
  empty check becomes a real `if/else` so the two branches are mutually exclusive.
- `printProducts`: takes a **`Predicate<Product>` filter** alongside the comparator; the
  copy-list-then-sort body becomes a single pipeline.
- **new** `getDiscounts()`: the first grouping collector here — `groupingBy` on the star
  string, `summingDouble` over discounts, wrapped in `collectingAndThen` so each total
  comes back already currency-formatted.
- `Shop`: calls `getDiscounts()`, re-enables `printProductReport(106)`, passes a
  `price < 2` predicate to `printProducts`, and comments out two of 106's reviews.

Fixed while annotating:

- `printProducts` built its `StringBuilder` but had lost the `System.out.println(txt)` in
  the rewrite, so it produced no output at all. Restored.
- Same method filtered *after* sorting; reordered to `.filter(...).sorted(...)` so
  discarded elements aren't ordered first.
- `findProduct` used `orElseGet(() -> null)`; `orElse(null)` is the direct form — a
  supplier buys nothing for a constant.

Not a bug, though it looks like one: `getDiscounts()` reports `£0.00` for drink buckets
most of the day. `Drink.getDiscount()` only applies the discount between 11:30 and 14:30
and returns `BigDecimal.ZERO` outside that window.

## `[12]` 9b71ded — Exceptions, logging, parsing

Three related changes: errors stop being silent, they get logged instead of printed, and
input stops being typed method arguments.

- **new** `ProductManagerException extends Exception` — checked, three constructors
  (no-arg / message / message+cause).
- `findProduct` no longer returns `null` on a miss; it `orElseThrow`s the new exception.
  Every caller had to react, which is the whole point:
  - `reviewProduct(int, ...)` — `if (product == null) return null` became a `catch` that logs
    at `INFO` and returns null. Same result, but the reason is recorded.
  - `printProductReport(int)` — wraps the call in `try/catch`; before this a bad id would
    have NPE'd inside `printProductReport(Product)`.
- **new** `static final Logger logger` (`java.util.logging`), replacing the swallow-and-return
  style used everywhere until now.
- **new** `config.properties` — `product.data.format` and `review.data.format`. Kept separate
  from `resources*.properties` on purpose: that file is *output* text, this one is *input*
  patterns. Loaded into two `MessageFormat` fields.
- **new** `parseReview(String)` — `MessageFormat.parse` in reverse, then the usual
  `reviewProduct`. Catches `ParseException` (line shape wrong) and `NumberFormatException`
  (line shape fine, contents not numeric) separately.
- **new** `parseProduct(String)` — `values[0]` is the type discriminator; `"F"` also parses
  `values[5]` as a `LocalDate`. Multi-catch (`ParseException | NumberFormatException |
  DateTimeParseException`) since all three get identical handling.
- `printProductReport(Product)` gained a `Collections.sort(reviews)`. Redundant when reviews
  arrive via `reviewProduct`, but `parseReview` is now an entry point too.
- `Shop`: `p1`..`p6` locals finally deleted; five `reviewProduct` calls and one `createProduct`
  replaced by parsed text lines; `printProductReport(101)` re-enabled before any review lands,
  so the no-reviews branch actually gets exercised.

Fixed while annotating:

- Both `catch` blocks in `parseReview` called `logger.log(level, msg, e.getMessage())`. That
  binds `log(Level, String, Object)` — the parameter-substitution overload — so the exception
  was thrown away and **no stack trace was ever recorded**. `parseProduct` passes `e` and gets
  one. Changed both to `e`.
- `parseReview` declared `throws NumberFormatException` while catching that same exception
  inside. Removed.
- `Shop` had an accidental IDE auto-import of `javax.sound.midi.Soundbank`. Removed.

Still open, needs a decision:

- `product.data.format` declares six placeholders, so a `"D"` line (five fields — no
  best-before date) can never parse. `parseProduct("D, 201, Water, 0.99, 4")` logs
  `java.text.ParseException: MessageFormat parse error!` and creates nothing. Only `"F"`
  lines work as written. Fix is either a second `drink.data.format` key with five
  placeholders, or padding drink lines with a trailing empty field.
  **Still open in `[13]`, and it matters more now** — `loadAllData` reads product CSVs from
  disk, so any `D` file on disk is skipped silently.
- `ProductManagerException` triggers a `javac -Xlint:serial` warning (no `serialVersionUID`).
  Harmless for a course project; add `private static final long serialVersionUID = 1L;` to
  silence it. `[13]` added three more of the same warning (`Product`, `Food`, `Drink`).

## `[13]` uncommitted — java.io and NIO.2

Data stops living only in memory. Three separate I/O mechanisms land at once, and they are
easy to confuse:

| | writes | reads | format |
|---|---|---|---|
| **reports** | `printProductReport` | nobody | text, human-facing output |
| **data** | nobody (yet) | `loadAllData` | CSV, human-editable input |
| **temp** | `dumpData` | `restoreData` | Java serialization, binary snapshot |

- **new** folder config in `config.properties`: `reports.folder`, `data.folder`, `temp.folder`,
  plus name templates `report.file`, `product.data.file`, `reviews.data.file`, `temp.file`.
- `review.data.format` drops its leading id field (`{0}, {1}` instead of `{0}, {1}, {2}`) —
  reviews now live in `reviews{id}.csv`, so the file name carries the id.
- `printProductReport(Product)` stops writing to stdout and writes
  `reports/product{id}report.txt` through a `PrintWriter` → `OutputStreamWriter` →
  `OutputStream` decorator stack in try-with-resources. It now `throws IOException`; the
  `printProductReport(int)` overload catches it at `SEVERE`. **This is why `Shop` went quiet** —
  only `printProducts` still prints.
- **new** `loadAllData` / `loadProduct` / `loadReviews` — rebuild the catalogue from CSV.
  Called from the `ProductManager(String)` constructor, so a manager boots populated.
- **new** `dumpData` / `restoreData` — serialize the whole `Map` to `temp/{Instant}.tmp` and
  read it back, deleting the file on close (`StandardOpenOption.DELETE_ON_CLOSE`). Both private,
  so `Shop` can't call them; the calls there are commented out.
- `Product` and `Review` now `implements Serializable` — required by `dumpData`, since the map
  keys *and* values have to be serializable.
- `parseProduct` and `parseReview` went private and now **return** what they built instead of
  applying it, so the loaders can assemble the map themselves.
- `Shop`: most calls commented out, one new product (164, Tajine) with four reviews.

Fixed while annotating:

- **`loadAllData` threw away everything it loaded.** It declared a local
  `Map<Product, List<Review>> products` that shadowed the field, so the assembled map was
  built and discarded. Products still showed up — but only as a side effect of
  `loadProduct` → `parseProduct` → `createProduct` putting them in the field with an *empty*
  list. Every review read off disk was silently dropped. Verified: a `reviews201.csv` with two
  reviews produced a report reading `Not Reviewed`; after the fix both reviews appear.
- **Reports were never truncated.** `Files.newOutputStream(file, CREATE)` implies `WRITE` but
  not `TRUNCATE_EXISTING`, so rewriting a report with shorter content left the tail of the old
  one behind. Verified: a rerun over a longer file left `HIRD STALE LINE XXXXX` at the bottom.
  Added `TRUNCATE_EXISTING`.
- **Four unclosed streams.** `Files.list` and `Files.lines` return streams that hold an open
  directory/file handle and must be closed; `loadAllData`, `loadProduct`, `loadReviews` and
  `restoreData` all leaked one. Wrapped in try-with-resources.
- `printProductReport` assumed `reportsFolder` existed. `dumpData` creates its folder, this
  didn't — a fresh clone would hit `NoSuchFileException` on the first report. Creates it now.
- `loadReviews` returned `null` on `IOException`, and `Collectors.toMap` throws
  `NullPointerException` on a null value — one unreadable review file would have killed the
  entire load. Starts as an empty list now.
- `new OutputStreamWriter(out, "UTF-8")` uses the String overload, which declares
  `UnsupportedEncodingException` for a charset that is guaranteed to exist. Swapped to
  `StandardCharsets.UTF_8`.
- `loadProduct` did `dataFolder.resolve(file)` on a path `Files.list` already returned as
  absolute — a no-op that read as meaningful. Dropped.
- `restoreData` cast to the raw type `(HashMap)`; changed to `(Map<Product, List<Review>>)`,
  which is what the `@SuppressWarnings("unchecked")` was already covering.

Still open, needs a decision:

- **The folder paths in `config.properties` are absolute and machine-specific**
  (`/home/an2s/Programming/java/...`). The project won't run anywhere else. Options: relative
  paths resolved against the working directory, or a `-D` system property.
- `data.folder` points at the *source* package directory, mixing generated CSV data in with
  `.java` and `.properties` files. Worth a folder of its own.
- `product.data.file` is defined in the config but never read — `loadAllData` hardcodes the
  `startsWith("product")` filter instead.
- `dumpData` / `restoreData` are private and called from nowhere. Dead until something calls
  them.
- Nothing ever *writes* the CSV files that `loadAllData` reads. The load path is only
  exercisable by hand-authoring files in `data.folder`.

---

## Dead code still in the tree

- `ProductManager.reviewProduct`: `int i = 0` and `boolean reviewed = false` are `[8.1]`
  leftovers from the array-slot scan. `[9.1]` replaced that loop with a for-each.
- `_9_collections/Theory/Food` and `Drink` each declare a `private String name` that
  shadows the inherited one and is never used.
- `Shop`: the `Collections` / `IntStream` / `Stream` / `Locale` imports. (`p1`..`p6` were
  deleted in `[12]`.)
