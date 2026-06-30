$javaPath = (Get-Command java).Source
$javaBinFolder = Split-Path $javaPath
$javaHome = Split-Path $javaBinFolder
$originalCacerts = Join-Path $javaHome "lib\security\cacerts"

if (-not (Test-Path $originalCacerts)) {
    $originalCacerts = Join-Path $javaHome "jre\lib\security\cacerts"
}

$localCacerts = "c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\cacerts"

Write-Host "Original cacerts: $originalCacerts"
Write-Host "Target local cacerts: $localCacerts"

if (Test-Path $originalCacerts) {
    # Copy file to local directory
    Copy-Item $originalCacerts $localCacerts -Force
    Write-Host "Copied cacerts to workspace."

    $certFile = "c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\maven.cer"
    $alias = "maven-central-repo"
    $keytoolPath = Join-Path $javaBinFolder "keytool.exe"
    
    # Import cert into local cacerts
    & $keytoolPath -import -noprompt -alias $alias -keystore $localCacerts -file $certFile -storepass changeit
    Write-Host "Successfully imported certificate to local truststore."
} else {
    Write-Host "Error: Original cacerts not found."
}
