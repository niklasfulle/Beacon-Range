param($Minecraft = "$env:APPDATA\.minecraft", $Jdk = $env:JAVA_HOME, [ValidateSet('26.3','26.4')]$GameVersion = '26.4')
$ErrorActionPreference = 'Stop'
if (!$PSBoundParameters.ContainsKey("Jdk") -and (Test-Path .jdk-path)) { $Jdk = (Get-Content .jdk-path -Raw).Trim() } elseif (!$Jdk) { $Jdk = (Get-ChildItem -Directory 'jdk-25*' | Select-Object -First 1).FullName }
$version = "$Minecraft\versions\$GameVersion\$GameVersion"
$libs = (Get-Content "$version.json" -Raw | ConvertFrom-Json).libraries | ForEach-Object {
  $path = "$Minecraft\libraries\$($_.downloads.artifact.path)"
  if (Test-Path -LiteralPath $path -PathType Leaf) { $path }
}
$mixin = Get-ChildItem "$Minecraft\libraries\net\fabricmc\sponge-mixin" -Recurse -Filter '*.jar' | Sort-Object LastWriteTime -Descending | Select-Object -First 1
if (!$mixin) { throw 'Install Fabric Loader first' }
$cp = (@("$version.jar",$mixin.FullName) + $libs) -join ';'
$out = "build/beaconrange-$GameVersion"
New-Item -ItemType Directory -Force "$out/resources",dist | Out-Null
$files = (Get-ChildItem src,tests -Recurse -Filter '*.java').FullName
& "$Jdk\bin\javac.exe" -encoding UTF-8 -proc:none --release 25 -cp $cp -d $out $files
if ($LASTEXITCODE) { throw 'Compilation failed' }
& "$Jdk\bin\java.exe" -ea -cp $out RangeTest
if ($LASTEXITCODE) { throw 'Test failed' }
$meta = Get-Content resources/fabric.mod.json -Raw | ConvertFrom-Json
$meta.depends.minecraft = $GameVersion
$meta | ConvertTo-Json -Depth 8 | Set-Content "$out/resources/fabric.mod.json" -Encoding utf8NoBOM
Copy-Item resources/beaconrange.mixins.json "$out/resources"
New-Item -ItemType Directory -Force "$out/resources/assets/beaconrange" | Out-Null
Copy-Item icons/beaconrange.png "$out/resources/assets/beaconrange/icon.png"
& "$Jdk\bin\jar.exe" --create --file "dist/beaconrange-$($meta.version)-mc$GameVersion.jar" -C $out range -C "$out/resources" .
if ($LASTEXITCODE) { throw 'Packaging failed' }

