
## Project Overview

This project uses Java to monitor file integrity by generating SHA-256 hashes and comparing files against an original baseline.

The goal of this project is to identify file changes, detect newly added or missing files, and verify whether files remain unchanged through cryptographic hashing.

## Technologies Used

- Java
- SHA-256
- Java NIO
- GitHub
- IntelliJ IDEA

## Data Structure

The program stores file information using the following data:

- File Name - Identifies each file in the monitored directory.
- SHA-256 Hash - Stores the cryptographic hash generated for each file.
- Baseline - Stores the original file names and their corresponding hashes for future comparisons.

## Security Questions

This application addresses questions such as:

1. Which files have been modified since the original baseline was created?
2. Have any new files been added to the monitored directory?
3. Are any original files missing?
4. Which files remain unchanged?
5. Which changes occurred to the monitored files?

## Java Concepts Demonstrated

- Variables
- Methods
- Maps and TreeMaps
- For Loops
- While Loops
- Conditional Statements
- File Handling
- Exception Handling
- Java NIO
- Input Streams
- SHA-256 Hashing
- StringBuilder
- Base64 Encoding
- Data Comparison

## Project Files

- **FileIntegrityMonitor.java** - Creates file baselines, calculates SHA-256 hashes, scans directories, compares file information, and identifies changes to monitored files.

## How to Run

1. Open the project in IntelliJ IDEA.
2. Compile the `FileIntegrityMonitor.java` file.
3. Run the program using the `init` command to create an original file baseline.
4. Use the `scan` command to compare current files against the saved baseline.
5. View the results in the IntelliJ terminal.

## What This Project Demonstrates

This project demonstrates my ability to use Java to monitor file integrity, implement cryptographic hashing, process directory contents, compare file information, and identify potential file changes using fundamental cybersecurity concepts.
