$ErrorActionPreference = "Stop"

$root = "C:\Users\yaya1\Desktop\smartcity-traffic-system"
$logsDir = Join-Path $root ".runlogs"

New-Item -ItemType Directory -Force $logsDir | Out-Null

$javaHome = "C:\Program Files\Java\jdk-21"
if (-not (Test-Path (Join-Path $javaHome "bin\java.exe"))) {
    throw "Java 21 introuvable dans $javaHome"
}

$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$env:Path"

function Test-Port {
    param([int]$Port)
    try {
        return (Test-NetConnection -ComputerName localhost -Port $Port -WarningAction SilentlyContinue).TcpTestSucceeded
    } catch {
        return $false
    }
}

if (-not (Test-Port 9092)) {
    Write-Host "Kafka n'est pas disponible sur localhost:9092." -ForegroundColor Yellow
    Write-Host "Tu dois démarrer Kafka localement ou laisser le broker Docker déjà lancé." -ForegroundColor Yellow
    exit 1
}

$services = @(
    @{
        Name = "sensor-flux-ws"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 2-sensors\sensor-flux-ws exec:java -Dexec.mainClass=ma.um5.smartcity.sensor.flux.ServeurFluxWS > .runlogs\sensor-flux-ws.log 2>&1'
    },
    @{
        Name = "sensor-poll-rest"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 2-sensors\sensor-poll-rest exec:java -Dexec.mainClass=ma.um5.smartcity.sensor.pollution.ServeurPollutionRest > .runlogs\sensor-poll-rest.log 2>&1'
    },
    @{
        Name = "sensor-camera-rmi"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 2-sensors\sensor-camera-rmi exec:java -Dexec.mainClass=ma.um5.smartcity.sensor.camera.ServeurCameraRMI > .runlogs\sensor-camera-rmi.log 2>&1'
    },
    @{
        Name = "sensor-noise-tcp"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 2-sensors\sensor-noise-tcp exec:java -Dexec.mainClass=ma.um5.smartcity.sensor.noise.ServeurNoiseTCP > .runlogs\sensor-noise-tcp.log 2>&1'
    },
    @{
        Name = "central-orchestrator"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 4-central-service exec:java -Dexec.mainClass=ma.um5.smartcity.central.engine.SmartCityOrchestrator > .runlogs\central-orchestrator.log 2>&1'
    },
    @{
        Name = "web-dashboard-backend"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 3-actuators\traffic-light-controller exec:java -Dexec.mainClass=ma.um5.smartcity.actuator.trafficlight.Dashbord.WebDashboardBackend > .runlogs\web-dashboard-backend.log 2>&1'
    },
    @{
        Name = "traffic-light-consumer"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 3-actuators\traffic-light-controller exec:java -Dexec.mainClass=ma.um5.smartcity.actuator.trafficlight.TrafficLightKafkaConsumer > .runlogs\traffic-light-consumer.log 2>&1'
    },
    @{
        Name = "environment-actuator"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 3-actuators\traffic-light-controller exec:java -Dexec.mainClass=ma.um5.smartcity.actuator.trafficlight.EnvironnementActuator > .runlogs\environment-actuator.log 2>&1'
    },
    @{
        Name = "data-lake-archiver"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 3-actuators\traffic-light-controller exec:java -Dexec.mainClass=ma.um5.smartcity.actuator.trafficlight.storage.DataLakeArchiver > .runlogs\data-lake-archiver.log 2>&1'
    },
    @{
        Name = "traffic-light-rpc"
        Command = 'set JAVA_HOME=C:\Program Files\Java\jdk-21&& set PATH=%JAVA_HOME%\bin;%PATH%&& cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system&& mvn -pl 3-actuators\traffic-light-controller exec:java -Dexec.mainClass=ma.um5.smartcity.actuator.trafficlight.ServeurTrafficLightRPC > .runlogs\traffic-light-rpc.log 2>&1'
    },
    @{
        Name = "smartcity-dashboard"
        Command = 'cd /d C:\Users\yaya1\Desktop\smartcity-traffic-system\smartcity-dashboard&& npm run dev -- --port 5174 > ..\.runlogs\smartcity-dashboard.log 2>&1'
    }
)

foreach ($service in $services) {
    Start-Process cmd.exe -ArgumentList "/c $($service.Command)" | Out-Null
    Start-Sleep -Milliseconds 750
    Write-Host "Demarre: $($service.Name)"
}

Write-Host ""
Write-Host "Lancement termine." -ForegroundColor Green
Write-Host "Dashboard: http://localhost:5174"
Write-Host "Logs: $logsDir"
