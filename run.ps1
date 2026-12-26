param(
    [switch]$Rebuild,
    [switch]$NoBrowser
)

$ErrorActionPreference = 'Stop'

# Portable official archives (downloaded only into .tools/, never installed globally)
$JDK_URL    = 'https://aka.ms/download-jdk/microsoft-jdk-17-windows-x64.zip'
$MAVEN_URL  = 'https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip'
$TOMCAT_URL = 'https://archive.apache.org/dist/tomcat/tomcat-10/v10.1.63/bin/apache-tomcat-10.1.63-windows-x64.zip'
$MYSQL_URL  = 'https://cdn.mysql.com/Downloads/MySQL-8.0/mysql-8.0.46-winx64.zip'

$RootDir     = Split-Path -Parent $MyInvocation.MyCommand.Path
$ToolsDir    = Join-Path $RootDir '.tools'
$DownloadDir = Join-Path $ToolsDir 'downloads'
$AppContext  = 'student-management-system'
$AppUrl      = "http://localhost:8080/$AppContext/login"

Add-Type -AssemblyName System.IO.Compression.FileSystem

function Test-PortOpen {
    param([string]$HostName = '127.0.0.1', [int]$Port)
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $async = $client.BeginConnect($HostName, $Port, $null, $null)
        if ($async.AsyncWaitHandle.WaitOne(800, $false)) {
            $client.EndConnect($async)
            return $true
        }
        return $false
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Download-And-Extract {
    param(
        [string]$Label,
        [string]$Url,
        [string]$ZipName,
        [string]$DestDir
    )
    New-Item -ItemType Directory -Path $DownloadDir -Force | Out-Null
    $zipPath = Join-Path $DownloadDir $ZipName

    Write-Host "[setup] Downloading $Label ..."
    if (Get-Command curl.exe -ErrorAction SilentlyContinue) {
        & curl.exe -fSL --retry 2 --output $zipPath $Url
        if ($LASTEXITCODE -ne 0) {
            throw "Failed to download $Label from $Url"
        }
    } else {
        $prevPref = $ProgressPreference
        $ProgressPreference = 'SilentlyContinue'
        try {
            Invoke-WebRequest -Uri $Url -OutFile $zipPath -UseBasicParsing
        } finally {
            $ProgressPreference = $prevPref
        }
    }

    Write-Host "[setup] Extracting $Label ..."
    if (Test-Path $DestDir) {
        Remove-Item -Path $DestDir -Recurse -Force
    }
    New-Item -ItemType Directory -Path $DestDir -Force | Out-Null
    [System.IO.Compression.ZipFile]::ExtractToDirectory($zipPath, $DestDir)
    Remove-Item -Path $zipPath -Force -ErrorAction SilentlyContinue
}

function Find-Jdk17 {
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
    $localJdkRoot = Join-Path $ToolsDir 'jdk'
    if (Test-Path $localJdkRoot) {
        $candidates += (Get-ChildItem -Path $localJdkRoot -Directory | Select-Object -ExpandProperty FullName)
    }
    foreach ($base in @('C:\Program Files\Microsoft', 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java')) {
        if (Test-Path $base) {
            $candidates += (Get-ChildItem -Path $base -Directory -Filter '*17*' | Select-Object -ExpandProperty FullName)
        }
    }

    foreach ($dir in ($candidates | Select-Object -Unique)) {
        $javac = Join-Path $dir 'bin\javac.exe'
        if (Test-Path $javac) {
            $verOut = (& $javac -version 2>&1) | Out-String
            if ($verOut -match '\bjavac\s+17\.') {
                return $dir
            }
        }
    }
    return $null
}

function Ensure-Jdk17 {
    $found = Find-Jdk17
    if ($found) {
        Write-Host "[ok] JDK 17: $found"
        return $found
    }
    $jdkDest = Join-Path $ToolsDir 'jdk'
    Download-And-Extract -Label 'Microsoft OpenJDK 17' -Url $JDK_URL -ZipName 'jdk17.zip' -DestDir $jdkDest
    $found = Find-Jdk17
    if (-not $found) {
        throw "JDK 17 extracted to $jdkDest but bin\javac.exe was not found."
    }
    Write-Host "[ok] JDK 17: $found"
    return $found
}

function Ensure-Maven {
    $globalMvn = Get-Command mvn.cmd -ErrorAction SilentlyContinue
    if ($globalMvn) {
        Write-Host "[ok] Maven: $($globalMvn.Source)"
        return $globalMvn.Source
    }
    $mvnDir = Join-Path $ToolsDir 'maven'
    $mvnExe = Join-Path $mvnDir 'apache-maven-3.9.9\bin\mvn.cmd'
    if (-not (Test-Path $mvnExe)) {
        Download-And-Extract -Label 'Apache Maven 3.9.9' -Url $MAVEN_URL -ZipName 'maven.zip' -DestDir $mvnDir
    }
    if (-not (Test-Path $mvnExe)) {
        throw "Maven extracted, but $mvnExe was not found."
    }
    Write-Host "[ok] Maven: $mvnExe"
    return $mvnExe
}

function Find-MySqlClient {
    $global = Get-Command mysql.exe -ErrorAction SilentlyContinue
    if ($global) { return $global.Source }
    $portable = Join-Path $ToolsDir 'mysql\mysql-8.0.46-winx64\bin\mysql.exe'
    if (Test-Path $portable) { return $portable }
    foreach ($base in @('C:\Program Files\MySQL', 'C:\Program Files (x86)\MySQL')) {
        if (Test-Path $base) {
            $match = Get-ChildItem -Path $base -Recurse -Filter 'mysql.exe' -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($match) { return $match.FullName }
        }
    }
    return $null
}

function Ensure-MySqlClient {
    $client = Find-MySqlClient
    if ($client) { return $client }
    $mysqlDest = Join-Path $ToolsDir 'mysql'
    Download-And-Extract -Label 'MySQL 8.0.46 (portable)' -Url $MYSQL_URL -ZipName 'mysql8.zip' -DestDir $mysqlDest
    $client = Find-MySqlClient
    if (-not $client) { throw 'MySQL extracted, but mysql.exe was not found.' }
    return $client
}

function Invoke-MySql {
    param(
        [string]$MysqlExe,
        [int]$Port = 3306,
        [string]$Password,
        [string]$Query,
        [string]$Database = '',
        [string]$SqlFile = ''
    )
    $prevPwd = $env:MYSQL_PWD
    try {
        if ($Password -ne '') {
            $env:MYSQL_PWD = $Password
        } else {
            Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
        }

        $mysqlArgs = @('-h', '127.0.0.1', '-P', "$Port", '-u', 'root', '--batch', '--skip-column-names')
        if ($Database -ne '') { $mysqlArgs += $Database }

        if ($SqlFile -ne '') {
            $prevOutEnc = $OutputEncoding
            $OutputEncoding = New-Object System.Text.UTF8Encoding($false)
            try {
                $content = [System.IO.File]::ReadAllText($SqlFile, [System.Text.Encoding]::UTF8)
                $content | & $MysqlExe --default-character-set=utf8mb4 @mysqlArgs | Out-Null
            } finally {
                $OutputEncoding = $prevOutEnc
            }
        } else {
            $mysqlArgs += @('-e', $Query)
            & $MysqlExe @mysqlArgs | Out-Null
        }
        return $LASTEXITCODE
    } finally {
        if ($null -eq $prevPwd) {
            Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
        } else {
            $env:MYSQL_PWD = $prevPwd
        }
    }
}

function Invoke-MySqlScalar {
    param(
        [string]$MysqlExe,
        [int]$Port = 3306,
        [string]$Password,
        [string]$Query
    )
    $prevPwd = $env:MYSQL_PWD
    try {
        if ($Password -ne '') {
            $env:MYSQL_PWD = $Password
        } else {
            Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
        }
        $out = & $MysqlExe -h 127.0.0.1 -P $Port -u root --batch --skip-column-names -e $Query 2>$null
        if ($LASTEXITCODE -ne 0) {
            return $null
        }
        return ("$out").Trim()
    } finally {
        if ($null -eq $prevPwd) {
            Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
        } else {
            $env:MYSQL_PWD = $prevPwd
        }
    }
}

function Get-PortableMySqlPort {
    param([string]$MyIniPath)
    if (Test-Path $MyIniPath) {
        $match = Select-String -Path $MyIniPath -Pattern '^\s*port\s*=\s*(\d+)' | Select-Object -First 1
        if ($match) {
            return [int]$match.Matches[0].Groups[1].Value
        }
    }
    return 3306
}

function Ensure-MySqlRunningAndInitialized {
    $mysqlUser = 'root'
    $mysqlPassword = ''
    $mysqlPort = 3306
    $mysqlDir = Join-Path $ToolsDir 'mysql'
    $mysqlHome = Join-Path $mysqlDir 'mysql-8.0.46-winx64'
    $mysqldExe = Join-Path $mysqlHome 'bin\mysqld.exe'
    $dataDir = Join-Path $mysqlDir 'data'
    $myIni = Join-Path $mysqlDir 'my.ini'
    $mysqlLog = Join-Path $mysqlDir 'mysqld.log'

    $usePortable = $false
    $existingPortablePort = Get-PortableMySqlPort -MyIniPath $myIni

    if ((Test-Path $myIni) -and (Test-Path $mysqldExe) -and (Test-PortOpen -Port $existingPortablePort)) {
        $mysqlExe = Join-Path $mysqlHome 'bin\mysql.exe'
        if ((Invoke-MySql -MysqlExe $mysqlExe -Port $existingPortablePort -Password '' -Query 'SELECT 1' 2>$null) -eq 0) {
            $mysqlPort = $existingPortablePort
            Write-Host "[ok] Portable MySQL already running on 127.0.0.1:$mysqlPort"
        }
    } elseif ((Test-Path $myIni) -and (Test-Path $mysqldExe) -and ($existingPortablePort -ne 3306)) {
        $mysqlPort = $existingPortablePort
        $usePortable = $true
        Write-Host "[ok] Reusing portable MySQL configuration on port $mysqlPort"
    } elseif (Test-PortOpen -Port 3306) {
        Write-Host '[ok] Found existing MySQL listening on 127.0.0.1:3306'
        $mysqlExe = Ensure-MySqlClient
        $code = Invoke-MySql -MysqlExe $mysqlExe -Port 3306 -Password '' -Query 'SELECT 1' 2>$null
        if ($code -ne 0) {
            Write-Host ''
            Write-Host 'Existing MySQL on port 3306 requires a root password.'
            Write-Host 'Press ENTER with it blank to instead run a separate portable MySQL on port 3307 (no password needed).'
            $sec = Read-Host -Prompt 'Root password for port 3306 (or Enter to use portable MySQL on 3307)' -AsSecureString
            $bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($sec)
            try {
                $mysqlPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
            } finally {
                [System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
            }
            if ($mysqlPassword -eq '') {
                $mysqlPort = 3307
                $usePortable = $true
            } else {
                $code = Invoke-MySql -MysqlExe $mysqlExe -Port 3306 -Password $mysqlPassword -Query 'SELECT 1'
                if ($code -ne 0) {
                    throw 'Could not authenticate to MySQL on 127.0.0.1:3306 as root.'
                }
            }
        }
    } else {
        $usePortable = $true
    }

    if ($usePortable) {
        if ($mysqlPort -eq 3307 -and (Test-PortOpen -Port 3307)) {
            $mysqlExe = Join-Path $mysqlHome 'bin\mysql.exe'
            if ((Test-Path $mysqlExe) -and (Invoke-MySql -MysqlExe $mysqlExe -Port 3307 -Password '' -Query 'SELECT 1' 2>$null) -eq 0) {
                Write-Host '[ok] Portable MySQL already running on 127.0.0.1:3307'
                $usePortable = $false
            } else {
                throw 'Port 3307 is also in use. Free port 3307 or provide the MySQL root password for port 3306.'
            }
        }
    }

    if ($usePortable) {
        if (-not (Test-Path $mysqldExe)) {
            Download-And-Extract -Label 'MySQL 8.0.46 (portable)' -Url $MYSQL_URL -ZipName 'mysql8.zip' -DestDir $mysqlDir
        }
        $mysqlExe = Join-Path $mysqlHome 'bin\mysql.exe'

        $iniBase = $mysqlHome.Replace('\', '/')
        $iniData = $dataDir.Replace('\', '/')
        $iniText = @"
[mysqld]
basedir=$iniBase
datadir=$iniData
port=$mysqlPort
bind-address=127.0.0.1
mysqlx=OFF
character-set-server=utf8mb4
collation-server=utf8mb4_unicode_ci
"@
        [System.IO.File]::WriteAllText($myIni, $iniText, (New-Object System.Text.UTF8Encoding($false)))

        if (-not (Test-Path (Join-Path $dataDir 'mysql'))) {
            Write-Host '[setup] Initializing portable MySQL data directory (first run only) ...'
            if (Test-Path $dataDir) { Remove-Item -Path $dataDir -Recurse -Force }
            New-Item -ItemType Directory -Path $dataDir -Force | Out-Null
            & $mysqldExe "--defaults-file=$myIni" --initialize-insecure --console
            if ($LASTEXITCODE -ne 0) {
                throw 'Portable MySQL initialization failed.'
            }
        }

        Write-Host "[start] Starting portable MySQL 8 on 127.0.0.1:$mysqlPort ..."
        Start-Process -FilePath $mysqldExe `
            -ArgumentList @("--defaults-file=$myIni", "--log-error=$mysqlLog") `
            -WindowStyle Hidden | Out-Null

        $ready = $false
        for ($i = 0; $i -lt 45; $i++) {
            if (Test-PortOpen -Port $mysqlPort) {
                if ((Invoke-MySql -MysqlExe $mysqlExe -Port $mysqlPort -Password '' -Query 'SELECT 1' 2>$null) -eq 0) {
                    $ready = $true
                    break
                }
            }
            Start-Sleep -Seconds 1
        }
        if (-not $ready) {
            throw "MySQL did not become ready on port $mysqlPort within 45 seconds. Check $mysqlLog"
        }
        Write-Host "[ok] Portable MySQL 8 is ready on 127.0.0.1:$mysqlPort."
    }

    # Import backup.sql if present, else schema.sql + sample_data.sql, only when attendance table is not present yet.
    $countLine = Invoke-MySqlScalar -MysqlExe $mysqlExe -Port $mysqlPort -Password $mysqlPassword `
        -Query "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='student_management' AND table_name='attendance';"
    if ($countLine -ne '1') {
        $backupPath = Join-Path $RootDir 'sql\backup.sql'
        if (Test-Path $backupPath) {
            Write-Host '[setup] Importing full database snapshot sql/backup.sql ...'
            if ((Invoke-MySql -MysqlExe $mysqlExe -Port $mysqlPort -Password $mysqlPassword -SqlFile $backupPath) -ne 0) {
                throw 'Failed to import sql/backup.sql.'
            }
            Write-Host '[ok] Database restored from sql/backup.sql.'
        } else {
            Write-Host '[setup] Importing sql/schema.sql and sql/sample_data.sql ...'
            $schemaPath = Join-Path $RootDir 'sql\schema.sql'
            $samplePath = Join-Path $RootDir 'sql\sample_data.sql'
            if ((Invoke-MySql -MysqlExe $mysqlExe -Port $mysqlPort -Password $mysqlPassword -SqlFile $schemaPath) -ne 0) {
                throw 'Failed to import sql/schema.sql.'
            }
            if ((Invoke-MySql -MysqlExe $mysqlExe -Port $mysqlPort -Password $mysqlPassword -SqlFile $samplePath) -ne 0) {
                throw 'Failed to import sql/sample_data.sql.'
            }
            Write-Host '[ok] Database schema and sample data imported.'
        }
    } else {
        Write-Host '[ok] Database student_management already initialized.'
    }

    return @{
        Username = $mysqlUser
        Password = $mysqlPassword
        Port     = $mysqlPort
    }
}

function Ensure-WarBuilt {
    param([string]$JdkHome, [string]$MvnExe)
    $warPath = Join-Path $RootDir "target\$AppContext.war"
    $needsBuild = $Rebuild.IsPresent -or (-not (Test-Path $warPath))

    if (-not $needsBuild) {
        $warTime = (Get-Item $warPath).LastWriteTimeUtc
        $newestSrc = Get-ChildItem -Path (Join-Path $RootDir 'src'), (Join-Path $RootDir 'pom.xml') -Recurse -File |
            Sort-Object LastWriteTimeUtc -Descending | Select-Object -First 1
        if ($newestSrc -and $newestSrc.LastWriteTimeUtc -gt $warTime) {
            $needsBuild = $true
        }
    }

    if ($needsBuild) {
        Write-Host '[build] Building WAR with Maven (first run downloads Maven dependencies) ...'
        $env:JAVA_HOME = $JdkHome
        $env:Path = "$JdkHome\bin;$env:Path"
        & $MvnExe -f (Join-Path $RootDir 'pom.xml') package -DskipTests -B
        if ($LASTEXITCODE -ne 0) {
            throw 'Maven build failed.'
        }
    } else {
        Write-Host "[ok] WAR is up to date: $warPath"
    }
    return $warPath
}

function Ensure-TomcatAndDeploy {
    param(
        [string]$JdkHome,
        [string]$WarPath,
        [hashtable]$DbCreds
    )
    $tomcatRoot = Join-Path $ToolsDir 'tomcat'
    $catalinaHome = Join-Path $tomcatRoot 'apache-tomcat-10.1.63'
    $catalinaBat = Join-Path $catalinaHome 'bin\catalina.bat'
    if (-not (Test-Path $catalinaBat)) {
        Download-And-Extract -Label 'Apache Tomcat 10.1.63' -Url $TOMCAT_URL -ZipName 'tomcat10.zip' -DestDir $tomcatRoot
    }
    if (-not (Test-Path $catalinaBat)) {
        throw "Tomcat extracted, but $catalinaBat was not found."
    }

    $webappDir = Join-Path $catalinaHome "webapps\$AppContext"
    if (Test-PortOpen -Port 8080) {
        try {
            $probe = Invoke-WebRequest -Uri $AppUrl -UseBasicParsing -TimeoutSec 4
            if ($probe.StatusCode -eq 200) {
                Write-Host "[ok] CampusSMS is already running at $AppUrl"
                return
            }
        } catch {
            throw 'Port 8080 is already in use by another process. Stop it and run again.'
        }
        throw 'Port 8080 is already in use by another process. Stop it and run again.'
    }

    Write-Host '[deploy] Extracting WAR into portable Tomcat ...'
    if (Test-Path $webappDir) {
        Remove-Item -Path $webappDir -Recurse -Force
    }
    [System.IO.Compression.ZipFile]::ExtractToDirectory($WarPath, $webappDir)

    # Patch only the deployed copy's db.properties (repo file stays CHANGE_ME).
    # Escape '$' so passwords containing '$' are not treated as regex backreferences.
    $deployedProps = Join-Path $webappDir 'WEB-INF\classes\db.properties'
    $safeUser = $DbCreds.Username.Replace('$', '$$')
    $safePass = $DbCreds.Password.Replace('$', '$$')
    $propsText = [System.IO.File]::ReadAllText((Join-Path $RootDir 'src\main\resources\db.properties'))
    $propsText = $propsText -replace 'localhost:3306', "localhost:$($DbCreds.Port)"
    $propsText = $propsText -replace 'db\.username=.*', "db.username=$safeUser"
    $propsText = $propsText -replace 'db\.password=.*', "db.password=$safePass"
    [System.IO.File]::WriteAllText($deployedProps, $propsText, (New-Object System.Text.UTF8Encoding($false)))

    Write-Host '[start] Starting portable Tomcat 10.1 on http://localhost:8080 ...'
    $env:JAVA_HOME = $JdkHome
    $env:JRE_HOME = $JdkHome
    $env:CATALINA_HOME = $catalinaHome
    $env:CATALINA_BASE = $catalinaHome
    Start-Process -FilePath $catalinaBat -ArgumentList @('start') -WorkingDirectory (Join-Path $catalinaHome 'bin') -WindowStyle Hidden | Out-Null

    $ready = $false
    for ($i = 0; $i -lt 45; $i++) {
        try {
            $resp = Invoke-WebRequest -Uri $AppUrl -UseBasicParsing -TimeoutSec 3
            if ($resp.StatusCode -eq 200) {
                $ready = $true
                break
            }
        } catch {
            # Still starting up
        }
        Start-Sleep -Seconds 1
    }
    if (-not $ready) {
        throw "Tomcat did not serve $AppUrl within 45 seconds. Check $catalinaHome\logs\"
    }
    Write-Host "[ok] Application ready at $AppUrl"
}

Write-Host '=== CampusSMS Student Management System Launcher ==='
Write-Host 'Downloads portable tools into .tools\ only (no global installs).'
Write-Host ''

$jdkHome = Ensure-Jdk17
$mvnExe  = Ensure-Maven
$dbCreds = Ensure-MySqlRunningAndInitialized
$warPath = Ensure-WarBuilt -JdkHome $jdkHome -MvnExe $mvnExe
Ensure-TomcatAndDeploy -JdkHome $jdkHome -WarPath $warPath -DbCreds $dbCreds

Write-Host ''
Write-Host '======================================================'
Write-Host "  App URL : $AppUrl"
Write-Host '  Admin   : admin   / Admin@123'
Write-Host '  Student : aarav01 / Student@123  (or priya02, rohan03, meera04, alexj05)'
Write-Host '  Stop    : Run stop.bat (stops portable Tomcat + MySQL)'
Write-Host '======================================================'

if (-not $NoBrowser) {
    Start-Process $AppUrl | Out-Null
}
