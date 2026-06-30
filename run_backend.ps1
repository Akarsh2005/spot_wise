$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStore=c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\cacerts -Djavax.net.ssl.trustStorePassword=changeit"

$mvnPath = "c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\maven\apache-maven-3.9.6\bin\mvn.cmd"
$modules = @("auth-service", "user-service", "provider-service", "booking-service", "payment-service", "notification-service", "api-gateway")

foreach ($mod in $modules) {
    Write-Host "Starting $mod in a new window..."
    Start-Process powershell -ArgumentList "-NoProfile -NoExit -Command `"`$env:MAVEN_OPTS='$env:MAVEN_OPTS'; cd c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\backend\$mod; & '$mvnPath' spring-boot:run`"" -WindowStyle Normal
    Start-Sleep -Seconds 3
}
