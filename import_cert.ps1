$javaPath = (Get-Command java).Source
Write-Host "Java executable path: $javaPath"

# The cacerts file is usually in the lib/security folder relative to the java home
$javaBinFolder = Split-Path $javaPath
$javaHome = Split-Path $javaBinFolder
$cacertsPath = Join-Path $javaHome "lib\security\cacerts"

if (-not (Test-Path $cacertsPath)) {
    # Try alternative paths for older JDK structures
    $cacertsPath = Join-Path $javaHome "jre\lib\security\cacerts"
}

Write-Host "Cacerts path: $cacertsPath"

if (Test-Path $cacertsPath) {
    $certFile = "c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\maven.cer"
    
    # Run keytool to import the cert
    $alias = "maven-central-repo"
    
    # We use -noprompt and store output
    $keytoolPath = Join-Path $javaBinFolder "keytool.exe"
    
    & $keytoolPath -import -noprompt -alias $alias -keystore $cacertsPath -file $certFile -storepass changeit
    Write-Host "Certificate import command executed."
} else {
    Write-Host "Error: Could not find cacerts file."
}
