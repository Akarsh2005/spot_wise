$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStore=c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\cacerts -Djavax.net.ssl.trustStorePassword=changeit"
Write-Host "Set MAVEN_OPTS to: $env:MAVEN_OPTS"

cd c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\backend
& c:\Users\91850\OneDrive\Documents\GitHub\spot_wise\maven\apache-maven-3.9.6\bin\mvn.cmd clean compile
