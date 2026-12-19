# diagnose.ps1 —— 由 diagnose.cmd 调用，输出会被重定向到 diagnose.log
$ErrorActionPreference = 'Continue'

$dir = $PSScriptRoot
if ([string]::IsNullOrWhiteSpace($dir)) { $dir = (Get-Location).Path }
$main = Join-Path $dir 'mc-capture.ps1'

'=== diagnose.ps1 ==='
'时间        : ' + (Get-Date).ToString('yyyy-MM-dd HH:mm:ss')
'PowerShell  : ' + $PSVersionTable.PSVersion.ToString()
'PSEdition   : ' + $PSVersionTable.PSEdition
'CLRVersion  : ' + $PSVersionTable.CLRVersion
'语言模式    : ' + $ExecutionContext.SessionState.LanguageMode
'PSHOME      : ' + $PSHOME
'PSCommandPath: ' + $PSCommandPath
'当前目录    : ' + (Get-Location).Path
'脚本目录    : ' + $dir
'系统        : ' + [System.Environment]::OSVersion.VersionString
'64 位进程   : ' + [System.Environment]::Is64BitProcess
'用户        : ' + [System.Environment]::UserName
''
'--- Get-ExecutionPolicy -List ---'
try {
    Get-ExecutionPolicy -List | Format-Table -AutoSize | Out-String
} catch {
    'Get-ExecutionPolicy 失败: ' + $_.Exception.Message
}
'--- 脚本目录文件清单 ---'
try {
    Get-ChildItem -LiteralPath $dir | Select-Object Name, Length, LastWriteTime | Format-Table -AutoSize | Out-String
} catch {
    '列目录失败: ' + $_.Exception.Message
}
'--- 解析 mc-capture.ps1（[scriptblock]::Create）---'
if (-not (Test-Path -LiteralPath $main)) {
    '文件不存在: ' + $main
} else {
    $bytes = [System.IO.File]::ReadAllBytes($main)
    $head = ($bytes[0..2] | ForEach-Object { $_.ToString('X2') }) -join ' '
    '文件大小    : ' + $bytes.Length + ' 字节'
    '前 3 字节   : ' + $head + '  (UTF-8 BOM 应为 EF BB BF)'
    try {
        $src = Get-Content -LiteralPath $main -Raw
        $sb = [scriptblock]::Create($src)
        'PARSE_OK    参数个数=' + $sb.Ast.ParamBlock.Parameters.Count + ' 文本长度=' + $src.Length
    } catch {
        'PARSE_FAIL'
        $_.Exception.ToString()
    }
}
'--- Add-Type 最小 C# 编译测试 ---'
try {
    if ('DiagProbe' -as [type]) {
        'DiagProbe 已存在，跳过'
    } else {
        Add-Type -TypeDefinition 'public static class DiagProbe { public static int Add(int a, int b) { return a + b; } }' -Language CSharp -CompilerOptions '/langversion:5' -ErrorAction Stop
        'ADDTYPE_OK 1+2=' + [DiagProbe]::Add(1, 2)
    }
} catch {
    'ADDTYPE_FAIL: ' + $_.Exception.Message
}
'--- Add-Type 编译 mc-capture.ps1 内嵌 C#（/langversion:5）---'
try {
    if (-not (Test-Path -LiteralPath $main)) {
        '跳过（mc-capture.ps1 不存在）'
    } elseif ('McWin32' -as [type]) {
        'McWin32 已存在，跳过'
    } else {
        $src2 = Get-Content -LiteralPath $main -Raw
        $m = [regex]::Match($src2, "(?s)@'\r?\n(.*?)\r?\n'@")
        if (-not $m.Success) {
            'CS_BLOCK_NOT_FOUND（未找到 here-string）'
        } else {
            Add-Type -TypeDefinition $m.Groups[1].Value -Language CSharp -CompilerOptions '/langversion:5' -ErrorAction Stop
            'CS_COMPILE_OK（C# 5 语法通过）'
        }
    }
} catch {
    'CS_COMPILE_FAIL'
    $_.Exception.ToString()
}
'--- 结束 ---'
