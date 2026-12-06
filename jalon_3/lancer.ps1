param([ValidateSet('diagnostic','build','infra','start','one','test','stop','docker','test-docker','stop-docker')][string]$Action='diagnostic',
      [string]$Module='')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$stage=[int]((Get-Item $PSScriptRoot).Name -replace 'jalon_','')
$state=Join-Path $PSScriptRoot '.execution'
New-Item -ItemType Directory -Force $state | Out-Null
$ports=[ordered]@{'config-server'=8888;'eureka-server'=8761;'service-beneficiaires'=8082;'service-utilisateurs'=8081;'service-astreintes'=8086;'service-alertes'=8083;'service-interventions'=8084;'api-gateway'=8090;'service-notification'=8085}
$modules=@($ports.Keys | Where-Object {Test-Path (Join-Path $_ 'pom.xml')})
function External([string]$Program, [string[]]$Parameters) {
    & $Program @Parameters
    if ($LASTEXITCODE -ne 0) {throw "$Program a échoué (code $LASTEXITCODE)."}
}
function Wait-Api([string]$Url, [int]$Seconds=240) {
    $end=(Get-Date).AddSeconds($Seconds)
    do {
        try { $r=Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 4
              if ($r.StatusCode -eq 200) { return } } catch {}
        Start-Sleep -Seconds 2
    } while ((Get-Date) -lt $end)
    throw "Délai dépassé pour $Url. Consultez .execution et lancez diagnostic."
}
function Build {
    External 'mvn.cmd' @('-B','-ntp','clean','verify')
}
function Check-Port([int]$Port) {
    $tcp=New-Object Net.Sockets.TcpClient
    try {
        $r=$tcp.BeginConnect('127.0.0.1',$Port,$null,$null)
        if (!$r.AsyncWaitHandle.WaitOne(350)) {return $false}
        $tcp.EndConnect($r)
        return $true
    } catch {return $false} finally {$tcp.Dispose()}
}
function Infrastructure {
    if ($stage -ge 5) {
        External 'docker' @('compose','up','-d','rabbitmq','mailpit')
        Wait-Api 'http://localhost:8025/api/v1/info'
        Wait-Api 'http://localhost:15672/'
    }
}
function Start-ServiceJar([string]$Name) {
    if ($Name -notin $modules) {throw "Module inconnu. Choisir parmi $modules"}
    $port=$ports[$Name]
    if (Check-Port $port) {
        Write-Host "Port $port occupé. Vérification de $Name..."
        Wait-Api "http://localhost:$port/actuator/health" 8
        if ($stage -ge 3 -and $Name -notin @('config-server','eureka-server')) {
            $proof=Invoke-RestMethod "http://localhost:$port/preuve/config"
            if ($proof.site -ne "Maison Safran V$stage" -or $proof.mission -ne $Name) {throw "Autre application sur $port"}
        }
        return
    }
    $jar=Join-Path $PSScriptRoot "$Name/target/$Name-$stage.0.jar"
    if (!(Test-Path $jar)) {throw "JAR absent pour $Name. Lancez build."}
    $env:TELE_CONFIG_DIR=Join-Path $PSScriptRoot 'config-repo'
    $env:TELE_DATA_DIR=Join-Path $PSScriptRoot 'data'
    $log=Join-Path $state $Name
    $process=Start-Process java -ArgumentList @('-XX:ActiveProcessorCount=2','-Xms48m','-Xmx240m','-jar',('"' + $jar + '"')) -WorkingDirectory $PSScriptRoot -PassThru -WindowStyle Hidden -RedirectStandardOutput "$log.log" -RedirectStandardError "$log.err"
    Set-Content "$log.pid" $process.Id
    Write-Host "Démarrage de $Name sur $port (PID $($process.Id))"
    Wait-Api "http://localhost:$port/actuator/health"
}
function Stop-ServiceJar([string]$Name) {
    $file=Join-Path $state "$Name.pid"
    if (!(Test-Path $file)) {throw "$Name n'a pas été démarré par le lanceur. Arrêtez-le dans IntelliJ, ou utilisez le mode docker."}
    $ownerId=[int](Get-Content $file)
    $proc=Get-CimInstance Win32_Process -Filter "ProcessId=$ownerId" -ErrorAction SilentlyContinue
    $jar=Join-Path $PSScriptRoot "$Name/target/$Name-$stage.0.jar"
    if ($proc -and $proc.CommandLine.IndexOf($jar,[StringComparison]::OrdinalIgnoreCase) -lt 0) {
        throw "Le PID $ownerId a été réutilisé. Aucun processus arrêté."
    }
    if ($proc) {Stop-Process -Id $ownerId; Wait-Process -Id $ownerId -ErrorAction SilentlyContinue}
    Remove-Item $file
}
function Wait-Routes {
    if ($stage -ge 2) {
        foreach ($path in @('beneficiaries','protocols','interventions','users','shifts')) {
            Wait-Api "http://localhost:8090/api/$path"
        }
    }
}
function Tests([bool]$InDocker) {
    $newman=(Get-Command newman.cmd -ErrorAction Stop).Source
    $logDir=Join-Path $state ('preuves-'+(Get-Date -Format 'yyyyMMdd-HHmmss'))
    New-Item -ItemType Directory -Force $logDir | Out-Null
    $envFile=Join-Path $logDir 'environnement.json'
    '{"name":"Tele-Care","values":[]}' | Set-Content -Encoding Ascii $envFile
    function Collection([string]$Pattern, [string]$ReportName='') {
        $f=Get-ChildItem "postman/$Pattern*.json" | Select-Object -First 1
        if (!$f) {throw "Collection absente : $Pattern"}
        if (!$ReportName) {$ReportName=$f.BaseName}
        $next=Join-Path $logDir 'suivant.json'
        External $newman @('run',$f.FullName,'--environment',$envFile,'--export-environment',$next,'--timeout-request','15000','--reporters','cli,json','--reporter-json-export',(Join-Path $logDir ($ReportName+'.newman.json')))
        Move-Item -Force $next $envFile
    }
    function Pause-App([string]$Name) {
        if ($InDocker) {External 'docker' @('compose','stop',$Name)} else {Stop-ServiceJar $Name}
    }
    function Resume-App([string]$Name) {
        if ($InDocker) {External 'docker' @('compose','start',$Name); Wait-Api "http://localhost:$($ports[$Name])/actuator/health"}
        else {Start-ServiceJar $Name}
    }
    Wait-Routes
    Get-ChildItem 'postman/0*.json' | Sort-Object Name | ForEach-Object {Collection $_.BaseName}
    if ($stage -eq 6) {Collection '04-parcours' '04-parcours-rejeu'}
    if ($stage -ge 5) {
        Pause-App 'service-notification'
        try {Collection '10-'} finally {Resume-App 'service-notification'}
        Collection '11-'
    }
    if ($stage -ge 6) {
        Collection '12-'
        Pause-App 'service-beneficiaires'
        try {Collection '13-'} finally {Resume-App 'service-beneficiaires'}
        Wait-Routes
        Collection '14-'
        Pause-App 'service-utilisateurs'
        try {Collection '15-'} finally {Resume-App 'service-utilisateurs'}
        Wait-Routes
        Collection '16-'
    }
    Write-Host "Rapports de cette exécution : $logDir"
}
function Diagnostic {
    foreach ($cmd in @('java','mvn.cmd','git','docker','newman.cmd')) {
        $found=Get-Command $cmd -ErrorAction SilentlyContinue
        if ($found) {Write-Host "$cmd -> $($found.Source)"} else {Write-Host "$cmd -> absent du PATH"}
    }
    foreach ($name in $modules) {
        $port=$ports[$name]
        if (!(Check-Port $port)) {Write-Host "$name $port : arrêté"; continue}
        try { $h=Invoke-RestMethod "http://localhost:$port/actuator/health" -TimeoutSec 3; Write-Host "$name $port : $($h.status)" }
        catch {Write-Host "$name $port : occupé, contrôle HTTP en échec"}
    }
    if ($stage -ge 5) {
        foreach ($port in @(5672,15672,1025,8025)) {Write-Host "Infrastructure $port accessible : $(Check-Port $port)"}
    }
}
switch ($Action) {
    'diagnostic' {Diagnostic}
    'build' {Build}
    'infra' {Infrastructure}
    'one' {Start-ServiceJar $Module}
    'start' {
        if (@($modules | Where-Object {!(Test-Path "$_/target/$_-$stage.0.jar")}).Count -gt 0) {Build}
        Infrastructure
        foreach ($name in $modules) {Start-ServiceJar $name}
        Wait-Routes
    }
    'test' {Tests $false}
    'stop' {
        [array]::Reverse($modules)
        foreach ($name in $modules) {if (Test-Path (Join-Path $state "$name.pid")) {Stop-ServiceJar $name}}
        if ($stage -ge 5) {External 'docker' @('compose','stop','rabbitmq','mailpit')}
    }
    'docker' {
        if ($stage -lt 5) {throw "Compose complet est proposé en V5 et V6."}
        Build
        External 'docker' @('compose','up','--build','-d','--wait','--wait-timeout','480')
        Wait-Routes
    }
    'test-docker' {Tests $true}
    'stop-docker' {External 'docker' @('compose','down')}
}
