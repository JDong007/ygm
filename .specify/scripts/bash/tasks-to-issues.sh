#!/bin/bash

# 约个喵平台 - 任务转 GitHub Issues
# 用法: bash tasks-to-issues.sh <branch-name> [org/repo]

set -e

# 颜色定义
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 检查参数
if [ "$1" == "--help" ] || [ "$1" == "-h" ]; then
    echo "用法: $0 <branch-name> <owner/repo> [options]"
    echo ""
    echo "参数:"
    echo "  branch-name    功能分支名称（默认为 feature/<feature-name>)"
    echo "  owner/repo    GitHub 仓库（默认为读取当前仓库）"
    echo ""
    echo "选项:"
    echo "  --dry-run     只显示将要创建的 issues，不实际创建"
    echo "  --assign      指派给的 GitHub 用户名"
    exit 0
fi

# 默认分支前缀
BRANCH_PREFIX="feature/"
OWNER_REPO=""
DRY_RUN=false

# 解析参数
while [[ "$#" -gt 0 ]]; do
    case "$1" in
        --branch-prefix)
            BRANCH_PREFIX="$2"
            shift
            ;;
        --owner-repo)
            OWNER_REPO="$2"
            shift
            ;;
        --dry-run)
            DRY_RUN=true
            shift
            ;;
        *)
            echo "未知参数: $1"
            exit 1
            ;;
    esac
    shift
done

# 获取任务文件路径
TASKS_FILE="$SPEC_DIR/tasks.md"
if [ ! -f "$TASKS_FILE" ]; then
    echo -e "${RED}错误: tasks.md 文件不存在: $TASKS_FILE${NC}"
    exit 1
fi

# 获取 feature 目录
FEATURE_DIR=$(dirname "$TASKS_FILE")

# 检查是否在 git 仓库中
if [ ! -d ".git" ]; then
    echo -e "${RED}错误: 不在 git 仓库中${NC}"
    exit 1
fi

# 获取任务内容
TASKS=$(grep -E '^\- \[ \] TASK-' "$TASKS_FILE" | sed 's/^- \[ \] TASK-//' | sed 's/\] (Priority.*//' | sed 's/  \] (Priority.*//' | sed 's/^\[ //' | sed 's/\]$//')

# 统计任务数量
TASK_COUNT=$(echo "$TASKS" | grep -c '^\- \[' | wc -l)

echo -e "${BLUE}发现 $TASK_COUNT 个任务${NC}"
echo ""

# 获取当前 git 信息
GIT_ORIGIN=$(git config --get remote.origin.url 2>/dev/null || echo "")
GIT_BRANCH=$(git rev-parse --abbrev-ref HEAD 2>/dev/null || echo "")

# 解析仓库信息
if [ -z "$GIT_ORIGIN" ]; then
    echo -e "${YELLOW}警告: 未找到 git remote${NC}"
    echo -e "${YELLOW}使用默认值: https://github.com/your-org/ygm-cat-care-platform${NC}"
    GIT_ORIGIN="https://github.com/your-org/ygm-cat-care-platform"
fi

# 解析仓库名称（从 URL 或当前目录）
REPO_NAME=""
if [[ "$GIT_ORIGIN" =~ github\.com[/:](.+) ]]; then
    REPO_NAME="${BASH_REMATCH[1]}"
elif [[ "$GIT_ORIGIN" =~ gitlab\.com[/:](.+) ]]; then
    REPO_NAME="${BASH_REMATCH[1]}"
else
    REPO_NAME="ygm-cat-care-platform"
fi

if [ -n "$OWNER_REPO" ]; then
    OWNER_REPO="${REPO_NAME%/*}"
fi

# 构建分支名
if [ "$BRANCH_PREFIX" == "default" ]; then
    BRANCH_NAME="feature/$(basename $FEATURE_DIR)"
else
    BRANCH_NAME="${BRANCH_PREFIX}$(basename $FEATURE_DIR)"
fi

FULL_BRANCH="${BRANCH_NAME}-${GIT_BRANCH}"

echo -e "${BLUE}仓库: $REPO_NAME${NC}"
echo -e "${BLUE}分支: $FULL_BRANCH${NC}"
echo ""

# 检查分支是否已存在
if git rev-parse --verify "$FULL_BRANCH" >/dev/null 2>&1; then
    echo -e "${YELLOW}警告: 分支已存在${NC}"
    echo "提示: 使用 -f 选项强制创建 issues"
fi

# 显示将要创建的 issues
echo -e "${GREEN}将要创建以下 GitHub Issues:${NC}"
echo ""

# 处理每个任务
ISSUE_COUNT=0
for TASK in $TASKS; do
    # 提取任务编号
    TASK_NUM=$(echo "$TASK" | grep -oP -E '[0-9]+' || echo "000")

    # 提取任务标题和描述
    TASK_LINE=$(grep -A 10 "TASK-${TASK_NUM}:" "$TASKS_FILE")
    TITLE=$(echo "$TASK_LINE" | grep -E 'TASK-[0-9]+: ' | sed 's/TASK-[0-9]+: //' | sed 's/(Priority.*//' | sed 's/ \] (Priority.*//' | sed 's/\\[ //' | sed 's/\\] //' | sed 's/^\s*//' | xargs)

    # 提取子任务
    SUBTASKS=$(grep -E "^\s*- \[ \] TASK-${TASK_NUM}-" "$TASKS_FILE" | sed 's/^\s*- \[ \] //' | sed 's/\] (Priority.*//' | sed 's/^\[ //' | sed 's/\\[ //' | sed 's/\\] //')

    # 构建 Issue 主体
    ISSUE_BODY="## 任务描述"
    ISSUE_BODY="${ISSUE_BODY}\\n\\n\\n**优先级**: [TASK_LINE](Priority.*]\\n\\n\\n"

    ISSUE_BODY="${ISSUE_BODY}\\n### 子任务\\n\\n"

    if [ -n "$SUBTASKS" ]; then
        ISSUE_BODY="${ISSUE_BODY}暂无子任务\\n"
    else
        I=0
        for SUBTASK in $SUBTASKS; do
            SUBTASK_NUM=$(echo "$SUBTASK" | grep -oP -E '[0-9]+' || echo "000")
            SUBTASK_TITLE=$(echo "$SUBTASK" | grep -E 'TASK-[0-9]{2}-' | sed 's/TASK-[0-9]{2}- //' | sed 's/\] (Priority.*//' | sed 's/\\[ //' | sed 's/\\] //')

            ISSUE_BODY="${ISSUE_BODY}- [ ] ${SUBTASK_TITLE}\\n"
            I=$((I+1))
        done
    fi

    # 添加任务状态说明
    ISSUE_BODY="${ISSUE_BODY}\\n\\n**任务状态**: 待开始\\n\\n**所属故事**: $([TASK_NUM]-1)/2/3\\n\\n\\n"

    # 显示 Issue 信息
    echo -e "${YELLOW}[${TASK_NUM}] ${TITLE}${NC}"

    # 计算 Issue 标题
    if [ "$TASK_NUM" -le 9 ]; then
        ISSUE_TITLE="[P$(printf "%02d" $TASK_NUM)] ${TITLE}"
    else
        ISSUE_TITLE="${TITLE}"
    fi

    if [ "$DRY_RUN" = false ]; then
        # 创建 Issue
        ISSUE_NUMBER=$(gh issue create --repo "$OWNER_REPO/$REPO_NAME" --title "$ISSUE_TITLE" --body "$ISSUE_BODY" --label "task" --assignee "$OWNER_REPO" 2>/dev/null)

        if [ $? -eq 0 ]; then
            echo -e "  ${GREEN}✓ Issue #${ISSUE_NUMBER} 已创建${NC}"
            ISSUE_COUNT=$((ISSUE_COUNT+1))
        else
            echo -e "${RED}创建失败${NC}"
        fi
    else
        echo -e "  [DRY RUN] ${ISSUE_TITLE}${NC}"
    fi
done

echo ""
echo -e "${BLUE}共创建 $ISSUE_COUNT 个 Issues${NC}"
echo -e "${BLUE}分支: $FULL_BRANCH${NC}"
