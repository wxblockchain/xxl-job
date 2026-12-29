# Windows 本机用：在临时副本里把 com.wxbc.wx-base 换成 com.wxblockchain，签名并发布到 Maven Central
# 只发布已经 git commit 的内容
$ErrorActionPreference = 'Stop'
$tmp = Join-Path ([IO.Path]::GetTempPath()) "central-$([guid]::NewGuid())"
git clone -q $PSScriptRoot $tmp
if ($LASTEXITCODE -ne 0) { throw 'git clone 失败：脚本要放在 Git 仓库根目录' }
Push-Location $tmp
try {
    Get-ChildItem $tmp -Recurse -Filter pom.xml | ForEach-Object {
        $xml = [IO.File]::ReadAllText($_.FullName)
        if ($xml.Contains('>TODO<')) { throw "先填好 TODO：$($_.FullName)" }
        if ($xml.Contains('-SNAPSHOT</version>')) { throw "Central 不接受 SNAPSHOT 版本：$($_.FullName)" }
        [IO.File]::WriteAllText($_.FullName, $xml.Replace('<groupId>com.wxbc.wx-base', '<groupId>com.wxblockchain'))
    }
    mvn -B -Pcentral clean deploy @args
    if ($LASTEXITCODE -ne 0) { throw '发布失败，看上面的 Maven 日志' }
    # 留一份发布包，方便检查内容
    New-Item -ItemType Directory -Force "$PSScriptRoot/target" | Out-Null
    Copy-Item "$tmp/target/central-publishing/central-bundle.zip" "$PSScriptRoot/target/"
} finally {
    Pop-Location
    Remove-Item $tmp -Recurse -Force
}
