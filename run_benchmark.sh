#!/bin/bash

# Configuration
results_dir="benchmark_results"
results_file="$results_dir/benchmark_results.csv"
log_file="$results_dir/benchmark_log.txt"
src_path="src/main/java"
build_path="build"
fastutil_jar="lib/fastutil-8.5.15.jar"
level_path="complevels"
timeout_seconds=30
strategies=("astar" "hybrid" "eecbs")  # List of strategies to try
date_time=$(date "+%Y-%m-%d_%H-%M-%S")

# Create results directory
mkdir -p "$results_dir"

# Initialize log file
exec > >(tee -a "$log_file") 2>&1
echo "=== Benchmark started at $(date) ==="
echo "Timeout per level: $timeout_seconds seconds"

# Make sure the build directory exists
mkdir -p "$build_path"

# Compile the Java code
echo "Compiling Java code..."
if ! javac -cp "$fastutil_jar" -d "$build_path" "$src_path"/*.java; then
    echo "Compilation failed!"
    exit 1
fi

# Initialize results file with header
echo "Level,Strategy,Solved,Time(s),Actions,MemoryUsed(MB)" > "$results_file"

# Get a list of all level files
levels=$(find "$level_path" -name "*.lvl" | sort)

# Count total levels and strategies for progress reporting
total_levels=$(echo "$levels" | wc -l)
total_strategies=${#strategies[@]}
total_tests=$((total_levels * total_strategies))
current=0

echo "Found $total_levels levels to process with $total_strategies strategies"
echo "Total number of tests to run: $total_tests"
echo "Results will be saved to $results_file"
echo "-------------------------------------------------------------------------"

# Function to extract results from server output
extract_results() {
    local output=$1
    local level_name=$2
    local strategy=$3
    
    # Check if level was solved
    if echo "$output" | grep -q "Level solved: Yes"; then
        # Extract time
        time=$(echo "$output" | grep "Time to solve:" | sed 's/.*Time to solve: \([0-9\.]*\) seconds.*/\1/')
        
        # Extract actions
        actions=$(echo "$output" | grep "Actions used:" | sed 's/.*Actions used: \([0-9]*\).*/\1/')
        
        # Extract memory usage if available
        memory=$(echo "$output" | grep -o "\[Used: [0-9.]* MB" | sed 's/\[Used: \([0-9.]*\) MB/\1/')
        if [ -z "$memory" ]; then
            memory="N/A"
        fi
        
        # Write to results file
        echo "$level_name,$strategy,Yes,$time,$actions,$memory" >> "$results_file"
        echo "  ✓ SOLVED: $level_name with $strategy in ${time}s using ${memory}MB with $actions actions"
    else
        # Level not solved
        echo "$level_name,$strategy,No,>$timeout_seconds,-,-" >> "$results_file"
        echo "  ✗ FAILED: $level_name with $strategy (timeout or unsolvable)"
    fi
}

start_time=$(date +%s)

# Process each level with each strategy
for level_file in $levels; do
    # Extract level name without path and extension
    level_name=$(basename "$level_file" .lvl)
    
    echo ""
    echo "=== Processing level: $level_name ==="
    
    for strategy in "${strategies[@]}"; do
        current=$((current + 1))
        percent_complete=$(( (current * 100) / total_tests ))
        
        # Calculate estimated time remaining
        elapsed=$(($(date +%s) - start_time))
        if [ $current -gt 0 ]; then
            time_per_test=$((elapsed / current))
            remaining=$((time_per_test * (total_tests - current)))
            remaining_min=$((remaining / 60))
            remaining_sec=$((remaining % 60))
        else
            remaining_min="?"
            remaining_sec="?"
        fi
        
        echo "[$current/$total_tests - ${percent_complete}% complete] Running $level_name with $strategy (est. remaining: ${remaining_min}m ${remaining_sec}s)"
        
        # Run the level with timeout
        output=$(timeout $timeout_seconds java -Xmx4g -jar server.jar \
            -l "$level_file" \
            -c "java -Xmx4g -cp ${build_path}:${fastutil_jar} Main -${strategy}" \
            -g 2>&1 || true)
        
        # Extract and record results
        extract_results "$output" "$level_name" "$strategy"
        
        # Save detailed output for debugging
        echo "$output" > "$results_dir/${level_name}_${strategy}.log"
        
        # Add a small delay between runs to allow cleanup
        sleep 1
    done
    
    # After all strategies, determine the best one for this level
    best_strategy=$(grep "^$level_name," "$results_file" | grep ",Yes," | sort -t, -k5,5n | head -1 | cut -d, -f2)
    if [ -n "$best_strategy" ]; then
        echo "  Best strategy for $level_name: $best_strategy"
    else
        echo "  No successful strategy found for $level_name"
    fi
done

end_time=$(date +%s)
total_time=$((end_time - start_time))
hours=$((total_time / 3600))
minutes=$(( (total_time % 3600) / 60 ))
seconds=$((total_time % 60))

echo "-------------------------------------------------------------------------"
echo "Benchmark complete! Total time: ${hours}h ${minutes}m ${seconds}s"
echo "Results saved to $results_file"

# Print a summary of results
for strategy in "${strategies[@]}"; do
    solved=$(grep ",$strategy,Yes," "$results_file" | wc -l)
    echo "Strategy $strategy: Solved $solved out of $total_levels levels"
done

# Create a sorted report of the levels by solution length
echo ""
echo "Top 10 shortest solutions (by actions):"
grep ",Yes," "$results_file" | sort -t, -k5,5n | head -10

echo ""
echo "Top 10 fastest solutions (by time):"
grep ",Yes," "$results_file" | sort -t, -k4,4n | head -10

echo ""
echo "Levels that could not be solved by any strategy:"
unsolved_count=0
for level_file in $levels; do
    level_name=$(basename "$level_file" .lvl)
    if ! grep -q "$level_name,.*,Yes," "$results_file"; then
        echo "  - $level_name"
        unsolved_count=$((unsolved_count + 1))
    fi
done

if [ $unsolved_count -eq 0 ]; then
    echo "  All levels were solved by at least one strategy!"
else
    echo "  Total unsolved levels: $unsolved_count"
fi

echo ""
echo "=== Benchmark finished at $(date) ===" 