#!/bin/bash

# Script to run all levels in complevels directory with astar strategy

# Check if complevels directory exists
if [ ! -d "complevels" ]; then
    echo "Error: complevels directory not found"
    exit 1
fi

# Get all .lvl files from complevels directory
level_files=$(find complevels -name "*.lvl" -type f)

# Loop through each level file and run with astar strategy
for level_file in $level_files; do
    # Extract filename without extension and directory
    filename=$(basename "$level_file" .lvl)
    
    echo "Running level: $filename with astar strategy"
    ./run.sh "$filename" astar
    
    # Optional: add a pause between runs
    echo "Press Enter to continue to the next level..."
    read
done

echo "All levels completed!" 