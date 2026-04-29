#!/usr/bin/env bash
# 服务器一次性准备脚本。在云服务器上以 sudo 跑一次:
#   ssh -t master 'sudo bash /tmp/setup_server.sh'
#
# 执行后:
#   - 创建 school 系统用户(无 shell)
#   - 创建 /opt/school-mgmt /var/log/school-mgmt /etc/school-mgmt 目录
#   - 创建 env 占位文件(用户随后 sudo vim 填真值)
#   - 配置 sudoers.d:让普通登录用户(脚本调用者的目标用户)能 NOPASSWD 跑 deploy.sh 需要的几个 systemctl/mv/chown
#   - ufw allow 8080
# 不写 systemd unit 文件、不启动服务 —— 那部分由 deploy.sh 在第一次 deploy 时完成。

set -euo pipefail

if [[ "${EUID}" -ne 0 ]]; then
    echo "请用 sudo 跑:sudo bash $0"
    exit 1
fi

# 调用者用户名 —— deploy.sh 通过 ssh master 进来时是这个用户。
# 用 SUDO_USER 拿到执行 sudo 的原用户;若直接 root 跑则报错(因为 deploy.sh 不会用 root ssh)。
DEPLOY_USER="${SUDO_USER:-}"
if [[ -z "$DEPLOY_USER" || "$DEPLOY_USER" == "root" ]]; then
    echo "请用普通用户的 sudo 调用本脚本(deploy.sh 走该用户 ssh),不要直接 root。"
    exit 1
fi
echo "[*] 部署调用者:$DEPLOY_USER"

echo "==> 创建 school 系统用户..."
if ! id -u school &>/dev/null; then
    useradd -r -s /usr/sbin/nologin school
    echo "    school 用户创建完成"
else
    echo "    school 用户已存在,跳过"
fi

echo "==> 创建目录..."
mkdir -p /opt/school-mgmt /var/log/school-mgmt /etc/school-mgmt
chown school:school /opt/school-mgmt /var/log/school-mgmt
chmod 755 /opt/school-mgmt /var/log/school-mgmt
chown root:school /etc/school-mgmt
chmod 750 /etc/school-mgmt

echo "==> 准备 env 文件占位..."
ENV_FILE=/etc/school-mgmt/school-mgmt.env
if [[ ! -f "$ENV_FILE" ]]; then
    cat > "$ENV_FILE" <<'EOF'
MYSQL_USER=school_app
MYSQL_PASSWORD=CHANGE_ME
REDIS_PASSWORD=CHANGE_ME
JWT_SECRET=CHANGE_ME_AT_LEAST_32_CHARS_RANDOM
EOF
    chown root:school "$ENV_FILE"
    chmod 640 "$ENV_FILE"
    echo "    !!! $ENV_FILE 已创建占位,请之后 sudo vim 改成真值"
else
    echo "    $ENV_FILE 已存在,跳过(若内容仍是 CHANGE_ME 请手动改)"
fi

echo "==> 配置 sudoers.d 让 deploy.sh 免密..."
SUDOERS_FILE=/etc/sudoers.d/school-mgmt-deploy
# 命令绝对路径白名单 + 通配符精准范围。
# 注意:visudo 风格、绝对路径、空格分隔列表用 NOPASSWD: 后接逗号分隔。
cat > "$SUDOERS_FILE" <<EOF
# 让 $DEPLOY_USER 可以无密码执行 deploy.sh 需要的运维命令
# (其他 sudo 操作仍需要密码,影响最小)
$DEPLOY_USER ALL=(root) NOPASSWD: /bin/systemctl daemon-reload, \\
                                  /bin/systemctl start school-mgmt, \\
                                  /bin/systemctl stop school-mgmt, \\
                                  /bin/systemctl restart school-mgmt, \\
                                  /bin/systemctl status school-mgmt, \\
                                  /bin/systemctl enable school-mgmt, \\
                                  /bin/systemctl kill school-mgmt, \\
                                  /bin/systemctl is-active school-mgmt, \\
                                  /bin/journalctl -u school-mgmt *, \\
                                  /usr/bin/mv /tmp/school-mgmt.jar.new /opt/school-mgmt/school-mgmt.jar, \\
                                  /usr/bin/mv /tmp/school-mgmt.service.new /etc/systemd/system/school-mgmt.service, \\
                                  /usr/bin/chown school\\:school /opt/school-mgmt/school-mgmt.jar
EOF
chmod 440 "$SUDOERS_FILE"
# 校验 sudoers 语法 —— 错了立刻撤回
if ! visudo -cf "$SUDOERS_FILE"; then
    rm -f "$SUDOERS_FILE"
    echo "❌ sudoers 校验失败,已回滚"
    exit 1
fi
echo "    sudoers.d/school-mgmt-deploy 已写入并通过 visudo 校验"

echo "==> 开放 8080 端口(ufw)..."
if command -v ufw &>/dev/null; then
    ufw allow 8080/tcp || true
fi

echo
echo "✅ 服务器准备完成。下一步:"
echo "    1. sudo vim $ENV_FILE   # 把 CHANGE_ME 替换成真密码"
echo "    2. 回 Mac 跑 ./deploy.sh"
