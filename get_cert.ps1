$url = "https://repo.maven.apache.org"
$webRequest = [System.Net.WebRequest]::Create($url)
try {
    $response = $webRequest.GetResponse()
    $response.Close()
} catch {
    # Ignore protocol error as we only need the certificate
}
$cert = $webRequest.ServicePoint.Certificate
if ($cert -ne $null) {
    $bytes = $cert.Export([System.Security.Cryptography.X509Certificates.X509ContentType]::Cert)
    [System.IO.File]::WriteAllBytes("c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\maven.cer", $bytes)
    Write-Host "Success: Certificate saved."
} else {
    Write-Host "Error: Could not retrieve certificate."
}
