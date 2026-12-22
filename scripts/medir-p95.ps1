# Mide p95 de GET /api/v1/giros con 50 usuarios simultaneos.
# Cada trabajador crea su HttpClient. El backend debe estar en el puerto 8080.

$ErrorActionPreference = 'Stop'
$url = 'http://localhost:8080/api/v1/giros?page=0&size=10'
$concurrency = 50
$requestsPerWorker = 20

$script = {
    param($url, $n)
    Add-Type -AssemblyName System.Net.Http
    $client = [System.Net.Http.HttpClient]::new()
    $client.Timeout = [TimeSpan]::FromSeconds(10)
    $client.DefaultRequestHeaders.Add('X-Cliente-Id', 'CL-01')
    $times = New-Object System.Collections.Generic.List[double]
    for ($i = 0; $i -lt $n; $i++) {
        $sw = [System.Diagnostics.Stopwatch]::StartNew()
        try {
            $response = $client.GetAsync($url).GetAwaiter().GetResult()
            $null = $response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
            $sw.Stop()
            if ([int]$response.StatusCode -eq 200) {
                $times.Add($sw.Elapsed.TotalMilliseconds)
            }
        } catch {
            $sw.Stop()
        }
    }
    $client.Dispose()
    $times
}

$runspacePool = [runspacefactory]::CreateRunspacePool(1, $concurrency)
$runspacePool.Open()
$workers = @()
1..$concurrency | ForEach-Object {
    $ps = [powershell]::Create()
    $ps.RunspacePool = $runspacePool
    [void]$ps.AddScript($script).AddArgument($url).AddArgument($requestsPerWorker)
    $workers += [pscustomobject]@{ Pipe = $ps; Handle = $ps.BeginInvoke() }
}

$ok = New-Object System.Collections.Generic.List[double]
foreach ($worker in $workers) {
    $result = $worker.Pipe.EndInvoke($worker.Handle)
    foreach ($value in $result) {
        foreach ($ms in $value) { $ok.Add([double]$ms) }
    }
    $worker.Pipe.Dispose()
}
$runspacePool.Close()

if ($ok.Count -eq 0) {
    throw 'Ninguna peticion exitosa. Esta el backend en el puerto 8080?'
}

$sorted = $ok | Sort-Object
$index = [Math]::Min($sorted.Count - 1, [Math]::Ceiling($sorted.Count * 0.95) - 1)
$p95 = [Math]::Round($sorted[$index], 1)
$avg = [Math]::Round(($sorted | Measure-Object -Average).Average, 1)
Write-Host "peticiones_ok=$($sorted.Count) promedio_ms=$avg p95_ms=$p95"
if ($p95 -lt 300) {
    Write-Host 'Resultado: p95 menor a 300 ms.'
} else {
    Write-Host 'Resultado: p95 no cumple 300 ms.'
}
