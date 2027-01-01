$g1Path = "g1gc.log"
$zgcPath = "zgc.log"

New-Item -ItemType Directory `
    -Path "results" `
    -Force | Out-Null

# G1 Pauses - Example log line
# GC(0) Pause Young (Normal) (G1 Evacuation Pause) 35M->3M(66M) 2.456ms
# GC ID, pause type, heap usage before GC, heap usage after GC, total committed heap capacity, pause duration
$g1 = Get-Content $g1Path | ForEach-Object {
    if ($_ -match ('GC\((\d+)\) (Pause .+?) (\d+)M->(\d+)M\((\d+)M\) ([\d.]+)ms$')) {
        [PSCustomObject]@{
            GC_ID        = [int]$Matches[1]
            PauseType    = $Matches[2]
            Before_MiB   = [int]$Matches[3]
            After_MiB    = [int]$Matches[4]
            Capacity_MiB = [int]$Matches[5]
            PauseMs      = [double]::Parse(
                $Matches[6], 
                [cultureinfo]::InvariantCulture
            )
        }
    }
}

$g1 | Export-Csv "results/g1-pauses.csv" -NoTypeInformation

# ZGC Pauses - Example log lines
# GC(1) Y: Pause Mark Start (Major) 0.007ms
# GC(5) y: Pause Relocate Start 0.005ms
# GC(17) O: Pause Relocate Start 0.004ms
# GC ID, Young/Old Generation, Pause Phase, Pause Duration 
$zgc = Get-Content $zgcPath | ForEach-Object {
    if ($_ -match ('GC\((\d+)\) ([YyOo]): (Pause .+?) ([\d.]+)ms$')) {
        [PSCustomObject]@{
            GC_ID      = [int]$Matches[1]
            Generation = $Matches[2].ToUpper()
            PausePhase = $Matches[3]
            PauseMs    = [double]::Parse(
                $Matches[4],
                [cultureinfo]::InvariantCulture
            )
        }
    }
}

$zgc | Export-Csv "results/zgc-pauses.csv" -NoTypeInformation

# ZGC Concurrent Garbage Collection Cycles - Example Logs 
# GC(0) Major Collection (Warmup) 26M(10%)->30M(12%) 0.005s
# GC ID, Major/Minor Collection (Major collects both Young and Old generations, while Minor collects only Young generation)
# Heap usage before -> after, the total cycle wall-clock time 
# Why heap usage went up?
# Because ZGC runs concurrently while the program keeps running and allocating new objects 
# during startup, the app allocated slightly more memory during those 5 milliseconds than ZGC reclaimed
$zgcCycles = Get-Content $zgcPath | ForEach-Object {
    if ($_ -match ('GC\((\d+)\) (Major|Minor) Collection \(([^)]+)\) (\d+)M\(\d+%\)->(\d+)M\(\d+%\) ([\d.]+)s$')) {
        [PSCustomObject]@{
            GC_ID          = [int]$Matches[1]
            CollectionType = $Matches[2]
            Reason         = $Matches[3]
            Before_MiB     = [int]$Matches[4]
            After_MiB      = [int]$Matches[5]
            DurationMs     = 1000 * [double]::Parse(
                $Matches[6],
                [cultureinfo]::InvariantCulture 
            )
        }
    }
}

$zgcCycles | Export-Csv "results/zgc-cycles.csv" -NoTypeInformation

Write-Host "`n=== G1 ==="
$g1 | Measure-Object -Property PauseMs `
    -Average -Maximum -Minimum -Sum | Format-List Count, Average, Maximum, Minimum, Sum

Write-Host "`n=== ZGC STW Phases ==="
$zgc | Measure-Object -Property PauseMs `
    -Average -Maximum -Minimum -Sum | Format-List Count, Average, Maximum, Minimum, Sum

Write-Host "`n=== ZGC Collection Cycles ==="
$zgcCycles | Group-Object CollectionType | Select-Object Name, Count
Format-Table -AutoSize