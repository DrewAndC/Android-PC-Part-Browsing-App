# PiecebyPC Project Structure Guide

This app is a native Android Java app for browsing PC parts. The assignment brief requires a product-browsing app with category selection, searchable lists, detail pages with multiple images, Firestore-backed data, model inheritance, and dynamic RecyclerViews.

## Core Idea

The clean structure is:

```text
Activity/View -> Adapter -> Model
Activity/View -> Manager -> Firestore
Activity/View -> Intent -> Next Activity
```

Activities control screens. Adapters bind model data into RecyclerViews. Models describe the data. Managers hide business rules and Firestore queries so Activities do not become huge.

## Current Package Layout

```text
app/src/main/java/com/group4/piecebypc/
  models/
    Product.java
    CPU.java
    GPU.java
    Motherboard.java
    PSU.java
    Category.java
    IProductDisplay.java
    ICompatibilityCheckable.java

  managers/
    FireStoreManager.java
    CompatibilityChecker.java
    WishlistManager.java

  ui/
    activities/
      MainActivity.java
      ListActivity.java
      DetailsActivity.java
      SearchActivity.java
      CompareActivity.java
      CompatibilityActivity.java
      WishlistActivity.java

    adapters/
      CategoryAdapter.java
      TopPicksAdapter.java
      ItemAdapter.java
      ImageSliderAdapter.java
      RelatedItemsAdapter.java
      WishlistAdapter.java
```

## How The Screens Should Interact

### MainActivity

Purpose: home screen.

Responsibilities:

- Fetch categories from `FireStoreManager.getCategories`. This derives categories from the existing `products` collection.
- Show categories using `CategoryAdapter`.
- Fetch top picks using `FireStoreManager.getTopPicks`.
- Show top picks using `TopPicksAdapter`.
- Search bar sends the query to `SearchActivity`.
- Category tap sends the selected category to `ListActivity`.
- Product tap sends the selected product ID to `DetailsActivity`.

Intent data to use:

```java
intent.putExtra("EXTRA_CATEGORY", category.getName());
intent.putExtra("EXTRA_PRODUCT_ID", product.getId());
intent.putExtra("EXTRA_QUERY", query);
```

### ListActivity

Purpose: display products in one selected category.

Responsibilities:

- Read `EXTRA_CATEGORY`.
- Call `FireStoreManager.getProductsByCategory(category, callback)`.
- Display results using the reusable `ItemAdapter`.
- On product click, increment view count and open `DetailsActivity`.

Use one `ListActivity` for CPU, GPU, PSU, and Motherboard unless the layout truly needs to be different.

### SearchActivity

Purpose: display search results.

Responsibilities:

- Read `EXTRA_QUERY`.
- Validate empty queries.
- Call `FireStoreManager.searchProducts(query, callback)`.
- Show a visible empty state when there are no matches.
- Reuse `ItemAdapter`.
- On product click, open `DetailsActivity`.

### DetailsActivity

Purpose: show one complete product.

Responsibilities:

- Read `EXTRA_PRODUCT_ID`.
- Call `FireStoreManager.getProductById(productId, callback)`.
- Show product title, price, brand, description, and specs.
- Use `ImageSliderAdapter` for at least three images.
- Show related products from the same category using `RelatedItemsAdapter`.
- Add/remove wishlist using `WishlistManager`.

### CompareActivity

Purpose: compare two products side by side.

Responsibilities:

- Let the user select two products from the same category.
- Lock comparison category after first selection.
- Display matching spec rows.
- Use cautious color highlighting only where "better" is objectively clear, such as lower TDP, higher wattage, more cores, more VRAM, or lower price.

### CompatibilityActivity

Purpose: validate whether selected PC parts work together.

Responsibilities:

- Let the user choose one CPU, GPU, Motherboard, and PSU.
- Pass selected model objects into `CompatibilityChecker`.
- Show clear reasons, not only pass/fail.

Current compatibility rules:

- CPU socket must match motherboard socket.
- PSU wattage must cover CPU TDP plus GPU power draw with 30 percent headroom.

### WishlistActivity

Purpose: show saved products.

Responsibilities:

- Ask `WishlistManager` for saved product IDs.
- Fetch product details through `FireStoreManager`.
- Display products with `WishlistAdapter`.
- Allow removal.

For the final app, store wishlist data in Firestore or `SharedPreferences`; an in-memory wishlist disappears when the app process restarts.

## Model Layer

`Product` is the base class. It owns fields shared by all hardware:

- `id`
- `name`
- `price`
- `brand`
- `description`
- `category`
- `searchName`
- `imageUrls`
- `viewCount`
- `specs`

Specific parts extend it:

- `CPU`
- `GPU`
- `Motherboard`
- `PSU`

This is the right direction for the brief because Top Picks, Search, List, Related Products, and Wishlist can all render `Product` objects without caring which exact hardware type they are.

## Firestore Shape

Your current Firestore schema is already usable:

```text
products/cpu_intel_i9_14900kf
  name: "Intel Core i9-14900KF"
  price: 899.0
  brand: "Intel"
  category: "cpu"
  searchName: "Intel Core i9-14900KF"
  description: "..."
  imageUrls: ["https://...", "...", "..."]
  viewCount: 0
  specs: {
    socket: "LGA1700",
    tdp: 125,
    cores: 24,
    threads: 32
  }
```

Use one `products` collection with a `category` field. The code normalizes lowercase database values like `cpu`, `gpu`, `motherboard`, and `psu` into display names like `CPU`, `GPU`, `Motherboard`, and `PSU`.

You do not need a separate `categories` collection. `FireStoreManager.getCategories()` can discover the category list from the products already stored online.

## Required Layout Files

The main layout files already exist:

- `activity_main.xml`
- `activity_list.xml`
- `activity_details.xml`
- `activity_search.xml`
- `activity_compare.xml`
- `activity_compatibility.xml`
- `activity_wishlist.xml`
- `item_product_row.xml`

Likely extra row/card layouts to add:

- `item_category_tile.xml`
- `item_top_pick.xml`
- `item_related_product.xml`
- `item_wishlist_row.xml`
- `item_image_slide.xml`
- `item_spec_row.xml`

Each RecyclerView should have its own row layout, but Activities should still reuse adapters where the row design is the same.

## Critique Of The Planning Document

Strong parts:

- The chosen topic, PC parts, fits the assignment well.
- Four categories exceed the minimum of three.
- The plan correctly uses `Product` as a base class with `CPU`, `GPU`, `PSU`, and `Motherboard` subclasses.
- Reusing one `ItemAdapter` for list and search is exactly what the brief asks for.
- Top Picks based on `viewCount` is a good dynamic rule and avoids the hardcoded RecyclerView penalty.
- Three-plus image URLs per item directly addresses the DetailsActivity requirement.
- Compatibility and comparison are good stretch features if the required screens are completed first.

Issues to tighten:

- The planning document mentions both subcollections and one `products` collection. Your actual database uses one `products` collection, which is the better choice for this project.
- The "Category Page" section adds subcategories such as Intel/AMD/NVIDIA. That is useful, but not required. Build the main category list first, then add filters only if time allows.
- Comparison is assigned under MainActivity work, but it should live mostly in `CompareActivity`, with shared data coming from `FireStoreManager`.
- Wishlist is described as user data but the current starter manager is in memory. Persist it before demo.
- The compatibility formula in the text should be written clearly as `(cpuTdp + gpuPowerDraw) * 1.3 <= psuWattage`.
- The plan says "all possible exceptions"; that is too broad. Name the real ones: empty query, no results, Firestore failure, no network, missing product ID, and malformed product specs.
- The current `MainActivity` contains Firestore test methods. These are useful temporarily, but should be replaced with actual RecyclerView setup before final submission.

## Best Build Order From Here

1. Finish models and Firestore conversion.
2. Build `CategoryAdapter` and wire category RecyclerView in `MainActivity`.
3. Build `TopPicksAdapter` and wire top picks in `MainActivity`.
4. Wire category click from `MainActivity` to `ListActivity`.
5. Wire `ListActivity` using `ItemAdapter`.
6. Wire `SearchActivity` using `ItemAdapter` and empty states.
7. Wire `DetailsActivity` with image slider, specs table, and related products.
8. Add wishlist persistence.
9. Add compatibility screen.
10. Add compare screen.
11. Polish Material spacing, navigation, loading states, and error states.
12. Test on at least two screen sizes and one rotation scenario.

This order protects your marks: first satisfy the brief, then add the impressive features.
