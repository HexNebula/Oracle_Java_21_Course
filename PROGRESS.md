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
| `[11]` | *uncommitted* | `practice_11` | Streams: pipelines replace the imperative loops, plus filtering and grouping |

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

## `[11]` uncommitted — Streams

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

---

## Dead code still in the tree

- `ProductManager.reviewProduct`: `int i = 0` and `boolean reviewed = false` are `[8.1]`
  leftovers from the array-slot scan. `[9.1]` replaced that loop with a for-each.
- `_9_collections/Theory/Food` and `Drink` each declare a `private String name` that
  shadows the inherited one and is never used.
- `Shop`: `p1`..`p6` locals, and the `Collections` / `IntStream` / `Stream` / `Locale`
  imports.
