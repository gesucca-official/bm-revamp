# SB-32 — Atlante dei lotti 1–9

Stato: atlanti e verifiche completati; nove catture conservate. La cattura mobile completa è limitata dallo strumento precedente a SB-31 F5.

## Modifica e selezione

D192 e D224: sostituite le immagini O9 con le 125 scelte del Set Base; inventario C4 aggiornato solo per i due atlanti e il manifest, su autorizzazione della regia. Le altre voci e i font restano invariati. Atlas legge la cartella SB-32; l’inventario storico O9 resta al suo posto.

Lo script temporaneo `%TEMP%/sb32-selection.py` legge le tabelle di chiusura dei lotti 1–9 (D204, D208, D212, D214, D218, D219, D221, D223, D224), aggiunge le dieci scelte D193 e confronta l’insieme con le classi dell’allegato. Per versione 1 usa il PNG senza suffisso, altrimenti `-n`; associa i metadati alla voce sorgente esatta, usando la provenienza comune delle sezioni per tre voci del campione. Misura dimensioni e byte del PNG e confronta SHA-256 con il registro: 125 corrispondenti.

I test art passano da 34 riquadri e 91 segnaposto a 125 e zero, e da sei classi estranee a nessuna, secondo D192/D224; i test per nomi sconosciuti restano. VerifyDecks passa da 33 a 124 volti illustrati su autorizzazione della regia: il token non ha volto nel catalogo; le altre asserzioni restano.

## Classi scelte

| Classe | Versione | Decisione |
|---|---:|---|
| `base.bruiser.TiFaccioSpazio` | 1 | D204 |
| `base.cesira.ContoSalato` | 3 | D219 |
| `base.cesira.LoMettoInConto` | 3 | D219 |
| `base.cesira.LoRivendo` | 1 | D219 |
| `base.cesira.LoSannoTutti` | 3 | D219 |
| `base.cesira.LoSapevo` | 2 | D219 |
| `base.cesira.Malelingue` | 2 | D219 |
| `base.cesira.OhGuardaLa` | 3 | D219 |
| `base.cesira.Ricatto` | 1 | D219 |
| `base.cesira.bound.Battutina` | 8 | D219 |
| `base.cesira.bound.FareIlVago` | 2 | D219 |
| `base.cesira.bound.NeRiparliamoFuori` | 3 | D219 |
| `base.character.Cesira` | 6 | D193 |
| `base.character.Gigi` | 1 | D193 |
| `base.character.Mara` | 1 | D193 |
| `base.character.Pino` | 6 | D193 |
| `base.character.Rocco` | 3 | D193 |
| `base.com.AcquaInFaccia` | 6 | D221 |
| `base.com.BeggingMoney` | 2 | D221 |
| `base.com.CoccioDiBottiglia` | 2 | D221 |
| `base.com.DentiStretti` | 1 | D221 |
| `base.com.DueDitaInGola` | 1 | D221 |
| `base.com.EstasiDaCocaEtilene` | 2 | D221 |
| `base.com.FasciaturaColFazzolettaccio` | 2 | D221 |
| `base.com.ManoLesta` | 2 | D221 |
| `base.com.MattoneDelCantiere` | 3 | D221 |
| `base.com.RincorsaDalMarciapiede` | 4 | D221 |
| `base.com.SecondoFiato` | 2 | D221 |
| `base.com.Sgambetto` | 1 | D221 |
| `base.com.ShuffleFeet` | 1 | D221 |
| `base.com.Spintone` | 5 | D221 |
| `base.com.SputoDaPosacenere` | 2 | D221 |
| `base.com.TartarugaSulMarciapiede` | 1 | D221 |
| `base.gigi.ChiaveDaTredici` | 6 | D218 |
| `base.gigi.ColpoDiChiaveInglese` | 6 | D218 |
| `base.gigi.LavoroFattoBene` | 1 | D218 |
| `base.gigi.QuestoTornaUtile` | 1 | D218 |
| `base.gigi.SottoIlCofano` | 1 | D218 |
| `base.gigi.UnaStrettaDiProva` | 1 | D218 |
| `base.gigi.bound.ColpoDiCacciavite` | 2 | D218 |
| `base.gigi.bound.Lima` | 2 | D218 |
| `base.gigi.bound.UnaStrettaEPassa` | 6 | D218 |
| `base.items.AmaroNelBicchiereDiPlastica` | 3 | D223 |
| `base.items.CascoDaLavoro` | 1 | D223 |
| `base.items.ContoDelTavoloSei` | 1 | D223 |
| `base.items.EspressoDelDistributore` | 1 | D223 |
| `base.items.GhiaccioNelTovagliolo` | 1 | D223 |
| `base.items.GiubbottoDiFintaPelle` | 1 | D223 |
| `base.items.GrappaDellaCasa` | 1 | D223 |
| `base.items.GuantiDaOfficina` | 1 | D223 |
| `base.items.MezzaMineraleSgasata` | 1 | D223 |
| `base.items.PaninoDelKebab` | 1 | D223 |
| `base.items.PasticcaTrovataSulBancone` | 1 | D223 |
| `base.items.PosacenereDiVetro` | 1 | D193 |
| `base.items.SantinoDellaPortinaia` | 1 | D223 |
| `base.items.SigarettaAccesa` | 1 | D223 |
| `base.mara.CinghiataDiTraverso` | 3 | D208 |
| `base.mara.PresoAlVolo` | 3 | D208 |
| `base.mara.Sgommata` | 3 | D208 |
| `base.mara.Slalom` | 1 | D208 |
| `base.mara.SorpassoInCurva` | 2 | D208 |
| `base.mara.TiStringoLaCurva` | 2 | D208 |
| `base.mara.TraDueParaurti` | 2 | D208 |
| `base.mara.bound.CambioMarcia` | 2 | D208 |
| `base.mara.bound.ColpoDiStriscio` | 6 | D208 |
| `base.mara.bound.PassoStretto` | 2 | D208 |
| `base.pino.GoingBerserk` | 3 | D214 |
| `base.pino.IlBanconeRegge` | 2 | D214 |
| `base.pino.OffroIo` | 2 | D214 |
| `base.pino.PrimaIlBrindisi` | 3 | D214 |
| `base.pino.QuestoLoFiniscoIo` | 4 | D214 |
| `base.pino.RuttoADistanzaSociale` | 2 | D214 |
| `base.pino.TestataDaUltimoGiro` | 2 | D214 |
| `base.pino.UltimoGiro` | 2 | D214 |
| `base.pino.bound.CinqueMinutiEVado` | 2 | D214 |
| `base.pino.bound.Coccio` | 2 | D214 |
| `base.pino.bound.SpallataAlBancone` | 7 | D193 |
| `base.rocco.Capocciata` | 2 | D219 |
| `base.rocco.EAllora` | 3 | D219 |
| `base.rocco.Incassare` | 1 | D219 |
| `base.rocco.NeHoPreseDiPeggio` | 3 | D219 |
| `base.rocco.NoccheSbucciate` | 5 | D219 |
| `base.rocco.PrimaIo` | 3 | D219 |
| `base.rocco.TeLoSpiegoIo` | 3 | D219 |
| `base.rocco.TestaDura` | 2 | D219 |
| `base.rocco.bound.AlzoLaVoce` | 1 | D219 |
| `base.rocco.bound.Colpetto` | 2 | D219 |
| `base.rocco.bound.MiRialzo` | 4 | D219 |
| `base.spazienzio.bound.TestaAlMuro` | 2 | D204 |
| `base.tossico.UnAssaggino` | 1 | D212 |
| `base.tossico.bound.RaschiareIlFondo` | 2 | D212 |
| `bruiser.BadEducation` | 2 | D221 |
| `bruiser.BreakYourToy` | 1 | D218 |
| `bruiser.CantFeelAnything` | 1 | D221 |
| `bruiser.ExtremelyViolentBlow` | 4 | D204 |
| `bruiser.Glare` | 1 | D204 |
| `bruiser.HealingBlow` | 2 | D221 |
| `bruiser.MadeOfStone` | 2 | D204 |
| `bruiser.SeagullFly` | 1 | D221 |
| `bruiser.SickeningBlow` | 2 | D221 |
| `bruiser.StunningBlow` | 5 | D221 |
| `bruiser.SuperImpact` | 5 | D204 |
| `bruiser.YouStop` | 1 | D204 |
| `bruiser.character.BigBadBruiser` | 3 | D193 |
| `bruiser.character.LittleRage` | 5 | D204 |
| `bruiser.character.LittleSmack` | 8 | D204 |
| `com.Grab` | 3 | D221 |
| `com.Steal` | 5 | D221 |
| `com.basic.BruiserGrab` | 2 | D204 |
| `com.basic.ToxicGrab` | 1 | D212 |
| `com.items.AnotherRottenBeer` | 1 | D223 |
| `com.items.CocktailOnTheGround` | 1 | D223 |
| `com.items.MarvelousCocktail` | 2 | D223 |
| `com.items.RottenBeer` | 1 | D223 |
| `com.last.Struggle` | 1 | D224 |
| `com.tokens.BrokenBeerBottle` | 3 | D193 |
| `junkie.AmphetamineReflexes` | 1 | D212 |
| `junkie.Cough` | 1 | D212 |
| `junkie.LethalHeroinDose` | 3 | D212 |
| `junkie.MethDrivenRage` | 3 | D212 |
| `junkie.PervertedMetabolism` | 3 | D212 |
| `junkie.ToxicBloodDrain` | 3 | D212 |
| `junkie.character.PatheticBlade` | 1 | D212 |
| `junkie.character.RottenSmile` | 2 | D212 |
| `junkie.character.ToxicJunkie` | 1 | D193 |

## Misure e verifiche

- Atlas: 125 riquadri e segnaposto, nessuna sorgente mancante o estranea; base-0 2048×2048, 937.992 byte; base-1 2048×2048, 830.618 byte.
- Test 412/412; Build verde; Size verde: JS gzip 402.813 byte, totale gzip 3.018.421 byte, texture 48.700.568 byte, 96,8% di 48 MiB (margine 1.631.080 byte).
- Server pulito; jar Server -Offline ricostruito, successo. Verify verde a 1366×768, 844×390 e 1920×1080; VerifyDecks verde a 1366×768 e 844×390 dopo adeguamento autorizzato. Evidenze in `%TEMP%/bm-verify-all-2026-11-30T13-46-58-570Z-nddsdc` e `%TEMP%/bm-verify-all-2026-11-30T14-02-28-999Z-s4hGQy`.
- Il primo VerifyAll aveva riuso client senza anteprima e falliva per connessione rifiutata; ripetuto con anteprima gestita. Il primo Test aveva `dist` vecchio, corretto ricostruendo. VerifyDecks inizialmente rilevava 124 contro 33: atteso aggiornato con autorizzazione.
- `check-rules.py` verde; `check-links.py` segnala i 22 collegamenti preesistenti; `git diff --check` verde.
- Catture: script invariato eseguito in `sb-32-atlante/`; otto desktop e una mobile prodotte. A 844×390 timeout su `filter-character` nascosto, prima delle altre catture: lo script precede il pulsante «Filtri» introdotto in SB-31 F5 e non lo apre. È un limite dello strumento di cattura, non una regressione del blocco; nessun caso costo superiore alla salute osservato nel giro desktop. Lo script non è una verifica del client.

## Domande per la regia

1. Le texture occupano il 96,8% del tetto di 48 MiB: come gestire il margine nelle prossime aggiunte?

## Visione per il proprietario

PC: avviare il server locale e `./client-web/run.ps1 -Task Serve`, aprire l’indirizzo mostrato, accedere e usare catalogo o partita. Per iPhone seguire la procedura LAN di `client-web/README.md` con `-Task Physical` e il codice di accesso; aprire il catalogo o una partita sul telefono. La cattura Playwright emula la dimensione, non sostituisce una prova fisica.

## Passata di omogeneità — atlanti (D228)

**Esito:** atlanti ricomposti dalle copie omogenee e verifiche verdi; resta il giudizio del proprietario su iPhone.

- Rigenerazione con `correggi.mjs` invariato: 125 impronte coincidono con quelle precedentemente registrate in `misure.json`, rimasto identico. Mescolone Micidiale coincide byte per byte con l'originale. `assets.json` registra copie, originali e impronta dei parametri D227.
- Atlas invariato: 125 riquadri nelle stesse celle e segnaposto, nessuna sorgente mancante o estranea, entrambi 2048×2048. `base-0.webp` da 937.992 a 880.464 byte; `base-1.webp` da 830.618 a 803.762 byte. Aggiornati manifest e tre voci dell'inventario.
- Build verde; Test 412/412 dopo Build. Il primo Test, prima della Build, rilevava le vecchie impronte in `dist`. Size verde: JS gzip 402.813 byte, totale gzip 2.933.974 byte, texture 48.700.568 byte, 96,8% di 48 MiB (margine 1.631.080 byte); limiti rigidi rispettati.
- Il prompt iniziale chiedeva il jar D225 perché nessun commit successivo cambiava il server. Durante l'attesa SB-30b ha committato B5c (`ac218bf`, D229): su autorizzazione del proprietario, con `server/` pulito, `Server -Offline` ha ricostruito il jar da HEAD `32a9796eb81bbe0a5a74ac96488b3d78f7dd8ee1`, includendo B5c. Jar del 30 novembre 2026 17:45:54, SHA-256 `00d696b9583de7960679516c78c7495bda1243ebc428629e11c05d22ae6ee7eb`.
- Con il nuovo jar: Verify verde a 1366×768, 844×390 e 1920×1080; VerifyDecks verde a 1366×768 e 844×390. Evidenze rispettivamente in `%TEMP%/bm-verify-all-2026-11-30T16-46-16-997Z-nbQ3rv/evidence`, `bm-verify-all-2026-11-30T16-47-23-705Z-FT6lDw/evidence`, `bm-verify-all-2026-11-30T16-49-03-281Z-GDmgGQ/evidence`, `bm-verify-all-2026-11-30T16-50-34-202Z-3jXFVP/evidence` e `bm-verify-all-2026-11-30T16-52-10-600Z-IYEGdz/evidence`. Anche i giri precedenti col jar D225 erano verdi; il caso `unpayableSeen` a 844×390 non si era presentato.
- `check-rules.py` verde; `check-links.py` segnala 22 collegamenti preesistenti; `git diff --check` verde. Catture col nuovo jar a 1366×768 in [omogeneita](sb-32-atlante/omogeneita/f4-captures.json), nessun problema, compresa la salute insufficiente. La cattura 844×390 resta il limite dello strumento dichiarato da D225 (4).
- Prova iPhone ancora da fare: con il server avviato, eseguire `./client-web/run.ps1 -Task Physical`; sulla stessa Wi-Fi aprire sul telefono l'indirizzo LAN con codice monouso stampato dal comando, accedere e aprire Collezione/catalogo e una partita. Guardare uniformità e leggibilità delle facce nel catalogo, ispezione e primi piani, e le facce da 60 px in partita. Procedura completa nel [README client](../../../client-web/README.md#prova-su-telefono-rete-locale).

## Esito

Fase 3 accettata e SB-32 chiuso il 30 novembre 2026, dopo la prova del proprietario su iPhone ([D230](../../set-base-decisioni.md#decisioni-del-proprietario)).
