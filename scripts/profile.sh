#!/bin/bash
# HMCL 构建性能分析脚本

set -e

PROFILE_DIR="build/reports/profile"
mkdir -p "$PROFILE_DIR"

echo "=========================================="
echo "  HMCL Build Profiler"
echo "=========================================="

# 运行带性能分析的构建
echo "[1/3] 运行性能分析构建..."
./gradlew clean build --no-daemon --parallel --profile --stacktrace 2>&1 | tee build/profile.log

# 提取性能数据
echo ""
echo "[2/3] 提取性能数据..."
if [ -f "build/reports/profile/profile.html" ]; then
    # 提取关键指标
    TOTAL_TIME=$(grep -oP 'Total time: \K[\d\.]+' build/reports/profile/profile.html 2>/dev/null || echo "N/A")
    CONFIG_TIME=$(grep -oP 'Configuration time: \K[\d\.]+' build/reports/profile/profile.html 2>/dev/null || echo "N/A")
    EXECUTION_TIME=$(grep -oP 'Execution time: \K[\d\.]+' build/reports/profile/profile.html 2>/dev/null || echo "N/A")
    
    echo "=========================================="
    echo "  Build Performance Summary"
    echo "=========================================="
    echo "Total time:      ${TOTAL_TIME}s"
    echo "Configuration:   ${CONFIG_TIME}s"
    echo "Execution:       ${EXECUTION_TIME}s"
    echo "=========================================="
    
    # 复制报告
    cp build/reports/profile/profile.html "$PROFILE_DIR/latest.html" 2>/dev/null || true
fi

# 生成优化建议
echo ""
echo "[3/3] 生成优化建议..."
generate_suggestions() {
    echo "# Build Optimization Suggestions"
    echo ""
    echo "## Configuration Analysis"
    
    if grep -q "BUILD FAILED" build/profile.log 2>/dev/null; then
        echo "⚠️ Build contains failures - check logs"
    else
        echo "✅ Build completed successfully"
    fi
    
    echo ""
    echo "## Memory Usage"
    echo "Current JVM args: -Xmx4g"
    echo "Consider adjusting based on available RAM"
    
    echo ""
    echo "## Parallelism"
    echo "Current workers: 4"
    echo "For 8+ core systems, consider increasing to 6-8"
}

generate_suggestions > "$PROFILE_DIR/suggestions.md"

echo ""
echo "✅ Profile report: $PROFILE_DIR/latest.html"
echo "✅ Suggestions: $PROFILE_DIR/suggestions.md"
