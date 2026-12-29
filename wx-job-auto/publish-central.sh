#!/usr/bin/env bash
# 云效流水线用：在临时副本里把 com.wxbc.wx-base 换成 com.wxblockchain，签名并发布到 Maven Central
set -euo pipefail
cd "$(dirname "$0")"
: "${CENTRAL_USER:?缺少}" "${CENTRAL_PASS:?缺少}" "${SIGNING_KEY_BASE64:?缺少}"
SIGNING_PASSWORD="${SIGNING_PASSWORD:-}"
export CENTRAL_USER CENTRAL_PASS

tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
cp -R . "$tmp/src"
if grep -rn --include=pom.xml -e '>TODO<' "$tmp/src"; then echo "先填好 pom.xml 里的 TODO"; exit 1; fi
if grep -rn --include=pom.xml -e '-SNAPSHOT</version>' "$tmp/src"; then echo "Central 不接受 SNAPSHOT 版本"; exit 1; fi
find "$tmp/src" -name pom.xml -exec sed -i 's#<groupId>com\.wxbc\.wx-base</groupId>#<groupId>com.wxblockchain</groupId>#g' {} +

# 只写变量名，不把密码落盘
cat > "$tmp/settings.xml" <<'X'
<settings><servers><server>
  <id>central</id><username>${env.CENTRAL_USER}</username><password>${env.CENTRAL_PASS}</password>
</server></servers></settings>
X
cd "$tmp/src"
MAVEN_GPG_KEY="$(printf %s "$SIGNING_KEY_BASE64" | base64 -d)" MAVEN_GPG_PASSPHRASE="$SIGNING_PASSWORD" \
  mvn -B -s "$tmp/settings.xml" -Pcentral -Dgpg.signer=bc clean deploy "$@"
