#!/usr/bin/env bash
# 一键部署。本地 Mac 跑:
#   ./deploy.sh
#
# 流程:
#   1. mvn package(本地)
#   2. scp jar 到服务器 /tmp
#   3. 检查 systemd unit 是否需要更新(hash 比对),变了才上传 + daemon-reload
#   4. 移 jar 到 /opt/school-mgmt + chown + restart 服务(全 NOPASSWD,见 deploy/setup_server.sh)
#   5. 等几秒,curl 健康检查
#
# 前置:服务器上已经跑过一次 deploy/setup_server.sh,且 /etc/school-mgmt/school-mgmt.env 已填真密码。

set -euo pipefail

SSH_HOST="${SSH_HOST:-master}"
# 禁用 ~/.ssh/config 里 master 的 LocalForward(MySQL/Redis 隧道)。
# 用户开发期会在另一终端长开 ssh master 占着 3306/6379,deploy 走 -o ClearAllForwardings
# 既不冲突也不干扰那个会话。
SSH_OPTS=(-o ClearAllForwardings=yes)
PUBLIC_HOST="${PUBLIC_HOST:-115.120.93.161}"
REMOTE_DIR="/opt/school-mgmt"
SERVICE_NAME="school-mgmt"
JAR_NAME="school-mgmt.jar"

cd "$(dirname "$0")"

echo "==> [1/5] Maven 打包(跳过测试)..."
./mvnw clean package -DskipTests -q
LOCAL_JAR=$(ls -t target/school-mgmt-*.jar 2>/dev/null | grep -v '\.original$' | head -1)
if [[ -z "$LOCAL_JAR" ]]; then
    echo "❌ 没找到 jar,打包失败"
    exit 1
fi
echo "    打出 jar:$LOCAL_JAR ($(du -h "$LOCAL_JAR" | cut -f1))"

echo "==> [2/5] 上传 jar 到服务器..."
scp "${SSH_OPTS[@]}" -q "$LOCAL_JAR" "$SSH_HOST:/tmp/${JAR_NAME}.new"

echo "==> [3/5] 检查 systemd unit 是否需要更新..."
LOCAL_UNIT_HASH=$(shasum -a 256 deploy/${SERVICE_NAME}.service | awk '{print $1}')
REMOTE_UNIT_HASH=$(ssh "${SSH_OPTS[@]}" "$SSH_HOST" "sha256sum /etc/systemd/system/${SERVICE_NAME}.service 2>/dev/null | awk '{print \$1}'" || true)
if [[ "$LOCAL_UNIT_HASH" != "$REMOTE_UNIT_HASH" ]]; then
    echo "    unit 文件变化(或首次部署),上传并 daemon-reload..."
    scp "${SSH_OPTS[@]}" -q deploy/${SERVICE_NAME}.service "$SSH_HOST:/tmp/${SERVICE_NAME}.service.new"
    ssh "${SSH_OPTS[@]}" "$SSH_HOST" "sudo /usr/bin/mv /tmp/${SERVICE_NAME}.service.new /etc/systemd/system/${SERVICE_NAME}.service && sudo /bin/systemctl daemon-reload"
    # 第一次部署时 enable 自启;重复执行 enable 是幂等的
    ssh "${SSH_OPTS[@]}" "$SSH_HOST" "sudo /bin/systemctl enable ${SERVICE_NAME}" >/dev/null 2>&1 || true
else
    echo "    unit 文件无变化,跳过"
fi

echo "==> [4/5] 替换 jar 并重启服务..."
ssh "${SSH_OPTS[@]}" "$SSH_HOST" "sudo /usr/bin/mv /tmp/${JAR_NAME}.new ${REMOTE_DIR}/${JAR_NAME} \
              && sudo /usr/bin/chown school:school ${REMOTE_DIR}/${JAR_NAME} \
              && sudo /bin/systemctl restart ${SERVICE_NAME}"

echo "==> [5/5] 等 10 秒后做健康检查..."
sleep 10
HTTP_CODE=$(curl -s -o /tmp/.deploy_resp.txt -w '%{http_code}' \
    "http://${PUBLIC_HOST}:8080/api/auth/login" \
    -X POST -H 'Content-Type: application/json' -d '{}' || echo "000")
if [[ "$HTTP_CODE" == "200" ]]; then
    BODY=$(cat /tmp/.deploy_resp.txt)
    if grep -q '"code":9001' <<<"$BODY"; then
        echo "✅ 部署成功:HTTP 200 + 业务返回 9001(参数错误,说明应用正常处理请求)"
        echo "    响应体:$BODY"
    else
        echo "⚠️ HTTP 200 但响应体不预期:$BODY"
    fi
    echo
    ssh "${SSH_OPTS[@]}" "$SSH_HOST" "sudo /bin/systemctl status ${SERVICE_NAME} --no-pager -l 2>&1 | head -12" || true
else
    echo "❌ 健康检查失败 HTTP=$HTTP_CODE"
    echo "    响应体:$(cat /tmp/.deploy_resp.txt 2>/dev/null || echo '<empty>')"
    echo
    echo "==> 最近 50 行日志:"
    ssh "${SSH_OPTS[@]}" "$SSH_HOST" "sudo /bin/journalctl -u ${SERVICE_NAME} -n 50 --no-pager"
    exit 1
fi
