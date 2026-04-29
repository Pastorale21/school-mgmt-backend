# 部署到云服务器

公网 URL:`http://115.120.93.161:8080`

## 一次性服务器准备(只跑一次)

本地把 setup 脚本 scp 上去并交互式 sudo 执行:

```bash
scp deploy/setup_server.sh master:/tmp/
ssh -t master 'sudo bash /tmp/setup_server.sh'
ssh -t master 'sudo vim /etc/school-mgmt/school-mgmt.env'   # 把 CHANGE_ME 替换成真密码
```

setup_server.sh 干这些事:
- 创建 `school` 系统用户(无 shell)
- 创建 `/opt/school-mgmt` `/var/log/school-mgmt` `/etc/school-mgmt` 目录,权限/owner 设置好
- 写 `/etc/school-mgmt/school-mgmt.env` 占位文件
- 写 `/etc/sudoers.d/school-mgmt-deploy` 让你这个登录用户能 NOPASSWD 跑 `deploy.sh` 用到的 `systemctl restart` / `mv jar` / `chown` 等
- ufw 放行 8080

## 日常部署

每次代码改完跑一次:

```bash
./deploy.sh
```

它做这些:
1. `mvn clean package -DskipTests`(本地)
2. `scp` jar 到 `master:/tmp/school-mgmt.jar.new`
3. 比对 systemd unit 文件 hash,变化了就上传新版 + `daemon-reload`(首次部署一定走这个分支)
4. 移 jar 到 `/opt/school-mgmt/`、`chown school:school`、`systemctl restart school-mgmt`
5. 等 10 秒做健康检查 —— `curl POST /api/auth/login -d '{}'` 期望返回 9001(空请求体的合法业务错)

## 排错

```bash
# 服务状态
ssh master "sudo systemctl status school-mgmt --no-pager -l"

# 实时日志(systemd 抓的 stdout / stderr)
ssh master "sudo journalctl -u school-mgmt -f"

# 应用自己的 logback 文件(滚动)
ssh master "ls -lh /var/log/school-mgmt/"
ssh master "sudo tail -f /var/log/school-mgmt/app.log"
```

## 关键路径

| 路径 | 内容 | 谁拥有 | 权限 |
|---|---|---|---|
| `/opt/school-mgmt/school-mgmt.jar` | 当前运行的 jar | school:school | 644 |
| `/etc/school-mgmt/school-mgmt.env` | 真密码(MYSQL/REDIS/JWT) | root:school | 640 |
| `/etc/systemd/system/school-mgmt.service` | systemd unit | root:root | 644 |
| `/etc/sudoers.d/school-mgmt-deploy` | deploy.sh 免密白名单 | root:root | 440 |
| `/var/log/school-mgmt/` | 应用日志,按天滚动 | school:school | 755 |

## 已知技术债

- CORS 当前 `allowedOriginPatterns("*")` + `allowCredentials(true)`,前端联调期临时全开。前端域名定下来后改成具体值
- 没有 HTTPS;没有 nginx 反代;8080 直接暴露
- 没有自动回滚;deploy.sh 不保留历史 jar 备份
