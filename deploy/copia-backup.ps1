<#
DE-1d: copia sul PC i backup della VM con ssh e scp (Windows PowerShell 5.1). Non cancella nulla e non conserva credenziali:
usa la chiave indicata o quella di ssh. Esce con errore se un'impronta non torna, se sulla VM c'e' FALLITO o se l'ultima copia
notturna ha piu' di 36 ore.
  .\deploy\copia-backup.ps1 -Server ubuntu@<indirizzo> -Destinazione D:\bm-backup [-Chiave C:\percorso\chiave]
#>
[CmdletBinding()]
param(
  [Parameter(Mandatory = $true)][ValidatePattern('^[A-Za-z0-9._-]+@[A-Za-z0-9._-]+$')][string]$Server,
  [Parameter(Mandatory = $true)][string]$Destinazione,
  [string]$Chiave,
  [ValidateRange(1, 720)][int]$OreMassime = 36
)
$ErrorActionPreference = 'Stop'
$cartella = '/var/lib/bm/backup'
$nome = '^bm-(notte|manuale|rilascio|cambio|ritorno|ripristino)-[0-9]{8}T[0-9]{6}Z\.tar\.gz$'
$opzioni = @()
if ($Chiave) {
  if (!(Test-Path -LiteralPath $Chiave -PathType Leaf)) { throw "Chiave non trovata: $Chiave" }
  $opzioni = @('-i', $Chiave)
}
$null = New-Item -ItemType Directory -Force -Path $Destinazione
$Destinazione = (Resolve-Path -LiteralPath $Destinazione).ProviderPath

$elenco = @(& ssh @opzioni $Server "ls -1 $cartella")
if ($LASTEXITCODE -ne 0) { throw "ssh non riuscito (codice $LASTEXITCODE)" }
$archivi = @($elenco | Where-Object { $_ -match $nome -and $elenco -contains "$_.sha256" })
$copiati = 0
foreach ($a in $archivi) {
  $finale = Join-Path $Destinazione $a
  if (Test-Path -LiteralPath $finale) { continue }
  $parziale = "$finale.parziale"
  & scp @opzioni -q "${Server}:$cartella/$a" $parziale
  if ($LASTEXITCODE -ne 0) { throw "scp non riuscito per $a" }
  & scp @opzioni -q "${Server}:$cartella/$a.sha256" "$finale.sha256"
  if ($LASTEXITCODE -ne 0) { throw "scp non riuscito per $a.sha256" }
  $attesa = ((Get-Content -LiteralPath "$finale.sha256" -TotalCount 1) -split '\s+')[0]
  $vera = (Get-FileHash -LiteralPath $parziale -Algorithm SHA256).Hash
  if ($vera -ne $attesa) { throw "Impronta diversa: $a (resta $parziale)" }
  Move-Item -LiteralPath $parziale -Destination $finale
  Write-Output "Copiato $a"
  $copiati++
}
Write-Output "$copiati copiati, $($archivi.Count) sulla VM, destinazione $Destinazione"

if ($elenco -contains 'FALLITO') { throw "L'ultimo backup sulla VM e' fallito: leggere $cartella/FALLITO e journalctl -u bm-backup" }
$notti = @($archivi | Where-Object { $_ -match '^bm-notte-' } | Sort-Object)
if ($notti.Count -eq 0) { throw 'Nessuna copia notturna sulla VM' }
$ultima = [DateTime]::ParseExact($notti[-1].Substring(9, 16), "yyyyMMdd'T'HHmmss'Z'", [Globalization.CultureInfo]::InvariantCulture,
  [Globalization.DateTimeStyles]'AssumeUniversal, AdjustToUniversal')
$ore = ([DateTime]::UtcNow - $ultima).TotalHours
if ($ore -gt $OreMassime) { throw ('Ultima copia notturna di {0:N0} ore fa: guardare systemctl status bm-backup.timer' -f $ore) }
