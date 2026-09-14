package _4_implement_inheritance_and_use_records.Practice.data;

import _4_implement_inheritance_and_use_records.Practice.data.Product;
import _3_classes_and_objects.Practice.data.Rating;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author an2s
 * <p>
 * Commit legend (see PROGRESS.md):
 * [7.1]  7bec88c  Rateable interface
 * [7.2]  93c2fbf  localized review/rating reporting
 * [8.1]  6c82d9f  multiple reviews via array
 * [9.1]  82a1a6a  Map<Product, List<Review>> replaces the array
 * [9.2]  c1b90a9  review sorting + findProduct/id-based overloads
 * [9.2b] 6026f29  callers stop reassigning the returned Product
 * [10]   614f2a7  ResourceFormatter + Comparator-driven printProducts
 * [11]   e49551c  imperative loops rewritten as Stream pipelines; filtering + grouping
 * [12]   9b71ded  checked ProductManagerException, java.util.logging, MessageFormat parsing
 * [13]   uncommitted  java.io / NIO.2 — reports written to files, CSV loading, serialized dumps
 **/
public class ProductManager {

    // [7.2] state was a single Product + single Review held by the manager itself.
    // [8.1] the single Review became `Review[] reviews = new Review[5]`, grown by Arrays.copyOf.
    // [9.1] both dropped: one manager now holds ALL products, each mapped to its own review list,
    //       so nothing is "the current product" anymore.
    // private Product product;
    // private Review[] reviews = new Review[5];
    private Map<Product, List<Review>> products = new HashMap<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Lock writeLock = lock.writeLock();
    private final Lock readLock = lock.readLock();
    // [10] the four raw formatting fields below moved into the ResourceFormatter inner class,
    //      and the manager now just points at one of the pre-built formatters.
    // [12] new: config.properties holds the *input* text patterns, kept separate from
    //      resources*.properties (which is output/display text). MessageFormat runs in reverse
    //      here — parse() instead of format().
    private final ResourceBundle config = ResourceBundle.getBundle("_4_implement_inheritance_and_use_records.Practice.data.config");
    private final MessageFormat reviewFormat = new MessageFormat(config.getString("review.data.format"));
    private final MessageFormat productFormat = new MessageFormat(config.getString("product.data.format"));
    // private ResourceFormatter formatter;
    // [12] new: java.util.logging replaces the swallowed-error / return-null style used until now.
    private static final Logger logger = Logger.getLogger(ProductManager.class.getName());
    private static final ProductManager pm = new ProductManager();

    private final static Map<String, ResourceFormatter> formatters =
            // keys must match Locale#toLanguageTag output — Locale.UK is "en-GB", not "en-UK"
            Map.of("en-GB", new ResourceFormatter(Locale.UK), "en-US", new ResourceFormatter(Locale.US), "fr-FR", new ResourceFormatter(Locale.FRANCE), "ru-RU", new ResourceFormatter(Locale.of("ru", "RU")), "zh-CH", new ResourceFormatter(Locale.CHINA));

    // [13] new: three folders, all configured rather than hardcoded in Java. Note the values in
    //      config.properties are absolute paths under /home/an2s — see PROGRESS.md, they make the
    //      project non-portable.
    private final Path reportsFolder = Path.of(config.getString("reports.folder"));
    private final Path dataFolder = Path.of(config.getString("data.folder"));
    private final Path tempFolder = Path.of(config.getString("temp.folder"));

    // [10] new: bundles locale + bundle + date/number formatters into one reusable unit.
    //      Before this, ProductManager owned these fields directly and rebuilt them per instance,
    //      and every format call was inlined into printProductReport.
    private static class ResourceFormatter {
        private Locale locale;
        private ResourceBundle resourceBundle;
        private DateTimeFormatter dateTimeFormatter;
        private NumberFormat numberFormat;

        private ResourceFormatter(Locale locale) {
            this.locale = locale;
            this.resourceBundle = ResourceBundle.getBundle("_4_implement_inheritance_and_use_records.Practice.data.resources", locale);
            this.dateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).localizedBy(locale);
            this.numberFormat = NumberFormat.getCurrencyInstance(locale);
        }


        private String formatProduct(Product product) {
            String type = switch (product) {
                case Food food -> resourceBundle.getString("food");
                case Drink drink -> resourceBundle.getString("drink");
            };

            return MessageFormat.format(resourceBundle.getString("product"), product.getName(), numberFormat.format(product.getPrice()), product.getRating().getStars(), dateTimeFormatter.format(product.getBestBefore()), type);
        }

        private String formatReview(Review review) {
            return MessageFormat.format(resourceBundle.getString("review"), review.rating().getStars(), review.comments());
        }

        private String getText(String key) {
            return resourceBundle.getString(key);
        }
    }


    // [10] new primary constructor: pick a formatter by language tag instead of building one.
    private ProductManager() {
        // changeLocale(languageTag);
        loadAllData(); // [13] the manager now boots with whatever is on disk instead of empty
    }

    // [7.2] originally THE constructor — it built resourceBundle/dateTimeFormatter/numberFormat inline.
    // [10]  demoted to a thin delegate so old Locale-based callers still compile.

    /*
    public ProductManager(Locale locale) {
        this(locale.toLanguageTag());
    }
     */

    // [9.1] both overloads: `product` went from a field assignment to a local + putIfAbsent,
    //       registering the product in the map with an empty review list.
    public Product createProduct(int id, String name, BigDecimal price, Rating rating, LocalDate bestBefore) {
        Product product = null;
        try {
            writeLock.lock();
            product = new Food(id, name, price, rating, bestBefore);
            products.putIfAbsent(product, new ArrayList<>());
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error adding product " + e.getMessage(), e);
            return null;
        } finally {
            writeLock.unlock();
        }
        return product;
    }

    public Product createProduct(int id, String name, BigDecimal price, Rating rating) {
        Product product = null;
        try {
            writeLock.lock();
            product = new Drink(id, name, price, rating);
            products.putIfAbsent(product, new ArrayList<>());
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error adding product " + e.getMessage(), e);
            return null;
        } finally {
            writeLock.unlock();
        }
        return product;
    }

    // [9.2] new: linear search over the keySet so callers can work with plain ids
    //       instead of holding onto Product references.
    // [11]  the manual loop + `result`/`break` became filter().findFirst(). Same linear scan,
    //       but short-circuiting is now the stream's job. Old version kept below for contrast.
    // [12]  stops returning null on a miss and throws a checked ProductManagerException instead,
    //       which pushes the "what do we do about it" decision onto every caller. That's the
    //       whole point of the lab — the try/catch blocks below are the fallout.
    public Product findProduct(int productId) throws ProductManagerException {
        /*
        Product result = null;
        for (Product product : products.keySet()) {
            if (product.getId() == productId) {
                result = product;
                break;
            }
        }
        return result;
         */
        try {
            readLock.lock();
            return products.keySet().stream()
                    .filter(p -> p.getId() == productId)
                    .findFirst()
                    // [11] was orElse(null); [12] orElseThrow — the supplier only runs on a miss.
                    .orElseThrow(() -> new ProductManagerException("Product with id: " + productId + " not found"));
        } finally {
            readLock.unlock();
        }
        // Note that there is no catch block, since findProduct method is declared to propagate exception to the invoker.

    }

    // [7.2] first version: `review = new Review(...)` + `product.applyRating(rating)` — one review, rating
    //       taken straight from the new review.
    // [8.1] grew the array when full, scanned for the first null slot to insert, and averaged all
    //       ratings via Rateable.convertToRating(round(sum/i)).
    // [9.1] rewritten for the map: pull the product's review list, remove the key (its hashCode is
    //       rating-independent but the re-rated Product is a NEW object), average, re-put under the new key.
    private Product reviewProduct(Product product, Rating rating, String comments) {

        List<Review> reviews = products.get(product);

        products.remove(product);
        Review review = new Review(rating, comments);
        reviews.add(review);
        Collections.sort(reviews); // [9.2] added — relies on Review implementing Comparable

        // [8.1] leftovers: `i` and `reviewed` drove the array-slot scan loop.
        // [9.1] the loop became a for-each over the list, so both are now dead.
        // [11] manual sum-then-divide replaced by mapToInt().average(), which returns an
        //      OptionalDouble — so the empty-list case is handled by orElse(0) instead of
        //      dividing by reviews.size() and blowing up. Old version kept below for contrast.
        /*
        int sum = 0;
        boolean reviewed = false;

        for (Review r : reviews) {
            sum += r.rating().ordinal();
        }

        product = product.applyRating(Rateable.convertToRating(Math.round((float) sum / reviews.size())));
         */
        product = product.applyRating(Rateable.convertToRating(
                        (int) Math.round(
                                reviews.stream()
                                        .mapToInt(r -> r.rating().ordinal())
                                        .average()
                                        .orElse(0)
                        )
                )
        );

        products.put(product, reviews);
        return product;
    }

    // [9.2] new: id-based overload, so Shop no longer needs to pass Product references around.
    // [12]  was `if (product == null) return null`. Same outcome for the caller, but the reason
    //       now gets logged instead of vanishing. Level.INFO, not WARNING: a missing id is a
    //       caller mistake, not a broken manager.
    public Product reviewProduct(int id, Rating rating, String comments) {
        Product product = null;
        try {
            writeLock.lock();
            product = findProduct(id);
        } catch (ProductManagerException e) {
            logger.log(Level.INFO, e.getMessage());
            return null;
        } finally {
            writeLock.unlock();
        }
        return reviewProduct(product, rating, comments);
    }
    /*
    Note: This practice makes an assumption that private methods of the ProductManager
    would not be used by concurrent invokers. This is not a realistic design, as this cannot
    really be guaranteed. If you want, you can add read and write locks to private methods
    as well, but it would be quite a repetitive task.
     */

    // [init] started as `txt.append(product)` + "Not reviewed" — plain toString, no locale.
    // [7.2]  switched to MessageFormat + ResourceBundle keys (product/review/no.reviews/food/drink).
    // [8.1]  single-review branch became a loop over the array, breaking at the first null.
    // [9.1]  takes the Product as a parameter (no more manager-held "current product"), loops the List.
    // [10]   all the inline MessageFormat calls collapsed into formatter.formatProduct/formatReview.
    //        That refactor also dropped the append on the no.reviews branch — restored below.
    // [11]   the review loop became a stream mapped to formatted lines and joined; the
    //        empty check turned into a proper if/else so the two paths are mutually exclusive.
    // [13]   stops printing to stdout entirely — the report is written to
    //        reports/product{id}report.txt instead. Hence the new `throws IOException`, and hence
    //        Shop going quiet for every product it reports on.
    private void printProductReport(Product product, String languageTag, String client) throws IOException {
        Path productFile = reportsFolder.resolve(MessageFormat.format(config.getString("report.file"), product.getId(), client));
        /*
        Note: This additional parameter allows product reports to use different names for
        different concurrent callers and thus prevents these callers from writing the same file at
        the same time. (we talk about the extra client:String argument)
         */
        List<Review> reviews = products.get(product);
        // [12] re-sort here as well as in reviewProduct — needed now that parseReview is the
        //      entry point, since nothing guarantees the caller went through reviewProduct.
        Collections.sort(reviews);
        // [13] fixed: reportsFolder was assumed to exist. dumpData creates its folder, this didn't —
        //      a fresh clone would get NoSuchFileException on the first report.
        if (Files.notExists(reportsFolder)) {
            Files.createDirectories(reportsFolder);
        }
        // [13] PrintWriter -> OutputStreamWriter -> OutputStream: the classic decorator stack.
        //      try-with-resources closes all three, and closing is what flushes the buffer.
        //      fixed: CREATE alone implies WRITE but NOT truncation, so rewriting a report with
        //      shorter content left the old tail behind. TRUNCATE_EXISTING added.
        //      fixed: the "UTF-8" string overload throws UnsupportedEncodingException for a
        //      charset that is guaranteed present; StandardCharsets.UTF_8 can't fail.
        try (PrintWriter out = new PrintWriter(
                new OutputStreamWriter(
                        Files.newOutputStream(productFile,
                                StandardOpenOption.CREATE,
                                StandardOpenOption.TRUNCATE_EXISTING),
                        StandardCharsets.UTF_8
                ))) {
            ResourceFormatter formatter = changeLocale(languageTag);
            out.append(formatter.formatProduct(product) + System.lineSeparator());
            if (reviews.isEmpty()) {
                out.append(formatter.getText("no.reviews") + System.lineSeparator());
            } else {
                out.append(
                        reviews.stream()
                                .map(r -> formatter.formatReview(r) + System.lineSeparator())
                                .collect(Collectors.joining())
                );
            }
        }
    }

    // [9.2] new: id-based overload matching reviewProduct(int, ...).
    public void printProductReport(int id, String languageTag, String client) {
        try {
            readLock.lock();
            printProductReport(findProduct(id), languageTag, client);
        } catch (ProductManagerException e) {
            logger.log(Level.INFO, e.getMessage());
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error printing product report " + e.getMessage(), e);
        } finally {
            readLock.unlock();
        }
    }

    // [10] new: dumps every product sorted by a caller-supplied Comparator — the first place
    //      the code hands sorting policy to the caller instead of hardcoding it.
    // [11] gained a Predicate<Product> filter param, and the copy-list-then-sort loop became a
    //      stream pipeline collected with Collectors.joining.
    public void printProducts(Predicate<Product> filter, Comparator<Product> sorter, String languageTag) {
        /*
        List<Product> productList = new ArrayList<>(products.keySet());
        productList.sort(sorter);
        StringBuilder txt = new StringBuilder();
        for (Product p : productList) {
            txt.append(formatter.formatProduct(p));
            txt.append('\n');
        }
       */
        try{
            readLock.lock();
            ResourceFormatter formatter = changeLocale(languageTag);
            StringBuilder txt = new StringBuilder();
            txt.append(
                    products.keySet().stream()
                            // filter before sorted: no point ordering elements that get discarded
                            .filter(filter)
                            .sorted(sorter)
                            .map(p -> formatter.formatProduct(p) + '\n')
                            .collect(Collectors.joining())
            );
        /* Another way with using forEach
        products.keySet().stream()
                .sorted(sorter)
                .forEach(p ->
                        txt.append(formatter.formatProduct(p) + '\n'));
         */
            System.out.println(txt);
        } finally {
            readLock.unlock();
        }

    }

    // [10] new: locale is now switchable at runtime. Before this it was fixed at construction.
    public ResourceFormatter changeLocale(String languageTag) {
        return formatters.getOrDefault(languageTag, formatters.get("en-GB"));
    }

    public static ProductManager getInstance() {
        return pm;
    }

    // [10] new
    public static Set<String> getSupportedLocals() {
        return formatters.keySet();
    }

    // [11] new: the first real grouping collector in the codebase. Buckets products by their
    //      star string, sums each bucket's discount, then collectingAndThen runs the total
    //      through the locale's currency formatter — so the Map values come back display-ready.
    //      Note Drink.getDiscount() is happy-hour gated (11:30–14:30) and returns ZERO outside
    //      that window, so drink buckets legitimately read as 0.00 most of the day.
    public Map<String, String> getDiscounts(String languageTag) {
        try {
            readLock.lock();
            ResourceFormatter formatter = changeLocale(languageTag);
            return products.keySet()
                    .stream()
                    .collect(Collectors.groupingBy(
                                    product -> product.getRating().getStars(),
                                    Collectors.collectingAndThen(
                                            Collectors.summingDouble(
                                                    product -> product.getDiscount().doubleValue()
                                            ),
                                            discount -> formatter.numberFormat.format(discount)
                                    )
                            )
                    );
        } finally {
            readLock.unlock();
        }

    }

    // [13] new: reads the whole map back from the newest .tmp file via Java serialization, then
    //      deletes it (DELETE_ON_CLOSE). Note this is a different mechanism from loadAllData —
    //      dump/restore is a binary snapshot of the live object graph, loadAllData rebuilds it
    //      from human-readable CSV. That's why Product and Review had to implement Serializable.
    //      fixed: Files.list returns a Stream holding an open directory handle; it was never
    //      closed. Wrapped in try-with-resources.
    @SuppressWarnings("unchecked")
    private void restoreData() {
        try (Stream<Path> tempFiles = Files.list(tempFolder)) {
            Path tempFile = tempFiles
                    .filter(path -> path.getFileName().toString().endsWith("tmp"))
                    .findFirst().orElseThrow();
            try (ObjectInputStream in = new ObjectInputStream(
                    Files.newInputStream(tempFile, StandardOpenOption.DELETE_ON_CLOSE)
            )) {
                products = (Map<Product, List<Review>>) in.readObject();
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error restoring data " + e.getMessage(), e);
        }
    }

    // [13] new: serializes the whole map to temp/{Instant}.tmp and then clears it, so the manager
    //      can shed memory and pick it up later. Creates its folder first; printProductReport
    //      didn't, which is what the fix above is about.
    private void dumpData() {
        try {
            if (Files.notExists(tempFolder)) {
                Files.createDirectory(tempFolder);
            }
            Path tempFile = tempFolder.resolve(
                    MessageFormat.format(config.getString("temp.file"), Instant.now())
            );
            try (ObjectOutputStream out = new ObjectOutputStream(
                    Files.newOutputStream(tempFile, StandardOpenOption.CREATE)
            )) {
                out.writeObject(products);
                products = new HashMap<>();
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error dumping data " + e.getMessage(), e);
        }
    }

    // [13] new: rebuilds the catalogue from CSV on the data folder — every product{id}.csv becomes
    //      a Product, and each one's reviews{id}.csv becomes its review list. Called from the
    //      constructor, so a manager comes up already populated.
    //      fixed: the result was assigned to a LOCAL `Map products` that shadowed the field, so
    //      the loaded map was built and thrown away. Products still appeared, but only as a side
    //      effect of loadProduct -> parseProduct -> createProduct putting them in the field with
    //      an EMPTY list — every review read off disk was silently discarded. Assigns the field now.
    //      fixed: Files.list stream left open.
    private void loadAllData() {
        try (Stream<Path> files = Files.list(dataFolder)) {
            products = files
                    .filter(file -> file.getFileName().toString().startsWith("product"))
                    .map(file -> loadProduct(file))
                    .filter(product -> product != null)
                    .collect(Collectors.toMap(product -> product,
                            product -> loadReviews(product)));
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading data " + e.getMessage(), e);
        }
    }

    // [13] new: one product per file, first line only. Reuses [12]'s parseProduct — which is why
    //      that method changed from void to returning the Product it built.
    //      fixed: Files.lines stream left open (this one holds a file handle, not a dir handle).
    //      fixed: dataFolder.resolve(file) — `file` already comes back absolute from Files.list,
    //      so resolve was a no-op that only looked meaningful.
    private Product loadProduct(Path file) {
        Product product = null;
        try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
            product = parseProduct(lines.findFirst().orElseThrow());
        } catch (IOException e) {
            logger.log(Level.WARNING, "Error loading product " + e.getMessage(), e);
        }
        return product;
    }

    // [13] new: one review per line. Missing file is normal (a product with no reviews yet), so
    //      that path returns an empty list rather than logging.
    //      fixed: Files.lines stream left open.
    //      fixed: on IOException this returned null, and Collectors.toMap in loadAllData throws
    //      NullPointerException on a null value — one unreadable review file killed the whole load.
    //      Starts as an empty list instead.
    private List<Review> loadReviews(Product product) {
        List<Review> reviews = new ArrayList<>();
        Path file = dataFolder.resolve(
                MessageFormat.format(
                        config.getString("reviews.data.file"), product.getId()
                )
        );
        if (Files.exists(file)) {
            try (Stream<String> lines = Files.lines(file, StandardCharsets.UTF_8)) {
                reviews = lines
                        .map(text -> parseReview(text))
                        .filter(review -> review != null)
                        .collect(Collectors.toList());
            } catch (IOException e) {
                logger.log(Level.WARNING, "Error loading reviews " + e.getMessage(), e);
            }
        }
        return reviews;
    }

    // [12] new: builds a review from one line of text instead of typed arguments.
    //      Two failure modes, caught separately: ParseException (line doesn't match the
    //      "{0}, {1}, {2}" pattern) and NumberFormatException (it matched, but the id or
    //      star count isn't an int). Neither escapes — a bad line is skipped, not fatal.
    //      Fixed: both catches passed `e.getMessage()`, which binds the
    //      log(Level, String, Object) overload — the Throwable was dropped, so no stack
    //      trace was ever recorded. Passing `e` picks log(Level, String, Throwable).
    //      Fixed: the method declared `throws NumberFormatException` while catching it.
    // [13] no longer applies the review itself — it just builds and returns one, so loadReviews
    //      can collect them. Went private, and review.data.format lost its id field ({0}, {1}
    //      instead of {0}, {1}, {2}) because reviews now live in a per-product file whose NAME
    //      carries the id.
    private Review parseReview(String text) {
        Review review = null;
        try {
            Object[] values = reviewFormat.parse(text);
            review = new Review(Rateable.convertToRating(Integer.parseInt((String) values[0])), (String) values[1]);
        } catch (ParseException e) {
            logger.log(Level.WARNING, "Error parsing review " + text, e);
        } catch (NumberFormatException e) {
            logger.log(Level.WARNING, "Error parsing numeric value from " + text, e);
        }
        return review;
    }

    // [12] new: same idea for products. values[0] is the type discriminator — "D" builds a
    //      Drink, "F" also parses values[5] as the best-before date. Multi-catch here because
    //      all three failures get identical handling.
    //      NOTE: config's product.data.format has six placeholders, so a "D" line with five
    //      fields never parses. See PROGRESS.md — only "F" lines work as written.
    // [13] returns the created Product instead of void, so loadProduct has something to key the
    //      review list on. Went private too — Shop no longer feeds it text directly.
    private Product parseProduct(String text) {
        Product product = null;
        try {
            Object[] values = productFormat.parse(text);
            int id = Integer.parseInt((String) values[1]);
            String name = (String) values[2];
            BigDecimal value = BigDecimal.valueOf(Double.parseDouble((String) values[3]));
            Rating rating = Rateable.convertToRating(Integer.parseInt((String) values[4]));
            switch ((String) values[0]) {
                case "D":
                    product = createProduct(id, name, value, rating);
                    break;
                case "F":
                    LocalDate date = LocalDate.parse((String) values[5]);
                    product = createProduct(id, name, value, rating, date);
                    break;
            }
        } catch (ParseException | NumberFormatException | DateTimeParseException e) {
            logger.log(Level.WARNING, "Error parsing product " + text, e);
        }
        return product;
    }


}
