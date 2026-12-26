$ErrorActionPreference = 'Continue'

$RootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ToolsDir = Join-Path $RootDir '.tools'

# Stop portable Tomcat if present
$catalinaHome = Join-Path $ToolsDir 'tomcat\apache-tomcat-10.1.63'
$catalinaBat = Join-Path $catalinaHome 'bin\catalina.bat'
if (Test-Path $catalinaBat) {
    $jdkDir = $null
    $localJdkRoot = Join-Path $ToolsDir 'jdk'
    if (Test-Path $localJdkRoot) {
        $jdkDir = (Get-ChildItem -Path $localJdkRoot -Directory | Select-Object -First 1 -ExpandProperty FullName)
    }
    if (-not $jdkDir) {
        foreach ($base in @('C:\Program Files\Microsoft', 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java')) {
            if (Test-Path $base) {
                $jdkDir = (Get-ChildItem -Path $base -Directory -Filter '*17*' | Select-Object -First 1 -ExpandProperty FullName)
                if ($jdkDir) { break }
            }
        }
    }
    if (-not $jdkDir -and $env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
        $jdkDir = $env:JAVA_HOME
    }
    if ($jdkDir) {
        $env:JAVA_HOME = $jdkDir
        $env:JRE_HOME = $jdkDir
    }
    $env:CATALINA_HOME = $catalinaHome
    $env:CATALINA_BASE = $catalinaHome
    Write-Host '[stop] Stopping portable Tomcat 10.1 ...'
    & $catalinaBat stop | Out-Null
} else {
    Write-Host '[skip] Portable Tomcat not found.'
}

# Stop portable MySQL only if its mysqld.exe process is running from .tools\
$mysqlHome = Join-Path $ToolsDir 'mysql\mysql-8.0.46-winx64'
$mysqlAdmin = Join-Path $mysqlHome 'bin\mysqladmin.exe'
$portableMysqld = Join-Path $mysqlHome 'bin\mysqld.exe'
$runningPortable = Get-Process -Name mysqld -ErrorAction SilentlyContinue |
    Where-Object { $_.Path -eq $portableMysqld }

if ($runningPortable -and (Test-Path $mysqlAdmin)) {
    $mysqlPort = 3306
    $myIni = Join-Path $ToolsDir 'mysql\my.ini'
    if (Test-Path $myIni) {
        $match = Select-String -Path $myIni -Pattern '^\s*port\s*=\s*(\d+)' | Select-Object -First 1
        if ($match) { $mysqlPort = [int]$match.Matches[0].Groups[1].Value }
    }
    Write-Host "[stop] Stopping portable MySQL 8 (port $mysqlPort) ..."
    & $mysqlAdmin -h 127.0.0.1 -P $mysqlPort -u root shutdown | Out-Null
} else {
    Write-Host '[skip] Portable MySQL is not running.'
}

Write-Host '[ok] Done.'
