# PieceByPC

A native Android app for browsing, searching, and comparing PC parts. Built with Java and Firebase Firestore as a group coursework project (Group 4).

---

## Overview

PieceByPC lets users explore PC hardware across four categories — CPU, GPU, Motherboard, and PSU — and check whether their chosen parts are compatible with each other. Products are fetched from a live Firestore database, and the app surfaces top picks based on real view counts so the home screen stays dynamic.

---

## Features

- **Home screen** — Category tiles and a horizontally scrollable Top Picks carousel driven by product view counts
- **Product list** — Browse all products in a selected category using a shared RecyclerView adapter
- **Search** — Query products by name across all categories with an empty-state fallback
- **Product details** — Image slider (3+ photos), full specs table, price, and related products from the same category
- **Compatibility checker** — Select one CPU, GPU, Motherboard, and PSU; the app validates socket match and PSU wattage headroom and explains any failures
- **Compare** — Side-by-side spec comparison of two products from the same category
- **Wishlist** — Save and remove products; persisted for the session via a singleton manager
