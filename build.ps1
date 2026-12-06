param(
    [ValidateSet("debug", "release")]
    [string]$Configuration = "debug"
)

$ErrorActionPreference = "Stop"
$projectRoot = $PSScriptRoot

function Read-Properties {
    param([string]$Path)
    $result = @{}
    foreach ($line in Get-Content -LiteralPath $Path) {
        $trimmed = $line.Trim()
        if (-not $trimmed -or $trimmed.StartsWith("#") -or -not $trimmed.Contains("=")) {
            continue
        }
        $separator = $trimmed.IndexOf("=")
        $key = $trimmed.Substring(0, $separator).Trim()
        $value = $trimmed.Substring($separator + 1).Trim().Replace('\\', '\')
        $result[$key] = $value
    }
    return $result
}

function Invoke-Tool {
    param([string]$Path, [string[]]$Arguments)
    & $Path @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "Command failed with exit code ${LASTEXITCODE}: $Path"
    }
}

$local = Read-Properties (Join-Path $projectRoot "local.properties")
$build = Read-Properties (Join-Path $projectRoot "sdk-build.properties")
$sdk = $local["sdk.dir"]
$jdk = $local["jdk.dir"]
$buildToolsDir = Join-Path $sdk ("build-tools\" + $build["buildTools"])
$androidJar = Join-Path $sdk ("platforms\android-" + $build["compileSdk"] + "\android.jar")
$aapt2 = Join-Path $buildToolsDir "aapt2.exe"
$d8Jar = Join-Path $buildToolsDir "lib\d8.jar"
$zipalign = Join-Path $buildToolsDir "zipalign.exe"
$apksignerJar = Join-Path $buildToolsDir "lib\apksigner.jar"
$java = Join-Path $jdk "bin\java.exe"
$javac = Join-Path $jdk "bin\javac.exe"
$jar = Join-Path $jdk "bin\jar.exe"
$keytool = Join-Path $jdk "bin\keytool.exe"

$requiredFiles = @(
    $androidJar, $aapt2, $d8Jar, $zipalign, $apksignerJar,
    $java, $javac, $jar, $keytool
)
foreach ($file in $requiredFiles) {
    if (-not (Test-Path -LiteralPath $file -PathType Leaf)) {
        throw "Required build tool not found: $file"
    }
}

$manifest = Join-Path $projectRoot "app\src\main\AndroidManifest.xml"
$resourceDir = Join-Path $projectRoot "app\src\main\res"
$javaDir = Join-Path $projectRoot "app\src\main\java"
$workDir = Join-Path $projectRoot ("app\build\sdk\" + $Configuration)
$outputDir = Join-Path $projectRoot ("app\build\outputs\apk\" + $Configuration)
if (Test-Path -LiteralPath $workDir) {
    Remove-Item -LiteralPath $workDir -Recurse -Force
}
New-Item -ItemType Directory -Path $workDir -Force | Out-Null
New-Item -ItemType Directory -Path $outputDir -Force | Out-Null

$compiledResources = Join-Path $workDir "compiled-resources.zip"
$resourceApk = Join-Path $workDir "resources.apk"
$generatedJavaDir = Join-Path $workDir "generated-java"
$classesDir = Join-Path $workDir "classes"
$dexDir = Join-Path $workDir "dex"
$unsignedApk = Join-Path $workDir "unsigned.apk"
$alignedApk = Join-Path $workDir "aligned.apk"
New-Item -ItemType Directory -Path $generatedJavaDir, $classesDir, $dexDir -Force | Out-Null

Write-Host "[1/6] Compiling resources"
Invoke-Tool $aapt2 @("compile", "--dir", $resourceDir, "-o", $compiledResources)

Write-Host "[2/6] Linking resources and manifest"
$linkArguments = @(
    "link", "-I", $androidJar,
    "--manifest", $manifest,
    "--java", $generatedJavaDir,
    "--min-sdk-version", $build["minSdk"],
    "--target-sdk-version", $build["targetSdk"],
    "--version-code", $build["versionCode"],
    "--version-name", $build["versionName"],
    "-o", $resourceApk,
    $compiledResources
)
if ($Configuration -eq "debug") {
    $linkArguments += "--debug-mode"
}
Invoke-Tool $aapt2 $linkArguments

Write-Host "[3/6] Compiling Java"
$javaSources = @(Get-ChildItem -LiteralPath $javaDir -Recurse -Filter "*.java" -File | ForEach-Object { $_.FullName })
$javaSources += @(Get-ChildItem -LiteralPath $generatedJavaDir -Recurse -Filter "*.java" -File | ForEach-Object { $_.FullName })
if ($javaSources.Count -eq 0) {
    throw "No Java sources found"
}
$javacArguments = @(
    "-source", "8", "-target", "8", "-Xlint:-options",
    "-encoding", "UTF-8",
    "-classpath", $androidJar,
    "-d", $classesDir
) + $javaSources
Invoke-Tool $javac $javacArguments

Write-Host "[4/6] Creating DEX"
$classFiles = @(Get-ChildItem -LiteralPath $classesDir -Recurse -Filter "*.class" -File | ForEach-Object { $_.FullName })
$d8Mode = if ($Configuration -eq "debug") { "--debug" } else { "--release" }
$d8Arguments = @(
    "-cp", $d8Jar, "com.android.tools.r8.D8",
    "--lib", $androidJar,
    "--min-api", $build["minSdk"],
    $d8Mode,
    "--output", $dexDir
) + $classFiles
Invoke-Tool $java $d8Arguments

Write-Host "[5/6] Packaging and aligning APK"
Copy-Item -LiteralPath $resourceApk -Destination $unsignedApk -Force
Push-Location $dexDir
try {
    Invoke-Tool $jar @("uf", $unsignedApk, "classes.dex")
} finally {
    Pop-Location
}
Push-Location (Join-Path $projectRoot "app\src\main")
try {
    Invoke-Tool $jar @("uf", $unsignedApk, "assets")
} finally {
    Pop-Location
}
Invoke-Tool $zipalign @("-f", "4", $unsignedApk, $alignedApk)

Write-Host "[6/6] Finalizing and verifying"
if ($Configuration -eq "debug") {
    $keystore = Join-Path $projectRoot ".tooling\nookclock-debug.keystore"
    if (-not (Test-Path -LiteralPath $keystore -PathType Leaf)) {
        Invoke-Tool $keytool @(
            "-genkeypair",
            "-keystore", $keystore,
            "-storepass", "android",
            "-alias", "androiddebugkey",
            "-keypass", "android",
            "-keyalg", "RSA",
            "-keysize", "2048",
            "-validity", "10950",
            "-dname", "CN=NookClock Debug,O=NookClock,C=US"
        )
    }
    $outputApk = Join-Path $outputDir "app-debug.apk"
    Invoke-Tool $java @(
        "-jar", $apksignerJar, "sign",
        "--ks", $keystore,
        "--ks-pass", "pass:android",
        "--key-pass", "pass:android",
        "--v1-signing-enabled", "true",
        "--v2-signing-enabled", "true",
        "--out", $outputApk,
        $alignedApk
    )
    Invoke-Tool $java @("-jar", $apksignerJar, "verify", "--verbose", "--print-certs", $outputApk)
} else {
    $releaseSigningConfig = Join-Path $projectRoot ".tooling\nookclock-release-signing.ps1"
    if (Test-Path -LiteralPath $releaseSigningConfig -PathType Leaf) {
        . $releaseSigningConfig
        $releaseKeystore = Join-Path $projectRoot ".tooling\nookclock-release.keystore"
        if (-not (Test-Path -LiteralPath $releaseKeystore -PathType Leaf)) {
            throw "Release keystore not found: $releaseKeystore"
        }
        if ([string]::IsNullOrWhiteSpace($env:NOOKCLOCK_RELEASE_STOREPASS) -or
                [string]::IsNullOrWhiteSpace($env:NOOKCLOCK_RELEASE_KEYPASS)) {
            throw "Release signing passwords are not configured"
        }
        $outputApk = Join-Path $outputDir "app-release.apk"
        Invoke-Tool $java @(
            "-jar", $apksignerJar, "sign",
            "--ks", $releaseKeystore,
            "--ks-pass", "env:NOOKCLOCK_RELEASE_STOREPASS",
            "--key-pass", "env:NOOKCLOCK_RELEASE_KEYPASS",
            "--v1-signing-enabled", "true",
            "--v2-signing-enabled", "true",
            "--v3-signing-enabled", "true",
            "--out", $outputApk,
            $alignedApk
        )
        Invoke-Tool $java @("-jar", $apksignerJar, "verify", "--verbose", "--print-certs", $outputApk)
    } else {
        $outputApk = Join-Path $outputDir "app-release-unsigned.apk"
        Copy-Item -LiteralPath $alignedApk -Destination $outputApk -Force
    }
}

Invoke-Tool $zipalign @("-c", "4", $outputApk)
Invoke-Tool $aapt2 @("dump", "badging", $outputApk)
Invoke-Tool $aapt2 @("dump", "permissions", $outputApk)
$artifact = Get-Item -LiteralPath $outputApk
$hash = Get-FileHash -LiteralPath $outputApk -Algorithm SHA256
Write-Host ("APK=" + $artifact.FullName)
Write-Host ("BYTES=" + $artifact.Length)
Write-Host ("SHA256=" + $hash.Hash.ToLowerInvariant())
