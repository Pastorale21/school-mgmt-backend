#!/usr/bin/env bash
# tea-3 批量录成绩接口端到端验证脚本
#
# 前置:
#   1) Spring Boot 已经在 localhost:8080 启动
#   2) SSH 隧道已建立(127.0.0.1:3306 → 远端 MySQL)
#   3) Python3 + pymysql(脚本会自检,缺则提示安装命令)
#
# 设计:
#   - DB 操作走 python3 + pymysql,而不是 mysql 客户端
#     原因:本机 mysql 客户端是 9.3,远端 server 用 mysql_native_password 插件,
#     新客户端的 dlopen 找不到旧插件 .so,直接报 ERROR 2059。pymysql 没这个坑。
#   - 凭据从 application-local.yml 读 password,绝不硬编码
#   - 用 trap 注册退出钩子,任何路径退出(成功/失败/Ctrl-C)都执行清理
#
# 用法:
#   bash tea-3-验证/run_tests.sh
set -u
set -o pipefail

# ===== 路径与基础变量 =====
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
LOCAL_YML="$PROJECT_DIR/src/main/resources/application-local.yml"
BASE_URL="${BASE_URL:-http://localhost:8080}"

# ANSI 颜色(失败时仍能 grep)
G="\033[32m"; R="\033[31m"; Y="\033[33m"; C="\033[36m"; N="\033[0m"

PASS_CNT=0
FAIL_CNT=0

# ===== 工具函数 =====

note()  { printf "${C}[*] %s${N}\n" "$*"; }
ok()    { printf "${G}[✓ PASS]${N} %s\n" "$*"; PASS_CNT=$((PASS_CNT+1)); }
bad()   { printf "${R}[✗ FAIL]${N} %s\n" "$*"; FAIL_CNT=$((FAIL_CNT+1)); }
warn()  { printf "${Y}[!] %s${N}\n" "$*"; }
section(){ printf "\n${C}========== %s ==========${N}\n" "$*"; }

require_cmd() {
    command -v "$1" >/dev/null 2>&1 || { bad "缺少命令: $1"; exit 1; }
}

# 从 application-local.yml 抠 datasource.password —— 简单 awk,不引入依赖
read_db_password() {
    if [[ ! -f "$LOCAL_YML" ]]; then
        echo "missing-yml"; return 1
    fi
    # 在 datasource: 块里找第一行 password: xxx
    awk '
        /^[[:space:]]*datasource:/ { in_ds=1; next }
        in_ds && /^[[:space:]]*password:/ {
            sub(/^[[:space:]]*password:[[:space:]]*/, "")
            gsub(/^"|"$|^'\''|'\''$/, "")
            print
            exit
        }
        in_ds && /^[^[:space:]]/ { in_ds=0 }
    ' "$LOCAL_YML"
}

# Python helper:把 SQL 当参数传进去,通过 stdin 喂参数 JSON
# 用法:py_sql "<SQL>" [param1 param2 ...]
py_sql() {
    local sql="$1"; shift
    DB_PASS="$DB_PASS" SQL="$sql" python3 - "$@" <<'PYEOF'
import os, sys, json
import pymysql
sql = os.environ['SQL']
args = sys.argv[1:]
conn = pymysql.connect(host='127.0.0.1', port=3306,
                       user='school_app', password=os.environ['DB_PASS'],
                       database='school_mgmt', autocommit=True,
                       charset='utf8mb4')
cur = conn.cursor()
cur.execute(sql, args if args else None)
if cur.description:
    cols = [c[0] for c in cur.description]
    rows = cur.fetchall()
    print(json.dumps({"cols": cols, "rows": [list(r) for r in rows]}, default=str))
else:
    print(json.dumps({"affected": cur.rowcount}))
conn.close()
PYEOF
}

# 登录拿 token。打印到 stdout
login() {
    local user="$1"
    local pwd="$2"
    local resp
    resp=$(curl -s -X POST "$BASE_URL/api/auth/login" \
        -H "Content-Type: application/json" \
        -d "{\"username\":\"$user\",\"password\":\"$pwd\"}")
    local code
    code=$(echo "$resp" | python3 -c 'import sys,json; print(json.load(sys.stdin).get("code"))')
    if [[ "$code" != "0" ]]; then
        bad "登录失败 user=$user resp=$resp"
        return 1
    fi
    echo "$resp" | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["token"])'
}

# 比对 jq-like 字段。$1=resp $2=jsonpath_python_expr $3=expected $4=description
expect_field() {
    local resp="$1"
    local expr="$2"
    local expected="$3"
    local desc="$4"
    local got
    got=$(echo "$resp" | python3 -c "import sys, json; d=json.load(sys.stdin); print($expr)" 2>&1) || {
        bad "$desc :: 解析失败 resp=$resp"
        return
    }
    if [[ "$got" == "$expected" ]]; then
        ok "$desc :: $expr == $expected"
    else
        bad "$desc :: 期望 $expr=$expected, 实际=$got, resp=$resp"
    fi
}

# ===== 自检 =====
require_cmd curl
require_cmd python3
require_cmd awk
python3 -c "import pymysql" 2>/dev/null || {
    bad "缺少 pymysql。安装:pip3 install --user pymysql"
    exit 1
}

DB_PASS="$(read_db_password || true)"
if [[ -z "${DB_PASS:-}" || "$DB_PASS" == "missing-yml" ]]; then
    bad "无法从 $LOCAL_YML 读到 datasource.password"
    exit 1
fi

# 应用是否在线
if ! curl -sf -m 3 "$BASE_URL/api/ping" >/dev/null; then
    bad "$BASE_URL/api/ping 不可达,请先启动 Spring Boot"
    exit 1
fi

# 强制 devtools 热重载:IntelliJ 跑的应用如果没自动 build,target/classes 不会更新;
# 即使更新了,devtools 也只在 .class 时间戳变化时才 restart。这里两步都做:
#   1) mvn compile 把最新源码编出来
#   2) touch 主类的 .class 触发 devtools restart
# 然后等待新上下文真正起来(用 /api/auth/login 探活,而不仅是 /api/ping —— 防止
# 部分接口已起、其他还在初始化时就开始测试)。
note "确保最新代码加载到运行中的 Spring Boot..."
( cd "$PROJECT_DIR" && mvn -q compile ) || { bad "mvn compile 失败"; exit 1; }
MAIN_CLASS="$PROJECT_DIR/target/classes/com/school/mgmt/SchoolMgmtApplication.class"
[[ -f "$MAIN_CLASS" ]] && touch "$MAIN_CLASS"

note "等待应用就绪(最多 90s)..."
# devtools 触发的重启不是即时的:旧上下文先收到 SIGINT 关 Tomcat,新上下文重新装 bean。
# 简单 ping/login 探活会在"旧死、新未起"的窗口里假阳性。改成连续 N 次都成功才判就绪。
ok_streak=0
target_streak=3
ready=0
for i in $(seq 1 90); do
    sleep 1
    probe=$(curl -s -m 2 -X POST "$BASE_URL/api/auth/login" \
        -H "Content-Type: application/json" \
        -d '{"username":"T0001","password":"Test@123"}' 2>/dev/null || true)
    code=$(echo "$probe" | python3 -c 'import sys,json
try:
    d=json.load(sys.stdin); print(d.get("code"))
except Exception:
    print("err")' 2>/dev/null)
    if [[ "$code" == "0" ]]; then
        ok_streak=$((ok_streak+1))
        if [[ "$ok_streak" -ge "$target_streak" ]]; then ready=1; break; fi
    else
        ok_streak=0
    fi
done
if [[ "$ready" -ne 1 ]]; then
    bad "应用未就绪,$target_streak 次连续登录探活失败"
    exit 1
fi

note "环境检查通过。BASE_URL=$BASE_URL"

# ===== 备份关键状态(供 cleanup 还原) =====
section "备份与清理(setup)"

# 学期 phase
ORIG_PHASE_JSON=$(py_sql "SELECT phase FROM semester WHERE semester_id=%s" 1)
ORIG_PHASE=$(echo "$ORIG_PHASE_JSON" | python3 -c 'import sys,json; print(json.load(sys.stdin)["rows"][0][0])')
note "原 semester(1).phase = $ORIG_PHASE"

# enrollment 1 status —— 当前 03_test_data 装载完是 selected,但 stu-4 可能改成了 dropped
ORIG_ENROLL1_STATUS_JSON=$(py_sql "SELECT status FROM enrollment WHERE enrollment_id=%s" 1)
ORIG_ENROLL1_STATUS=$(echo "$ORIG_ENROLL1_STATUS_JSON" \
    | python3 -c 'import sys,json; r=json.load(sys.stdin)["rows"]; print(r[0][0] if r else "MISSING")')
note "原 enrollment(1).status = $ORIG_ENROLL1_STATUS"

if [[ "$ORIG_ENROLL1_STATUS" == "MISSING" ]]; then
    bad "enrollment_id=1 不存在,无法继续(请检查 03_test_data 是否已导入)"
    exit 1
fi

# grade 行(可能没有)
ORIG_GRADE1_JSON=$(py_sql "SELECT enrollment_id, regular_score, exam_score, total_score, gpa, status, audited_by FROM grade WHERE enrollment_id=%s" 1)
ORIG_GRADE1_ROWS=$(echo "$ORIG_GRADE1_JSON" | python3 -c 'import sys,json; print(len(json.load(sys.stdin)["rows"]))')
note "原 grade(enrollment_id=1) 行数 = $ORIG_GRADE1_ROWS"

# trap:无论怎么退出都恢复
cleanup_done=0
cleanup() {
    if [[ "$cleanup_done" -eq 1 ]]; then return; fi
    cleanup_done=1
    section "清理(restore via trap)"

    # 还原 phase
    py_sql "UPDATE semester SET phase=%s WHERE semester_id=%s" "$ORIG_PHASE" 1 >/dev/null \
        && note "phase 还原为 $ORIG_PHASE" \
        || warn "phase 还原失败"

    # 还原 enrollment 1 status
    py_sql "UPDATE enrollment SET status=%s WHERE enrollment_id=%s" "$ORIG_ENROLL1_STATUS" 1 >/dev/null \
        && note "enrollment(1).status 还原为 $ORIG_ENROLL1_STATUS" \
        || warn "enrollment status 还原失败"

    # 删掉测试期间写入的 grade(enrollment_id=1)
    py_sql "DELETE FROM grade WHERE enrollment_id=%s" 1 >/dev/null \
        && note "已删除测试写入的 grade(enrollment_id=1)" \
        || warn "delete grade 失败"

    # 如有原始 grade 行,恢复它
    if [[ "$ORIG_GRADE1_ROWS" -gt 0 ]]; then
        ORIG_GRADE_PASS="$DB_PASS" python3 <<PYEOF
import os, json, pymysql
data = json.loads('''$ORIG_GRADE1_JSON''')
row = data["rows"][0]
conn = pymysql.connect(host='127.0.0.1', port=3306,
                       user='school_app', password=os.environ['ORIG_GRADE_PASS'],
                       database='school_mgmt', autocommit=True, charset='utf8mb4')
cur = conn.cursor()
cur.execute("""INSERT INTO grade
    (enrollment_id, regular_score, exam_score, total_score, gpa, status, audited_by)
    VALUES (%s,%s,%s,%s,%s,%s,%s)""", row)
conn.close()
PYEOF
        note "已恢复原 grade 行"
    fi

    if [[ "$FAIL_CNT" -eq 0 ]]; then
        printf "${G}✅ 清理完成,数据库回到测试前状态${N}\n"
    else
        printf "${G}✅ 清理完成,数据库回到测试前状态${N} ${R}(测试有 $FAIL_CNT 项失败)${N}\n"
    fi
}
trap cleanup EXIT INT TERM

# 准备状态:enrollment(1) → selected,删除 grade(1),phase → grading
py_sql "UPDATE enrollment SET status='selected' WHERE enrollment_id=1" >/dev/null
note "enrollment(1).status -> selected"
py_sql "DELETE FROM grade WHERE enrollment_id=1" >/dev/null
note "删除 grade(enrollment_id=1) 旧记录"
py_sql "UPDATE semester SET phase='grading' WHERE semester_id=1" >/dev/null
note "semester(1).phase -> grading"

# ===== 登录拿 token =====
section "登录"

T0001_TOKEN=$(login "T0001" "Test@123") || exit 1
note "T0001 token 取得"
T0002_TOKEN=$(login "T0002" "Test@123") || exit 1
note "T0002 token 取得"
S_TOKEN=$(login "20240101" "Test@123") || exit 1
note "20240101 student token 取得"

put_grades() {
    local token="$1"
    local offering="$2"
    local body="$3"
    curl -s -X PUT "$BASE_URL/api/teacher/offerings/$offering/grades" \
        -H "Authorization: Bearer $token" \
        -H "Content-Type: application/json" \
        -d "$body"
}

# ===== 用例 1:正常录入 =====
section "用例 1:T0001 给 enrollment_id=1 录入 85/92(走 INSERT)"
RESP1=$(put_grades "$T0001_TOKEN" 1 \
    '{"grades":[{"enrollment_id":1,"regular_score":85,"exam_score":92}]}')
echo "$RESP1"
expect_field "$RESP1" 'd["code"]'                 '0' "case1.code"
expect_field "$RESP1" 'd["data"]["success_count"]' '1' "case1.success_count"
expect_field "$RESP1" 'd["data"]["fail_count"]'    '0' "case1.fail_count"

# DB 验证
note "查 DB grade(enrollment_id=1):"
DB1=$(py_sql "SELECT regular_score, exam_score, total_score, gpa, status FROM grade WHERE enrollment_id=1")
echo "$DB1"
# CS101 的 regular_weight=0.30, exam_weight=0.70 → 85*.30 + 92*.70 = 25.5 + 64.4 = 89.90
DB1_TOTAL=$(echo "$DB1" | python3 -c 'import sys,json; print(json.load(sys.stdin)["rows"][0][2])')
DB1_STATUS=$(echo "$DB1" | python3 -c 'import sys,json; print(json.load(sys.stdin)["rows"][0][4])')
[[ "$DB1_TOTAL" == "89.90" ]] && ok "case1.db.total_score=89.90" || bad "case1.db.total_score 期望89.90, 实际=$DB1_TOTAL"
[[ "$DB1_STATUS" == "draft" ]] && ok "case1.db.status=draft" || bad "case1.db.status 期望draft, 实际=$DB1_STATUS"

# ===== 用例 2:重录同一条(测 ON DUPLICATE) =====
section "用例 2:重录同一 enrollment(测 ON DUPLICATE 路径)"
RESP2=$(put_grades "$T0001_TOKEN" 1 \
    '{"grades":[{"enrollment_id":1,"regular_score":60,"exam_score":60}]}')
echo "$RESP2"
expect_field "$RESP2" 'd["code"]'                 '0' "case2.code"
expect_field "$RESP2" 'd["data"]["success_count"]' '1' "case2.success_count"

note "再查 DB grade(enrollment_id=1):"
DB2=$(py_sql "SELECT regular_score, exam_score, total_score, gpa, status FROM grade WHERE enrollment_id=1")
echo "$DB2"
DB2_TOTAL=$(echo "$DB2" | python3 -c 'import sys,json; print(json.load(sys.stdin)["rows"][0][2])')
[[ "$DB2_TOTAL" == "60.00" ]] && ok "case2.db.total_score=60.00 (60*0.3+60*0.7)" \
    || bad "case2.db.total_score 期望60.00, 实际=$DB2_TOTAL"

# ===== 用例 3:混合成功失败 =====
section "用例 3:混合(1 条 OK + 1 条超分 + 1 条不存在 enrollment)"
RESP3=$(put_grades "$T0001_TOKEN" 1 '{
  "grades":[
    {"enrollment_id":1,"regular_score":85,"exam_score":90},
    {"enrollment_id":1,"regular_score":120,"exam_score":50},
    {"enrollment_id":99999,"regular_score":80,"exam_score":80}
  ]
}')
echo "$RESP3"
expect_field "$RESP3" 'd["code"]'                  '0' "case3.code"
expect_field "$RESP3" 'd["data"]["success_count"]'  '1' "case3.success_count=1"
expect_field "$RESP3" 'd["data"]["fail_count"]'     '2' "case3.fail_count=2"
expect_field "$RESP3" 'len(d["data"]["fails"])'     '2' "case3.fails 长度=2"
# 失败 msg 内容(前端展示用),抽两个关键字检查
HAS_RANGE=$(echo "$RESP3" | python3 -c 'import sys,json,re; d=json.load(sys.stdin); print(any("超出范围" in f["msg"] for f in d["data"]["fails"]))')
[[ "$HAS_RANGE" == "True" ]] && ok "case3.fails 含'分数超出范围'" || bad "case3 缺少分数超范围 msg"
HAS_NOTFOUND=$(echo "$RESP3" | python3 -c 'import sys,json; d=json.load(sys.stdin); print(any("不存在" in f["msg"] or "不属于" in f["msg"] for f in d["data"]["fails"]))')
[[ "$HAS_NOTFOUND" == "True" ]] && ok "case3.fails 含 enrollment 不存在/不属于此开课" || bad "case3 缺少 enrollment 不存在 msg"

# ===== 用例 4:学期不在 grading(改回 enrolling 触发 5001) =====
section "用例 4:学期 phase=enrolling 调用,期望 5001"
py_sql "UPDATE semester SET phase='enrolling' WHERE semester_id=1" >/dev/null
RESP4=$(put_grades "$T0001_TOKEN" 1 \
    '{"grades":[{"enrollment_id":1,"regular_score":80,"exam_score":80}]}')
echo "$RESP4"
expect_field "$RESP4" 'd["code"]' '5001' "case4.code=5001"
# 用完立刻改回 grading,后面用例还要用
py_sql "UPDATE semester SET phase='grading' WHERE semester_id=1" >/dev/null

# ===== 用例 5:别人开的课(T0001 调 offering 2) =====
section "用例 5:T0001 调 offering 2(T0002 的课),期望 1004"
RESP5=$(put_grades "$T0001_TOKEN" 2 \
    '{"grades":[{"enrollment_id":2,"regular_score":80,"exam_score":80}]}')
echo "$RESP5"
expect_field "$RESP5" 'd["code"]' '1004' "case5.code=1004"

# ===== 用例 6:学生 token 调 =====
section "用例 6:学生 20240101 token 调,期望 1004(@RequiresRole 类级先拦)"
RESP6=$(put_grades "$S_TOKEN" 1 \
    '{"grades":[{"enrollment_id":1,"regular_score":80,"exam_score":80}]}')
echo "$RESP6"
expect_field "$RESP6" 'd["code"]' '1004' "case6.code=1004"

# ===== 用例 7:空 grades 列表 =====
section "用例 7:空 grades,期望 9001"
RESP7=$(put_grades "$T0001_TOKEN" 1 '{"grades":[]}')
echo "$RESP7"
expect_field "$RESP7" 'd["code"]' '9001' "case7.code=9001"

# ===== 汇总 =====
section "汇总"
TOTAL=$((PASS_CNT+FAIL_CNT))
printf "通过:${G}%d${N} / %d  失败:${R}%d${N}\n" "$PASS_CNT" "$TOTAL" "$FAIL_CNT"
[[ "$FAIL_CNT" -eq 0 ]] && exit 0 || exit 2
