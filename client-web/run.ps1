param([ValidateSet('Install','Test','Build','Dev','Serve','Physical','Verify','VerifyModes','VerifyLifecycle','VerifyFfa','VerifyDecks','VerifyPublic','VerifyProfile','VerifyResolution','VerifyAim','VerifyLayout','VerifyOutcomeAudio','VerifyAll','Size','Atlas','CareerAssets','VerifyCareers','CareerBench')][string]$Task='Build',[switch]$Offline,[switch]$Quick,[switch]$ReuseJar,[switch]$ReuseClient,[string]$Measures,[string]$Only,[string]$Publish,[ValidateRange(0,8)][int]$Parallel=0,[string]$Split,[string]$Solo,[switch]$Careers)
$ErrorActionPreference='Stop'
$repo=Split-Path $PSScriptRoot -Parent
# Same isolated Node runtime as C0 (./client-c0/run.ps1 -Task Bootstrap); separate dependencies.
$runtime=Join-Path $repo '.tools/client-c0/node-v24.13.0-win-x64'
$cache=Join-Path $repo '.tools/client-c0/npm-cache'
if(!(Test-Path -LiteralPath "$runtime/node.exe")){throw 'Prima predisporre Node: ./client-c0/run.ps1 -Task Bootstrap'}
$savedWebPath=$env:Path
$savedCareers=$env:BM_CAREERS
if(($Careers -and $Task -in @('Build','Serve')) -or $Task -in @('VerifyCareers','CareerBench')){$env:BM_CAREERS='1'}
$env:Path="$runtime;$savedWebPath"
Push-Location $PSScriptRoot
try {
  switch($Task){
    'Install' {$a=@('ci','--cache',$cache,'--no-audit','--no-fund');if($Offline){$a+='--offline'};& npm @a}
    'Test' {& npm run test}
    'Build' {& npm run build}
    'Dev' {& npm run start}
    'Serve' {
      if($Careers){& npm run build}
      if(!$Careers -or $LASTEXITCODE -eq 0){& npm run serve}
    }
    # Build, then serve on the private LAN address with an access code (iPhone test).
    'Physical' {& npm run build;if($LASTEXITCODE -eq 0){$saved=$env:BM_LAN;if(!$env:BM_LAN){$env:BM_LAN='lan'};try{& npm run serve}finally{$env:BM_LAN=$saved}}}
    'Verify' {& npm run verify}
    'VerifyModes' {& npm run verify:modes}
    # Starts and stops its own server on a temporary database (D12): port 8080 must be free.
    'VerifyLifecycle' {& npm run verify:lifecycle}
    # C2b-3: five-seat FFA on its own temporary server, like VerifyLifecycle (port 8080 free, Serve running).
    'VerifyFfa' {& npm run verify:ffa}
    # C2b-4: catalog, decks and open 1vCom with devAlice on its own temporary server (port 8080 free, Serve running).
    'VerifyDecks' {& npm run verify:decks}
    # C2b-5: home, rules and sign-up on its own temporary server (port 8080 free, Serve running); stops it for the last scenario.
    'VerifyPublic' {& npm run verify:public}
    # C2b-6: profile, admin panel (synthetic ADMIN, HTTP Basic from environment variables), error reports and tools on its own temporary server.
    'VerifyProfile' {& npm run verify:profile}
    # C3-1: resolution facts on real games (quick 1vCom, FFA, turn jump, open 1vCom with synthetic decks) on its own temporary server; BM_RECORD=1 rewrites the unit-test views.
    'VerifyResolution' {& npm run verify:resolution}
    # C3-3: aim arrows (number, destination, locked choice, FFA, reduced motion, drag performance) on its own temporary server (port 8080 free, Serve running).
    'VerifyAim' {& npm run verify:aim}
    # C3-L: table geometry (own character larger, own piles in the middle, sizes, overlaps, close-ups) in the duel and the five-seat FFA on its own temporary server (port 8080 free, Serve running).
    'VerifyLayout' {& npm run verify:layout}
    # C4-7-bis: outcome sound on quick 1v1 games (devAlice and devBob, a win and a loss per game) on its own temporary server (port 8080 free, Serve running); sounds counted only with the audio probe (README).
    'VerifyOutcomeAudio' {& npm run verify:outcome-audio}
    # C4-1 (O23): whole verification in one launch, in series, on a rebuilt jar; see README «Lancio unico».
    # -Quick: reduced scenarios, one measure, NOT equivalent to the consolidation. -ReuseJar / -ReuseClient: declared, not rebuilt/not mine.
    # -Measures 1366x768,844x390  -Only verify,modes,...  -Publish docs/reports/<dir> (copies evidence only after a complete green run).
    # C4-1c: -Parallel 4 -Split 'resolution,ffa' [-Solo 'aim,layout']; N>4 is declared, never published.
    # Default includes 1920x1080 for Verify and VerifyLayout only. Split parts time out after 15 min (BM_PART_TIMEOUT_MIN).
    'VerifyAll' {$a=@();if($Quick){$a+='--quick'};if($ReuseJar){$a+='--reuse-jar'};if($ReuseClient){$a+='--reuse-client'};if($Measures){$a+="--measures=$Measures"};if($Only){$a+="--only=$Only"};if($Publish){$a+="--publish=$Publish"};if($Parallel -gt 0){$a+="--parallel=$Parallel"};if($Split){$a+="--split=$Split"};if($Solo){$a+="--solo=$Solo"};& npm run verify:all -- @a}
    'Size' {& npm run size}
    'Atlas' {& npm run atlas}
    # CA-0g G2: derivatives and fonts of the careers in career-assets/ with their inventory, from the packages and the cast (-Quick: only check).
    'CareerAssets' {$a=@('tools/career-assets.mjs');if($Quick){$a+='--check'};& node @a}
    # CA-0g G2: build with the careers switch on, then the «prova» in Edge on its own preview (BM_PORT, default 4321), no game server; Playwright, exclusive.
    'VerifyCareers' {& npm run build;if($LASTEXITCODE -eq 0){$saved=$env:BM_MEASURES;if($Measures){$env:BM_MEASURES=$Measures};try{& node tests/career-verify.mjs}finally{$env:BM_MEASURES=$saved}}}
    # CA-0g G3: build with the careers switch on, the fluidity bench on its own preview (BM_PORT, default 4322; BM_DEFECT=1 injects the test defects), then the standard build again in dist. A measure: exclusive, alone on the machine.
    'CareerBench' {
      & npm run build
      if($LASTEXITCODE -eq 0){& node tools/career-bench.mjs}
      $bench=$LASTEXITCODE
      $env:BM_CAREERS=$null
      & npm run build
      if($bench -ne 0){$global:LASTEXITCODE=$bench}
    }
  }
  if($LASTEXITCODE -ne 0){throw "client-web $Task exited with code $LASTEXITCODE"}
} finally { Pop-Location; $env:Path=$savedWebPath; $env:BM_CAREERS=$savedCareers }
