#!/bin/bash

# Set the specific level to run
level="AGACode"
strategy="${1:-hybrid}"
results_file="${level}_results.txt"
src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"
level_path="complevels"
timeout_seconds=30
level_file="${level_path}/${level}.lvl"

# Make sure the build directory exists
mkdir -p "$build_path"

# Check if the level file exists
if [ ! -f "$level_file" ]; then
    echo "Error: Level file $level_file does not exist."
    exit 1
fi

# Compile the Java code
echo "Compiling Java code..."
if ! javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java; then
    echo "Compilation failed!"
    exit 1
fi

# Initialize results file with header
echo "Level,Strategy,Solved,Time(s),Actions" > "$results_file"

echo "Running level: $level with strategy: $strategy"
echo "Results will be saved to $results_file"
echo "-------------------------------------------------------------------------"

# Run the level with timeout
echo "Starting $level with a $timeout_seconds second timeout..."
output=$(timeout $timeout_seconds java -Xmx4g -jar server.jar \
    -l "$level_file" \
    -c "java -Xmx4g -cp ${build_path}:${fastutil_jar} Main -${strategy}" \
    -g 2>&1 || true)

# Check if level was solved
if echo "$output" | grep -q "Level solved: Yes"; then
    # Extract time
    time=$(echo "$output" | grep "Time to solve:" | sed 's/.*Time to solve: \([0-9\.]*\) seconds.*/\1/')
    
    # Extract actions
    actions=$(echo "$output" | grep "Actions used:" | sed 's/.*Actions used: \([0-9]*\).*/\1/')
    
    # Write to results file
    echo "$level,$strategy,Yes,$time,$actions" >> "$results_file"
    echo "✓ SOLVED: $level in ${time}s with $actions actions"
else
    # Level not solved
    echo "$level,$strategy,No,>$timeout_seconds,-" >> "$results_file"
    echo "✗ FAILED: $level (timeout or unsolvable)"
    
    # Print some debug info from the output
    echo "Debug output excerpts:"
    echo "$output" | grep -E "error|Exception|exceeded|timeout" | head -10
fi

echo "-------------------------------------------------------------------------"
echo "Testing complete! Results saved to $results_file" 