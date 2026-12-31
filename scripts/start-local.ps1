# Load .env variables into current session
Get-Content .\.env | ForEach-Object {
  if ($_ -match '^\s*([^#\s=]+)\s*=\s*(.*)$') {
    Set-Item -Path "env:$($matches[1])" -Value ($matches[2].Trim().Trim('"').Trim("'"))
  }
}

$dbUser = $env:POSTGRES_USER
$dbPass = $env:POSTGRES_PASSWORD
$dbName = $env:POSTGRES_DB
$dbUrl  = "jdbc:postgresql://localhost:5433/$dbName"

Write-Host "Starting Discovery Service (8761)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "java -jar (Get-ChildItem '.\discovery-service\target\*.jar' -Exclude '*.original' | Select-Object -First 1).FullName"
Start-Sleep -Seconds 10

Write-Host "Starting Auth Service (8081)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "java -Deureka.instance.prefer-ip-address=true -Deureka.instance.ip-address=127.0.0.1 -Dspring.datasource.url=$dbUrl -Dspring.datasource.username=$dbUser -Dspring.datasource.password=$dbPass -jar (Get-ChildItem '.\auth-service\target\*.jar' -Exclude '*.original' | Select-Object -First 1).FullName"

Write-Host "Starting Project Service (8082)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "java -Deureka.instance.prefer-ip-address=true -Deureka.instance.ip-address=127.0.0.1 -Dspring.jpa.hibernate.ddl-auto=update -Dspring.datasource.url=$dbUrl -Dspring.datasource.username=$dbUser -Dspring.datasource.password=$dbPass -jar .\project-service\target\project-service-0.1.0-SNAPSHOT.jar"

Write-Host "Starting API Gateway (8080)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "java -jar .\api-gateway\target\api-gateway-0.1.0-SNAPSHOT.jar"

Write-Host "All 4 services launching in separate windows!" -ForegroundColor Green
