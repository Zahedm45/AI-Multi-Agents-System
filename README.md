# Searchclient README

```
/*******************************************************\
|                     Searchclient                      |
|                        README                         |
\*******************************************************/
```

This readme describes how to use the included Java `searchclient` with the server that is contained in `server.jar`.

## Requirements

- Java Development Kit (JDK) 11 or newer.
- Tested with OpenJDK.
- **Important:** If you have the `CLASSPATH` environment variable set, the following commands may fail. You should only set `CLASSPATH` if you know what you're doing.

All the following commands assume the working directory is `ProgrammingProject/src/main/java`.

## Server Help

You can read about the server options using the `-h` argument:

```bash
$ java -jar ../../../server.jar -h
```

## Compiling the SearchClient

To compile the client:

```bash
$ javac *.java
```

## Running the SearchClient with the Server

Start the server using the compiled client:

```bash
$ java -jar ../../../server.jar -l ../../../levels/SAD1.lvl -c "java searchclient.SearchClient" -g -s 150 -t 180
```

## Search Strategies

The `SearchClient` uses the **BFS** strategy by default. You can specify alternative strategies using these flags:

- `-dfs`
- `-astar`
- `-wastar`
- `-greedy`

Example using DFS:

```bash
$ java -jar ../../../server.jar -l ../../../levels/SAD1.lvl -c "java searchclient.SearchClient -dfs" -g -s 150 -t 180
```

## Memory Settings

**Recommended:** Let the JVM allocate at least **4GB** of memory for the search client.

You can configure memory usage with JVM options:

- `-Xmx`: Maximum heap size.
- `-Xms`: Initial heap size.

Example setting max heap to 4GB:

```bash
$ java -jar ../../../server.jar -l ../../../levels/SAD1.lvl -c "java -Xmx4g searchclient.SearchClient" -g -s 150 -t 180
```

> ⚠️ Note that this option is set for the *client*.
> Avoid setting heap size too high, as it can cause your OS to start memory swapping, which is very slow.

## Running the tests
Just add`test`keyword in the command:
```bash
$ java -jar ../../../server.jar -l ../../../levels/SAD1.lvl -c "java Main -bfs -test" -g
```
If it is run in debugging mode:
```bash
$ java -jar ../../../server.jar -l ../../../levels/SAD1.lvl -c "java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005,quiet=y,suspend=y Main -test" -g
```
To run all the defined tests:
```bash
# Compile it once, no need for recompiling
$ chmod +x tests.sh

# Run the script
$ ./tests.sh 
```