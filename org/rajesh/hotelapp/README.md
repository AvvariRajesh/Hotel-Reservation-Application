Rajesh Hotel App - Rewritten, robust, different architecture
============================================================

This project is intentionally restructured and rewritten to be distinct from other public examples.
It uses `java.time` (LocalDate), concurrency-safe collections, file export, admin panel and better validation.

How to compile & run (from project root):
-----------------------------------------
cd src
javac org/rajesh/hotelapp/Main.java org/rajesh/hotelapp/ui/CLI.java org/rajesh/hotelapp/model/*.java org/rajesh/hotelapp/service/*.java
java org.rajesh.hotelapp.Main

Notes:
- Java 11 or newer recommended.
- Date format: dd/MM/yyyy
- Admin password (demo): admin123
- Exported CSV path: reservations_export.csv
