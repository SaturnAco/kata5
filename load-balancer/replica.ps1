param($Id, $Port, $Service)
$jdk = Get-ChildItem "$env:USERPROFILE\.jdks" -Filter "openjdk-27*" | Select-Object -First 1
$jar = "$PSScriptRoot\..\fibonacci-service\target\fibonacci-service-1.0.jar"
& "$($jdk.FullName)\bin\java.exe" -jar $jar $Id localhost $Port http://localhost:8500 $Service