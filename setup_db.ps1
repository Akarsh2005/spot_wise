$env:PGPASSWORD = "akarsh123"
Write-Host "Creating database spotwise..."
& psql -U postgres -h localhost -c "CREATE DATABASE spotwise;"

Write-Host "Creating extension postgis..."
& psql -U postgres -h localhost -d spotwise -c "CREATE EXTENSION IF NOT EXISTS postgis;"
