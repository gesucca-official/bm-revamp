# R37 — `vite build` che non esce: diagnosi

Diagnosi del 4 dicembre 2026 della voce R37 di [rossi-noti.md](../rossi-noti.md), decisa da [DC29](../../ca-plan.md#decisioni) (domanda 1 di
[CA-0f F5](ca-0f-f5.md#rossi)). Solo lettura e prove in una cartella di lavoro fuori dal repository: nessun file di codice, di configurazione,
`node_modules` o la macchina è stato toccato.

**Esito: il blocco non si riproduce più, e la causa più probabile è esterna al progetto: Microsoft Defender sulla macchina era in cattivo stato
fra le 01:50 e le 04:42 del 4 dicembre.** L'handle che teneva vivo Node non è stato catturato (il blocco era già finito quando ho cominciato);
quello che segue è una correlazione forte con i registri di Windows, **non una prova**. Nessuna correzione nel repository è necessaria.

## 1. Che cosa ho provato (4 dicembre, 09:50–10:10)

Tutte le corse sotto limite di tempo (30–90 s), con i processi avviati da me e chiusi per PID. Uscita sempre pulita; `vite build` da solo
impiega 1,0–1,4 s, di cui «built in» 0,58 s (F5 ne vide 0,44 s: stessa velocità).

| Prova | Esito |
|---|---|
| `vite build` diretto, Node 24.13.0 isolato (quello di `run.ps1`), 12 corse di fila, uscita su file | 12/12 escono, 1,0–1,4 s |
| Stessa corsa con il gancio `--import` (`process.getActiveResourcesInfo()` e `_getActiveHandles()` ogni 2 s) | esce; a build finita resta solo un `CloseReq` che sparisce in 2 s, poi `EXIT 0` |
| `npm run build` (`tsc --noEmit` + `vite build`) | esce, 22 s la prima volta, 9 s dopo |
| `./client-web/run.ps1 -Task Build` | esce, codice 0, 9 s |
| `vite build` dallo strumento Bash con `timeout`, come F5 | esce, codice 0, 1,2 s |
| `career-bundle.test.ts` e `signup-bundle.test.ts` da soli | escono in 2,2 s e 6,8 s |
| stdin: pipe aperta mai chiusa, pipe chiusa, ereditato; Node 24 isolato e Node 26 di sistema | tutte e 4 le combinazioni escono |

Con `dist` vero (`npm run build`, `run.ps1`) ho riscritto `client-web/dist`, che è ignorata da git; le altre corse sono andate in una cartella di
lavoro con `--outDir`. `git status` pulito.

## 2. Che cosa si esclude

- **Il progetto.** `vite.config.ts` non avvia server né osservatori in `build` (`accessGate` agisce solo in `preview`, `validateCareers` solo con
  `BM_CAREERS=1` e fa un `import`); `node_modules` è invariato dal 23 novembre (`vite` 8.3.5); F5 lo riprodusse sulla base `5c351b62`, e oggi
  la stessa base e lo stesso HEAD escono. Il comportamento è cambiato **senza che cambiasse nulla nel repository**.
- **La versione di Node.** F5 lo vide con Node 24.13.0 e con Node 26; oggi entrambi escono.
- **Variabili d'ambiente, stdin, rediretti o no.** Provati (tabella): nessuna differenza. Le variabili `NODE*`/`VITE*`/`ROLLDOWN*`/`NPM*`/`BM_*`
  della sessione sono assenti salvo `NODE_USE_SYSTEM_CA=1` (e non cambia nulla).
- **Un riavvio.** Il portatile **non** è stato riavviato: avvio del 24 novembre 19:48 (`LastBootUpTime`). Il blocco è passato da solo.
- **Aggiornamenti di Windows.** Gli ultimi sono del 3 novembre e dell'11 novembre (KB5127690, KB5132061, KB5132688); nessuno fra F3 e F5.

## 3. Che cosa è cambiato sulla macchina nella finestra giusta

Il client di F3 finì le verifiche alle 01:22 circa (`%TEMP%\ca0f-f3-*`); le prime prove F5 col blocco sono delle 02:35 (`ca0f-f5-client-Test.log`), le
ultime delle 03:25 (`ca0f-f5-client-Build.log`: «built in 441ms» e basta). Nei registri di Windows (`System`, `Application`, `Microsoft-Windows-Windows
Defender/Operational`) la finestra contiene:

| Ora (4 dicembre) | Evento |
|---|---|
| 01:37–01:38 | aggiornamento «Security Intelligence» di Defender (KB2267602, versione 1.463.592) e due cambi di configurazione (id 5007) |
| 01:50:32 | parte la scansione rapida di Defender («Scheduled maintenance», id 1000, `Scan Only If Idle`). **Non c'è nessun evento di fine** |
| 02:52:20 | Defender: **`5008` motore terminato: «Hang»**, risorsa `C:\Users\PEDM17\Desktop\EAS_DEV (engfifsr02.ent.bhicorp.com).lnk` (collegamento a un server di rete). Subito dopo: **`MsMpEng.exe` in errore** (Application Error 1000, `CriticalProcessFault2`) e **3002 «Real-Time Protection ha incontrato un errore»** per On Access, Behavior Monitoring e Network Inspection, codice `0x80070006` (handle non valido) |
| 04:42:08–04:42:13 | `Service Control Manager` 7031 (un servizio terminato in modo inatteso) e Defender `5008` «Unexpected Crash»: il servizio riparte (5007, 1152) |
| dopo le 04:42 | solo rapporti di salute («RTP state: Enabled», 1150/1151) fino a ora; `WinDefend`, `WdFilter`, `WdNisSvc` in esecuzione |

Contorno: per tutta la finestra (primi errori nei registri alle 01:14) la macchina non raggiunge il controller di dominio (Group Policy 1129, DNS 8016 ogni 10 minuti, NETLOGON 5719 alle 02:31), che
è esattamente la condizione in cui una scansione che incontra un collegamento di rete può bloccarsi. Ci sono anche `LiveKernelEvent 141` (GPU) alle 01:49 e 02:52,
senza rapporto evidente. Nessun evento di Windows Update, riavvio o spegnimento.

## 4. Ipotesi, con il suo grado di certezza

**Ipotesi.** Con il motore di Defender in stallo (scansione rapida lunga un'ora su un collegamento di rete non raggiungibile, poi arresto e riavvio
del servizio alle 02:52 e alle 04:42), la protezione in tempo reale smette di rispondere ai filtri di file. Un processo che scrive molti file
nuovi in `dist` e li chiude (`vite build`, via Rust/rolldown) può restare in attesa del via di `WdFilter` alla chiusura o all'uscita **senza
consumare CPU**: è la descrizione di F5. Le 42 prove di F5 che uscivano non costruiscono; le due che costruiscono no (l'ipotesi che sia la scrittura a contare è mia, non provata).

**Cosa la sostiene:** la coincidenza di tempo (nessun blocco fino alle 01:22; tutte le prove con blocco fra le 02:35 e le 03:25; nessuno
dalle 09:50, a Defender sano); l'indipendenza da versione di Node, da base e da HEAD; il fatto che a parità di file, di comando e di Node la
corsa oggi esce; il fatto che il processo bloccato non consumasse CPU.

**Cosa manca:** non ho una traccia dello stato del processo bloccato (un `process.getActiveResourcesInfo()` di quella fase, o lo stato dei suoi
thread: `WaitReason`). Non so se in quel tempo anche altri processi (Java, `git`) rallentassero sulla scrittura: F5 ne ebbe di normali nello stesso intervallo
(Maven alle 02:21, la suite `Test` del server). Non è stato provato che Defender fosse la causa e non, per esempio, un altro filtro del file system
(OneDrive, indicizzazione) in stato analogo. **Confidenza: media.** Non ho potuto leggere le esclusioni di Defender (servono diritti di amministratore).

## 5. Proposta (nessuna è fatta)

1. **Nessuna modifica al repository.** `vite.config.ts`, `package.json`, `run.ps1`, i test sui bundle non c'entrano: non vanno toccati per R37.
2. **Voce R37:** da «noto» a «**non riproducibile dal 4 dicembre 09:50, probabile effetto di Defender in stallo fra le 01:50 e le 04:42**»; resta
   aperta finché non si ripresenta con la traccia del punto 3, poi si chiude spostandola in «Chiuse» (la regia decide, il proprietario non deve fare
   nulla se non si ripresenta). Finché è aperta, la regola della voce («build giudicata dalla `dist` scritta e dal limite di tempo») resta valida.
3. **Se si ripresenta**, **prima** di riavviare e di uccidere il processo, per non perdere l'evidenza (due minuti, nessun file del repository):
   ```powershell
   # PID del node bloccato (uno che non è quello di un altro esecutore)
   (Get-Process -Id <PID>).Threads | Group-Object ThreadState, WaitReason | Select Count, Name
   Get-Process MsMpEng | Select Id, CPU, Threads
   Get-WinEvent -FilterHashtable @{LogName='Microsoft-Windows-Windows Defender/Operational'; Id=5008,3002,1000,1001; StartTime=(Get-Date).AddHours(-6)}
   ```
   e, se il processo è stato lanciato con `node --import <gancio>`, il gancio che scrive `process.getActiveResourcesInfo()` ogni 2 s
   (il file usato qui, fuori dal repository, è nella cartella di lavoro della sessione: una ventina di righe, riscrivibile in un minuto). Un blocco con tutti i
   thread di Node in `Executive`/`UserRequest` e `MsMpEng` fermo o assente conferma l'ipotesi; un `Active resource` vero (timer, server, worker) la smentisce
   e indica il colpevole.
4. **Se è Defender (ipotesi confermata)**, due rimedi della macchina, **decisione del proprietario, con diritti di amministratore, non automatici**:
   escludere dalla scansione in tempo reale `C:\_simone\claude\bm-revamp-on-laptop\client-web\dist` e la cartella `.tools\client-c0` (riduce anche il
   costo delle build), oppure togliere dal Desktop il collegamento di rete `EAS_DEV…lnk` che ha bloccato la scansione. Per sbloccare in corso d'opera basta
   riavviare il servizio `WinDefend` (se consentito) o il portatile. Il progetto non deve difendersi da questo con un `process.exit` nei test o nella
   build: nasconderebbe lo stato della macchina, non lo cura.
5. **Verifica del rimedio** (solo se serve): `./client-web/run.ps1 -Task Build` e `-Task Test`, 3 corse di fila che escono
   in meno di 30 s; il comando è quello della tabella delle [aree protette](../../aree-protette.md).

## 6. Stato e prossimo passo

- Fatto: diagnosi, ricerca del colpevole nei registri, 4 modi di lancio × 2 Node, 12 corse ripetute. Nessun processo lasciato aperto; nessun
  processo altrui toccato.
- Non fatto (di proposito): nessuna scrittura fuori dal perimetro; nessuna misura esclusiva.
- Domande: nessuna. La regia può aggiornare la voce come al punto 2 (già fatto qui sotto, solo nella riga R37) e decidere se tenerla aperta.

## Revisione della regia

4 dicembre 2026, sul commit `686634a2`: solo il rapporto e la riga R37, dentro il perimetro. Diagnosi accettata come proposta al §5:
nessuna modifica al repository, voce aperta come «non riproducibile», traccia del punto 3 se ricompare. Due prove della regia confermano la
finestra: `vite build` col Node 26 di sistema e col Node 24.13.0 isolato, entrambe ferme dopo aver scritto `dist` alle 03:37 e alle 03:41
del 4 dicembre (limite di 90 s), dentro lo stallo di Defender fra le 01:50 e le 04:42. Le esclusioni di Defender e il collegamento di rete
sul Desktop sono una scelta del proprietario sulla sua macchina, da fare solo se il blocco ricompare.
