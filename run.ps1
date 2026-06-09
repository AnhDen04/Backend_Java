$env:JAVA_HOME = "C:\Users\phant\Downloads\OpenJDK21U-jdk_x64_windows_hotspot_21.0.11_10\jdk-21.0.11+10"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
Write-Host "Using Java: $(java -version 2>&1 | Select-Object -First 1)"
./mvnw spring-boot:run