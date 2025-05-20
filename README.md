# Searchclient README

This is a project assignment by Group 6 in Artificial Intelligence and Multi-Agent Systems at DTU.
Group members:
- Zahed
- Van
- Halley


## Requirements
- Java Development Kit (JDK) 11 or newer.
- Fastutil library
- Main run and tested on MacOS

All the following commands assume the working directory is `ProgrammingProject/src/main/java`.

## Adding fastutil library

```bash
# Make create a directory
$ mkdir -p lib
# Download the library
$ curl -L -o lib/fastutil-8.5.15.jar https://repo1.maven.org/maven2/it/unimi/dsi/fastutil/8.5.15/fastutil-8.5.15.jar
```


## Running the SearchClient with the Server
```bash
# Compile shell script
$ chmod -x run.sh
$ run.sh <level-name>
# Example:
$ run.sh thegate
```

## Running the tests

To run all the defined tests:
```bash
# Compile it once, no need for recompiling
$ chmod +x tests.sh

# Run the script
$ ./tests.sh <level-name> 
```

Debugging/logging mode can turned on by setting Main.DEBUG to true.
