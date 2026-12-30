# Starts all 9 Spring Boot microservices in separate PowerShell windows in dependency order.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$backend = Join-Path $root "backend"

$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source
if (-not $mvnCmd) {
    $fallbackMvn = "C:\Users\shanm\.gemini\antigravity\brain\699201ae-8710-4a15-8515-4e38dda0e21a\scratch\apache-maven-3.9.9\bin\mvn.cmd"
    if (Test-Path $fallbackMvn) {
        $mvnCmd = $fallbackMvn
    } else {
        Write-Error "Maven (mvn) was not found on PATH. Please install Apache Maven 3.9+ and add it to PATH."
        exit 1
    }
}

if (Test-Path "C:\Program Files\Java\jdk-21") {
    $env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
    $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
}

$services = @(
    @{ Name = "discovery-server";     Wait = 12 },
    @{ Name = "api-gateway";          Wait = 6  },
    @{ Name = "auth-service";         Wait = 2  },
    @{ Name = "user-service";         Wait = 2  },
    @{ Name = "property-service";     Wait = 2  },
    @{ Name = "search-service";       Wait = 2  },
    @{ Name = "enquiry-service";      Wait = 2  },
    @{ Name = "visit-service";        Wait = 2  },
    @{ Name = "notification-service"; Wait = 1  }
)

Write-Host "Starting EstateHub microservices from $backend ..." -ForegroundColor Green

foreach ($svc in $services) {
    $name = $svc.Name
    Write-Host "Launching $name ..." -ForegroundColor Cyan
    $cmd = "`$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'; `$env:PATH = `"`$env:JAVA_HOME\bin;`$env:PATH`"; cd `"$backend`"; `$Host.UI.RawUI.WindowTitle = 'EstateHub - $name'; & `"$mvnCmd`" -pl $name spring-boot:run"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd
    Start-Sleep -Seconds $svc.Wait
}

Write-Host "`nAll 9 services launched!" -ForegroundColor Green
Write-Host "Eureka Dashboard : http://localhost:8761"
Write-Host "API Gateway      : http://localhost:8088/actuator/health"
Write-Host "AuthService      : http://localhost:8089/swagger-ui.html"
Write-Host "Kafka UI         : http://localhost:8090"
