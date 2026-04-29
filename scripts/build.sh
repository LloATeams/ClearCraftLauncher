#!/bin/bash
# HMCL 优化构建脚本
# 使用并行构建和缓存

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}  HMCL Optimized Build Script${NC}"
echo -e "${GREEN}========================================${NC}"

# 设置 Gradle 选项
export GRADLE_OPTS="-Xmx4g -XX:+UseParallelGC -XX:+HeapDumpOnOutOfMemoryError"

# 清理旧的构建
clean() {
    echo -e "${YELLOW}Cleaning old builds...${NC}"
    ./gradlew clean --no-daemon
}

# 增量构建
build() {
    echo -e "${YELLOW}Building with parallel execution...${NC}"
    ./gradlew build --parallel --build-cache --no-daemon
}

# 检查
check() {
    echo -e "${YELLOW}Running checks...${NC}"
    ./gradlew check --parallel --build-cache --no-daemon
}

# 完整构建
full() {
    clean
    build
    check
}

# 仅编译
compile() {
    echo -e "${YELLOW}Compiling...${NC}"
    ./gradlew classes testClasses --parallel --no-daemon
}

# 运行测试
test() {
    echo -e "${YELLOW}Running tests...${NC}"
    ./gradlew test --parallel --no-daemon
}

# 打包
package() {
    echo -e "${YELLOW}Creating packages...${NC}"
    ./gradlew jar --parallel --no-daemon
}

# 显示帮助
show_help() {
    echo "Usage: ./scripts/build.sh [command]"
    echo ""
    echo "Commands:"
    echo "  clean    - Clean old builds"
    echo "  build    - Build with optimizations"
    echo "  check    - Run all checks"
    echo "  compile  - Compile only"
    echo "  test     - Run tests only"
    echo "  package  - Create JAR packages"
    echo "  full     - Full clean build check"
    echo "  help     - Show this help"
}

# 主逻辑
case "${1:-build}" in
    clean)
        clean
        ;;
    build)
        build
        ;;
    check)
        check
        ;;
    compile)
        compile
        ;;
    test)
        test
        ;;
    package)
        package
        ;;
    full)
        full
        ;;
    help|--help|-h)
        show_help
        ;;
    *)
        echo -e "${RED}Unknown command: $1${NC}"
        show_help
        exit 1
        ;;
esac

echo -e "${GREEN}Done!${NC}"
