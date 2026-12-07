& {
    $ErrorActionPreference = 'Stop'
    $os = [System.Runtime.InteropServices.RuntimeInformation]::OSArchitecture.ToString()
    if ($os -notin @('X64', 'Arm64')) { throw 'Requires x64 Windows or Windows 11 on Arm with x64 emulation.' }
    $asset = 'alarm-cascade-win-x64.zip'
    $url = 'https://github.com/brunnojob/java-offshore-alarm-cascade-correlator/releases/latest/download'
    $temp = Join-Path ([IO.Path]::GetTempPath()) ('alarm-cascade-' + [guid]::NewGuid().ToString('N'))
    $null = New-Item -ItemType Directory -Path $temp
    try {
        $zip = Join-Path $temp $asset
        $checksum = "$zip.sha256"
        Invoke-WebRequest -UseBasicParsing "$url/$asset" -OutFile $zip
        Invoke-WebRequest -UseBasicParsing "$url/$asset.sha256" -OutFile $checksum
        $expected = ((Get-Content -Raw -LiteralPath $checksum).Trim() -split '\s+')[0]
        if ((Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash -ne $expected) {
            throw 'Release checksum verification failed.'
        }
        Expand-Archive -LiteralPath $zip -DestinationPath $temp
        $runArgs = $args
        if ($runArgs.Count -eq 0) { $runArgs = @('--demo') }
        $ansi = [string]($Host.UI.SupportsVirtualTerminal -and -not [Console]::IsOutputRedirected)
        & (Join-Path $temp "runtime/bin/java.exe") "-DalarmCascade.ansi=$($ansi.ToLowerInvariant())" -jar (Join-Path $temp "alarm-cascade.jar") @runArgs
        if ($LASTEXITCODE -ne 0) { throw "Application exited with status $LASTEXITCODE." }
    }
    finally {
        Remove-Item -LiteralPath $temp -Recurse -Force
    }
} @args
