$ports = 8081, 8082, 1099, 8083, 8888, 9090, 9092, 5174

foreach ($port in $ports) {
    $ok = $false
    try {
        $ok = (Test-NetConnection -ComputerName localhost -Port $port -WarningAction SilentlyContinue).TcpTestSucceeded
    } catch {
        $ok = $false
    }

    [PSCustomObject]@{
        Port = $port
        Listening = $ok
    }
}
