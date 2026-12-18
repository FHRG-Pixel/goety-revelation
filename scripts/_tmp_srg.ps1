param([Parameter(ValueFromRemainingArguments=$true)][string[]]$Ids)
$ErrorActionPreference='Stop'
$pg='C:\Users\1\.gradle\caches\minecraftforge\forgegradle\mavenizer\caches\minecraft_tasks\1.21.1\client_mappings.txt'
$tsrg='C:\Users\1\.gradle\caches\minecraftforge\forgegradle\mavenizer\caches\mcp\de\oceanlabs\mcp\mcp_config\1.21.1-20240808.132146\joined\data\mappings\joined.tsrg'
$lines=Get-Content $pg
$classMap=@{}
foreach($l in $lines){ if($l -match '^([^\s].*?) -> ([A-Za-z0-9_$]+):$'){ $classMap[$matches[1]]=$matches[2] } }
function Desc([string]$t){
  $t=$t.Trim()
  switch($t){ 'void'{return 'V'} 'int'{return 'I'} 'float'{return 'F'} 'boolean'{return 'Z'} 'long'{return 'J'} 'double'{return 'D'} 'byte'{return 'B'} 'short'{return 'S'} 'char'{return 'C'} }
  if($t.EndsWith('[]')){return '['+ (Desc $t.Substring(0,$t.Length-2))}
  return 'L'+$classMap[$t]+';'
}
# tsrg: classObf|memberObf|desc -> srg  ; classObf|fieldObf -> srg
$t=Get-Content $tsrg
$cur=''
$meth=New-Object 'System.Collections.Generic.Dictionary[string,string]' ([System.StringComparer]::Ordinal)
$fld=New-Object 'System.Collections.Generic.Dictionary[string,string]' ([System.StringComparer]::Ordinal)
foreach($l in $t){
  if($l -match '^(\S+) (\S+) (\d+)$'){ $cur=$matches[1]; continue }
  if($l -match '^\t(\S+) (\S+) ([fm]_\d+_) (\d+)$'){ $meth[$cur+'|'+$matches[1]+'|'+$matches[2]]=$matches[3]; continue }
  if($l -match '^\t(\S+) ([fm]_\d+_) (\d+)$'){ $fld[$cur+'|'+$matches[1]]=$matches[2]; continue }
}
# iterate ProGuard blocks, resolve srg->official
$map=New-Object 'System.Collections.Generic.Dictionary[string,string]' ([System.StringComparer]::Ordinal)
$curName=''; $curObf=''
foreach($l in $lines){
  if($l -match '^([^\s].*?) -> ([A-Za-z0-9_$]+):$'){ $curName=$matches[1]; $curObf=$matches[2]; continue }
  if($curObf -eq ''){continue}
  if($l -match '^\s+(\S+) (\w+) -> (\w+)$'){
    $s=$fld[$curObf+'|'+$matches[3]]
    if($s){ $map[$s]=$curName+'.'+$matches[2] }
    continue
  }
  if($l -match '^\s+\d+:\d+:(\S+) (\w+)\((.*)\) -> (\w+)$'){
    $ret=$matches[1]; $name=$matches[2]; $params=$matches[3]; $obf=$matches[4]
    $ps=@(); if($params.Trim() -ne ''){ $ps=$params.Split(',') | ForEach-Object { Desc $_ } }
    $d='('+($ps -join '')+')'+(Desc $ret)
    $s=$meth[$curObf+'|'+$obf+'|'+$d]
    if($s){ $map[$s]=$curName+'.'+$name+$d }
  }
}
foreach($id in $Ids){ if($map.ContainsKey($id)){ '{0} = {1}' -f $id,$map[$id] } else { '{0} = ?' -f $id } }
