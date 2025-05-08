#!/bin/bash

# Paths and settings
strategy="${1:-hybrid}"
results_file="level_results.txt"
src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"
level_path="complevels"
timeout_seconds=30

# Make sure the build directory exists
mkdir -p "$build_path"

# Compile the Java code
echo "Compiling Java code..."
if ! javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java; then
    echo "Compilation failed!"
    exit 1
fi

# Initialize results file with header
echo "Level,Strategy,Solved,Time(s),Actions" > "$results_file"

# Get a list of all level files
levels=$(find "$level_path" -name "*.lvl" | sort)

# Count total levels for progress reporting
total_levels=$(echo "$levels" | wc -l)
current=0

echo "Found $total_levels levels to process"
echo "Results will be saved to $results_file"
echo "-------------------------------------------------------------------------"

# Function to extract results from server output
extract_results() {
    local output=$1
    local level_name=$2
    
    # Check if level was solved
    if echo "$output" | grep -q "Level solved: Yes"; then
        # Extract time
        time=$(echo "$output" | grep "Time to solve:" | sed 's/.*Time to solve: \([0-9\.]*\) seconds.*/\1/')
        
        # Extract actions
        actions=$(echo "$output" | grep "Actions used:" | sed 's/.*Actions used: \([0-9]*\).*/\1/')
        
        # Write to results file
        echo "$level_name,$strategy,Yes,$time,$actions" >> "$results_file"
        echo "  ✓ SOLVED: $level_name in ${time}s with $actions actions"
    else
        # Level not solved
        echo "$level_name,$strategy,No,>$timeout_seconds,-" >> "$results_file"
        echo "  ✗ FAILED: $level_name (timeout or unsolvable)"
    fi
}

# Process each level
for level_file in $levels; do
    # Extract level name without path and extension
    level_name=$(basename "$level_file" .lvl)
    current=$((current + 1))
    
    echo "[$current/$total_levels] Processing level: $level_name"
    
    # Run the level with timeout
    output=$(timeout $timeout_seconds java -Xmx4g -jar server.jar \
        -l "$level_file" \
        -c "java -Xmx4g -cp ${build_path}:${fastutil_jar} Main -${strategy}" \
        -g 2>&1 || true)
    
    # Extract and record results
    extract_results "$output" "$level_name"
    
    # Add a small delay between runs to allow cleanup
    sleep 1
done

echo "-------------------------------------------------------------------------"
echo "Testing complete! Results saved to $results_file"

# Print a summary of results
solved=$(grep ",Yes," "$results_file" | wc -l)
echo "Summary: Solved $solved out of $total_levels levels"

# Create a sorted report of the solved levels by solution length
echo ""
echo "Top 10 shortest solutions:"
grep ",Yes," "$results_file" | sort -t, -k5,5n | head -10

echo ""
echo "Top 10 fastest solutions (by time):"
grep ",Yes," "$results_file" | sort -t, -k4,4n | head -10 