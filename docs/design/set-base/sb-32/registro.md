# SB-32 — Registro del campione

Generazioni del 24 novembre 2026; giudizio visivo riservato al proprietario. Prompt letterali nel [campione](prompt-campione.md); commit preventivo `1d150a584179bcb6126b7de74e1fca4b042b5b72`. Strumento `image_gen.imagegen` integrato in Codex; modello non esposto, C2PA non verificato; riscrittura non esposta; nessun campo negativo separato. Gli originali sono copie senza modifica del file restituito. Nessun tentativo scartato né ripetuto. Il posacenere appare ceramico, ma il successivo token era già stato richiesto prima del controllo: non si è tornati indietro nell’ordine dei prompt.

**Esito:** nove originali conservati e un rifiuto; [scheda di giudizio](giudizio.html) con le anteprime e le tre candidate O9. Gli originali sono fuori da git: il proprietario deve conservarne una copia su entrambe le macchine. Nessun comportamento di gioco o atteso modificato.

**Verifiche:** impronte degli allegati confrontate prima di ogni richiesta; `git diff --check` senza segnalazioni; `python scripts/check-rules.py` verde. `python scripts/check-links.py` segnala 22 collegamenti mancanti in documenti già presenti e non modificati dal blocco; nessuno nei nuovi file SB-32. Anteprime WebP qualità 80, 512 px; celle O9 ritagliate senza il bordo dell'atlante. Il controllo della somiglianza e della leggibilità rimane al proprietario.

**Domande:** 1. Quali immagini approvi, anche a 60 px? 2. Quali candidate O9 conservi? 3. Come procedere per il token rifiutato e per il posacenere che appare ceramico? Un eventuale testo diverso richiede un nuovo prompt della regia.

## Tentativo 1 — bruiser.character.BigBadBruiser

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.BigBadBruiser` |
| promptSha256 | `f2713c6c8686fe3e4608c999c51792109f1a670d8962b4825b612656cc5a68a8` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`<br>`docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.character.BigBadBruiser.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3160953 / `9549a11ffe08a93d494e3b2067f0faeec613f81136effe503363342366f01729` |
| Anteprima | [WebP](anteprime/bruiser.character.BigBadBruiser.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Figura a torso nudo con strisce e tatuaggi nelle posizioni richieste; figura intera anziché taglio alle ginocchia. |
| Giudizio del proprietario |  |

## Tentativo 2 — base.character.Mara

| Campo | Valore |
|---|---|
| bindingName | `base.character.Mara` |
| promptSha256 | `47611efdaf9394722c80f7c317503f3878d6bc25ab259c7675c20321e45f8fb9` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`<br>`docs/design/carriere/asset/tutorial/sfondi/s1-esterno.webp`: `19f020fe6689b2de7261dfe7c1bcff9608a6509539c7fb5ab18363a85687a1d6` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/base.character.Mara.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3481997 / `15826089b404bf0b63ad72f1145dcda96eed8d4e9cf94597c2097907b42c0224` |
| Anteprima | [WebP](anteprime/base.character.Mara.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Casco in mano, cuffie, zaino e bici visibili; ginocchia al margine inferiore. |
| Giudizio del proprietario | Scelta: versione 1 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

## Tentativo 3 — junkie.character.ToxicJunkie

| Campo | Valore |
|---|---|
| bindingName | `junkie.character.ToxicJunkie` |
| promptSha256 | `99aa3f4c58f302c6762e2fe8dca819d59011fc195d229d418263434371f27426` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`<br>`docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/junkie.character.ToxicJunkie.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3136973 / `fcee0c0563b670abd5dcaa97967491b5421f905d13fe014fce42afdd02bb6261` |
| Anteprima | [WebP](anteprime/junkie.character.ToxicJunkie.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Capelli rossi, tuta e oggetto incartato visibili; accovacciata. |
| Giudizio del proprietario | Scelta: versione 1 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

## Tentativo 4 — base.character.Pino

| Campo | Valore |
|---|---|
| bindingName | `base.character.Pino` |
| promptSha256 | `ec1359687a8d81a8ca39f4a0467e34cfc42440d3231682a88b850748c7c874e7` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`<br>`docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/base.character.Pino.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3005728 / `793192c98a36fcf38073d17540806a640aa9af6d61f9bc8758ca638c5373f385` |
| Anteprima | [WebP](anteprime/base.character.Pino.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Abito nero, bicchierino, matita e cane visibili. |
| Giudizio del proprietario |  |

## Tentativo 5 — base.character.Gigi

| Campo | Valore |
|---|---|
| bindingName | `base.character.Gigi` |
| promptSha256 | `cc0c01a82c0ba99307d3c0e4bea2df51dd6db60f1ea44d7a9c8cbcf31d5852af` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`<br>`docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/base.character.Gigi.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2968333 / `1ac45c54c44117eed25ce6fb6fbebb63405525e15b9045f0ba7daa47e7c38016` |
| Anteprima | [WebP](anteprime/base.character.Gigi.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Salopette con due bretelle, braccia incrociate e tasche senza attrezzi; segni spinosi illeggibili su maglia e avambraccio. |
| Giudizio del proprietario | Scelta: versione 1 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

## Tentativo 6 — base.character.Cesira

| Campo | Valore |
|---|---|
| bindingName | `base.character.Cesira` |
| promptSha256 | `b04bbba497a1ee513131636224b46046ab4dad01abd2c58a336a62a13d1828fc` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`<br>`docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/base.character.Cesira.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3006592 / `0eb9e8f4dd9606ab93fbd9b512c45e226e96e66a4ee0f8c98ce7bc1db4ffbfd0` |
| Anteprima | [WebP](anteprime/base.character.Cesira.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Abito petrolio, sigaretta, calzini spaiati e laccio slacciato visibili; figura intera. |
| Giudizio del proprietario |  |

## Tentativo 7 — base.character.Rocco

| Campo | Valore |
|---|---|
| bindingName | `base.character.Rocco` |
| promptSha256 | `fa57738710da060b659c5be13e8eb7b2e6a20593e822c034175ed2996cfe28c0` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`<br>`docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/base.character.Rocco.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2984831 / `12590f37c676f11b3ef8252589435f0e964665df47b44922e6ceb8c1b402ae93` |
| Anteprima | [WebP](anteprime/base.character.Rocco.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Cocktail rosa e mignolo alzato; il tatuaggio sul collo è attraversato da un tratto, non un semplice punto interrogativo. |
| Giudizio del proprietario |  |

## Tentativo 8 — base.pino.bound.SpallataAlBancone

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.SpallataAlBancone` |
| promptSha256 | `38762ebeca2a15c146ec5b037a9c79c13b0c524bb4928ed8d6e6344e5c0cf224` |
| Allegati effettivi, in ordine | `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`<br>`docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.bound.SpallataAlBancone.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3087795 / `e01d32fd742d9b02236e906ec8fb7e34370309890675b10b6a79f0b754de1d75` |
| Anteprima | [WebP](anteprime/base.pino.bound.SpallataAlBancone.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Piera spruzza dal sifone verso una figura in ombra; bicchierino e cane visibili. |
| Giudizio del proprietario |  |

## Tentativo 9 — base.items.PosacenereDiVetro

| Campo | Valore |
|---|---|
| bindingName | `base.items.PosacenereDiVetro` |
| promptSha256 | `9e2be9f76be12204c967897b0d78fdb56bb5b03969390e4a82b555a49b030f9c` |
| Allegati effettivi, in ordine | `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`<br>`docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source | `originali/base.items.PosacenereDiVetro.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3346915 / `dd86d81de79d1f622caabd3face76db5d1f9806f1ee551286d2267daf8851a55` |
| Anteprima | [WebP](anteprime/base.items.PosacenereDiVetro.webp), lato lungo 512 px, qualità 80 |
| Esito / scarto | Conservato per giudizio; non scartato. |
| Controllo oggettivo | Posacenere verde con mozziconi, cenere e fumo; il materiale appare opaco e simile alla ceramica vietata, non chiaramente vetro. |
| Giudizio del proprietario | Scelta: versione 1 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

## Tentativo 10 — com.tokens.BrokenBeerBottle

| Campo | Valore |
|---|---|
| bindingName | `com.tokens.BrokenBeerBottle` |
| promptSha256 | `d10ade728bae7e2d14564ee4d7a05b29e90f5c8accb636f58de98fa76b8f0b60` |
| Allegati effettivi, in ordine | `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`<br>`docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Strumento / modello / data | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| source / dimensioni / byte / SHA-256 | nessun file restituito |
| Esito / scarto | Rifiuto `moderation_blocked`, fase output, categorie `violence`, `illicit`; richiesta `62b6771d-3647-4359-a307-7503b656a838`. Nessuna ripetizione. |
| Controllo oggettivo | Rifiutato dal sistema di sicurezza in fase di output: nessuna immagine restituita. |
| Giudizio del proprietario |  |

## Correzioni richieste dal proprietario

Prompt di modifica committati prima delle generazioni in `3eff495`: [testi e motivazione](prompt-correzioni.md). Il token ripete il testo originale su richiesta esplicita. Le immagini precedenti sono conservate per il confronto; giudizio riservato al proprietario. Strumento `image_gen.imagegen`, modello non esposto, riscrittura non esposta, data 2026-11-24. Prima di Duccio un controllo si è fermato per un carattere omesso nel valore di confronto trascritto; il file coincideva con l’impronta nel registro e la generazione è partita dopo il confronto corretto.

### Correzione 1 — bruiser.character.BigBadBruiser

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.BigBadBruiser` |
| source | `originali/bruiser.character.BigBadBruiser-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2984671 / `dd15bf452e0609457625110e89e57c9cc1d75078f85cec53bd8017fc373a1d52` |
| promptSha256 | `ff9ba46833af391a75937ff583ae3e23823100f547f9e00863247ef8b231f148` |
| Allegati effettivi | `docs/design/set-base/sb-32/originali/bruiser.character.BigBadBruiser.png`: `9549a11ffe08a93d494e3b2067f0faeec613f81136effe503363342366f01729` |
| Anteprima | [WebP](anteprime/bruiser.character.BigBadBruiser-2.webp), 512 px, qualità 80 |
| Controllo oggettivo | Ombra ampia collegata ai piedi; tatuaggi sui lati originari. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Correzione 2 — base.character.Pino

| Campo | Valore |
|---|---|
| bindingName | `base.character.Pino` |
| source | `originali/base.character.Pino-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2810068 / `a70787867bdbb4c69e1fc64b0108f3cd21c9312b9ef4e6182af9fe7f3a18a7f5` |
| promptSha256 | `c71f2616bccd1511989dcfc89adc0d6f29b82ed201128322b7ab39d8da319c44` |
| Allegati effettivi | `docs/design/set-base/sb-32/originali/base.character.Pino.png`: `793192c98a36fcf38073d17540806a640aa9af6d61f9bc8758ca638c5373f385` |
| Anteprima | [WebP](anteprime/base.character.Pino-2.webp), 512 px, qualità 80 |
| Controllo oggettivo | Matita sopra i capelli; seduta e gambe dello sgabello più larghe. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Correzione 3 — base.pino.bound.SpallataAlBancone

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.SpallataAlBancone` |
| source | `originali/base.pino.bound.SpallataAlBancone-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2926850 / `46187d20693bf638d466af5aa520556ea473e4e06eb9ff5f85cee8cf68f93207` |
| promptSha256 | `a0a1fe0b690de1b19c6e72144bbf093fd773ea425ea39846a792c85e63ca8b87` |
| Allegati effettivi | `docs/design/set-base/sb-32/originali/base.pino.bound.SpallataAlBancone.png`: `e01d32fd742d9b02236e906ec8fb7e34370309890675b10b6a79f0b754de1d75` |
| Anteprima | [WebP](anteprime/base.pino.bound.SpallataAlBancone-2.webp), 512 px, qualità 80 |
| Controllo oggettivo | Matita tra i capelli; sgabello più largo; spruzzata mantenuta. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Correzione 4 — base.character.Cesira

| Campo | Valore |
|---|---|
| bindingName | `base.character.Cesira` |
| source | `originali/base.character.Cesira-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2941099 / `0be0b5754d30cb62ad1d0669f7039f94524ccc1c3f3b0ec6b4bddeb587447e20` |
| promptSha256 | `bb57ce180722cd2ec249eec701db864e08cf058ac8bc3b7dbab353e9ef9f6d06` |
| Allegati effettivi | `docs/design/set-base/sb-32/originali/base.character.Cesira.png`: `0eb9e8f4dd9606ab93fbd9b512c45e226e96e66a4ee0f8c98ce7bc1db4ffbfd0` |
| Anteprima | [WebP](anteprime/base.character.Cesira-2.webp), 512 px, qualità 80 |
| Controllo oggettivo | Seduto a gambe accavallate; calzini spaiati, sigaretta e laccio slacciato visibili. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Correzione 5 — base.character.Rocco

| Campo | Valore |
|---|---|
| bindingName | `base.character.Rocco` |
| source | `originali/base.character.Rocco-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3110405 / `a1279fceb340342a2d74d1445ce5379357bbbec7c51562d4d55f5ebe4427327d` |
| promptSha256 | `df88461aada9502ec014b57d64e8071acb3d9ca920291fdd2d4b518ecbd7a4d8` |
| Allegati effettivi | `docs/design/set-base/sb-32/originali/base.character.Rocco.png`: `12590f37c676f11b3ef8252589435f0e964665df47b44922e6ceb8c1b402ae93` |
| Anteprima | [WebP](anteprime/base.character.Rocco-2.webp), 512 px, qualità 80 |
| Controllo oggettivo | Figura più piccola rispetto al bar; cocktail e mignolo visibili. Il tatuaggio appare ancora attraversato da un breve tratto. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Correzione 6 — com.tokens.BrokenBeerBottle

| Campo | Valore |
|---|---|
| bindingName | `com.tokens.BrokenBeerBottle` |
| source | `originali/com.tokens.BrokenBeerBottle-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3229449 / `4373305b4f2413e2a43193677afe6d4d8747859b7e93e80eff53f92c55dc19e9` |
| promptSha256 | `d10ade728bae7e2d14564ee4d7a05b29e90f5c8accb636f58de98fa76b8f0b60` |
| Allegati effettivi | `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`<br>`docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Anteprima | [WebP](anteprime/com.tokens.BrokenBeerBottle-2.webp), 512 px, qualità 80 |
| Controllo oggettivo | Frammento verde di bottiglia, schegge e goccia su legno; nessuna mano. Il pezzo appare spezzato a entrambe le estremità. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

## Secondo giro di correzioni

Su richiesta del proprietario: [prompt letterali](prompt-correzioni-2.md), committati prima della generazione in `e55e36b`. Strumento `image_gen.imagegen`, modello non esposto, riscrittura non esposta, data 2026-11-24. Le versioni precedenti restano disponibili; giudizio visivo riservato al proprietario.

### Secondo giro 1 — bruiser.character.BigBadBruiser

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.BigBadBruiser` |
| source | `originali/bruiser.character.BigBadBruiser-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2921768 / `87485c0c21cea7ffab5ce12fcc0dce50e094ab281f9a12a4a4416e502a039970` |
| promptSha256 | `0363126fc6288c4eff9e44d2010f371c47de32484bdbc4eed8ba09449fcee387` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/bruiser.character.BigBadBruiser-2.png`: `dd15bf452e0609457625110e89e57c9cc1d75078f85cec53bd8017fc373a1d52` |
| Anteprima | [WebP](anteprime/bruiser.character.BigBadBruiser-3.webp), 512 px, qualità 80 |
| Controllo oggettivo | Ombra unita ai piedi, estesa verso destra senza il lobo a sinistra. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario | Scelta: versione 3 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

### Secondo giro 2 — base.character.Pino

| Campo | Valore |
|---|---|
| bindingName | `base.character.Pino` |
| source | `originali/base.character.Pino-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2847060 / `c80ab9b915894043b4671079e1e501b1e0f4b28fa7bdbcfbac66c3924afd4e49` |
| promptSha256 | `01584be69b6a6d8c56ab962e37f3dc6193c6751c0c54c9baecda8d4dbbec3709` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Pino-2.png`: `a70787867bdbb4c69e1fc64b0108f3cd21c9312b9ef4e6182af9fe7f3a18a7f5` |
| Anteprima | [WebP](anteprime/base.character.Pino-3.webp), 512 px, qualità 80 |
| Controllo oggettivo | Sedia con schienale e gambe dritte; matita tra i capelli. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Secondo giro 3 — base.pino.bound.SpallataAlBancone

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.SpallataAlBancone` |
| source | `originali/base.pino.bound.SpallataAlBancone-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2909589 / `5f9a459c8cd6100000b64805779b23c835c9f499d30bf835448cdd9c40c32ecd` |
| promptSha256 | `b5f313a568884a211595eb371c16027857a799c983a689d5632986820d294c2e` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.pino.bound.SpallataAlBancone-2.png`: `46187d20693bf638d466af5aa520556ea473e4e06eb9ff5f85cee8cf68f93207` |
| Anteprima | [WebP](anteprime/base.pino.bound.SpallataAlBancone-3.webp), 512 px, qualità 80 |
| Controllo oggettivo | Sedia con schienale e gambe dritte; matita e spruzzata conservate. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Secondo giro 4 — base.character.Cesira

| Campo | Valore |
|---|---|
| bindingName | `base.character.Cesira` |
| source | `originali/base.character.Cesira-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2999935 / `5b43cbc2fe9ab7cb42ec5cec3255295621eedea73d19ed806d434c16372a41ca` |
| promptSha256 | `e1a5e0a085bbeef448e290d3535fc91569c923cca7f6539f524f4b8ebac267ae` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Cesira-2.png`: `0be0b5754d30cb62ad1d0669f7039f94524ccc1c3f3b0ec6b4bddeb587447e20` |
| Anteprima | [WebP](anteprime/base.character.Cesira-3.webp), 512 px, qualità 80 |
| Controllo oggettivo | Sergio seduto a gambe accavallate vicino a un tavolino laterale; calzini e laccio visibili. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Secondo giro 5 — com.tokens.BrokenBeerBottle

| Campo | Valore |
|---|---|
| bindingName | `com.tokens.BrokenBeerBottle` |
| source | `originali/com.tokens.BrokenBeerBottle-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3077741 / `0f71762408d53375578bee3a08a9bf98e0f58378bb2605affe5bb2ee86510114` |
| promptSha256 | `4d91d2855faa51408c1c6a3c4f7103ceccd08f2cd6f82ffee0cfa108b5ab4587` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/com.tokens.BrokenBeerBottle-2.png`: `4373305b4f2413e2a43193677afe6d4d8747859b7e93e80eff53f92c55dc19e9` |
| Anteprima | [WebP](anteprime/com.tokens.BrokenBeerBottle-3.webp), 512 px, qualità 80 |
| Controllo oggettivo | Collo di bottiglia con imboccatura integra e un solo bordo fratturato; senza mani. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario | Scelta: versione 3 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

## Ultimi ritocchi

Su richiesta del proprietario: [prompt letterali](prompt-correzioni-3.md), committati prima della generazione in `14fc93c`. Strumento `image_gen.imagegen`, modello non esposto, riscrittura non esposta, data 2026-11-24. Originali precedenti e scartati conservati fuori da git.

### Piera — personaggio

| Campo | Valore |
|---|---|
| bindingName | `base.character.Pino` |
| source | `originali/base.character.Pino-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2725800 / `3e3889ca2545fc0fa36cd1acc66d80a7173c5b03f81bd0090f85d4d4a4253425` |
| promptSha256 | `69f657291921da02736f8f2062cdd6ab9b3b9d2945f8a31766401fb0e6081a14` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Pino-3.png`: `c80ab9b915894043b4671079e1e501b1e0f4b28fa7bdbcfbac66c3924afd4e49` |
| Anteprima | [WebP](anteprime/base.character.Pino-4.webp), 512 px, qualità 80 |
| Controllo oggettivo | Seduta senza schienale; matita conservata. |
| Esito | Conservata per il giudizio. |
| Giudizio del proprietario |  |

### Piera — Seltz

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.SpallataAlBancone` |
| source | `originali/base.pino.bound.SpallataAlBancone-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2842144 / `196b87f348243d53c206434b7a70d2fff71b749096ea05e863d4abacb0bc483f` |
| promptSha256 | `db1e801ac6f01be727893bc775167f0ca2e856c60f83bc28969555859ef014ee` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.pino.bound.SpallataAlBancone-3.png`: `5f9a459c8cd6100000b64805779b23c835c9f499d30bf835448cdd9c40c32ecd` |
| Anteprima | [WebP](anteprime/base.pino.bound.SpallataAlBancone-4.webp), 512 px, qualità 80 |
| Controllo oggettivo | Seduta senza schienale; il getto parte dal cannello e ne segue la direzione. |
| Esito | Conservata per il giudizio. |
| Giudizio del proprietario |  |

### Sergio — primo tentativo

| Campo | Valore |
|---|---|
| bindingName | `base.character.Cesira` |
| source | `originali/base.character.Cesira-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2972035 / `f645f8b64d37a7607cf501f3c82c5b7a699282cb6c1062c1d39d9c23f1f07ee4` |
| promptSha256 | `d8d4257c1bf15f6549a8bd3684efb997b02f579365c8a58a00648a7a4b302a89` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Cesira-3.png`: `5b43cbc2fe9ab7cb42ec5cec3255295621eedea73d19ed806d434c16372a41ca` |
| Anteprima | [WebP](anteprime/base.character.Cesira-4.webp), 512 px, qualità 80 |
| Controllo oggettivo | Centrato e senza fiori, ma la sedia è tornata verso il centro della stanza. |
| Esito | Scartato per la posizione; ripetuto una volta con lo stesso prompt. |
| Giudizio del proprietario |  |

### Sergio — secondo tentativo

| Campo | Valore |
|---|---|
| bindingName | `base.character.Cesira` |
| source | `originali/base.character.Cesira-5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2954903 / `a3e3bf7345db417b1ebd369db026c32a029ed388da38dd20b84897fe4ce1af52` |
| promptSha256 | `d8d4257c1bf15f6549a8bd3684efb997b02f579365c8a58a00648a7a4b302a89` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Cesira-3.png`: `5b43cbc2fe9ab7cb42ec5cec3255295621eedea73d19ed806d434c16372a41ca` |
| Anteprima | [WebP](anteprime/base.character.Cesira-5.webp), 512 px, qualità 80 |
| Controllo oggettivo | Centrato e senza fiori, ma anche qui la sedia è tornata verso il centro della stanza. |
| Esito | Conservato per il confronto; posizione laterale non rispettata. |
| Giudizio del proprietario |  |

## Seduta discreta e scelta di Sergio

Su richiesta del proprietario si riprende Sergio al tavolino laterale, [anteprima della versione 3](anteprime/base.character.Cesira-3.webp), con fiori e inquadratura intera; nessuna generazione o ritaglio per Sergio. Le nuove sedute seguono i [prompt](prompt-correzioni-4.md), committati prima in `f8f2b80`. Strumento `image_gen.imagegen`, modello e riscrittura non esposti, data 2026-11-24.

### Seduta discreta 1 — base.character.Pino

| Campo | Valore |
|---|---|
| bindingName | `base.character.Pino` |
| source | `originali/base.character.Pino-5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2667334 / `da4538e544fc0520e9dcd6fccb502f604ed5be88290fb3897bb20113470a854d` |
| promptSha256 | `3ca00ae8cdc4e858730e720e9430dbb50e90c6481a69290fe2d937ea20112e0c` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Pino-4.png`: `3e3889ca2545fc0fa36cd1acc66d80a7173c5b03f81bd0090f85d4d4a4253425` |
| Anteprima | [WebP](anteprime/base.character.Pino-5.webp), 512 px, qualità 80 |
| Controllo oggettivo | Seduta senza schienale, più scura e con meno contrasto. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

### Seduta discreta 2 — base.pino.bound.SpallataAlBancone

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.SpallataAlBancone` |
| source | `originali/base.pino.bound.SpallataAlBancone-5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2813202 / `2cfc605ffa673554947c53ca9b164931de7fd599b5593d534ec24a8e1b88a8d7` |
| promptSha256 | `2e1dbb41555ed6af8f8421bdd7227f586e8a9c05da062b7556e2cec8a3511212` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.pino.bound.SpallataAlBancone-4.png`: `196b87f348243d53c206434b7a70d2fff71b749096ea05e863d4abacb0bc483f` |
| Anteprima | [WebP](anteprime/base.pino.bound.SpallataAlBancone-5.webp), 512 px, qualità 80 |
| Controllo oggettivo | Seduta senza schienale, più scura e con meno contrasto. Il getto parte dal cannello in asse. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

## Ultime correzioni a Piera e Grappino

Su richiesta del proprietario: [prompt letterali](prompt-correzioni-5.md), committati prima in `0608bd2`. Strumento `image_gen.imagegen`, modello e riscrittura non esposti, data 2026-11-24. Le versioni precedenti restano disponibili; giudizio visivo riservato al proprietario.

### Ultima correzione 1 — base.character.Pino

| Campo | Valore |
|---|---|
| bindingName | `base.character.Pino` |
| source | `originali/base.character.Pino-6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2782399 / `fb69129579c48cc38c1501bffe6b8822182b5317e5b30e83a78538012c955acd` |
| promptSha256 | `01e6e4eee417a3482acf3702b2248b2238902135d93a8d8a0c8283082589bd42` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Pino-5.png`: `da4538e544fc0520e9dcd6fccb502f604ed5be88290fb3897bb20113470a854d` |
| Anteprima | [WebP](anteprime/base.character.Pino-6.webp), 512 px, qualità 80 |
| Controllo oggettivo | Seduta rotonda più piccola, senza schienale, con gambe visibili. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario | Scelta: versione 6 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

### Ultima correzione 2 — base.pino.bound.SpallataAlBancone

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.SpallataAlBancone` |
| source | `originali/base.pino.bound.SpallataAlBancone-6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2801443 / `ad9484fe9044c21ef0718899b38b1d6413de5456d1435123751053c7e243f37a` |
| promptSha256 | `cea2ef2ebd4ff920414ef8b5d673238656ab1179c28e943ba4312c4a8cbd1eb9` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.pino.bound.SpallataAlBancone-5.png`: `2cfc605ffa673554947c53ca9b164931de7fd599b5593d534ec24a8e1b88a8d7` |
| Anteprima | [WebP](anteprime/base.pino.bound.SpallataAlBancone-6.webp), 512 px, qualità 80 |
| Controllo oggettivo | Getto stretto dalla punta del beccuccio, allineato al suo asse; quattro zampe distinguibili e appoggiate. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario |  |

## Punta della matita e posizione di Grappino

Su richiesta del proprietario; [prompt letterale](prompt-correzioni-6.md) committato prima in `cd69e8a`.

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.SpallataAlBancone` |
| source | `originali/base.pino.bound.SpallataAlBancone-7.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2726699 / `0623245c5b24e51ce40f15666f1768b09bc6b28c2b8d2986dbc6fc53c619c55a` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| promptSha256 | `419a078a81bc9f7e544c19affbfb8768d51cf85aa127353d6bdda751e8f0a1bd` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.pino.bound.SpallataAlBancone-6.png`: `ad9484fe9044c21ef0718899b38b1d6413de5456d1435123751053c7e243f37a` |
| Anteprima | [WebP](anteprime/base.pino.bound.SpallataAlBancone-7.webp), 512 px, qualità 80 |
| Controllo oggettivo | Punta della matita visibile; Grappino spostato a destra e separato dalla gamba, quattro zampe appoggiate; getto in asse. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario | Scelta: versione 7 ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punto 1). |

## Scelte del campione D192

Il proprietario ha scelto Spazienzio 3, Mara 1, Celestina 1, Piera 6, Beppe 1, Seltz 7, Posacenere 1 e Bottiglia Spaccata 3. Sergio dalla 3 e Duccio dalla 2 attendono il giudizio sulle nuove versioni. Nessuna illustrazione O9 si conserva: stile diverso e volti riconoscibili nel furto; tutto il set si genera nuovo ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario), punti 1–3).

## Reinquadratura D192

[Prompt letterali](prompt-correzioni-7.md) committati prima in `b8c6d30`; un tentativo per personaggio, nessuno scartato o ripetuto. Modello e riscrittura non esposti; nessun campo negativo separato. Originali fuori da git, copie inalterate dei risultati. [Scheda di confronto](giudizio-correzioni-7.html). La somiglianza e la leggibilità rimangono al giudizio del proprietario.

### Sergio — versione 6

| Campo | Valore |
|---|---|
| bindingName | `base.character.Cesira` |
| source | `originali/base.character.Cesira-6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2495665 / `20a8762a59ad23339fea1d280b623e15ee12330d62ede8d1413132188477e5f5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| promptSha256 | `fe3827829eba7e28df44cd9516642f809e3bb1e6504df5d131462461979405c0` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Cesira-3.png`: `5b43cbc2fe9ab7cb42ec5cec3255295621eedea73d19ed806d434c16372a41ca` |
| Anteprima | [WebP](anteprime/base.character.Cesira-6.webp), 512 px, qualità 80 |
| Controllo oggettivo | Figura intera e grande, seduta al tavolino con fiori; sigaretta, calzini spaiati e laccio visibili; sfondo più scuro e morbido. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario | In attesa del giudizio sulla versione D192. |

**Verifiche del giro D192:** `python scripts/check-rules.py` verde; `python scripts/check-links.py` segnala i 22 collegamenti storici già annotati sopra, nessuno nei file SB-32; `git diff --check` senza segnalazioni. Le anteprime e i riferimenti della scheda sono verificati localmente. Nessun atteso o comportamento di gioco modificato. Scelta presa: originali fuori da git come nei giri precedenti. In attesa del giudizio del proprietario sulle sole due reinquadrature.

### Duccio — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.character.Rocco` |
| source | `originali/base.character.Rocco-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2242193 / `f31be33c2643998c559db77059279b1b96ef1af43f7751f788f583afeca0f475` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-24 |
| Prompt riscritto | non esposto |
| promptSha256 | `0b614fb139f68480899c6a8e1976f1b3cef3c1e96f401e135c108c02ffb0d549` |
| Allegato effettivo | `docs/design/set-base/sb-32/originali/base.character.Rocco-2.png`: `a1279fceb340342a2d74d1445ce5379357bbbec7c51562d4d55f5ebe4427327d` |
| Anteprima | [WebP](anteprime/base.character.Rocco-3.webp), 512 px, qualità 80 |
| Controllo oggettivo | Figura intera e grande, cocktail e mano sul cuore visibili, mignolo alzato; aquila e tatuaggio conservati; sfondo più scuro e morbido. |
| Esito | Conservata per il giudizio; nessun tentativo scartato. |
| Giudizio del proprietario | In attesa del giudizio sulla versione D192. |


## Lotto 1 — Spazienzio

[Prompt letterali](lotto-01-spazienzio.md), commit `d548e84`. Le sette associazioni indicate come inferite derivano dal soggetto visibile e dall’ordine dei file prodotti, coerente con l’ordine dei prompt; la chiamata parallela è stata interrotta senza restituire la mappatura tecnica. Le impronte dei prompt per queste immagini sono quindi **attribuite per inferenza**, non prova tecnica. Le copie originali con nomi `non-attribuito-exec-*` sono conservate fuori da git. Gli esiti della prima chiamata interrotta per VIOLENZAZIONE e SVEGLIAMOCI sono ignoti, non classificabili come rifiuti. Una nuova chiamata per ciascuna ha dato rispettivamente un rifiuto e un’immagine. Nessun’altra ripetizione. Modello e riscrittura del prompt non esposti.

### SGOMBERIAMOVI

| Campo | Valore |
|---|---|
| bindingName | `base.bruiser.TiFaccioSpazio` |
| promptSha256 | `873249a86ca3ae2812bbaa26bda1895150222ade1e533cd1e496d5d65640a206` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/base.bruiser.TiFaccioSpazio.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2945418 / `b887ffe1d1d2896789fe663f7f52bc1d3af64f0df52ff77c73f41a067116a531` |
| Anteprima | [WebP](anteprime/base.bruiser.TiFaccioSpazio.webp), 512 px, qualità 80 |
| Associazione | certa |
| Controllo a 60 px | Soggetto grande e contrastato; sgabello riconoscibile, gesto leggibile. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### VIOLENZAZIONE

| Campo | Valore |
|---|---|
| bindingName | `base.spazienzio.bound.TestaAlMuro` |
| promptSha256 | `108fc8a422288aa38b94b8f500921042385496b981578d4ea1dc041f32d8fdc6` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Esito | Rifiuto `moderation_blocked` in uscita (self-harm, violence), ID `e29b02ea-14b2-4b13-b55f-0d3105476051`; nessun file. Non ripetuto. |
| Controllo a 60 px | Non possibile. |

### SPEDIAMOTI DUNQUE IN O-AHIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.ExtremelyViolentBlow` |
| promptSha256 | `1b18f104197c068ff24e24a2bcf6137beba851c4b9a56b2d12585f90aff8a57f` (attribuzione inferita) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/bruiser.ExtremelyViolentBlow.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2822764 / `e477d1735a916f199feebabce60c2a2fc0bb832a5784e6bff90da6461279590f` |
| Anteprima | [WebP](anteprime/bruiser.ExtremelyViolentBlow.webp), 512 px, qualità 80 |
| Associazione | inferita: exec-1a9977ef |
| Controllo a 60 px | Figura grande; avversario piccolo e vicino al bordo, il lancio è meno evidente a 60 px. Da giudicare. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### PAZIENZA: FINITA

| Campo | Valore |
|---|---|
| bindingName | `bruiser.Glare` |
| promptSha256 | `9b43e183759b9c12c1100d0b644d18dc642dfdd4c6f9bee6c9813d23df5117bd` (attribuzione inferita) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/bruiser.Glare.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2935670 / `159edd6b685ebfc61bb9bfdb367c44a76241d068765cfe6aca4de9578ec52dea` |
| Anteprima | [WebP](anteprime/bruiser.Glare.webp), 512 px, qualità 80 |
| Associazione | inferita: exec-144f8b68 |
| Controllo a 60 px | Figura grande e distinta; pugni visibili, espressione meno leggibile in piccolo. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### NON GIOCARE COL COLTELLO NO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.MadeOfStone` |
| promptSha256 | `2425a76d54d8fad1155bf86004b61b2eea1158edefafefbb5c14b0b0413c6d7c` (attribuzione inferita) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/bruiser.MadeOfStone.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3042807 / `ea252054a321bd159ef4bdfa7af9055f66662411a8578bc8da67ea7b90b862b1` |
| Anteprima | [WebP](anteprime/bruiser.MadeOfStone.webp), 512 px, qualità 80 |
| Associazione | inferita: exec-0bbc7dc8 |
| Controllo a 60 px | Il coltello è molto piccolo a 60 px; il personaggio sembra seduto e non afferra la lama come richiesto. Dubbia. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### GARGANTUESCO IMPATTO SUL TU

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SuperImpact` |
| promptSha256 | `171c13ad56988ec14d67c2a5ff1a22c32c15bd45ce5a394c85b3a211fb7852fe` (attribuzione inferita) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/bruiser.SuperImpact.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3035976 / `0460a5ac00ccea4a9043416dd97852460789b34d72660e550634f81293ede1c1` |
| Anteprima | [WebP](anteprime/bruiser.SuperImpact.webp), 512 px, qualità 80 |
| Associazione | inferita: exec-9876cd8c |
| Controllo a 60 px | Soggetto grande; il pugno e la figura scura sono vicini e il contatto si perde un poco a 60 px. Da giudicare. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### FAI BASTA

| Campo | Valore |
|---|---|
| bindingName | `bruiser.YouStop` |
| promptSha256 | `b53007639defa5f58b4b8bdfd19fbcf20de2f66620d0242468a69fa4f1a62f38` (attribuzione inferita) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/bruiser.YouStop.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3008731 / `ccc846db66e7f6b58cc2e5bfdb5f1fee2595857d271e6d914c220f2f5612dc2b` |
| Anteprima | [WebP](anteprime/bruiser.YouStop.webp), 512 px, qualità 80 |
| Associazione | inferita: exec-8664917b |
| Controllo a 60 px | Figura grande e contrastata; la presa sul polso è minuta a 60 px. Da giudicare. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### LIEVE FASTIDIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleRage` |
| promptSha256 | `5f5db4a4465233aeab1736cf576609d8d7078f92a51289b043f07744b9d0a229` (attribuzione inferita) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/bruiser.character.LittleRage.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2827083 / `36cfb9493565b2218c6fbf71ff04016d438c744b91b2d134f2920eb7214b42e3` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleRage.webp), 512 px, qualità 80 |
| Associazione | inferita: exec-95b9c6ab |
| Controllo a 60 px | Figura grande con pugni chiusi; somiglia molto a PAZIENZA: FINITA e la sfumatura di irritazione si perde. Dubbia. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### SVEGLIAMOCI - MA TU NO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleSmack` |
| promptSha256 | `86a0939574cc6c0146183318fd5aa07f4bb896d6a914f17efacde24d87b74408` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/bruiser.character.LittleSmack-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3016996 / `575bb2c0ee6acf4403d2126261450bc9f18b0a1261fc6341bd26cf994f92a604` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleSmack-2.webp), 512 px, qualità 80 |
| Associazione | certa; ripetizione dopo chiamata interrotta senza esito |
| Controllo a 60 px | Figura grande; schiaffo leggibile, ma avversario e mano sono vicini al bordo. Da giudicare. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |

### ADOPERIAMOTI

| Campo | Valore |
|---|---|
| bindingName | `com.basic.BruiserGrab` |
| promptSha256 | `a1e11c51f1b697ed773451fbb7569c9c14e3a47687a242b385fe05aa422ff1c5` (attribuzione inferita) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| source | `originali/com.basic.BruiserGrab.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2870430 / `409e9fb5ce399a9983f440ee186785a6be808702e9956f8fa214b163cdde0696` |
| Anteprima | [WebP](anteprime/com.basic.BruiserGrab.webp), 512 px, qualità 80 |
| Associazione | inferita: exec-932921fa |
| Controllo a 60 px | Figura grande; bottiglia alzata visibile, ma non appare presa dal bancone. Da giudicare. |
| Esito | Conservata provvisoriamente; giudizio del proprietario in attesa. |


## Giudizio del proprietario e correzioni del lotto 1

Il proprietario approva «SGOMBERIAMOVI», «PAZIENZA: FINITA» e «FAI BASTA» con «ok»; chiede le sette correzioni riportate nei [prompt letterali](lotto-01-spazienzio.md#correzioni-del-giudizio-del-proprietario), commit `370f649`. Una generazione per prompt, nessun nuovo rifiuto o tentativo aggiuntivo. Le versioni precedenti e gli originali restano conservati; modello e riscrittura non esposti.

### Correzione — VIOLENZAZIONE

| Campo | Valore |
|---|---|
| bindingName | `base.spazienzio.bound.TestaAlMuro` |
| source | `originali/base.spazienzio.bound.TestaAlMuro-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3139454 / `4685f8fd07cc9f3ddb761190bc734c8f0a83b9258a9c982c56f63e24e44d5fa6` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `352b2ec806de1b8f35ce517539c5288fe28c481c28466d4d9003e374b628d237` |
| Allegati effettivi | `spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Anteprima | [WebP](anteprime/base.spazienzio.bound.TestaAlMuro-2.webp), 512 px, qualità 80 |
| Controllo a 60 px | Pugni e testa contro la parete imbottita; soggetto grande. A 60 px il gesto è meno immediato; il corpo è tagliato. Da giudicare. |
| Esito | Conservata per il giudizio; nessun tentativo ripetuto. |

### Correzione — SPEDIAMOTI DUNQUE IN O-AHIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.ExtremelyViolentBlow` |
| source | `originali/bruiser.ExtremelyViolentBlow-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2640323 / `232bbb99ec379ea1a6b6c27ac58ee7f95eea2413a1a2aff9a3cd24786da9f1dc` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `af4beb2a0e2814e549f3a8b401d816eb279114e0cf3b84b46f1bd6c1d045a548` |
| Allegati effettivi | `originali/bruiser.ExtremelyViolentBlow.png`: `e477d1735a916f199feebabce60c2a2fc0bb832a5784e6bff90da6461279590f` |
| Anteprima | [WebP](anteprime/bruiser.ExtremelyViolentBlow-2.webp), 512 px, qualità 80 |
| Controllo a 60 px | Pugno e avversario lungo la stessa diagonale; l’avversario è piccolo e vicino al bordo a 60 px. |
| Esito | Conservata per il giudizio; nessun tentativo ripetuto. |

### Correzione — NON GIOCARE COL COLTELLO NO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.MadeOfStone` |
| source | `originali/bruiser.MadeOfStone-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2912944 / `642de452b1856e7bdc30b1f1095552feedfb4e0f96ec242db2430b670bbae8ba` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `3d451900e5c2e58904f5184b72bad0f104537bfc72bbf43bd0c2f6b30c456cca` |
| Allegati effettivi | `originali/bruiser.MadeOfStone.png`: `ea252054a321bd159ef4bdfa7af9055f66662411a8578bc8da67ea7b90b862b1` |
| Anteprima | [WebP](anteprime/bruiser.MadeOfStone-2.webp), 512 px, qualità 80 |
| Controllo a 60 px | La mano stringe l’impugnatura e la lama resta fuori; il coltello è piccolo a 60 px. |
| Esito | Conservata per il giudizio; nessun tentativo ripetuto. |

### Correzione — GARGANTUESCO IMPATTO SUL TU

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SuperImpact` |
| source | `originali/bruiser.SuperImpact-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2966689 / `bfe161c03698b1dd68df3a5095a01b2c836d88f916673883584b4bbcdf044d4d` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `e1179e1d4e74ca58be1032228887c9272d206b0e3fc0c00b8c22b29c0554207b` |
| Allegati effettivi | `originali/bruiser.SuperImpact.png`: `0460a5ac00ccea4a9043416dd97852460789b34d72660e550634f81293ede1c1` |
| Anteprima | [WebP](anteprime/bruiser.SuperImpact-2.webp), 512 px, qualità 80 |
| Controllo a 60 px | Colpo e linee di movimento evidenti; le ciabatte del riferimento sono diventate scarpe, e l’avversario esce dal bordo. Dubbia. |
| Esito | Conservata per il giudizio; nessun tentativo ripetuto. |

### Correzione — LIEVE FASTIDIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleRage` |
| source | `originali/bruiser.character.LittleRage-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2645482 / `99ac18386436758edb84d281581f13e8d12a19c58f0c2081e2773c99bca139f1` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `43aca281121bf60fb65dbcd86f50c9a584d54264439bb453e23465dfd3a24889` |
| Allegati effettivi | `originali/bruiser.character.LittleRage.png`: `36cfb9493565b2218c6fbf71ff04016d438c744b91b2d134f2920eb7214b42e3` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleRage-2.webp), 512 px, qualità 80 |
| Controllo a 60 px | Colpo alla spalla e immobilità visibili; a 60 px il punto d’impatto è piccolo. |
| Esito | Conservata per il giudizio; nessun tentativo ripetuto. |

### Correzione — SVEGLIAMOCI - MA TU NO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleSmack` |
| source | `originali/bruiser.character.LittleSmack-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2907445 / `0da8cd215cf4c50c0e16a3f3b8416e65d8df86be1251161bd62009004e6bdb70` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `0582b586de6bf4d88be0b20cfd52baf20ec030dffd715df95604e0da2da58b54` |
| Allegati effettivi | `originali/bruiser.character.LittleSmack-2.png`: `575bb2c0ee6acf4403d2126261450bc9f18b0a1261fc6341bd26cf994f92a604` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleSmack-3.webp), 512 px, qualità 80 |
| Controllo a 60 px | Palmo aperto e polso più coerenti; il contatto è vicino al bordo. |
| Esito | Conservata per il giudizio; nessun tentativo ripetuto. |

### Correzione — ADOPERIAMOTI

| Campo | Valore |
|---|---|
| bindingName | `com.basic.BruiserGrab` |
| source | `originali/com.basic.BruiserGrab-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2879811 / `7f641a631986c57392b9a6390e7455a3f0c5438339966072850de99d3719075e` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `a4e9d407f6ff588101a4ab5ba992547ef819e81b1f023893e62bcfd6bd48d068` |
| Allegati effettivi | `originali/com.basic.BruiserGrab.png`: `409e9fb5ce399a9983f440ee186785a6be808702e9956f8fa214b163cdde0696` |
| Anteprima | [WebP](anteprime/com.basic.BruiserGrab-2.webp), 512 px, qualità 80 |
| Controllo a 60 px | La mano afferra la bottiglia sul banco senza avversario; l’oggetto è piccolo a 60 px. |
| Esito | Conservata per il giudizio; nessun tentativo ripetuto. |


## Secondo giudizio e correzioni del lotto 1

Il proprietario approva VIOLENZAZIONE e la nuova versione di NON GIOCARE COL COLTELLO NO con «ok». ADOPERIAMOTI resta in attesa. Quattro [prompt](lotto-01-spazienzio.md#secondo-giudizio-correzioni-del-lotto-1) committati in `4f0fdec`; una generazione per prompt, nessun rifiuto o tentativo ripetuto. Modello e riscrittura non esposti.

### SPEDIAMOTI DUNQUE IN O-AHIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.ExtremelyViolentBlow` |
| source | `originali/bruiser.ExtremelyViolentBlow-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2583161 / `213e237b325d54631fd66bb4a7450f31451a8828099d5eeffe8341ecf1e36e73` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `1bd4439c42d516861d5ece2f86f14ecf249b1a8ab3dfaf070d207d2f783ad45f` |
| Allegato effettivo | `originali/bruiser.ExtremelyViolentBlow.png`: `e477d1735a916f199feebabce60c2a2fc0bb832a5784e6bff90da6461279590f` |
| Anteprima | [WebP](anteprime/bruiser.ExtremelyViolentBlow-3.webp), 512 px, qualità 80 |
| Controllo | Pugno a contatto e traiettoria coerente; avventore ancora vicino al bordo. |
| Esito | Conservata per il giudizio. |

### GARGANTUESCO IMPATTO SUL TU

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SuperImpact` |
| source | `originali/bruiser.SuperImpact-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2802381 / `8e520d5a2d19bbfeb3bd73bb587d6fce0976570073b8dea731cc10eff029b5c5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `0141a8da85424ba2970fab6bebafd9d53222c8e5bcd85c18817f0944eefeb56b` |
| Allegato effettivo | `originali/bruiser.SuperImpact-2.png`: `bfe161c03698b1dd68df3a5095a01b2c836d88f916673883584b4bbcdf044d4d` |
| Anteprima | [WebP](anteprime/bruiser.SuperImpact-3.webp), 512 px, qualità 80 |
| Controllo | Ciabatte visibili; dita visibili insieme ai calzini, dettaglio da giudicare. |
| Esito | Conservata per il giudizio. |

### LIEVE FASTIDIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleRage` |
| source | `originali/bruiser.character.LittleRage-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2683217 / `8f3bae1aad9644cc5e611ba34e9698620c01e8ce542d8933dae3d698bf63bd73` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `faa1c147715d403477c5e4015399ce64b4b3aa89db9acbf4b3c279c632cd2cc6` |
| Allegato effettivo | `originali/bruiser.character.LittleRage-2.png`: `99ac18386436758edb84d281581f13e8d12a19c58f0c2081e2773c99bca139f1` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleRage-3.webp), 512 px, qualità 80 |
| Controllo | Pugno sulla guancia e sorriso visibili; espressione piccola a 60 px. |
| Esito | Conservata per il giudizio. |

### SVEGLIAMOCI - MA TU NO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleSmack` |
| source | `originali/bruiser.character.LittleSmack-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2832624 / `2495c55cb523b1a8c8d09fe06b91351635ae00814184270685d6a920731dbc15` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `8d9e08d8760fa5b36dd9217ba43279677b26521b3fb8bd480569ad249e1c2a01` |
| Allegato effettivo | `originali/bruiser.character.LittleSmack-3.png`: `0da8cd215cf4c50c0e16a3f3b8416e65d8df86be1251161bd62009004e6bdb70` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleSmack-4.webp), 512 px, qualità 80 |
| Controllo | Due mani ai lati della testa; la posizione delle dita e il gesto meritano giudizio. |
| Esito | Conservata per il giudizio. |


## Terzo giudizio e correzioni del lotto 1

Il proprietario approva ADOPERIAMOTI con «ok» e chiede immagini che comunichino «un senso di movimento, di azione, di violenza». Quattro [prompt](lotto-01-spazienzio.md#terzo-giudizio-correzioni-del-lotto-1) committati in `521a02e`; una generazione per prompt, nessun rifiuto o tentativo ripetuto. Modello e riscrittura non esposti.

### SPEDIAMOTI DUNQUE IN O-AHIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.ExtremelyViolentBlow` |
| source | `originali/bruiser.ExtremelyViolentBlow-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2488482 / `290f537daaf61af081cc75c0b7608081f550ca876ffead2a34ed73ba139e61a8` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `ed98121f1b46e79d2557428b59e75240736c2decdec19a5a9b2b1b8b7d3a5595` |
| Allegato effettivo | `originali/bruiser.ExtremelyViolentBlow-3.png`: `213e237b325d54631fd66bb4a7450f31451a8828099d5eeffe8341ecf1e36e73` |
| Anteprima | [WebP](anteprime/bruiser.ExtremelyViolentBlow-4.webp), 512 px, qualità 80 |
| Nota | Lancio per i piedi e movimento visibili; Spazienzio indossa scarpe invece delle ciabatte. |
| Esito | Conservata per il giudizio. |

### GARGANTUESCO IMPATTO SUL TU

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SuperImpact` |
| source | `originali/bruiser.SuperImpact-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3059863 / `525d313f805ea598af1d78a2c10c8265695db65f8308eb13d3b2b72c68f17aaa` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `81b9250c73480edc0216fcc419efcbb6aa63cd66dc3aed18505fc9a71465692b` |
| Allegato effettivo | `originali/bruiser.SuperImpact-3.png`: `8e520d5a2d19bbfeb3bd73bb587d6fce0976570073b8dea731cc10eff029b5c5` |
| Anteprima | [WebP](anteprime/bruiser.SuperImpact-4.webp), 512 px, qualità 80 |
| Nota | Volto arrabbiato, impatto e movimento marcati; piedi fuori campo. |
| Esito | Conservata per il giudizio. |

### LIEVE FASTIDIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleRage` |
| source | `originali/bruiser.character.LittleRage-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3131825 / `6040aa38b656669552614c8720c98b7c8599a31e77a4295d9a1541857a71abe4` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `ed317d0a5fe41f1035d9de080f97b1e3e30a9e0e36ec7efdfd682154816496f2` |
| Allegato effettivo | `originali/bruiser.character.LittleRage-3.png`: `8f3bae1aad9644cc5e611ba34e9698620c01e8ce542d8933dae3d698bf63bd73` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleRage-4.webp), 512 px, qualità 80 |
| Nota | Primo piano con pugno sulla guancia e sorriso; il volto è molto deformato dal colpo. |
| Esito | Conservata per il giudizio. |

### SVEGLIAMOCI - MA TU NO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleSmack` |
| source | `originali/bruiser.character.LittleSmack-5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2928787 / `f96e2d0af68916c80e0f507ee44c07cee51126af496e869ba77af1b3de4dd9b3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-25 |
| promptSha256 | `dcc91dfacb0309807c2bea54c0c2c7fab30525df980c8fa0ac5083fb293c8722` |
| Allegato effettivo | `originali/bruiser.character.LittleSmack-4.png`: `2495c55cb523b1a8c8d09fe06b91351635ae00814184270685d6a920731dbc15` |
| Anteprima | [WebP](anteprime/bruiser.character.LittleSmack-5.webp), 512 px, qualità 80 |
| Nota | Due mani ai lati della testa; orecchie coperte e anatomia delle dita da giudicare. |
| Esito | Conservata per il giudizio. |


## Quarto giudizio: correzioni del lotto 1

Tre [prompt letterali](lotto-01-spazienzio.md#quarto-giudizio-correzioni-del-lotto-1) committati in `b8c42c7`; una generazione per carta, nessun tentativo ripetuto, scarto o rifiuto. Modello e riscrittura dello strumento non esposti. Originali fuori da git; giudizio del proprietario in attesa.

### GARGANTUESCO IMPATTO SUL TU

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SuperImpact` |
| source | `originali/bruiser.SuperImpact-5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2958669 / `546245494baf2031ef4e3db998cf31e21610c72884c052bf6b90af1ef19d3f69` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| promptSha256 | `90e568af925fce3a19ff7b443f6ecf855c6d4c1da2df47ecbdb347853e6fd735` |
| Allegati effettivi | `originali/bruiser.SuperImpact-4.png`: `525d313f805ea598af1d78a2c10c8265695db65f8308eb13d3b2b72c68f17aaa`; `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Riscrittura | Non esposta. |
| Tentativi scartati / rifiuti | Nessuno. |
| Anteprima | [WebP](anteprime/bruiser.SuperImpact-5.webp), 512 px, qualità 80 |
| Nota | A 60 px il pugno e il bersaglio si distinguono; la mano in alto è vicina al bordo e la pelle resta molto arancione. |
| Giudizio del proprietario | Approvata: «il resto va bene» (sesto giudizio, [D204](../../../set-base-decisioni.md#decisioni-del-proprietario)). |

### LIEVE FASTIDIO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleRage` |
| source | `originali/bruiser.character.LittleRage-5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3369726 / `bc162dcb63c843c8e3ace4e2f38467c8afdebe4ae516f5defb16a094b1c987a9` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| promptSha256 | `60d71c07d4786901c3691144472a90da25d7f61f5b410f9d9a7f5d7d8ca59421` |
| Allegati effettivi | `originali/bruiser.character.LittleRage-4.png`: `6040aa38b656669552614c8720c98b7c8599a31e77a4295d9a1541857a71abe4`; `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Riscrittura | Non esposta. |
| Tentativi scartati / rifiuti | Nessuno. |
| Anteprima | [WebP](anteprime/bruiser.character.LittleRage-5.webp), 512 px, qualità 80 |
| Nota | A 60 px sorriso e contatto sono leggibili; la deformazione della guancia resta marcata. |
| Giudizio del proprietario | Approvata: «il resto va bene» (sesto giudizio, [D204](../../../set-base-decisioni.md#decisioni-del-proprietario)). |

### SVEGLIAMOCI - MA TU NO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleSmack` |
| source | `originali/bruiser.character.LittleSmack-6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3060506 / `050ee2fb2f8cdb712604d237cba9c3a4c173686fa5007a995e9360f414e0dc81` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| promptSha256 | `341cb3d14291e9fe430fcce94f08541f9c589386117faf2cf5632dd60d3c0673` |
| Allegati effettivi | `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Riscrittura | Non esposta. |
| Tentativi scartati / rifiuti | Nessuno. |
| Anteprima | [WebP](anteprime/bruiser.character.LittleSmack-6.webp), 512 px, qualità 80 |
| Nota | A 60 px lo schiaffo e le stelle si leggono; il palmo copre il viso e le dita sono difficili da distinguere. |
| Giudizio del proprietario | Rifiutata: «la mano è orientata male»; richiesto un pugno a martello. |


## Quinto giudizio: SVEGLIAMOCI - MA TU NO

Il proprietario rifiuta la versione 6: «la mano è orientata male» e chiede «spazienzio che tira un cazzotto a martello col pugno chiuso sopra la testa dell'avventore». [Prompt](lotto-01-spazienzio.md#quinto-giudizio-correzione-di-svegliamoci---ma-tu-no) committato in `0ef26e2`; una generazione, nessun tentativo ripetuto o rifiuto dello strumento.

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleSmack` |
| source | `originali/bruiser.character.LittleSmack-7.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3214958 / `fd12338c8c22746b2a8657b7f48e73a85a33cc6b4e9c5dd3a8cc1e32eea52f0e` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| promptSha256 | `d57fb12b0e06c2727e75f4cbb8a0ca037eea0ec4b47d6f5bb2d11905e2a71a96` |
| Allegati effettivi | `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Riscrittura | Non esposta. |
| Tentativi scartati / rifiuti | Nessuno. |
| Anteprima | [WebP](anteprime/bruiser.character.LittleSmack-7.webp), 512 px, qualità 80 |
| Nota | Il pugno chiuso tocca la testa; a 60 px contatto e avventore si distinguono, ma l’avventore è vicino ai bordi. |
| Giudizio del proprietario | Da correggere: «non si vede l'avventore, è tutto capelli» (sesto giudizio); superata dalla versione 8. |


## Sesto giudizio: SVEGLIAMOCI - MA TU NO

Il proprietario chiede una faccia stordita per l’avventore e dice «il resto va bene»: approvate le altre immagini presentate, comprese SuperImpact-5, LittleRage-5 e ExtremelyViolentBlow-4. La versione LittleSmack-7 resta da correggere perché l’avventore non si vede. Prompt committato in `4e00cb9`; una generazione, nessuna ripetizione o rifiuto.

| Campo | Valore |
|---|---|
| bindingName | `bruiser.character.LittleSmack` |
| source | `originali/bruiser.character.LittleSmack-8.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2982301 / `0769e6d697a71dbcf0aa0068dda42231147c2cd238366076e3614fa818c75dce` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| promptSha256 | `d9d0f0eb07e305b1b524e52e39149c343abd54b29973bc4644e6212852ad465c` |
| Allegato effettivo | `originali/bruiser.character.LittleSmack-7.png`: `fd12338c8c22746b2a8657b7f48e73a85a33cc6b4e9c5dd3a8cc1e32eea52f0e` |
| Riscrittura | Non esposta. |
| Tentativi scartati / rifiuti | Nessuno. |
| Anteprima | [WebP](anteprime/bruiser.character.LittleSmack-8.webp), 512 px, qualità 80 |
| Nota | Il volto stordito e il contatto sono visibili; a 60 px il viso è piccolo. Lo sfondo è più scuro e meno dettagliato della versione 7. |
| Giudizio del proprietario | Approvata: «sì, approvo SVEGLIAMOCI-8» ([D204](../../../set-base-decisioni.md#decisioni-del-proprietario)). |


## Chiusura del lotto 1

Chiuso il 26 novembre 2026 ([D204](../../../set-base-decisioni.md#decisioni-del-proprietario)). Versioni scelte, tutte con l'originale presente in `originali/`:

| Carta | bindingName | Versione | Anteprima |
|---|---|---|---|
| SGOMBERIAMOVI | `base.bruiser.TiFaccioSpazio` | 1 | [WebP](anteprime/base.bruiser.TiFaccioSpazio.webp) |
| VIOLENZAZIONE | `base.spazienzio.bound.TestaAlMuro` | 2 | [WebP](anteprime/base.spazienzio.bound.TestaAlMuro-2.webp) |
| SPEDIAMOTI DUNQUE IN O-AHIO | `bruiser.ExtremelyViolentBlow` | 4 | [WebP](anteprime/bruiser.ExtremelyViolentBlow-4.webp) |
| PAZIENZA: FINITA | `bruiser.Glare` | 1 | [WebP](anteprime/bruiser.Glare.webp) |
| NON GIOCARE COL COLTELLO NO | `bruiser.MadeOfStone` | 2 | [WebP](anteprime/bruiser.MadeOfStone-2.webp) |
| GARGANTUESCO IMPATTO SUL TU | `bruiser.SuperImpact` | 5 | [WebP](anteprime/bruiser.SuperImpact-5.webp) |
| FAI BASTA | `bruiser.YouStop` | 1 | [WebP](anteprime/bruiser.YouStop.webp) |
| LIEVE FASTIDIO | `bruiser.character.LittleRage` | 5 | [WebP](anteprime/bruiser.character.LittleRage-5.webp) |
| SVEGLIAMOCI - MA TU NO | `bruiser.character.LittleSmack` | 8 | [WebP](anteprime/bruiser.character.LittleSmack-8.webp) |
| ADOPERIAMOTI | `com.basic.BruiserGrab` | 2 | [WebP](anteprime/com.basic.BruiserGrab-2.webp) |

Eccezione alla guida di stile: in SVEGLIAMOCI-8 l'avventore ha un volto generico e stordito, su richiesta del proprietario; non vale per le altre carte.

## Lotto 2 — Mara

[Prompt letterali](lotto-02-mara.md), commit `2799716`. Una generazione per prompt, in ordine; nessun rifiuto, tentativo ripetuto o scartato. Modello e riscrittura non esposti; nessun campo negativo separato. Gli originali sono copie non modificate, fuori da git. [Pagina di giudizio](giudizio-lotto-02.html).

### Lazo del Rider

| Campo | Valore |
|---|---|
| bindingName | `base.mara.CinghiataDiTraverso` |
| promptSha256 | `fe5732ad7703de420cf590f99c8ddeaaeaadef858cc78e6c5e4f9a2715da2b9c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.CinghiataDiTraverso.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2910124 / `5c1ad6e2c0def41eb5756549cbd8f4125e2e032739e62d84c71c3b260ac20d07` |
| Anteprima | [WebP](anteprime/base.mara.CinghiataDiTraverso.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mara e la cinghia si distinguono; il contatto con l’avversario è poco evidente. |
| Giudizio del proprietario | In attesa. |

### Requisire al Volo

| Campo | Valore |
|---|---|
| bindingName | `base.mara.PresoAlVolo` |
| promptSha256 | `490ab2b9dafdf97f87018b5f9d3b628e9b79559d8e756094a5663996632abdf9` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.PresoAlVolo.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2938631 / `355214c1b7dde700e3dbcfbab27b35fba49a9af9b6436c8e706529d55d0d965f` |
| Anteprima | [WebP](anteprime/base.mara.PresoAlVolo.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mara e il pacco si distinguono; il gesto di prenderlo dallo zaino è meno chiaro. |
| Giudizio del proprietario | In attesa. |

### Sgommata

| Campo | Valore |
|---|---|
| bindingName | `base.mara.Sgommata` |
| promptSha256 | `e97c47e635e6ec3cb839c84c7d210f6f5f38dcce82cda5eb1825c06b66542092` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.Sgommata.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3029351 / `84727d5ec84b6b2414ba3cb39b217af97f5f629203409727fee5a6b5f46a8d04` |
| Anteprima | [WebP](anteprime/base.mara.Sgommata.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bicicletta e sbandata leggibili; il contatto con l’avversario non è evidente. |
| Giudizio del proprietario | In attesa. |

### Slalom d'Avvicinamento

| Campo | Valore |
|---|---|
| bindingName | `base.mara.Slalom` |
| promptSha256 | `0c3f528f9e003dc728bfaffbe5bb08f1fa83a786588aab5f9975ccc71a360661` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.Slalom.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2881171 / `27f60b7faceed0dded2a7fc60f27a54cec37ba91e4035e04542140225614188c` |
| Anteprima | [WebP](anteprime/base.mara.Slalom.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | La corsa fra gli sgabelli si legge; il percorso a slalom è meno evidente. |
| Giudizio del proprietario | In attesa. |

### Agilità Innaturale

| Campo | Valore |
|---|---|
| bindingName | `base.mara.SorpassoInCurva` |
| promptSha256 | `3a95b8b7ef7d2a41c4447a36d6ffd784cd0fee576857ff29c2cf6b4e60d14fc9` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.SorpassoInCurva.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2836092 / `2810f3b76a68d146313b8e7bb3ee4dc6d6d9695fb3b5b1ab2361a3cbaf6328b7` |
| Anteprima | [WebP](anteprime/base.mara.SorpassoInCurva.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Il braccio teso e l’avversario si distinguono; il movimento di sorpasso è meno chiaro. |
| Giudizio del proprietario | In attesa. |

### Traiettoria Imprevedibile

| Campo | Valore |
|---|---|
| bindingName | `base.mara.TiStringoLaCurva` |
| promptSha256 | `3e23a11444c1f52b9a598c26c00d2759d64e8305adcb41606f0f4e5a563cbfc4` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.TiStringoLaCurva.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2876941 / `36732464ab1cd8f4b41bf92384cc55d7f2af06a21935fcebd2a6da7a8990c2ad` |
| Anteprima | [WebP](anteprime/base.mara.TiStringoLaCurva.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | La corsa e il cambio di direzione si suggeriscono; l’avversario è piccolo. |
| Giudizio del proprietario | In attesa. |

### Unta e Bisunta

| Campo | Valore |
|---|---|
| bindingName | `base.mara.TraDueParaurti` |
| promptSha256 | `21882994652d0be51293adc6297f35b96096acd77e7e6f0489de28f41c748bee` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.TraDueParaurti.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2795106 / `64fb6c231be0c3a72fd832f579e7b329a2a9c686cf40dcc6b7d0826057087d09` |
| Anteprima | [WebP](anteprime/base.mara.TraDueParaurti.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | La presa sul braccio e la torsione si distinguono; l’effetto unto è poco visibile. |
| Giudizio del proprietario | In attesa. |

### Semaforo Rosso

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.CambioMarcia` |
| promptSha256 | `d6360f6cf246ffe6237d08b0457efd251c822ceb4a39979a0d9a66535cb3058a` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.CambioMarcia.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2767119 / `f83be5de0e50470de63e68f0fee98b74cca61f706abb0acd699a1a8d5cb3a988` |
| Anteprima | [WebP](anteprime/base.mara.bound.CambioMarcia.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | La mano contro l’avversario e l’arresto si distinguono. |
| Giudizio del proprietario | In attesa. |

### Tagliare la Strada

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.ColpoDiStriscio` |
| promptSha256 | `5afd8d8ae74b7f7677456c8f055a2d61c01fa69fe1cbbe63a35531e1d2a12f82` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.ColpoDiStriscio.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2824070 / `b133eceac313c30c0a4f2261cc9f6e788cdc0b1061850a5f68a041266181e099` |
| Anteprima | [WebP](anteprime/base.mara.bound.ColpoDiStriscio.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | La corsa davanti all’avversario si distingue; le figure si sovrappongono. |
| Giudizio del proprietario | In attesa. |

### Sventare l'Assassinio

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.PassoStretto` |
| promptSha256 | `f77c10e9182bfd0a6c6e5cf2d6bc2a40794d2be475d117d93d5e6b4662b3df05` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.PassoStretto.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2770033 / `3058eac329e6c20150e218dc083179a32a6a6be49ad416ae5e6964d7b3e035fa` |
| Anteprima | [WebP](anteprime/base.mara.bound.PassoStretto.webp), 512 px, qualità 80 |
| Associazione | certa |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Il bicchiere che vola e il gesto della mano si distinguono. |
| Giudizio del proprietario | In attesa. |

### Primo giudizio del proprietario — lotto 2

26 novembre 2026. Slalom d’Avvicinamento: «bella», approvata. Correzioni richieste: mano in più in Lazo e Sventare; Requisire deve mettere il pacco nello zaino; Sgommata e Tagliare in bici fuori dal bar; rendere leggibili Agilità e Traiettoria; unto dei kebab e lieve sorriso in Unta; pollice e sguardo soddisfatto verso l’avventore in Semaforo. «Smettiamo di fare tutti gli avventori incappucciati»: avventori anonimi, senza cappucci. Prompt del giro aggiunti prima delle generazioni.

### Generazioni dopo il primo giudizio — lotto 2

Prompt preventivi: `4606e64`; rimozione localizzata di Lazo: `ea7dad2`. Dieci chiamate, una per prompt, nessun rifiuto o rilancio. Lazo versione 2 ha rimosso il casco ma lasciato l’arto: conservata e superata dalla versione 3 su indicazione con maschera del proprietario. Modello e riscrittura non esposti. Originali copiati senza modifica, fuori da git.

#### Lazo del Rider — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.CinghiataDiTraverso` |
| promptSha256 | `d06fff61d0c19afee1ed3963654d9b6c81349a5e7d8cebcc1a8b950d20c4ca21` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `originali/base.mara.CinghiataDiTraverso.png`: `5c1ad6e2c0def41eb5756549cbd8f4125e2e032739e62d84c71c3b260ac20d07` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.CinghiataDiTraverso-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2940334 / `e74e5bc6ed3df5386bdc7b100d9feef7aa2f5fe38d2ebf4201a693ff526fdbf0` |
| Anteprima | [WebP](anteprime/base.mara.CinghiataDiTraverso-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Cinghia e avventore leggibili; nella versione 2 resta il braccio pendente, corretto nella 3. |
| Giudizio del proprietario | In attesa. |

#### Requisire al Volo — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.PresoAlVolo` |
| promptSha256 | `c2c394c5cf1af952a391b2667e40aaba34e07318104553228c9a6ba1a056b9fa` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `originali/base.mara.PresoAlVolo.png`: `355214c1b7dde700e3dbcfbab27b35fba49a9af9b6436c8e706529d55d0d965f` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.PresoAlVolo-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2943439 / `d64d56cdfdb0c7a1daf9b34b287b57d91de29f5b89aa0dff85e09d622eb69ef8` |
| Anteprima | [WebP](anteprime/base.mara.PresoAlVolo-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Il pacco entra nello zaino; la direzione è segnalata anche da una freccia grafica. |
| Giudizio del proprietario | In attesa. |

#### Sgommata — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.Sgommata` |
| promptSha256 | `c70cdcd16d0baf2d849d7f1e8674732cd0222d578ec6f146cb31da2a89f584a3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `originali/base.mara.Sgommata.png`: `84727d5ec84b6b2414ba3cb39b217af97f5f629203409727fee5a6b5f46a8d04`; `../../carriere/asset/tutorial/sfondi/s1-esterno.webp`: `19f020fe6689b2de7261dfe7c1bcff9608a6509539c7fb5ab18363a85687a1d6` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.Sgommata-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3504046 / `f591c9c5226b0070db44f678c5cdb5bfb7bb11850d47ae005a037858ba0c7d75` |
| Anteprima | [WebP](anteprime/base.mara.Sgommata-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Sbandata in bici davanti alla facciata del bar. |
| Giudizio del proprietario | In attesa. |

#### Agilità Innaturale — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.SorpassoInCurva` |
| promptSha256 | `e0796e6b2cd2b30d492f9c2e92558f01dbdcc13081ecc4a3e3cc4e0d183e9228` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `../identikit/riferimenti/mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `../../carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.SorpassoInCurva-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2761222 / `5584a6a159680461c5dceb874ed05d2eedeef2be3ec88c8b26c6822b29b0a5df` |
| Anteprima | [WebP](anteprime/base.mara.SorpassoInCurva-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Il salto sullo sgabello e la schivata si distinguono. |
| Giudizio del proprietario | In attesa. |

#### Traiettoria Imprevedibile — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.TiStringoLaCurva` |
| promptSha256 | `5ac2261fb156f12ae3a3556b53bb4b8abb5baf01bd7a3e9a4f02ef15b17f773d` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `../identikit/riferimenti/mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `../../carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.TiStringoLaCurva-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2975642 / `bbb98562d6a28b92220c4e8ebdd1599e53d17a2669ef961b42f2235683970fb7` |
| Anteprima | [WebP](anteprime/base.mara.TiStringoLaCurva-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Piede piantato e torsione suggeriscono il cambio di direzione. |
| Giudizio del proprietario | In attesa. |

#### Unta e Bisunta — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.TraDueParaurti` |
| promptSha256 | `611dd6ddf3f0e49e5ea494fa6d7414f309806f586071a20710b30f22f50fe040` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `originali/base.mara.TraDueParaurti.png`: `64fb6c231be0c3a72fd832f579e7b329a2a9c686cf40dcc6b7d0826057087d09` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.TraDueParaurti-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2788215 / `b7183fd293604bb4af5aa1b9092bf42f89bb8ca8d6a737b6847ee11a16f43817` |
| Anteprima | [WebP](anteprime/base.mara.TraDueParaurti-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Sorriso e grandi macchie unte visibili; kebab spunta dallo zaino. |
| Giudizio del proprietario | In attesa. |

#### Semaforo Rosso — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.CambioMarcia` |
| promptSha256 | `58c472b60f6afd246649a98f2a3d682b8890b6b0bfbb5ee119a4b546356e34c1` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `originali/base.mara.bound.CambioMarcia.png`: `f83be5de0e50470de63e68f0fee98b74cca61f706abb0acd699a1a8d5cb3a988` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.CambioMarcia-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2739946 / `061430435258c60ff2602c4da62479d2e30ea5ed179e9515125d7b564dbbe2d6` |
| Anteprima | [WebP](anteprime/base.mara.bound.CambioMarcia-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Mara guarda soddisfatta l’avventore; il pollice resta piccolo a 60 px. |
| Giudizio del proprietario | In attesa. |

#### Tagliare la Strada — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.ColpoDiStriscio` |
| promptSha256 | `b4e74a7e30a9b7fcce0c5aaadeecc0ba16eb04159189654fcfc7c86dc4b98343` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `../identikit/riferimenti/mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; `../../carriere/asset/tutorial/sfondi/s1-esterno.webp`: `19f020fe6689b2de7261dfe7c1bcff9608a6509539c7fb5ab18363a85687a1d6` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.ColpoDiStriscio-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3066389 / `b67918357a262fe7bb3e12172bb062e84ab48308b41b3622c9afe9aa3d47d2ab` |
| Anteprima | [WebP](anteprime/base.mara.bound.ColpoDiStriscio-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | La bici attraversa la strada davanti all’avventore. |
| Giudizio del proprietario | In attesa. |

#### Sventare l'Assassinio — 2

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.PassoStretto` |
| promptSha256 | `acfa1fb7f0d11a9893d8205e47ef9eedea5d766d290284886f010bb134839aad` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | ; `originali/base.mara.bound.PassoStretto.png`: `3058eac329e6c20150e218dc083179a32a6a6be49ad416ae5e6964d7b3e035fa` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.PassoStretto-2.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2564188 / `2425e489e490597074138f416bb189eb7965fbb51966a7e51a02f8cffc04963d` |
| Anteprima | [WebP](anteprime/base.mara.bound.PassoStretto-2.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | La mano del casco a sinistra è rimossa; resta il gesto contro il bicchiere. |
| Giudizio del proprietario | In attesa. |

#### Lazo del Rider — 3

| Campo | Valore |
|---|---|
| bindingName | `base.mara.CinghiataDiTraverso` |
| promptSha256 | `754323b41a3b06d4b98158048bcd6dfe19bb9820057e4a050f0f990cffbb59d3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `originali/base.mara.CinghiataDiTraverso-2.png`: `e74e5bc6ed3df5386bdc7b100d9feef7aa2f5fe38d2ebf4201a693ff526fdbf0` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.CinghiataDiTraverso-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2916655 / `05e8271ed5f893dcbadcdaecb4f6a1da25539c29e3318e6c1ed1d3ec8ad21707` |
| Anteprima | [WebP](anteprime/base.mara.CinghiataDiTraverso-3.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessun rilancio; Lazo 2 superata dalla 3. |
| Controllo a 60 px | Braccio pendente rimosso; rimangono la cinghia e il gesto principale. |
| Giudizio del proprietario | In attesa. |

### Secondo giudizio del proprietario — lotto 2

26 novembre 2026. Approvate: Agilità Innaturale 2 («perfetta»), Traiettoria Imprevedibile 2 («ok»), Unta e Bisunta 2 («perfetta»), Semaforo Rosso 2, Sventare l’Assassinio 2, Lazo del Rider 3 («ok»). Slalom 1 resta approvata dal primo giudizio. Requisire torna alla prima versione con il braccio del casco corretto; Sgommata corregge il telaio; Tagliare corregge l’incrocio delle traiettorie.

### Generazioni dopo il secondo giudizio — lotto 2

Prompt preventivi: `0219059`. Tre chiamate, una per prompt; nessun rifiuto, rilancio o tentativo scartato. Modello e riscrittura non esposti. Originali copiati senza modifica, fuori da git.

#### Requisire al Volo — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.mara.PresoAlVolo` |
| promptSha256 | `28e1b862121a478e1801e2e7d2cf942d8d4afe549008d12eb8ba662233531ab3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `originali/base.mara.PresoAlVolo.png`: `355214c1b7dde700e3dbcfbab27b35fba49a9af9b6436c8e706529d55d0d965f` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.PresoAlVolo-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2809860 / `43b29c5aec0231d5d20bd131573cfbc5414b9b7dfd9b4b29ad5a497e4ce764b3` |
| Anteprima | [WebP](anteprime/base.mara.PresoAlVolo-3.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Braccio del casco più disteso; il pacco e lo zaino restano quelli della prima versione. |
| Giudizio del proprietario | In attesa. |

#### Sgommata — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.mara.Sgommata` |
| promptSha256 | `20dfbe696b25677f7792cf4a01cf3d8cfb362ead34fe95858daadf8eaceb2a3f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `originali/base.mara.Sgommata-2.png`: `f591c9c5226b0070db44f678c5cdb5bfb7bb11850d47ae005a037858ba0c7d75` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.Sgommata-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2965937 / `9986e66c6f4422d840b83f477fbb9b3b4881c72fe9d50c6bb31a347d2db3e3ea` |
| Anteprima | [WebP](anteprime/base.mara.Sgommata-3.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Telaio con tubi continui e triangoli più regolari; sbandata conservata. |
| Giudizio del proprietario | In attesa. |

#### Tagliare la Strada — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.ColpoDiStriscio` |
| promptSha256 | `d840e963a3974dddb39c6ba45f3f1a0f640f95c244e18618ce9cb763afcd6588` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `originali/base.mara.bound.ColpoDiStriscio-2.png`: `b67918357a262fe7bb3e12172bb062e84ab48308b41b3622c9afe9aa3d47d2ab` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.ColpoDiStriscio-3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3035713 / `594d73132c74b3f67b507b97d4e5e7822cb9f2a8f5bdcebd8c7e09eb5cc17a23` |
| Anteprima | [WebP](anteprime/base.mara.bound.ColpoDiStriscio-3.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bici di profilo davanti alle gambe dell’avventore; arresto e traiettorie perpendicolari più chiari. |
| Giudizio del proprietario | In attesa. |

### Terzo giudizio del proprietario — lotto 2

26 novembre 2026: Requisire al Volo 3 e Sgommata 3 approvate («ok»). Tagliare la Strada 3: tutto perfetto salvo la presa; la mano deve reggere la manopola più lontana dall’osservatore. Nuovo prompt preventivo per la sola correzione locale, versione 4. Nove carte approvate, una in attesa.

### Tagliare la Strada — versione 4

Prompt preventivo `b7c1bfc`. Una chiamata; nessun rifiuto, rilancio o tentativo scartato.

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.ColpoDiStriscio` |
| promptSha256 | `84dc30880d2067b898fae2b8ae79246b2c00b4db67653758a083b9fe31d0893c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `originali/base.mara.bound.ColpoDiStriscio-3.png`: `594d73132c74b3f67b507b97d4e5e7822cb9f2a8f5bdcebd8c7e09eb5cc17a23` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.ColpoDiStriscio-4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2677163 / `ea55dcc4876bdead5ad3acad353601c06aaa579cacc05eee792fc134997d37fb` |
| Anteprima | [WebP](anteprime/base.mara.bound.ColpoDiStriscio-4.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Presa spostata sulla manopola lontana; quella vicina è libera. Il dettaglio richiede la vista grande. |
| Giudizio del proprietario | In attesa. |

### Quarto giudizio del proprietario — lotto 2

26 novembre 2026. Tagliare 4 respinta: manubrio strano e bici troppo lunga. Richiesta: pedalare senza mani sul manubrio, una mano tiene il casco e l’altra allontana l’avventore; bici più proporzionata. Prompt preventivo della versione 5 nel documento del lotto. Nove carte restano approvate.

### Tagliare la Strada — versione 5

Prompt preventivo `e94120a`. Una chiamata; nessun rifiuto, rilancio o tentativo scartato.

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.ColpoDiStriscio` |
| promptSha256 | `076af5c6f716ae95a27baed31aa4a66e5c7768bc6cd783cfe3f8e758aceb0f11` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `originali/base.mara.bound.ColpoDiStriscio-4.png`: `ea55dcc4876bdead5ad3acad353601c06aaa579cacc05eee792fc134997d37fb` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.ColpoDiStriscio-5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2805203 / `c245ad7b698f247d7e5ed27f9cea59fc0bcb3c1b1b900960fd994c9499622e92` |
| Anteprima | [WebP](anteprime/base.mara.bound.ColpoDiStriscio-5.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bici più compatta e manubrio libero; braccio teso e avventore respinto si distinguono. |
| Giudizio del proprietario | In attesa. |

### Quinto giudizio del proprietario — lotto 2

26 novembre 2026: Tagliare 5 non accettata. Si torna alla versione 3 spostando solo la mano verso l’avventore, senza toccarlo e senza modificarlo. Bici e resto della scena da preservare. Prompt preventivo della versione 6.

### Tagliare la Strada — versione 6

Prompt preventivo `86b0062`. Una chiamata; nessun rifiuto, rilancio o tentativo scartato.

| Campo | Valore |
|---|---|
| bindingName | `base.mara.bound.ColpoDiStriscio` |
| promptSha256 | `98ac0fe2c761664a7c0317210de4e66384a9a0e970b951edf4e1f4039da69c5c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | `originali/base.mara.bound.ColpoDiStriscio-3.png`: `594d73132c74b3f67b507b97d4e5e7822cb9f2a8f5bdcebd8c7e09eb5cc17a23` |
| Prompt riscritto | non esposto |
| source | `originali/base.mara.bound.ColpoDiStriscio-6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2638841 / `fc23766951638484890183c40415c5604fc5d4ce1b6ce561afc854760494fbfe` |
| Anteprima | [WebP](anteprime/base.mara.bound.ColpoDiStriscio-6.webp), 512 px, qualità 80 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mano aperta rivolta verso l’avventore; gesto piccolo. Bici e avventore conservano la composizione della 3. La distanza dalle dita va giudicata in grande. |
| Giudizio del proprietario | Approvata: «va bene», 26 novembre 2026. |

## Chiusura del lotto 2

26 novembre 2026. Il proprietario approva Tagliare la Strada 6: «va bene». Con le approvazioni dei giri precedenti, tutte le dieci carte di Mara sono approvate. Versioni scelte:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| Lazo del Rider | `base.mara.CinghiataDiTraverso` | 3 | [WebP](anteprime/base.mara.CinghiataDiTraverso-3.webp) |
| Requisire al Volo | `base.mara.PresoAlVolo` | 3 | [WebP](anteprime/base.mara.PresoAlVolo-3.webp) |
| Sgommata | `base.mara.Sgommata` | 3 | [WebP](anteprime/base.mara.Sgommata-3.webp) |
| Slalom d’Avvicinamento | `base.mara.Slalom` | 1 | [WebP](anteprime/base.mara.Slalom.webp) |
| Agilità Innaturale | `base.mara.SorpassoInCurva` | 2 | [WebP](anteprime/base.mara.SorpassoInCurva-2.webp) |
| Traiettoria Imprevedibile | `base.mara.TiStringoLaCurva` | 2 | [WebP](anteprime/base.mara.TiStringoLaCurva-2.webp) |
| Unta e Bisunta | `base.mara.TraDueParaurti` | 2 | [WebP](anteprime/base.mara.TraDueParaurti-2.webp) |
| Semaforo Rosso | `base.mara.bound.CambioMarcia` | 2 | [WebP](anteprime/base.mara.bound.CambioMarcia-2.webp) |
| Tagliare la Strada | `base.mara.bound.ColpoDiStriscio` | 6 | [WebP](anteprime/base.mara.bound.ColpoDiStriscio-6.webp) |
| Sventare l’Assassinio | `base.mara.bound.PassoStretto` | 2 | [WebP](anteprime/base.mara.bound.PassoStretto-2.webp) |

Originali scelti verificati presenti in `originali/`, fuori da git; anteprime 512×512 WebP qualità 80. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.


## Lotto 3 — Celestina

[Prompt letterali](lotto-03-celestina.md), commit `2e220ec`, verificati invariati. Undici generazioni, una per prompt nell’ordine 1–11, con esclusivamente i due allegati nell’ordine dichiarato e impronte verificate: nessun rifiuto, rilancio, modifica o tentativo scartato. Modello e riscrittura non esposti; nessun campo negativo separato. I testi inviati sono i contenuti letterali dei blocchi, senza delimitatori né ritorno a capo finale; promptSha256 calcolato in UTF-8 con ritorni LF. Gli originali sono copie byte per byte dei PNG restituiti, fuori da git; anteprime a 512 × 512 px, WebP qualità 80. [Pagina di giudizio](giudizio-lotto-03.html).

**Diagnosi:** SHA-256 di entrambi gli allegati coincidenti; file dei prompt identico al commit indicato. Modifiche altrui già presenti nel checkout lasciate intatte. **Modifica:** solo originali esclusi da git, undici anteprime, questa sezione e pagina di giudizio; nessun comportamento o atteso cambiato. La generazione ha prodotto anomalie visive, conservate senza ritocchi e descritte nelle tabelle; il giudizio resta al proprietario.

### Desiderio Incontrollabile

| Campo | Valore |
|---|---|
| bindingName | `com.basic.ToxicGrab` |
| promptSha256 | `399da792fce55d31c170a17de87a9ebb0241f6fdb6be6c1e020d37e990e8c697` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/com.basic.ToxicGrab.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-256c17f0-cba3-4bcd-9c92-e564dd3b2035.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2977379 / `131213ec5e2bc0ce37c27dbfd569e5f0a5a76b7e555992c531ee39b31c53ab94` |
| Anteprima | [WebP](anteprime/com.basic.ToxicGrab.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 1, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mano alla bocca e volto leggibili; il piccolo avanzo di cibo non si distingue. |
| Anomalie visive | La tuta appare prugna brunito, con il violetto poco netto sotto la luce calda. |
| Giudizio del proprietario | In attesa. |

### Fondo del Posacenere

| Campo | Valore |
|---|---|
| bindingName | `junkie.character.PatheticBlade` |
| promptSha256 | `092644058f68f821a46a723f3e395b4f5e6ce8b2db4b0c2af789d734a19455ff` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.character.PatheticBlade.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-d806909b-9b23-4876-ab24-1c37d8f1ab2f.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3013310 / `0b2a968b72661b3d99524af16d7431f23b5b1e9541090a36369819ef1bd158d7` |
| Anteprima | [WebP](anteprime/junkie.character.PatheticBlade.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 2, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Posacenere rovesciato e mano alzata visibili; la scheggia è troppo piccola per identificarla. |
| Anomalie visive | La tuta appare prugna brunito; la scheggia viene mostrata sopra il mucchio. |
| Giudizio del proprietario | In attesa. |

### Rintanarsi nel Cappotto

| Campo | Valore |
|---|---|
| bindingName | `base.tossico.bound.RaschiareIlFondo` |
| promptSha256 | `e3cfa5d1532d06e0293dbf843bd8fe0377122abef1c757e2bf49499ddeb1f8d4` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.tossico.bound.RaschiareIlFondo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-55d976a9-36c7-4981-a454-b23b5d683660.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3065035 / `5f8528e63653ae9caad98141b8cbf6a1b0ea3dc9dd308744bd60541d6a61593a` |
| Anteprima | [WebP](anteprime/base.tossico.bound.RaschiareIlFondo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 3, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Cappotto e postura raccolta leggibili; le pieghe si fondono nelle ombre. |
| Anomalie visive | La tuta appare prugna brunito; la posa raccolta riprende in parte quella del riferimento. |
| Giudizio del proprietario | In attesa. |

### Tagliare la Dose

| Campo | Valore |
|---|---|
| bindingName | `junkie.character.RottenSmile` |
| promptSha256 | `d4c9f7f8dd5889b02873ef6171e834d3125dbf6cd22d9db0df20d46b1f3581d6` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.character.RottenSmile.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-860ad055-ba61-40fe-b00b-5d8d6144ab43.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3083496 / `8760af44427bf7dacbcc4d7c03d3be2c7c061a7a3ef1ef076234bd3fa6abe5d2` |
| Anteprima | [WebP](anteprime/junkie.character.RottenSmile.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 4, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Gesto di taglio e caramella rossa visibili; lama e singole porzioni poco distinte. |
| Anomalie visive | La tuta appare prugna brunito; tre spicchi separati e una porzione maggiore non formano quattro spicchi uguali. |
| Giudizio del proprietario | In attesa. |

### L'Ultimo Tiro

| Campo | Valore |
|---|---|
| bindingName | `junkie.LethalHeroinDose` |
| promptSha256 | `16a9bab3a5f14745a722806fde6a011a8c16595aa960bb5f57ce55ee3f340ee4` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.LethalHeroinDose.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-45cc9c57-231a-4ab9-af0c-c6c57aca7f34.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2939886 / `bb2dcb36f21801abf523e8580fe31ad392d755dd68ff79186f05cf170ca13fef` |
| Anteprima | [WebP](anteprime/junkie.LethalHeroinDose.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 5, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Nube e avversario arretrato leggibili; il filtro della sigaretta non si distingue. |
| Anomalie visive | Tre braccia visibili di Celestina: mano con sigaretta, appoggio sul gomito e ulteriore mano a terra. Tuta prugna brunito. |
| Giudizio del proprietario | In attesa. |

### Fare l'Inventario

| Campo | Valore |
|---|---|
| bindingName | `junkie.MethDrivenRage` |
| promptSha256 | `72cac89e8d0338a5af916f0c6abab90f71f27da10f3b55265776bbb89fba25e3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.MethDrivenRage.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-34c64093-cb5c-43b8-9bfc-dea30e55696c.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2981814 / `51288ff50ee955f3f648cef7728639f0b35ca9345daa19d30fb9cb4ea1e7b216` |
| Anteprima | [WebP](anteprime/junkie.MethDrivenRage.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 6, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mano lanciata e arco di oggetti visibili; i singoli oggetti non sono identificabili. |
| Anomalie visive | Il gesto è molto posato; tuta prugna brunito. |
| Giudizio del proprietario | In attesa. |

### Tossicone Scatarrante

| Campo | Valore |
|---|---|
| bindingName | `junkie.Cough` |
| promptSha256 | `fa34f735018af3ab41b35312f3a868b619058c1343d301766c3e17e4cff56d20` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.Cough.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-463a76b5-ee78-4031-adf4-3af9bf891004.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2870626 / `805f10b2ea11879bf952b38517913cf29e5938bf2091f5dae48bd1e6cead0582` |
| Anteprima | [WebP](anteprime/junkie.Cough.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 7, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Getto dalla bocca e avversario che si ritrae leggibili; mani minute e poco distinte. |
| Anomalie visive | Mano aggiuntiva alla gola, oltre alla mano sul tavolo e a quella sul ventre. Tuta prugna brunito. |
| Giudizio del proprietario | In attesa. |

### Metabolismo Corrotto

| Campo | Valore |
|---|---|
| bindingName | `junkie.PervertedMetabolism` |
| promptSha256 | `c5af64a11dd13ee026883ef4586b43e2610180177bebd4d141163eb2e65736ad` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.PervertedMetabolism.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-6d352617-e928-402f-a041-44a054baf259.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2710894 / `c5aba5753adfcb6edb4e8af20eeecb3713ca329f6095045efa4ca96415fec8e1` |
| Anteprima | [WebP](anteprime/junkie.PervertedMetabolism.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 8, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Braccia alzate e sagoma leggibili; le bottiglie ai piedi si confondono. |
| Anomalie visive | Alcune bottiglie hanno etichette; pugni entro il margine esterno del 5%. Tuta prugna brunito. |
| Giudizio del proprietario | In attesa. |

### Riflessi Aumentati dalla Speed

| Campo | Valore |
|---|---|
| bindingName | `junkie.AmphetamineReflexes` |
| promptSha256 | `9ef373451ed995ae2682c0bbf1e68e3bd86228b80fcf82726ed5a2161689fe52` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.AmphetamineReflexes.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-6fd12dd2-cdcb-47fc-9c98-836345ade014.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3074610 / `18c274f8b9b3da5ab8762af6f9edfbf2648d02a1b70a8a2d8406e39e2f6b5ab2` |
| Anteprima | [WebP](anteprime/junkie.AmphetamineReflexes.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 9, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Pugno alto e abbassamento di Celestina leggibili; dettagli del volto poco distinti. |
| Anomalie visive | La schivata è un abbassamento accovacciato; tuta prugna brunito. |
| Giudizio del proprietario | In attesa. |

### Trascinare nel Tunnel

| Campo | Valore |
|---|---|
| bindingName | `junkie.ToxicBloodDrain` |
| promptSha256 | `386e79acf8511555d8d16d5d2dd3d12efca25bcb63419a9667f687fe938d0664` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/junkie.ToxicBloodDrain.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-86bef904-0c37-4712-9331-62bcb3ede7ab.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2743989 / `b1df9cb07cf940239c703c66394f61de24f6acf2cd3c6662b524f15ff2c61c52` |
| Anteprima | [WebP](anteprime/junkie.ToxicBloodDrain.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 10, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Trazione tra le figure leggibile; stretta di mano minuta e ombra poco distinta. |
| Anomalie visive | L’ombra resta sul pavimento e non sale sull’avversario. Tuta prugna brunito. |
| Giudizio del proprietario | In attesa. |

### Un Assaggino

| Campo | Valore |
|---|---|
| bindingName | `base.tossico.UnAssaggino` |
| promptSha256 | `3019d624e522f1a710168b4b936a2e5cb819e9b3461ccb32feac2e668db4f7fc` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.tossico.UnAssaggino.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-8446db75-c897-4397-973c-d9d539107404.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2755646 / `e02a013fb8e47cb8853386755e63710b4b590ba85883d13340c69c7bf3d3e1a4` |
| Anteprima | [WebP](anteprime/base.tossico.UnAssaggino.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 11, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bicchiere alla bocca e mano del cliente protesa leggibili; annusare non è distinguibile. |
| Anomalie visive | Celestina è già seduta e beve; l’atto di annusare non è esplicito. Tuta prugna brunito. |
| Giudizio del proprietario | In attesa. |

**Verifica e consegna:** copie degli undici originali confrontate byte per byte con i file restituiti; dimensioni 1254 × 1254 px per tutti, undici anteprime 512 × 512 px WebP qualità 80 e controllo visivo sul foglio a 60 px. `git diff --check` senza errori; `python scripts/check-rules.py` verde; `python scripts/check-links.py` restituisce gli stessi 22 link mancanti rilevati prima della modifica, nessuno nuovo. Solo aggiunte al registro; nessun atteso cambiato. Modello e prompt riscritto non esposti dal tool, quindi non verificabili. Nessun atlas, client, catalogo, piano, README, decisione o guida modificati dal lotto; nessun push. Scelte prese: riduzione Lanczos per le anteprime; campi del giudizio compilabili senza salvataggio automatico. Tutte le undici carte attendono il giudizio del proprietario.


### Giudizio del proprietario e correzioni — 26 novembre 2026

Il proprietario, dopo il primo giro:

> **Rintanarsi nel Cappotto**: il cappotto è strano, non avvolge celestina. inoltre, lei dovrebbe essere triste
> **Tagliare la Dose** : la caramella è intera nonostante venga tagliata
> **L’Ultimo Tiro**  : il braccio di celestina si sdoppia, non va bene
> **Fare l’Inventario**  : perché gli oggetti stanno volando? disponiamoli sul tavolino con gelestina che li guarda
> **Metabolismo Corrotto**  : non ha senso. facciamo celestina con le vene tutte in risalto e verdi, come geralt in the witcher 3 quando prende le pozioni
> Trascinare nel Tunne: l'ombra è strana, e celestina dovrebbe apparire verdastra, per esaltare la sua tossicità
>
> le altre vanno bene

Recepita la richiesta: approvate le versioni 1 di Desiderio Incontrollabile, Fondo del Posacenere, Tossicone Scatarrante, Riflessi Aumentati dalla Speed e Un Assaggino. Le altre sei versioni 1 sono respinte e restano conservate. Si genera una versione 2 per ciascuna delle sei carte, con i medesimi due riferimenti verificati e senza modificare il file dei prompt iniziali. Per Metabolismo Corrotto si traduce il riferimento in vene verdi sottocutanee molto in risalto; per Trascinare nel Tunnel, pelle verdastra e normali ombre coerenti con la lampada. Nessuna modifica alle regole del gioco. Nuove versioni in attesa del giudizio.

#### Testi inviati per le versioni 2

##### Rintanarsi nel Cappotto — versione 2

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent scene with the posture and action specified below. Make the main gesture or physical condition readable at tiny size. Make the anatomy of arms and hands coherent and their ownership unambiguous: every figure has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Celestina sits hunched on a low bar chair, completely wrapped inside one enormous shabby overcoat like a closed cocoon. The coat is worn normally over both shoulders, both sleeves hang naturally, and its two front panels overlap firmly across her chest, belly and knees, enclosing her body rather than spreading outward. Both of her hands, close together at chest height, clutch the overlapping lapels shut. Her violet tracksuit trousers and mismatched shoes emerge only beneath the hem. The collar is raised without a hood. She looks down at the floor with sad, weary eyes, lowered brows and a drooping mouth: vulnerable, withdrawn and unhappy, with no smile or smirk.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a sad, withdrawn expression; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

##### Tagliare la Dose — versione 2

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent scene with the posture and action specified below. Make the main gesture or physical condition readable at tiny size. Make the anatomy of arms and hands coherent and their ownership unambiguous: every figure has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Celestina leans over a bare bar table with total concentration and finishes cutting one large round translucent red boiled sweet into four equal quarter-circle wedges using a small folding pocket knife. Show exactly four completely separate wedges of the same size on the table, with visible empty gaps between all four pieces. There is no whole sweet, no intact disc and no remaining central piece. The knife blade is lowered into the empty gap between two of the already separated wedges, completing the cut; one hand holds the knife and the other rests flat beside the pieces, safely away from the blade. The four pieces clearly belong to a single candy. No powder, lines or other objects on the table.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

##### L'Ultimo Tiro — versione 2

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent scene with the posture and action specified below. Make the main gesture or physical condition readable at tiny size. Make the anatomy of arms and hands coherent and their ownership unambiguous: every figure has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Celestina sprawls on the bar floor, propped on exactly one elbow, and blows a thick grey-green cloud from her mouth straight into the face of one standing shadowy opponent, who recoils. Her anatomy must show exactly two continuous arms and two hands in total: one supporting upper arm runs from her shoulder down to the elbow planted on the floor, with its forearm continuing along the floor to its single relaxed hand; her other arm is bent upward, its single hand holding one burnt-down cigarette filter beside her face. Keep the two arms clearly separated in silhouette. There is no extra arm, no additional supporting hand and no branching elbow. The opponent has exactly two arms, both lifted defensively, and his face is turned away into shadow.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

##### Fare l'Inventario — versione 2

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent scene with the posture and action specified below. Make the main gesture or physical condition readable at tiny size. Make the anatomy of arms and hands coherent and their ownership unambiguous: every figure has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Celestina sits at a small bar table, leaning forward and looking down intently at her small inventory arranged on the tabletop: exactly one bottle cap, one button, one key, one coin, one crumpled napkin and one lighter. All six objects rest flat and stationary on the table in a compact, clearly spaced group directly in front of her, with small contact shadows. Her eyes are directed at these objects, studying and counting them. Both of her hands rest on the tabletop beside the group; her belt bag is open at her waist. Nothing is being thrown, nothing floats, and there is no airborne object, trajectory or motion arc.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

##### Metabolismo Corrotto — versione 2

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent scene with the posture and action specified below. Make the main gesture or physical condition readable at tiny size. Make the anatomy of arms and hands coherent and their ownership unambiguous: every figure has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Celestina sits at the bar table, leaning forward with an exhausted but alert expression, her body visibly showing a fictional toxic metabolic reaction. Prominent raised veins form clear branching dark moss-green networks along both bare forearms and hands, up her neck and across her temples; the veins are visibly beneath her skin and follow plausible anatomy, with a muted green tint around them. Her skin is pallid with a sickly green cast, while her red hair and violet tracksuit remain distinct. Both sleeves are rolled to the elbows; both forearms lie openly on the table with exactly two arms and two hands, so the green veins are a main readable feature. Keep her original thin adult female body and face. No bottles scattered on the floor, no stretching or triumphant pose, no glowing veins, no neon, no drugs or paraphernalia.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

##### Trascinare nel Tunnel — versione 2

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent scene with the posture and action specified below. Make the main gesture or physical condition readable at tiny size. Make the anatomy of arms and hands coherent and their ownership unambiguous: every figure has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Celestina, with distinctly sickly pale green skin on her face, neck and hands, grips a shadowy opponent's right hand in one single clear right-handed handshake and pulls him toward her. Her expression is a crooked, excessively broad smile and he leans forward, dragged off balance. Keep her red hair and violet tracksuit, making the green skin clearly visible as a sign of fictional toxicity. Both figures have exactly two arms and two hands, with an anatomically coherent handshake. A single lamp high behind them casts ordinary grounded shadows in one consistent direction across the floor, away from the lamp; shadows remain simple, physically plausible and flat on the floor, with no supernatural silhouette, climbing shadow, extra figure or shadow limbs.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~


#### Ritocco localizzato richiesto dal proprietario

Durante il giro il proprietario ha chiesto: «Remove the area marked in the second image from the first image», indicando con una maschera l’avambraccio e la mano aggiuntivi nella versione 2 di L’Ultimo Tiro. Questa richiesta autorizza un ritocco tramite imagegen su quella versione, distinto dalle sei nuove generazioni con i due riferimenti. Il risultato è conservato come versione 3; versione 2 non riuscita conservata. Il percorso locale dell’immagine è stato letto correggendo il prefisso non valido `/C:/` in `C:/`.

Testo inviato per il ritocco:

~~~text
Edit the supplied colour illustration of Celestina on the bar floor. The other supplied image is a black mask with a white marked region: use the white region ONLY to identify the unwanted extra forearm and hand lying horizontally on the floor in the lower-left portion of the illustration. Remove that entire horizontal extra forearm and its hand, replacing them with a seamless continuation of the existing wooden floor, its perspective, ink lines, texture, warm lighting and shadows. Preserve the bent arm with its elbow resting on the floor and its hand raised holding the cigarette: this arm must remain a single continuous anatomically coherent arm, without a branch from its elbow. Preserve Celestina's face, body, pose, clothing, feet, belt bag, smoke cloud, opponent and bar interior. Change only what is necessary inside the marked region to remove the extra limb. Keep the square opaque full-bleed comic illustration and its original style, palette and composition. Do not include the mask, white paint or black overlay in the output. No text, watermark or border.
~~~


#### Risultati delle correzioni

Sei nuove generazioni in ordine, una per ciascun prompt di versione 2, più un ritocco con maschera richiesto esplicitamente dal proprietario durante il giro. Nessun rifiuto. Le immagini iniziali e la versione 2 non riuscita di L’Ultimo Tiro sono conservate. Le sei proposte correnti attendono il giudizio del proprietario; le altre cinque carte restano approvate nella versione 1.

##### Rintanarsi nel Cappotto — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.tossico.bound.RaschiareIlFondo` |
| Versione | 2 |
| promptSha256 | `14270bb6bc51223914952ac1eb1f2b29b59ca88313040f9146bd48d57147afc8` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/base.tossico.bound.RaschiareIlFondo-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-6249d4c8-ff26-412e-afe3-37b771151753.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2831776 / `868793dab1ebed48226ea5856f9a796c594e56a4133c71e23c91230f860a230b` |
| Anteprima | [WebP](anteprime/base.tossico.bound.RaschiareIlFondo-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Versione 1 respinta dal proprietario e conservata; nessun rilancio di questa richiesta. |
| Controllo a 60 px | Cappotto chiuso, testa bassa e postura raccolta leggibili; espressione triste poco dettagliata. |
| Anomalie / riscontro della richiesta | Nessun nuovo arto aggiuntivo osservato; il cappotto avvolge il corpo e lo sguardo è abbassato. |
| Giudizio del proprietario | In attesa. |

##### Tagliare la Dose — versione 2

| Campo | Valore |
|---|---|
| bindingName | `junkie.character.RottenSmile` |
| Versione | 2 |
| promptSha256 | `ae92b5eabd332fa4a5a6b5d024938563a77387e96984f4e60e27b4878187cc71` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.character.RottenSmile-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-1586b3a0-954f-40df-96fc-6d39a7fba032.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3084712 / `008a85056a741a78b6467af1642e2e3b26f0d9a32f832cad28bffeef35e40ac0` |
| Anteprima | [WebP](anteprime/junkie.character.RottenSmile-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Versione 1 respinta dal proprietario e conservata; nessun rilancio di questa richiesta. |
| Controllo a 60 px | Quattro pezzi rossi separati visibili; lama minuta. |
| Anomalie / riscontro della richiesta | Caramella in quattro spicchi separati; non compare più un disco intero. |
| Giudizio del proprietario | In attesa. |

##### L'Ultimo Tiro — versione 2

| Campo | Valore |
|---|---|
| bindingName | `junkie.LethalHeroinDose` |
| Versione | 2 |
| promptSha256 | `a5b45d9f5101d34bf5ce1bd8c76ed4119eb4d41c4902eae77ff4b13cd0d7b47d` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.LethalHeroinDose-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-97f9692c-c3e4-4d52-a8ba-70e40fe4b3cf.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3003999 / `14ec53f35b7655e93861640d0ee0775bcd53e9fdcddb2d3504dca8166d05a161` |
| Anteprima | [WebP](anteprime/junkie.LethalHeroinDose-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Versione 2 non riuscita, conservata; ritocco versione 3 autorizzato dal proprietario. |
| Controllo a 60 px | Nube e avversario leggibili; la biforcazione del braccio non è evidente a questa scala. |
| Anomalie / riscontro della richiesta | Correzione non riuscita: due avambracci partono ancora dal medesimo gomito. Superata dal ritocco versione 3 richiesto dal proprietario. |
| Giudizio del proprietario | Non accettata: richiesta di rimozione localizzata; vedere versione 3. |

##### Fare l'Inventario — versione 2

| Campo | Valore |
|---|---|
| bindingName | `junkie.MethDrivenRage` |
| Versione | 2 |
| promptSha256 | `525e65fdeefdce8e42833c72786619260ba0ef9d831bcec57987c4c4ac3de5b1` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.MethDrivenRage-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-e08b227b-1ac0-4c9a-a6aa-fb7de6f69f62.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3101602 / `9ea2d734d22f95db08a774358331c4f65ec5d79d48ce3ebb0c864a990746f994` |
| Anteprima | [WebP](anteprime/junkie.MethDrivenRage-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Versione 1 respinta dal proprietario e conservata; nessun rilancio di questa richiesta. |
| Controllo a 60 px | Oggetti fermi sul tavolo e sguardo rivolto in basso leggibili; singoli oggetti minuti. |
| Anomalie / riscontro della richiesta | Sei oggetti appoggiati sul tavolino; nessun oggetto in volo. |
| Giudizio del proprietario | In attesa. |

##### Metabolismo Corrotto — versione 2

| Campo | Valore |
|---|---|
| bindingName | `junkie.PervertedMetabolism` |
| Versione | 2 |
| promptSha256 | `8cff1f1cc73e661b1efb15ba7ab332014d994cb21602b2ba9c292efaf5c029a5` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.PervertedMetabolism-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-3018249d-b11b-489e-8332-e5fb685bd5ef.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3115067 / `9a9363063481fced77ba74ba51e07a3b93f4958085a19f7d5da53146030d2742` |
| Anteprima | [WebP](anteprime/junkie.PervertedMetabolism-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Versione 1 respinta dal proprietario e conservata; nessun rilancio di questa richiesta. |
| Controllo a 60 px | Avambracci scoperti leggibili; il reticolo delle vene verdi si perde a 60 px. |
| Anomalie / riscontro della richiesta | Vene verdi presenti a piena risoluzione su mani, avambracci, collo e tempia; leggibilità limitata a 60 px. |
| Giudizio del proprietario | In attesa. |

##### Trascinare nel Tunnel — versione 2

| Campo | Valore |
|---|---|
| bindingName | `junkie.ToxicBloodDrain` |
| Versione | 2 |
| promptSha256 | `2aaf80ccd620b33400f80f525f17ce221b3e5e8792b238df06ee04578cd1e50b` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.ToxicBloodDrain-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-f81df467-b9ab-428b-8943-d109867635dc.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2746113 / `f916e089a7258c75bdda7bf6cb6155d7fc899423298859e9263ce7bd145373b0` |
| Anteprima | [WebP](anteprime/junkie.ToxicBloodDrain-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Versione 1 respinta dal proprietario e conservata; nessun rilancio di questa richiesta. |
| Controllo a 60 px | Stretta di mano e volto verdastro distinguibili; ombra sul pavimento poco dettagliata. |
| Anomalie / riscontro della richiesta | Pelle verdastra presente; ombre ordinarie a terra, senza figura soprannaturale. |
| Giudizio del proprietario | In attesa. |

##### L'Ultimo Tiro — versione 3

| Campo | Valore |
|---|---|
| bindingName | `junkie.LethalHeroinDose` |
| Versione | 3 |
| promptSha256 | `1e76d8dbeea263754c41a34d15562ea48d4e64229f62f719580686a6cd75d1e9` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Contesto recente (2 immagini): maschera bianca/nera allegata dal proprietario in chat, SHA-256 non esposto perché senza percorso locale; PNG di versione 2 `originali/junkie.LethalHeroinDose-2.png`: `14ec53f35b7655e93861640d0ee0775bcd53e9fdcddb2d3504dca8166d05a161`. Nessun riferimento aggiuntivo. |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.LethalHeroinDose-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-15b058f8-d3f3-4a07-9a6f-416486a7a92e.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2940118 / `cd834191ae6b1c59f1d80ebfe653d68b303b09880aaff023b3541bc4af842e26` |
| Anteprima | [WebP](anteprime/junkie.LethalHeroinDose-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Versione 2 non riuscita, conservata; ritocco versione 3 autorizzato dal proprietario. |
| Controllo a 60 px | Nube e avversario leggibili; l’avambraccio a terra non compare più. |
| Anomalie / riscontro della richiesta | Rimosso l’avambraccio orizzontale con la mano; il pavimento occupa l’area indicata. L’altro braccio non è esposto nella posa. |
| Giudizio del proprietario | In attesa. |

**Verifiche del giro di correzione:** `git diff --check` e `python scripts/check-rules.py` verdi; `python scripts/check-links.py` conserva gli stessi 22 collegamenti mancanti della base, nessuno nuovo. Controllate le copie byte per byte dei sette file restituiti, le sette anteprime WebP qualità 80 a 512 × 512 px e le viste a 60 px; pagina verificata con 11 campi di giudizio, 11 viste a 60 px e tutti i riferimenti locali presenti. Modello, prompt riscritto e hash della maschera allegata in chat non esposti dal tool. Nessuna modifica ai prompt iniziali, al gioco o ai file altrui; nessun push. Cinque versioni 1 approvate; sei proposte correnti in attesa del proprietario, inclusa L’Ultimo Tiro versione 3. La versione 2 non riuscita resta documentata e conservata.


### Secondo giudizio del proprietario e nuove correzioni — 26 novembre 2026

> rintanarsi del cappotto: ok
> tagliare la dose: ok
> ultimo tiro: ok
> inventario: celestina sembra strabica, facciamole uno sguardo più pensieroso
> metabolismo corrotto: quasi ok, facciamole il volto un po' deformato dalla malvagità
> trascinare nel tunnel: non mi piace, cambiamo concetto: facciamo celestina che ficca un qualcosa di marcio in bocca alll'avventore

Approvate Rintanarsi nel Cappotto versione 2, Tagliare la Dose versione 2 e L’Ultimo Tiro versione 3. Il totale approvato sale a otto carte. Per Fare l’Inventario e Metabolismo Corrotto si ritocca soltanto il volto nelle rispettive versioni 2, conservando il resto; per Trascinare nel Tunnel si genera un nuovo soggetto con un boccone di pane ammuffito, secondo la richiesta. Una richiesta per ciascuna carta, senza rilanci automatici. Nessuna modifica ai prompt iniziali o alle regole del gioco. Le nuove proposte saranno versioni 3, in attesa di giudizio.

#### Prompt del secondo giro di correzioni

##### Fare l'Inventario — versione 3

~~~text
Edit this illustration only in Celestina's face and expression. Make her look thoughtful and absorbed in considering the six small objects on the table: a calm contemplative expression, slightly lowered eyelids, gently furrowed brow, and relaxed closed lips rather than a smirk. Correct the direction of her eyes: both eyes must be naturally aligned and look together at the same point on the tabletop; anatomically coherent pupils, no crossed eyes, no wandering or divergent eye. Keep her head angle, recognizable face, red shaved-side hair, violet tracksuit, body, two arms and two hands, belt bag, all six stationary objects, table, bar interior, lighting, palette, framing and ink-and-painted comic style unchanged. Do not add objects, movement, text or borders. Opaque square artwork.
~~~

##### Metabolismo Corrotto — versione 3

~~~text
Edit this illustration only in Celestina's face. Make her face subtly distorted by malice: more angular pinched cheekbones, a slightly twisted cruel grin lifting one corner of the mouth, an arched brow and a menacing narrowed gaze, an unsettling exaggerated comic expression. The deformation is slight but visible: she remains the same recognizable young adult woman with her original female face and red shaved-side hair. Preserve the prominent green veins on her temple, neck, forearms and hands and the sickly skin colour. Keep her pose, body, exactly two arms and two hands, violet tracksuit, belt bag, table, dive bar background, composition, lighting, colours and hand-inked comic style unchanged. No wounds, blood, extra facial parts, monstrous mouth, text or borders. Opaque square artwork.
~~~

##### Trascinare nel Tunnel — versione 3

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent scene with the posture and action specified below. Make the main gesture or physical condition readable at tiny size. Make the anatomy of arms and hands coherent and their ownership unambiguous: every figure has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Celestina forcibly pushes a small rotten piece of food into the open mouth of a seated shadowy adult bar patron. The spoiled food is clearly an ordinary lump of bread with fuzzy muted green mould and a dark soggy patch, held between the fingers of her right hand; half of this single morsel is entering his mouth, showing one unmistakable feeding action. Her left hand braces on the table, separate and clearly owned by her. She leans toward him with a malicious crooked grin; her face, neck and hands retain a sickly pale green cast, while her red hair and violet tracksuit remain distinct. The patron recoils in disgust and raises one hand defensively; his head is turned away in deep shadow, showing only an anonymous mouth and jaw, no recognizable face. Keep the two figures and hand-to-mouth contact large and readable; exactly two arms and two hands for each figure, no extra or detached limbs. One lamp casts ordinary consistent shadows. No handshake, no supernatural shadow, no gore, no vomiting, no drugs or paraphernalia.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~


#### Risultati del secondo giro di correzioni

Due ritocchi del volto sulle versioni 2 e una nuova generazione del tunnel. Una richiesta per carta, nessun rifiuto o rilancio. Tre versioni 3 in attesa del proprietario; tutte le versioni precedenti restano conservate.

##### Fare l'Inventario — versione 3

| Campo | Valore |
|---|---|
| bindingName | `junkie.MethDrivenRage` |
| Versione | 3 |
| promptSha256 | `52b166639ea88637975a34a339eb588c779cc2852f64b1aeb7b2fe606515153e` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/junkie.MethDrivenRage-2.png`: `9ea2d734d22f95db08a774358331c4f65ec5d79d48ce3ebb0c864a990746f994`. |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.MethDrivenRage-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-a8eb57d3-376c-418b-abeb-de4d9cdfbd7a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2772986 / `e265ed5e0f33c877af641121bba0cfc63a33c8739796f815ecda14538e34bbdf` |
| Anteprima | [WebP](anteprime/junkie.MethDrivenRage-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Nessuno nel giro; versione 2 da correggere secondo il proprietario e conservata. |
| Controllo a 60 px | Sguardo abbassato e postura raccolta leggibili; allineamento degli occhi non valutabile nel dettaglio. |
| Anomalie / riscontro della richiesta | Espressione pensierosa e labbra chiuse; non si osserva lo strabismo della versione precedente. Il tool ha rielaborato anche i tratti del volto, rendendoli più regolari. |
| Giudizio del proprietario | In attesa. |

##### Metabolismo Corrotto — versione 3

| Campo | Valore |
|---|---|
| bindingName | `junkie.PervertedMetabolism` |
| Versione | 3 |
| promptSha256 | `398394582be798619d03a08a18a3a31de9515001891b7410c8191691b29fe149` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/junkie.PervertedMetabolism-2.png`: `9a9363063481fced77ba74ba51e07a3b93f4958085a19f7d5da53146030d2742`. |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.PervertedMetabolism-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-8f7efd44-0a64-4ee8-a00b-927fa2501cb5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2639960 / `5592a5ef0c1ee1d4e8a4f33c6b7b19dddf2a2e00cd5a9415c7857e2c9279a3b4` |
| Anteprima | [WebP](anteprime/junkie.PervertedMetabolism-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Nessuno nel giro; versione 2 da correggere secondo il proprietario e conservata. |
| Controllo a 60 px | Ghigno e sopracciglia marcate distinguibili; vene verdi poco leggibili. |
| Anomalie / riscontro della richiesta | Volto più angoloso, ghigno storto e sopracciglia accentuate; vene verdi conservate. |
| Giudizio del proprietario | In attesa. |

##### Trascinare nel Tunnel — versione 3

| Campo | Valore |
|---|---|
| bindingName | `junkie.ToxicBloodDrain` |
| Versione | 3 |
| promptSha256 | `9b82ab2d656a25f9e7905c0bd7a2c040d1815d68f1b49b571a661ba349be2cbc` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto; testo inviato riportato sopra |
| source | `originali/junkie.ToxicBloodDrain-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a217df-b635-7070-9a74-02f502e68a8e/exec-20bc3eeb-2515-401d-879a-9a0674a4ca81.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3030203 / `0b429f2175ff1b20c9a2ab804b5694386b16999b9dac4f284d4d2b06de381692` |
| Anteprima | [WebP](anteprime/junkie.ToxicBloodDrain-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla rispettiva richiesta |
| Tentativi scartati | Nessuno nel giro; versione 2 da correggere secondo il proprietario e conservata. |
| Controllo a 60 px | Mano verso la bocca e reazione dell’avventore leggibili; muffa non identificabile nel dettaglio. |
| Anomalie / riscontro della richiesta | Boccone ammuffito introdotto nella bocca dell’avventore; compare altro pane sul piatto. Il colorito verdastro di Celestina resta poco evidente sotto la luce calda. |
| Giudizio del proprietario | In attesa. |

**Verifiche del secondo giro:** `git diff --check` e `python scripts/check-rules.py` verdi; `python scripts/check-links.py` conserva i 22 collegamenti mancanti preesistenti, nessuno nuovo. Tre originali confrontati byte per byte con le risposte del tool, tre anteprime 512 × 512 px WebP qualità 80 e controllo visivo a 60 px. Pagina verificata con otto giudizi approvati, tre in attesa, undici viste a 60 px e riferimenti locali presenti. Nessun rifiuto, nessun rilancio, nessun comportamento o atteso modificato; file altrui intatti, nessun push. Il proprietario giudica le tre versioni 3 di Inventario, Metabolismo e Tunnel.

## Chiusura del lotto 3

26 novembre 2026. Il proprietario approva le versioni 3 di Fare l’Inventario, Metabolismo Corrotto e Trascinare nel Tunnel: «Approvo, chiudi». Con le approvazioni dei giri precedenti, tutte le undici carte di Celestina sono approvate ([D212](../../../set-base-decisioni.md#decisioni-del-proprietario)). Versioni scelte:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| Desiderio Incontrollabile | `com.basic.ToxicGrab` | 1 | [WebP](anteprime/com.basic.ToxicGrab.webp) |
| Fondo del Posacenere | `junkie.character.PatheticBlade` | 1 | [WebP](anteprime/junkie.character.PatheticBlade.webp) |
| Rintanarsi nel Cappotto | `base.tossico.bound.RaschiareIlFondo` | 2 | [WebP](anteprime/base.tossico.bound.RaschiareIlFondo-2.webp) |
| Tagliare la Dose | `junkie.character.RottenSmile` | 2 | [WebP](anteprime/junkie.character.RottenSmile-2.webp) |
| L’Ultimo Tiro | `junkie.LethalHeroinDose` | 3 | [WebP](anteprime/junkie.LethalHeroinDose-3.webp) |
| Fare l’Inventario | `junkie.MethDrivenRage` | 3 | [WebP](anteprime/junkie.MethDrivenRage-3.webp) |
| Tossicone Scatarrante | `junkie.Cough` | 1 | [WebP](anteprime/junkie.Cough.webp) |
| Metabolismo Corrotto | `junkie.PervertedMetabolism` | 3 | [WebP](anteprime/junkie.PervertedMetabolism-3.webp) |
| Riflessi Aumentati dalla Speed | `junkie.AmphetamineReflexes` | 1 | [WebP](anteprime/junkie.AmphetamineReflexes.webp) |
| Trascinare nel Tunnel | `junkie.ToxicBloodDrain` | 3 | [WebP](anteprime/junkie.ToxicBloodDrain-3.webp) |
| Un Assaggino | `base.tossico.UnAssaggino` | 1 | [WebP](anteprime/base.tossico.UnAssaggino.webp) |

Originali scelti verificati presenti in `originali/`, fuori da git; anteprime 512×512 WebP qualità 80. Nota della regia per la passata di omogeneità (D206): in più immagini la tuta tende al prugna o al bordeaux invece che al viola della guida. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.

## Lotto 4 — Piera

[Prompt letterali](lotto-04-piera.md), commit `9a6c4da`, verificati invariati. Dieci generazioni, una per prompt nell’ordine 1–10, con esclusivamente i due allegati nell’ordine dichiarato e impronte verificate: nessun rifiuto, rilancio, modifica o tentativo scartato. Modello e riscrittura non esposti; nessun campo negativo separato. I testi inviati sono i contenuti letterali dei blocchi, senza delimitatori né ritorno a capo finale; promptSha256 calcolato in UTF-8 con ritorni LF. Gli originali sono copie byte per byte dei PNG restituiti, fuori da git; anteprime a 512 × 512 px, WebP qualità 80. [Pagina di giudizio](giudizio-lotto-04.html).

**Deroga al preliminare, proprietario:** «Sì, prosegui con il lotto 4 lasciando intatti i quattro file non tracciati in output/pdf/. Non includerli nel commit.» I quattro file preesistenti sono le bozze set base e starter, PDF e manifest; lasciati intatti ed esclusi dal commit.

**Diagnosi:** SHA-256 di entrambi gli allegati coincidenti; sorgente dei prompt identica al commit indicato. Fetch eseguito: HEAD avanti di un commit rispetto a origin/main, nessun commit remoto da integrare. La sandbox non avviava i processi; letture, copie e verifiche eseguite fuori sandbox tramite escalation autorizzata. **Modifica:** dieci originali esclusi da git, dieci anteprime, questa sezione e pagina di giudizio; nessun comportamento o atteso cambiato. Le anomalie visive sono conservate senza ritocchi e descritte nelle tabelle; il giudizio resta al proprietario.

### Fino all'Ultima Goccia

| Campo | Valore |
|---|---|
| bindingName | `base.pino.QuestoLoFiniscoIo` |
| promptSha256 | `a7557e12ea888427cc5c89e7c63e3dfdbdefa7b2e9b48831a747e319fde42935` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.QuestoLoFiniscoIo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-abfcf520-211f-41eb-bbe4-fb680618d130.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2813167 / `6e8d50caee0f5130e92e0342d8fd0792832a89401da2574e9fb5c410a7ada0fb` |
| Anteprima | [WebP](anteprime/base.pino.QuestoLoFiniscoIo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 1, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bicchiere alla bocca e sagoma leggibili; punta della matita non distinguibile; seduta tonda senza schienale visibile. |
| Anomalie visive | La matita espone il terminale rosso con ghiera; la punta temperata richiesta non è visibile. |
| Giudizio del proprietario | In attesa. |

### Posto Fisso

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.CinqueMinutiEVado` |
| promptSha256 | `357c8559a861aefd773ae58c433d17d4551e01734211541e36067e7ddb5a1307` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.bound.CinqueMinutiEVado.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-3c931e91-0463-4939-aeb5-d4f5ba804d09.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2707204 / `97a880312db0dbcb253c741bc95e55767e8745ae58d4bc867364d05fd0678c2a` |
| Anteprima | [WebP](anteprime/base.pino.bound.CinqueMinutiEVado.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 2, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Cane sullo sgabello e cliente che si ritrae leggibili; punta della matita minuta; seduta tonda visibile, quattro zampe non separabili a 60 px. |
| Anomalie visive | Piera tiene un braccio davanti al busto e l’altro al bancone: non entrambi gli avambracci poggiano sul banco. Quattro zampe del cane presenti a piena risoluzione, una parzialmente nascosta. |
| Giudizio del proprietario | In attesa. |

### Schiarirsi le Idee

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.Coccio` |
| promptSha256 | `6876a5023f26cc056989cc042803553c1bc883c78a8d8079fbc58dc70dbd807c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.bound.Coccio.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-69fe7a0b-3d67-4c02-9331-254ae28404b0.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3300520 / `ce1d04f3a897c265582a571ee374e459f85d3ac3f2b0a2ab3ddc2bb4e52fdaf1` |
| Anteprima | [WebP](anteprime/base.pino.bound.Coccio.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 3, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mani al viso e lavandino leggibili; punta della matita minuta; nessuna seduta presente. |
| Anomalie visive | Riflesso sfocato presente; lo sdoppiamento è lieve e non leggibile a 60 px. |
| Giudizio del proprietario | In attesa. |

### Ultimo Giro

| Campo | Valore |
|---|---|
| bindingName | `base.pino.UltimoGiro` |
| promptSha256 | `e5c210de9309a253fa8c33279a8a19911d8866e0a62cfc002d8d2caee4be0aab` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.UltimoGiro.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-87dce7a1-e96c-44be-9255-c56a5b97d11c.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2920015 / `e22e126de7420a1f520e72b858fab492d89384ba515fe8c59cd974269e77e0f0` |
| Anteprima | [WebP](anteprime/base.pino.UltimoGiro.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 4, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Vassoio inclinato e cliente chino leggibili; singoli bicchieri minuti; punta della matita minuta, seduta sul fondo poco distinta. |
| Anomalie visive | La seduta sul fondo è tagliata dal soggetto; nessuna seduta principale necessaria all’azione. |
| Giudizio del proprietario | In attesa. |

### Scompenso da Ultimo Giro

| Campo | Valore |
|---|---|
| bindingName | `base.pino.TestataDaUltimoGiro` |
| promptSha256 | `989f0f800ff66a0db66459bceb7d9b347ab065d4ea58771d16379d9d809ff47b` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.TestataDaUltimoGiro.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-f3101419-a3a6-4cdf-9651-188616f463f9.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2917703 / `def7a830a6341e52ffe77f6379c84c5629b2e50cbe05814eaf58c35dd87d7e7d` |
| Anteprima | [WebP](anteprime/base.pino.TestataDaUltimoGiro.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 5, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Caduta e urto leggibili; bicchiere in volo minuto; punta della matita non distinguibile, seduta rovesciata senza schienale visibile. |
| Anomalie visive | Contatto sul viso/naso contro il torso anziché nettamente sulla fronte; avversario inclinato all’indietro anziché piegato in avanti. Matita con terminale rosso e punta nascosta. |
| Giudizio del proprietario | In attesa. |

### Alla Goccia

| Campo | Valore |
|---|---|
| bindingName | `base.pino.GoingBerserk` |
| promptSha256 | `cb3f1c054d4d6de6b6f2b40ffb15f707fc05837a245e24a8cf8e73e0ee2c5fd5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.GoingBerserk.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-8d8d66e8-54f8-435c-8ff7-f4672360697e.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2787653 / `8731e49eea3dc2f2bc94d82f05f49b9eaf7156a827d16ad65d2497de0add0ab0` |
| Anteprima | [WebP](anteprime/base.pino.GoingBerserk.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 6, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Colpo dall’alto e avversario piegato leggibili; bicchiere minuto; punta della matita minuta, seduta senza schienale sul fondo. |
| Anomalie visive | Nessuna ulteriore anomalia macroscopica osservata a piena risoluzione; dettagli minuti non verificabili a 60 px. |
| Giudizio del proprietario | In attesa. |

### Avamposto Fortificato al Bancone

| Campo | Valore |
|---|---|
| bindingName | `base.pino.IlBanconeRegge` |
| promptSha256 | `0a3e41ecf2dff3cce737d939ab4381c47e9b745478d308adca9cc89d4485cdaa` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.IlBanconeRegge.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-ff917e02-7608-4aec-ba1c-a28b02b4dc71.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2856956 / `6517c2af879fe073c698f120fa5a403cf46c5116d3fc564858ba149a6191386a` |
| Anteprima | [WebP](anteprime/base.pino.IlBanconeRegge.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 7, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Piera e bancone inclinato leggibili; presa e bicchierino minuti; punta della matita minuta, seduta tonda inclinata visibile. |
| Anomalie visive | Mano appoggiata al bordo anziché braccio chiaramente avvolto intorno al bancone; bicchierino sostanzialmente verticale. |
| Giudizio del proprietario | In attesa. |

### Un Altro e Arrivo

| Campo | Valore |
|---|---|
| bindingName | `base.pino.OffroIo` |
| promptSha256 | `fc54a838841f248ef4a4c42cd3f8c4ed11c9ba66af4f2d5b22676c69756d61d5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.OffroIo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-f459e3e1-5f5a-42cd-81c4-164f38cc8e12.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2761729 / `7a13e72051a4a6d894969d92114b7daba0564276b49dde9a917648da47a1190c` |
| Anteprima | [WebP](anteprime/base.pino.OffroIo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 8, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Indice alzato e due clienti in attesa leggibili; punta della matita minuta; seduta tonda senza schienale visibile. |
| Anomalie visive | Barman assente; Piera mostra il volto alla sala, la direzione del gesto verso il barman non è verificabile. |
| Giudizio del proprietario | In attesa. |

### Rutto a Bruciapelo

| Campo | Valore |
|---|---|
| bindingName | `base.pino.RuttoADistanzaSociale` |
| promptSha256 | `617aaf50faa026bfa83fdd5faf15f9c4930e2d52bc12eb7d99fe0a871d15e8d1` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.RuttoADistanzaSociale.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-afd5c100-9586-4315-a23a-5f30d7c3d138.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3091514 / `0b38609386de982c852b15caefe4048c12b58183673a507d23f85ddd462a7cd4` |
| Anteprima | [WebP](anteprime/base.pino.RuttoADistanzaSociale.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 9, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Onda e avversario in volo leggibili; punta della matita minuta; seduta senza schienale visibile, cane sotto di essa, quattro zampe non verificabili. |
| Anomalie visive | Grappino si copre le orecchie; le zampe posteriori sono nascoste dalla posa, quindi non è verificabile l’appoggio di tutte e quattro. Cane separato dalle gambe di Piera. |
| Giudizio del proprietario | In attesa. |

### Un Altro... Grappino...

| Campo | Valore |
|---|---|
| bindingName | `base.pino.PrimaIlBrindisi` |
| promptSha256 | `34097bd7aea6ceb9d8183c05ecdc477adc8ba7216d2a404d356ee58ec08c1ba9` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.pino.PrimaIlBrindisi.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-7a09d8d9-e7eb-4acb-9d41-3c316d062d65.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2784671 / `d6f568f76db3311f0a9968f012a524c91264062830b31f6c4d7c30f8e9b62333` |
| Anteprima | [WebP](anteprime/base.pino.PrimaIlBrindisi.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 10, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Brindisi e cane rivolto ai clienti leggibili; punta della matita minuta; seduta laterale senza schienale visibile, quattro zampe non separabili a 60 px. |
| Anomalie visive | Quattro zampe del cane presenti a piena risoluzione, una posteriore parzialmente coperta; il cane rimane separato dalle gambe di Piera. Schizzo del brindisi vicino al margine superiore. |
| Giudizio del proprietario | In attesa. |

**Verifiche:** git diff --check verde; python scripts/check-rules.py verde; python scripts/check-links.py: 504 documenti, 22 link rotti preesistenti, elenco identico al commit di base 9a6c4da (confronto in memoria del registro originale), zero nuovi; controllo mirato del registro: zero link rotti. Dieci originali verificati identici ai file restituiti tramite SHA-256, dieci anteprime WebP verificate a 512 x 512 px, controllo visivo su riduzioni effettive a 60 px. Prompt sorgente invariata. Nessuna verifica server richiesta per questo perimetro. **Non verificato:** approvazione visiva del proprietario; nessuna chiusura del lotto o decisione registrata. **Scelte prese:** nessuna modifica dei prompt, nessuna selezione fra varianti; conservati tutti i risultati della singola richiesta per carta.

### Giudizio del proprietario e primo giro di correzioni — 26 novembre 2026

> ultima goccia: la matita ha la punta dalla parte della gomma
> posto fisso: la punta della matita è strana
> schiarirsi le idee: la punta della matita è strana
> ultimo giro: i bicchieri che cadono sono tutti diversi e il vassoio è al contrario, e la punta della matita è strana
> scompenso: va bene ma la matita sembra conficcata nella testa, mettiamola più inclinata
> alla goccia: il bicchiere è strano e sembra che piera abbia della bava sul mento
> avamposto fortificato: lei dovrebbe essere dietro il bancone, e con una faccia agguerrita
> un altro e arrivo: la mano alzata ha il pollice al contrario. non mi piace la posa
> rutto: va quasi bene a parte la matita e la sedia rovesciata che è strana
> un altro grappino: ok a parte la matita

Recepito il giudizio sulle dieci versioni 1. Si prepara una versione 2 per ciascuna carta, una sola richiesta per carta, senza rilanci. Per ogni richiesta l’unico allegato è l’originale della carta da correggere, senza identikit, riferimento del bar o maschere. Tutte le versioni precedenti restano conservate. Scompenso e Un Altro... Grappino... sono da conservare nella scena, con la sola correzione della matita richiesta; nessuna approvazione definitiva o chiusura del lotto viene registrata.

**Diagnosi:** checkout con i soli quattro file non tracciati già autorizzati in `output/pdf/`, lasciati intatti. Base del giro: `1fa9008`; modifiche di SB-34 già committate, estranee al perimetro. **Modifica prevista:** ritocchi localizzati su sette matite; in Ultimo Giro anche vassoio e bicchieri, in Alla Goccia bicchiere e mento, in Rutto a Bruciapelo anche sedia. Per Avamposto Fortificato si ricompone Piera dietro al bancone con espressione agguerrita; per Un Altro e Arrivo si cambia posa mantenendo la richiesta di un altro drink e correggendo l’anatomia della mano. Scelte esecutive: un bicchiere cilindrico robusto per Alla Goccia; mano vicina alla spalla e busto eretto per Un Altro e Arrivo. Nessuna modifica di regole o attesi.

#### Prompt preventivi delle versioni 2

Testi da inviare letteralmente, UTF-8 e LF, senza delimitatori o ritorno finale; da committare prima delle richieste.

##### Fino all'Ultima Goccia — versione 2

Unico allegato: `originali/base.pino.QuestoLoFiniscoIo.png`, SHA-256 `6e8d50caee0f5130e92e0342d8fd0792832a89401da2574e9fb5c410a7ada0fb`.

~~~text
Edit only the pencil in this attached illustration. Replace the pencil in her bun with one ordinary straight wooden pencil. Its exposed end on the left is a clean sharpened cone of pale wood ending in one small dark graphite point. There is no eraser or metal ferrule on that pointed end. The opposite blunt end is hidden among the curls. Lay the pencil shallowly and tangentially through the outer hair above the scalp, clearly held by the bun, never entering skin. Keep it short and physically plausible. Keep the drinking action, glass, patron, counter, backless stool, Piera's pose and all other details unchanged. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Posto Fisso — versione 2

Unico allegato: `originali/base.pino.bound.CinqueMinutiEVado.png`, SHA-256 `97a880312db0dbcb253c741bc95e55767e8745ae58d4bc867364d05fd0678c2a`.

~~~text
Edit only the pencil in this attached illustration. Replace the pencil in her bun with one ordinary straight wooden pencil. Its exposed end on the left is a clean sharpened cone of pale wood ending in one small dark graphite point. There is no eraser or metal ferrule on that pointed end. The opposite blunt end is hidden among the curls. Lay the pencil shallowly and tangentially through the outer hair above the scalp, clearly held by the bun, never entering skin. Keep it short and physically plausible. Keep Piera's pose and glass, the dog snarling on the round backless stool, all four natural dog legs and grounded paws, and the recoiling patron unchanged. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Schiarirsi le Idee — versione 2

Unico allegato: `originali/base.pino.bound.Coccio.png`, SHA-256 `ce1d04f3a897c265582a571ee374e459f85d3ac3f2b0a2ab3ddc2bb4e52fdaf1`.

~~~text
Edit only the pencil in this attached illustration. Replace the pencil in her bun with one ordinary straight wooden pencil. Its exposed end on the left is a clean sharpened cone of pale wood ending in one small dark graphite point. There is no eraser or metal ferrule on that pointed end. The opposite blunt end is hidden among the curls. Lay the pencil shallowly and tangentially through the outer hair above the scalp, clearly held by the bun, never entering skin. Keep it short and physically plausible. Keep Piera washing her face, both hands, all water splashes, sink, faucet and blurred mirror reflection unchanged. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Ultimo Giro — versione 2

Unico allegato: `originali/base.pino.UltimoGiro.png`, SHA-256 `e22e126de7420a1f520e72b858fab492d89384ba515fe8c59cd974269e77e0f0`.

~~~text
Edit this attached illustration only in the pencil, tray and falling shot glasses. Replace the pencil in her bun with one ordinary straight wooden pencil. Its exposed end on the left is a clean sharpened cone of pale wood ending in one small dark graphite point. There is no eraser or metal ferrule on that pointed end. The opposite blunt end is hidden among the curls. Lay the pencil shallowly and tangentially through the outer hair above the scalp, clearly held by the bun, never entering skin. Keep it short and physically plausible. Correct the tray's orientation: show the shallow concave serving surface with its raised rim facing the viewer and tipped downward toward the opponent, so glasses visibly slide and tumble off its lowered edge. Do not show the convex underside as the surface that held the drinks. Make every falling glass an identical small cylindrical shot glass, with the same simple straight sides, thick flat base, diameter and height; only its perspective and rotation vary. Keep the glasses intact, their liquor spilling onto the opponent, and preserve her two hands holding the tray and the opponent's defensive reaction. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Scompenso da Ultimo Giro — versione 2

Unico allegato: `originali/base.pino.TestataDaUltimoGiro.png`, SHA-256 `def7a830a6341e52ffe77f6379c84c5629b2e50cbe05814eaf58c35dd87d7e7d`.

~~~text
Edit only the pencil and the tiny surrounding area of hair in this attached illustration. Keep Piera's fall, closed eyes, impact, opponent, flying glass and tipped backless stool unchanged. Replace the pencil in her bun with one ordinary straight wooden pencil. Its exposed end on the left is a clean sharpened cone of pale wood ending in one small dark graphite point. There is no eraser or metal ferrule on that pointed end. The opposite blunt end is hidden among the curls. Lay the pencil shallowly and tangentially through the outer hair above the scalp, clearly held by the bun, never entering skin. Keep it short and physically plausible. Rotate the pencil farther toward horizontal, only about 15 degrees above the horizontal toward the exposed left point. Make its shaft visibly rest along the outer curls with hair supporting it; no shaft directed into the head, skin, face or scalp. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Alla Goccia — versione 2

Unico allegato: `originali/base.pino.GoingBerserk.png`, SHA-256 `8731e49eea3dc2f2bc94d82f05f49b9eaf7156a827d16ad65d2497de0add0ab0`.

~~~text
Edit this attached illustration only in the drinking glass used for the blow and the drop on Piera's chin. Replace the strange stemmed vessel with one ordinary sturdy empty cylindrical tumbler, straight glass walls, open circular rim and thick flat base, no stem and no pedestal foot. Her existing striking hand grips its side naturally and brings its base down onto the opponent's head; keep the glass intact and preserve the direction and force of the blow. Remove the drool-like drop and its streak completely: her chin is dry, with normal skin shading. Keep her face, smile, pose, pencil, other hand, opponent, impact marks and background unchanged. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Avamposto Fortificato al Bancone — versione 2

Unico allegato: `originali/base.pino.IlBanconeRegge.png`, SHA-256 `6517c2af879fe073c698f120fa5a403cf46c5116d3fc564858ba149a6191386a`.

~~~text
Edit this attached illustration to place Piera behind the bar counter, on the bartender's working side, with a fierce combative expression. Put the large solid wooden counter front in the foreground between the viewer and her lower body; her upper body rises prominently behind its top. She braces one arm firmly around the counter's edge and keeps the little grappa glass level in her other hand while the whole counter lurches diagonally and bottles and glasses slide. Give her a determined aggressive face with lowered knitted brows, narrowed aligned eyes and a tight defiant mouth; retain her recognizable age, round face and red nose. Recompose only as needed for this clear behind-the-counter position; do not show her sitting on a stool on the customer's side. Keep her recognizable clothes, bun and pencil, the bar shelves and lamp, and coherent anatomy. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Un Altro e Arrivo — versione 2

Unico allegato: `originali/base.pino.OffroIo.png`, SHA-256 `7a13e72051a4a6d894969d92114b7daba0564276b49dde9a917648da47a1190c`.

~~~text
Edit this attached illustration to replace Piera's disliked raised-arm pose with a natural readable order for one more drink. Keep her seated upright on the same modest round backless bar stool, in a relaxed side-on posture toward the counter, shoulders level, weight balanced. Rest one forearm naturally on the counter. Bend the other elbow close to her torso and raise that hand beside her shoulder with only the index finger pointing up to order another drink; no arm reaching backward over her head. Draw a coherent hand with five digits: the thumb emerges from the correct inner side of the palm and folds naturally across the curled middle, ring and little fingers. The hand and forearm must join naturally, no reversed thumb or twisted wrist. Let her head turn slightly toward the counter with her familiar serene drowsy expression. Keep the two anonymous impatient patrons by the door, glass, bun and pencil, furniture scale, and bar background. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Rutto a Bruciapelo — versione 2

Unico allegato: `originali/base.pino.RuttoADistanzaSociale.png`, SHA-256 `0b38609386de982c852b15caefe4048c12b58183673a507d23f85ddd462a7cd4`.

~~~text
Edit this attached illustration only in the pencil and the overturned chair at the lower right. Replace the pencil in her bun with one ordinary straight wooden pencil. Its exposed end on the left is a clean sharpened cone of pale wood ending in one small dark graphite point. There is no eraser or metal ferrule on that pointed end. The opposite blunt end is hidden among the curls. Lay the pencil shallowly and tangentially through the outer hair above the scalp, clearly held by the bun, never entering skin. Keep it short and physically plausible. Redraw that overturned chair as a simple physically coherent wooden bar chair resting on its side: one rectangular seat, one backrest connected to the rear seat corners by two continuous uprights, and exactly four legs attached at the four seat corners, with consistent perspective, no fused, disconnected or extra wooden parts. Keep the flying patron, belch shockwave, table, glasses, Piera's pose and her round backless stool unchanged. Preserve Grappino cowering underneath, separate from her legs, with no added or altered limbs. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

##### Un Altro... Grappino... — versione 2

Unico allegato: `originali/base.pino.PrimaIlBrindisi.png`, SHA-256 `d6f568f76db3311f0a9968f012a524c91264062830b31f6c4d7c30f8e9b62333`.

~~~text
Edit only the pencil in this attached illustration. Replace the pencil in her bun with one ordinary straight wooden pencil. Its exposed end on the left is a clean sharpened cone of pale wood ending in one small dark graphite point. There is no eraser or metal ferrule on that pointed end. The opposite blunt end is hidden among the curls. Lay the pencil shallowly and tangentially through the outer hair above the scalp, clearly held by the bun, never entering skin. Keep it short and physically plausible. Keep Piera's toast, raised glass and hand, other hand on the backless stool, open mouth, dog barking in the foreground, its four natural legs and paws on the floor, and the two startled patrons unchanged. Preserve the same recognizable Piera, face except where expressly changed, body proportions, all-black clothes, hair, exactly two arms and two anatomically coherent hands, the other figures, bar/restroom setting, warm lighting, palette, irregular ink contours and painted print texture. Preserve the original square composition except for the specified changes. Opaque square artwork, no text, border or watermark.
~~~

#### Risultati del primo giro di correzioni

Prompt preventivi nel commit `78d3fa6`. Dieci richieste nell’ordine delle carte, ciascuna con il solo originale della versione 1 da ritoccare. Nessun rifiuto, rilancio, maschera o tentativo scartato. Dieci versioni 2 proposte, tutte in attesa del proprietario; versioni 1 conservate. Modello e prompt riscritto non esposti. Originali copiati senza trasformazioni; anteprime WebP 512 px, qualità 80. [Pagina aggiornata](giudizio-lotto-04.html).

##### Fino all'Ultima Goccia — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.QuestoLoFiniscoIo` |
| Versione | 2 |
| promptSha256 | `db368adade7f614386038ec3a0c96bc7f983ff10429ea4d71aa73fe8fd9f7831` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.QuestoLoFiniscoIo.png`: `6e8d50caee0f5130e92e0342d8fd0792832a89401da2574e9fb5c410a7ada0fb`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.QuestoLoFiniscoIo-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-b5917492-ee3b-4e99-af01-27685b136e6e.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2506081 / `4b734bd2bbe786c8e54ba4436175ed8e0570d845bb5dcfb51119390a1809db1e` |
| Anteprima | [WebP](anteprime/base.pino.QuestoLoFiniscoIo-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 1, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bevuta e seduta tonda senza schienale leggibili; matita corta orizzontale, punta troppo minuta per verificarne la grafite. |
| Controllo oggettivo e anomalie | Matita corta con legno temperato e punta scura a sinistra; eliminati gomma e ghiera da quel lato. La scena resta quella della versione 1. |
| Giudizio del proprietario | In attesa. |

##### Posto Fisso — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.CinqueMinutiEVado` |
| Versione | 2 |
| promptSha256 | `5dd9fd9df23c85fa63e0af8018c9598fbc34549e88e8a4ac163ee55279d51807` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.bound.CinqueMinutiEVado.png`: `97a880312db0dbcb253c741bc95e55767e8745ae58d4bc867364d05fd0678c2a`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.bound.CinqueMinutiEVado-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-9887ded8-7a91-4f63-af76-2856be4c1a22.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2402163 / `00b20b89fa839eeed86908c6299c2e4beda4b076eab9baec3f330eb9606ce19b` |
| Anteprima | [WebP](anteprime/base.pino.bound.CinqueMinutiEVado-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 2, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Cane sullo sgabello e cliente che arretra leggibili; punta della matita minuta; seduta tonda visibile, quattro zampe non separabili. |
| Controllo oggettivo e anomalie | Matita corta appoggiata ai ricci, legno temperato e punta scura visibili a piena risoluzione. Quattro zampe del cane presenti, una posteriore parzialmente coperta; cane separato dalle gambe di Piera. |
| Giudizio del proprietario | In attesa. |

##### Schiarirsi le Idee — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.bound.Coccio` |
| Versione | 2 |
| promptSha256 | `f1e1071119cb74ddd42e81c07e079ebf6d1ba818ae568579ce9b3e54bd701065` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.bound.Coccio.png`: `ce1d04f3a897c265582a571ee374e459f85d3ac3f2b0a2ab3ddc2bb4e52fdaf1`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.bound.Coccio-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-1d56eefa-2f34-4305-a520-ecece2b1bcf5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2900505 / `67f11860c756e5243c47bca5f261ac020790613eee47c96b0273aa25d5e20e1f` |
| Anteprima | [WebP](anteprime/base.pino.bound.Coccio-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 3, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mani al viso e lavandino leggibili; matita orizzontale visibile ma grafite non verificabile; nessuna seduta. |
| Controllo oggettivo e anomalie | Matita appoggiata quasi orizzontalmente ai ricci, con legno chiaro temperato e punta scura; il fusto è stato ridisegnato tra le ciocche. Scena del lavaggio mantenuta. |
| Giudizio del proprietario | In attesa. |

##### Ultimo Giro — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.UltimoGiro` |
| Versione | 2 |
| promptSha256 | `1185ca7e2018aab1831766a95c2804683700407ab7da772e0a4204f70c89a484` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.UltimoGiro.png`: `e22e126de7420a1f520e72b858fab492d89384ba515fe8c59cd974269e77e0f0`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.UltimoGiro-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-f8d3f047-979e-4416-b436-1bab0d348b05.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2696377 / `b22a7721d716fb81c49a3fd586f0b9a5fa79bdfc64a8efbd9af5286d97a6d3df` |
| Anteprima | [WebP](anteprime/base.pino.UltimoGiro-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 4, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Interno del vassoio e caduta dei bicchieri leggibili; uniformità dei singoli bicchieri e punta della matita troppo minute; seduta sul fondo poco distinta. |
| Controllo oggettivo e anomalie | Superficie concava del vassoio e bordo rialzato rivolti allo spettatore; sei bicchieri cilindrici simili, con differenze prospettiche. Alcuni bicchieri in volo trattengono ancora liquido. Matita ridisegnata senza gomma sul lato appuntito. |
| Giudizio del proprietario | In attesa. |

##### Scompenso da Ultimo Giro — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.TestataDaUltimoGiro` |
| Versione | 2 |
| promptSha256 | `24f5c6b2a9a50f5af0382c7278ffb0fecad20c4a90ec49cf1acd94e1c38aba3d` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.TestataDaUltimoGiro.png`: `def7a830a6341e52ffe77f6379c84c5629b2e50cbe05814eaf58c35dd87d7e7d`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.TestataDaUltimoGiro-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-0ac66dc0-7f06-41f2-af93-27b0ff16db19.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2569347 / `453d6bb70aabd52c4dec325347aa73ca8f93acbc6329071ccb2ce71ca73adee3` |
| Anteprima | [WebP](anteprime/base.pino.TestataDaUltimoGiro-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 5, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Caduta e urto leggibili; matita quasi orizzontale, punta minuta; seduta rovesciata senza schienale visibile. |
| Controllo oggettivo e anomalie | Matita quasi orizzontale lungo i ricci, con punto scuro esposto a sinistra; il tratto visibile non entra nella pelle. Caduta, contatto e sgabello mantenuti. |
| Giudizio del proprietario | In attesa. |

##### Alla Goccia — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.GoingBerserk` |
| Versione | 2 |
| promptSha256 | `9ff5b77050741659a31d3a3d64451e859e7c2c5ad03d90b6c46bc22dc11c82ae` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.GoingBerserk.png`: `8731e49eea3dc2f2bc94d82f05f49b9eaf7156a827d16ad65d2497de0add0ab0`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.GoingBerserk-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-2233ba19-ded0-4158-aa23-5d1c606cfa51.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2438514 / `1194d6d8fa573c8c3b3cb4a42c02a4f4d30f9434616c15eee8cdb0afcddad480` |
| Anteprima | [WebP](anteprime/base.pino.GoingBerserk-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 6, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Colpo e bicchiere senza stelo leggibili; mento senza goccia; punta della matita minuta, seduta senza schienale sul fondo. |
| Controllo oggettivo e anomalie | Bicchiere cilindrico robusto, senza stelo né piede; goccia e striscia sul mento rimosse. Bicchiere integro contro la testa dell’avversario. |
| Giudizio del proprietario | In attesa. |

##### Avamposto Fortificato al Bancone — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.IlBanconeRegge` |
| Versione | 2 |
| promptSha256 | `d382aca3d323dee47f762ec1a7bc1d5fce666bdebd710b3e0a9fbd8ae0f608ed` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.IlBanconeRegge.png`: `6517c2af879fe073c698f120fa5a403cf46c5116d3fc564858ba149a6191386a`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.IlBanconeRegge-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-6b878ff7-1260-41d1-beac-70fdf46fdbcd.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2802951 / `d7bd4a3f7891794fcf8dc0786b350357838163b874bcff9280b75c8ad1afdf79` |
| Anteprima | [WebP](anteprime/base.pino.IlBanconeRegge-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 7, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Piera dietro il bancone e sopracciglia aggrottate leggibili; punta della matita minuta; nessuna seduta visibile. |
| Controllo oggettivo e anomalie | Bancone in primo piano davanti al corpo di Piera, espressione agguerrita e bicchierino verticale. Una mano afferra il bordo: il braccio non avvolge completamente il bancone. Ricomposizione più stretta, gambe e sgabello non visibili. |
| Giudizio del proprietario | In attesa. |

##### Un Altro e Arrivo — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.OffroIo` |
| Versione | 2 |
| promptSha256 | `04c41d31bc50d95ea2efff0f9b2044e465cb08a5007f17523c5117ea624a268e` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.OffroIo.png`: `7a13e72051a4a6d894969d92114b7daba0564276b49dde9a917648da47a1190c`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.OffroIo-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-b9fc98e6-abc7-442a-a6a9-53a6ca45d793.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2576866 / `77ce27760393a5f83c75adb0e83c72358d915cc1b414d640baae886726ac4c68` |
| Anteprima | [WebP](anteprime/base.pino.OffroIo-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 8, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Busto eretto e indice vicino alla spalla leggibili; pollice non verificabile a questa scala; punta della matita minuta, seduta tonda visibile. |
| Controllo oggettivo e anomalie | Posa più eretta e mano ridisegnata accanto alla spalla; pollice ripiegato presso le dita, dettaglio non verificabile a 60 px. Clienti alla porta e bicchiere sul banco mantenuti. |
| Giudizio del proprietario | In attesa. |

##### Rutto a Bruciapelo — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.RuttoADistanzaSociale` |
| Versione | 2 |
| promptSha256 | `42dfbcb3959765f02b8837d44f28e2f608f064fcbe01c898e4fe2820ddc0351a` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.RuttoADistanzaSociale.png`: `0b38609386de982c852b15caefe4048c12b58183673a507d23f85ddd462a7cd4`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.RuttoADistanzaSociale-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-0f63f07a-8366-440a-bf9d-06ab9c5ed5b7.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2811774 / `0512c5993f903adcbc1c8b6f4d65ba16f5b12e1143333776bdbba7fb166f78cd` |
| Anteprima | [WebP](anteprime/base.pino.RuttoADistanzaSociale-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 9, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Onda, avversario in volo e sedia laterale leggibili; punta della matita minuta; sgabello senza schienale visibile, quattro zampe di Grappino non verificabili. |
| Controllo oggettivo e anomalie | Sedia ridisegnata con seduta rettangolare, schienale e quattro gambe orientate verso destra; prospettiva rigida e attacchi da giudicare a piena risoluzione. Matita senza terminale rosso sul lato appuntito. Grappino mantiene le zampe anteriori sulle orecchie e le posteriori nascoste; appoggio di quattro zampe non verificabile. |
| Giudizio del proprietario | In attesa. |

##### Un Altro... Grappino... — risultato versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.pino.PrimaIlBrindisi` |
| Versione | 2 |
| promptSha256 | `8a02bec618d00dbd02e35708c18145d49e9d9bbcb7dbfb471952440143947b45` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.PrimaIlBrindisi.png`: `d6f568f76db3311f0a9968f012a524c91264062830b31f6c4d7c30f8e9b62333`. Nessuna maschera. |
| Prompt riscritto | non esposto; testo inviato riportato nei prompt preventivi sopra |
| source | `originali/base.pino.PrimaIlBrindisi-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-5f90b55f-618e-41cc-b2d1-165fd1f8ef6d.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2465212 / `ec9d65629e1903e90bf75d2f232b8b1031d1d6ba91f961095092dad77484e9d8` |
| Anteprima | [WebP](anteprime/base.pino.PrimaIlBrindisi-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt di correzione 10, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Brindisi e cane che abbaia leggibili; matita quasi orizzontale, punta minuta; seduta laterale senza schienale visibile, quattro zampe non separabili. |
| Controllo oggettivo e anomalie | Matita corta e quasi orizzontale sopra i ricci, con punta scura a sinistra. Brindisi, seduta e cane mantenuti; quattro zampe del cane presenti a piena risoluzione, una posteriore parzialmente coperta. |
| Giudizio del proprietario | In attesa. |

**Verifiche del giro:** git diff --check verde (anche sul solo perimetro); python scripts/check-rules.py verde sul checkout corrente; controllo mirato del registro: zero link rotti. Controllo globale: 505 documenti e 35 link rotti, identico elenco sostituendo in memoria il registro con quello della base 1fa9008: nessuno introdotto dal lotto. Ventidue destinazioni erano assenti nella base; tredici erano presenti e sono state rinominate dal lavoro concorrente sulle classi, fuori perimetro. Durante il giro sono comparse modifiche altrui anche in staging: lasciate intatte, commit limitato esplicitamente ai dodici percorsi del lotto. Verificati dieci allegati iniziali invariati, dieci copie byte per byte, dieci WebP a 512 x 512 px; pagina con dieci versioni 2, dieci viste a 60 px e tutte le versioni 1 e i giudizi precedenti. Prompt iniziali invariati; prompt di correzione preventivi nel commit 78d3fa6. Nessuna verifica server del lavoro concorrente attribuita a questo lotto. **Non verificato:** giudizio del proprietario sulle versioni 2; nessuna decisione o chiusura del lotto. **Scelte prese:** quelle dichiarate nei prompt preventivi; nessun ulteriore ritocco autonomo. Giro terminato, in attesa del giudizio.

### Secondo giro di correzioni — Alla Goccia, rimozione con maschera — 26 novembre 2026

Richiesta letterale del proprietario:

> Remove the area marked in the second image from the first image

Il primo allegato segnalato dalla chat non era leggibile per il prefisso Windows `/C:/`; la stessa immagine è disponibile nell’originale locale verificato `originali/base.pino.GoingBerserk-2.png`, SHA-256 `1194d6d8fa573c8c3b3cb4a42c02a4f4d30f9434616c15eee8cdb0afcddad480`. La seconda immagine è la maschera nera con area bianca sul lato sinistro: indica la mano e l’avambraccio protesi dietro Piera. Si rimuove quella parte visibile ricostruendo sfondo e bordo della manica; il braccio rimane fuori vista dietro il corpo. Un’unica richiesta di ritocco, versione 3, nessun rilancio. Tutte le versioni precedenti restano conservate; le altre nove carte non ricevono nuove richieste.

**Diagnosi:** originale versione 2 presente, impronta coincidente; perimetro SB-32 pulito. La maschera è disponibile come allegato della chat, senza percorso locale o SHA-256 esposti. **Modifica prevista:** solo la zona bianca, mantenendo colpo, bicchiere cilindrico e mento asciutto. Si inviano solo maschera e immagine da correggere tramite le due immagini recenti: immagine 1 maschera, immagine 2 originale caricato localmente. Nessun identikit o altro riferimento. Nessuna decisione o chiusura del lotto.

#### Prompt preventivo — Alla Goccia, versione 3

~~~text
Image 1 is the black-and-white removal mask supplied by the owner: white marks the only area to edit and black marks protected artwork. Image 2 is the illustration to edit. Remove the exposed hand and forearm at the far left of Piera, entirely within the white mask area. Remove every finger and the skin-coloured forearm of that rear-reaching limb. Fill the cleared area naturally with the existing dark bar background and, where it meets her body, a continuous edge of her black sleeve and sweatshirt. The arm should be out of sight behind her body, with no visible hand, detached stump or replacement limb there. Preserve everything outside the white region as closely as possible: the striking arm and its hand, ordinary cylindrical glass, impact on the opponent's head, both figures' faces and bodies, dry chin, pencil, furniture, floor, lighting, colours, ink contours, print texture and square framing. Do not alter the blow, invent another arm, add objects, lettering, borders or transparency. Return one opaque square illustration.
~~~

### Secondo giro di correzioni — Un Altro... Grappino..., rimozione con maschera — 26 novembre 2026

Ulteriore richiesta letterale del proprietario, ricevuta mentre era in corso il ritocco di Alla Goccia:

> Remove the area marked in the second image from the first image

L’immagine indicata è `exec-5f90b55f-618e-41cc-b2d1-165fd1f8ef6d.png`, disponibile nella copia locale verificata `originali/base.pino.PrimaIlBrindisi-2.png`, SHA-256 `ec9d65629e1903e90bf75d2f232b8b1031d1d6ba91f961095092dad77484e9d8`. La maschera allegata in chat indica la mano alzata e l’avambraccio del cliente in primo piano a destra, accanto alla testa di Grappino; non indica la mano più alta dell’altro cliente o quella inferiore presso il bordo destro. Maschera senza percorso locale o SHA-256 esposti.

**Diagnosi:** versione 2 già verificata; errore del collegamento `/C:/` aggirato caricando l’originale locale corretto. **Modifica prevista:** un solo ritocco locale, versione 3, con esclusivamente maschera e immagine da correggere (immagine 1 maschera, immagine 2 originale caricato localmente). Nessun rilancio; tutte le versioni conservate. Questa richiesta si aggiunge ad Alla Goccia nello stesso giro; le altre otto carte rimangono in versione 2, in attesa. Nessuna decisione o chiusura del lotto.

#### Prompt preventivo — Un Altro... Grappino..., versione 3

~~~text
Image 1 is the owner's black-and-white removal mask: white identifies the edit region and black protects the rest. Image 2 is the illustration to edit. In the white region only, remove the raised hand and exposed forearm of the foreground patron at the right side, just above and to the right of the barking dog's head. Remove all the fingers, palm and skin-coloured forearm in that marked region, reconstructing the ordinary bar background and the natural continuous edge of that patron's dark coat where needed. Leave this arm out of sight, not replaced by a stump, new hand or extra limb. Do not remove or change the other patron's higher raised hand, the foreground patron's lower hand near the bottom-right edge, Grappino's muzzle, ears, body, four natural legs and grounded paws, Piera's toast and both hands, her pencil, stool, glass, liquid splash or any unmarked detail. Preserve the existing warm lighting, colours, hand-inked comic style, print texture and square composition. No text, border or transparency. Return one opaque square illustration.
~~~

#### Risultati dei due ritocchi con maschera — versioni 3

Prompt preventivi nei commit `9b9aa3a` (Alla Goccia) e `6373038` (Un Altro... Grappino...). Una richiesta per carta, nessun rifiuto o rilancio. Originali e anteprime delle versioni 1 e 2 conservati; due proposte in versione 3 in attesa. Le maschere sono state passate come immagini guida bianche/nere, non come parametro di maschera separato (non esposto dallo strumento).

##### Alla Goccia — risultato versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.pino.GoingBerserk` |
| Versione | 3 |
| promptSha256 | `98504f0f40704a5ec8060779e0d8c5d4c8596f6718be345115bc10e0923d9f97` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. Maschera del proprietario allegata in chat per questa carta (SHA-256 non esposto); 2. `originali/base.pino.GoingBerserk-2.png`: `1194d6d8fa573c8c3b3cb4a42c02a4f4d30f9434616c15eee8cdb0afcddad480`. Solo queste due immagini recenti, nessun altro riferimento. |
| Prompt riscritto | non esposto; testo inviato riportato nel prompt preventivo |
| source | `originali/base.pino.GoingBerserk-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-2a0626c8-1a33-4285-95fa-6a35b5dcc294.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2346630 / `e2b06061f3aebb95c3d5a07855d7b24bc4611a9d63197baba2c6b27d638fd894` |
| Anteprima | [WebP](anteprime/base.pino.GoingBerserk-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla richiesta di ritocco di questa carta |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Colpo e bicchiere cilindrico leggibili; mano posteriore a sinistra assente, mento asciutto; punta della matita minuta, sgabello senza schienale sul fondo. |
| Controllo oggettivo | Rimossi dita, mano e avambraccio sinistri segnati; fondo del bar e profilo della felpa ricostruiti. Braccio che colpisce, bicchiere e impatto mantenuti. Il braccio posteriore non è esposto. |
| Limiti | Nessuna misura pixel per pixel fuori maschera: la maschera non è disponibile come file locale; possibili variazioni fini di tratto e texture della generazione. |
| Giudizio del proprietario | In attesa. |

##### Un Altro... Grappino... — risultato versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.pino.PrimaIlBrindisi` |
| Versione | 3 |
| promptSha256 | `92ef014b6537f417579d438aa8898a0774a59e39f45ef49d8c147b272912f534` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. Maschera del proprietario allegata in chat per questa carta (SHA-256 non esposto); 2. `originali/base.pino.PrimaIlBrindisi-2.png`: `ec9d65629e1903e90bf75d2f232b8b1031d1d6ba91f961095092dad77484e9d8`. Solo queste due immagini recenti, nessun altro riferimento. |
| Prompt riscritto | non esposto; testo inviato riportato nel prompt preventivo |
| source | `originali/base.pino.PrimaIlBrindisi-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-475755e6-5015-406d-84e8-c3c2f9ab037f.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2606297 / `11f018267cb98b96e0a0b5b1909b20a4b3b83c19041b608dfabb5ebbe3c1a11d` |
| Anteprima | [WebP](anteprime/base.pino.PrimaIlBrindisi-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla richiesta di ritocco di questa carta |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Brindisi e cane leggibili; mano accanto al muso assente; punta della matita minuta, seduta laterale senza schienale visibile, quattro zampe non separabili a 60 px. |
| Controllo oggettivo | Rimossi mano alzata e avambraccio del cliente in primo piano nella zona segnata. Restano la sua mano inferiore e quella alta dell’altro cliente. Grappino è separato dalle gambe di Piera; quattro zampe presenti a piena risoluzione, una posteriore parzialmente coperta. |
| Limiti | Nessuna misura pixel per pixel fuori maschera: la maschera non è disponibile come file locale; possibili variazioni fini di tratto e texture della generazione. |
| Giudizio del proprietario | In attesa. |

**Verifiche dei ritocchi:** git diff --check verde; python scripts/check-rules.py verde sul checkout corrente; controllo dei link del registro verde. Due originali identici byte per byte ai risultati restituiti, due anteprime WebP verificate a 512 x 512 px; controllo visivo delle riduzioni a 60 px. Pagina verificata: dieci carte, due versioni 3 correnti, dodici sezioni delle versioni precedenti, dieci campi di giudizio e 32 riferimenti immagine validi. Le anomalie globali dei link del lavoro concorrente restano quelle attribuite nel giro precedente; nessun file di quel lavoro viene modificato o incluso. Prompt iniziali invariati. **Non verificato:** giudizio del proprietario sulle versioni 3; nessuna decisione o chiusura del lotto. **Scelte prese:** rimozione limitata alle due parti indicate, senza sostituirle con nuovi arti. Giro terminato in attesa del proprietario.

### Terzo giudizio del proprietario e correzione del bicchiere — 26 novembre 2026

> ultima goccia: il bicchiere ha una forma strana
> posto fisso: ok
> schiarirsi le idee: ok
> ultimo giro: ok
> scompenso: ok
> alla goccia: ok
> avamposto: ok
> un altro e arrivo: ok
> rutto: ok
> grappino: ok

Recepiti i nove «ok»: Posto Fisso, Schiarirsi le Idee, Ultimo Giro, Scompenso da Ultimo Giro, Avamposto Fortificato al Bancone, Un Altro e Arrivo e Rutto a Bruciapelo approvate nella versione 2; Alla Goccia e Un Altro... Grappino... approvate nella versione 3. Fino all’Ultima Goccia versione 2 richiede il solo ritocco del bicchiere; si propone una versione 3 con un unico bicchiere cilindrico regolare, senza modificare il resto della scena. Nessuna chiusura del lotto o decisione della regia.

**Diagnosi:** perimetro SB-32 pulito; originale verificato `originali/base.pino.QuestoLoFiniscoIo-2.png`, SHA-256 `4b734bd2bbe786c8e54ba4436175ed8e0570d845bb5dcfb51119390a1809db1e`. **Modifica prevista:** una richiesta di ritocco con esclusivamente questo originale, senza maschera o riferimenti aggiuntivi; nessun rilancio e tutte le versioni conservate. Le altre nove carte non ricevono generazioni. Nessuna modifica di regole o attesi.

#### Prompt preventivo — Fino all’Ultima Goccia, versione 3

~~~text
Edit this attached illustration only in the glass Piera is drinking from and the tiny contact area between her fingers and that glass. Replace its distorted shape with one ordinary sturdy clear cylindrical tumbler, straight parallel side walls, one circular open rim shown as a clean ellipse in perspective, and one flat circular thick base shown in consistent perspective. The rim and base belong to the same regular cylinder, no bulges, warped lip, doubled rim, stem, handle, pedestal or extra glass. Keep the current tilt and position: her raised hand grips the side naturally and she pours the amber drink into her open mouth in one gulp. Preserve the existing liquid stream and drinking gesture, changing them only at the glass rim if required for a physically coherent pour. Keep her face, expression, head angle, pose, all-black clothes, bun, corrected short horizontal pencil, other hand, patron, counter, round backless stool, slippers, bar background, light, palette, ink contours, worn print texture and square framing unchanged. No extra fingers or limbs, no text, border or transparency. Return one opaque square illustration.
~~~

#### Risultato — Fino all’Ultima Goccia, versione 3

Prompt preventivo nel commit `92867d7`. Una richiesta, nessun rifiuto, rilancio o tentativo scartato. Versioni 1 e 2 conservate; versione 3 proposta in attesa. Nove altre carte approvate come riportato nel giudizio precedente, senza nuove generazioni.

| Campo | Valore |
|---|---|
| bindingName | `base.pino.QuestoLoFiniscoIo` |
| Versione | 3 |
| promptSha256 | `202e4bef4239dcfbcadcc717b1c4ad5e436e48672e01710226585d3e09e19f37` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato, immagine da ritoccare: `originali/base.pino.QuestoLoFiniscoIo-2.png`: `4b734bd2bbe786c8e54ba4436175ed8e0570d845bb5dcfb51119390a1809db1e`. Nessuna maschera o altro riferimento. |
| Prompt riscritto | non esposto; testo inviato riportato nel prompt preventivo |
| source | `originali/base.pino.QuestoLoFiniscoIo-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-9a493bb1-7ed4-4e0f-b555-f7d6f97f4f99.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2453395 / `90539e06526916e98b6ac4866266e45c17d511bb613de5c3c8be3ac3ac1cdbcc` |
| Anteprima | [WebP](anteprime/base.pino.QuestoLoFiniscoIo-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla richiesta di correzione del bicchiere |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bevuta e bicchiere inclinato leggibili; dettagli di bordo e fondo poco distinti; punta della matita minuta, seduta tonda senza schienale visibile. |
| Controllo oggettivo | Bicchiere ridisegnato con pareti dritte, bordo e base ellittici; getto alla bocca mantenuto. Nessuno stelo o rigonfiamento evidente a piena risoluzione; posa e matita mantenute. |
| Giudizio del proprietario | In attesa. |

**Verifiche del bicchiere:** git diff --check verde; python scripts/check-rules.py verde sul checkout corrente; controllo dei link del registro verde. Originale versione 2 verificato invariato; versione 3 identica byte per byte al file restituito; anteprima WebP 512 x 512 px, qualità 80; controllo visivo a 60 px eseguito. Pagina verificata: dieci carte, nove giudizi ok, un giudizio in attesa, 33 riferimenti immagine validi e tutte le versioni precedenti conservate. Prompt iniziali invariati. Nessun intervento sul lavoro concorrente. **Non verificato:** giudizio del proprietario su questa versione 3; nessuna decisione o chiusura del lotto. **Scelte prese:** bicchiere cilindrico semplice, mantenendo inclinazione e azione. Giro terminato in attesa del proprietario.

### Quarto giudizio del proprietario e sostituzione del bicchiere — 26 novembre 2026

> il bicchiere è sempre strano, non mi piace cambiamolo del tutto in un bicchiere da grappa

Fino all’Ultima Goccia versione 3 non accettata. Si sostituisce del tutto il cilindro con un piccolo calice da grappa a tulipano: coppa arrotondata e stretta all’imboccatura, stelo corto e piede circolare. La mano impugna lo stelo; si conserva il gesto del bere, adeguando soltanto mano e polso quanto serve. Una richiesta per la versione 4, nessun rilancio, tutte le versioni precedenti conservate. I nove «ok» restano riferiti alle altre carte; nessuna chiusura del lotto o decisione della regia.

**Diagnosi:** perimetro SB-32 pulito; originale `originali/base.pino.QuestoLoFiniscoIo-3.png` verificato, SHA-256 `90539e06526916e98b6ac4866266e45c17d511bb613de5c3c8be3ac3ac1cdbcc`. Base corrente `4f44638`, con altri commit estranei al lotto lasciati intatti. **Modifica prevista:** solo bicchiere e presa della mano nella versione 3. Unico allegato l’originale da correggere, nessuna maschera o riferimento aggiuntivo. Nessuna modifica di regole o attesi.

#### Prompt preventivo — Fino all’Ultima Goccia, versione 4

~~~text
Edit this attached illustration by completely replacing the current cylindrical tumbler with a recognizable traditional Italian grappa tasting glass. Draw one small clear stemmed tulip glass: a compact rounded bulb-shaped bowl at the bottom that narrows toward a small circular drinking rim, a short slender stem below the bowl, and one simple flat circular foot. Keep the anatomy and perspective coherent: one continuous glass, one rim, one bowl, one stem and one foot, no doubled edges or fused parts. Piera holds the short stem naturally between thumb and fingers of her raised hand and tilts the entire grappa glass toward her open mouth to drink, with the small rim at her lips and a little amber grappa flowing from the rim into her mouth. Repose only that hand and adjust the wrist minimally as needed for the new stem grip; all five fingers belong naturally to the same hand. The bowl, short stem and circular foot must all remain visibly connected and recognizable, even while tilted. Remove the old tumbler completely. Preserve Piera's recognizable face, drowsy expression, head angle, body and seated pose, all-black clothes, bun and corrected short horizontal pencil, her other hand, the anonymous patron, counter, round backless stool, slippers, bar shelves and lamp, warm lighting, restrained palette, irregular ink contours, worn print texture and square framing. No extra hand or limb, second glass, text, border or transparency. Return one opaque square illustration.
~~~

#### Risultato — Fino all’Ultima Goccia, versione 4

Prompt preventivo nel commit `9c73e29`. Una richiesta di sostituzione del bicchiere, nessun rifiuto, rilancio o tentativo scartato. Versioni 1, 2 e 3 conservate; versione 4 in attesa. Le altre nove carte restano approvate nelle rispettive versioni già indicate.

| Campo | Valore |
|---|---|
| bindingName | `base.pino.QuestoLoFiniscoIo` |
| Versione | 4 |
| promptSha256 | `461ba011fd8e64210145eb5266898fd4ec37ac6250966a887df4b59b47b40cea` (UTF-8, LF, senza ritorno finale) |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | Unico allegato: `originali/base.pino.QuestoLoFiniscoIo-3.png`: `90539e06526916e98b6ac4866266e45c17d511bb613de5c3c8be3ac3ac1cdbcc`. Nessuna maschera o altro riferimento. |
| Prompt riscritto | non esposto; testo inviato riportato nel prompt preventivo |
| source | `originali/base.pino.QuestoLoFiniscoIo-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a218c6-cd70-7e12-87fc-82a14ea0ace8/exec-ad0d648c-827b-4756-9fb2-ca3bac27c8bb.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2359514 / `bd7807efa0d14844f779f35e51f27f622c11bcd5afde65e7f83a7eaa81a977d5` |
| Anteprima | [WebP](anteprime/base.pino.QuestoLoFiniscoIo-4.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta alla richiesta di sostituzione del bicchiere |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bevuta leggibile; calice minuto con stelo e piede poco distinti; punta della matita minuta, seduta tonda senza schienale visibile. |
| Controllo oggettivo | Calice da grappa con coppa arrotondata, imboccatura stretta, stelo e piede circolare visibilmente collegati. Mano ridisegnata sullo stelo e polso adattato; bicchiere inclinato alla bocca, resto della scena mantenuto. |
| Giudizio del proprietario | In attesa. |

**Verifiche del calice:** git diff --check verde; python scripts/check-rules.py verde sul checkout corrente; controllo dei link del registro verde. Originale versione 3 invariato, versione 4 identica byte per byte al file restituito, anteprima WebP verificata a 512 x 512 px, qualità 80; controllo visivo a 60 px eseguito. Pagina verificata: dieci carte, nove ok, un giudizio in attesa e 34 riferimenti immagine validi; tutte le versioni conservate. Prompt iniziali invariati; lavoro concorrente lasciato intatto. **Non verificato:** giudizio del proprietario sulla versione 4. **Scelte prese:** calice da grappa a tulipano, stelo corto e piede, con adeguamento della sola presa. Giro terminato; nessuna decisione o chiusura del lotto.

## Chiusura del lotto 4

26 novembre 2026. Il proprietario approva Fino all’Ultima Goccia 4: «Approvo, chiudi». Con le approvazioni dei giri precedenti, tutte le dieci carte del lotto sono approvate ([D214](../../../set-base-decisioni.md#decisioni-del-proprietario)); Violenta Spruzzata di Seltz resta quella del campione (Seltz 7, D192). Versioni scelte:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| Fino all’Ultima Goccia | `base.pino.QuestoLoFiniscoIo` | 4 | [WebP](anteprime/base.pino.QuestoLoFiniscoIo-4.webp) |
| Posto Fisso | `base.pino.bound.CinqueMinutiEVado` | 2 | [WebP](anteprime/base.pino.bound.CinqueMinutiEVado-2.webp) |
| Schiarirsi le Idee | `base.pino.bound.Coccio` | 2 | [WebP](anteprime/base.pino.bound.Coccio-2.webp) |
| Ultimo Giro | `base.pino.UltimoGiro` | 2 | [WebP](anteprime/base.pino.UltimoGiro-2.webp) |
| Scompenso da Ultimo Giro | `base.pino.TestataDaUltimoGiro` | 2 | [WebP](anteprime/base.pino.TestataDaUltimoGiro-2.webp) |
| Alla Goccia | `base.pino.GoingBerserk` | 3 | [WebP](anteprime/base.pino.GoingBerserk-3.webp) |
| Avamposto Fortificato al Bancone | `base.pino.IlBanconeRegge` | 2 | [WebP](anteprime/base.pino.IlBanconeRegge-2.webp) |
| Un Altro e Arrivo | `base.pino.OffroIo` | 2 | [WebP](anteprime/base.pino.OffroIo-2.webp) |
| Rutto a Bruciapelo | `base.pino.RuttoADistanzaSociale` | 2 | [WebP](anteprime/base.pino.RuttoADistanzaSociale-2.webp) |
| Un Altro... Grappino... | `base.pino.PrimaIlBrindisi` | 3 | [WebP](anteprime/base.pino.PrimaIlBrindisi-3.webp) |

Originali scelti verificati presenti in `originali/`, fuori da git; anteprime 512×512 WebP qualità 80. Nota della regia per la passata di omogeneità (D206): sotto la luce calda i vestiti neri di Piera tendono al marrone scuro. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.


## Lotto 5 — Beppe

[Prompt letterali](lotto-05-beppe.md), commit `3dbedaa`, verificati invariati. Dieci generazioni in ordine, una per prompt, con i due allegati indicati e impronte verificate; nessun rifiuto, rilancio o tentativo scartato. Modello e riscrittura non esposti. Prompt letterali senza delimitatori né ritorno finale, SHA-256 su UTF-8 con ritorni LF. Originali copiati byte per byte fuori da git; anteprime WebP 512 × 512, qualità 80. [Pagina di giudizio](giudizio-lotto-05.html). Sandbox non inizializzabile: letture, copie e verifiche eseguite tramite escalation. I file SB-34 preesistenti restano esclusi.

### Questo Torna Utile

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.QuestoTornaUtile` |
| promptSha256 | `0afbd776f8c1c44c0927af47382164a653b0f6fa2287b5dbfe09a68d39616e54` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.QuestoTornaUtile.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-274dc69b-4f00-4585-a9c1-dc89cd67bc5a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2919372 / `68ce3e95ee1f3339bd0d59a728248edcd0e7e48f1aeebe9090e1c1c166038116` |
| Anteprima | [WebP](anteprime/base.gigi.QuestoTornaUtile.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 1, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Beppe e sedia rotta leggibili; pezzo di legno distinto. Braccia separate, dita e tasche troppo minute; nessun attrezzo in tasca distinguibile. |
| Anomalie visive | Nessuna evidente alla vista grande. |
| Giudizio del proprietario | In attesa. |

### Cuffie e Testa Bassa

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.UnaStrettaEPassa` |
| promptSha256 | `7454e1e6b1808e945ef168b8dc7f05ef99d346e7e7f05e1f93e8cb9f93707181` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.UnaStrettaEPassa.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-0390102d-8301-48fd-ab2f-f32792de1813.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2876286 / `5991df13b70782e94dbd4bc282b3ca92ac5da28fdf840fa51d83a0af93ab2395` |
| Anteprima | [WebP](anteprime/base.gigi.bound.UnaStrettaEPassa.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 2, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sagoma e pugni avversari leggibili; mani e arti separati, dita minute; tasche poco distinguibili, nessun attrezzo visibile. |
| Anomalie visive | Avversario parzialmente fuori campo. |
| Giudizio del proprietario | In attesa. |

### Colpo col Cacciavite

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.ColpoDiCacciavite` |
| promptSha256 | `1463ab4bdfe7947486674947bc721b1fcb5829831908a657125079d1aa4b3ae8` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.ColpoDiCacciavite.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-59afb342-466f-473d-998c-42b77758e7a3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2769225 / `5369567ed45a2b028b27f5b74c87e76eeee47d4e9b35667d4226074a78e89fe0` |
| Anteprima | [WebP](anteprime/base.gigi.bound.ColpoDiCacciavite.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 3, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Beppe e avversario distinguibili; cacciavite sottile, punta e dita minute; arti parzialmente coperti, tasche senza attrezzi distinguibili. |
| Anomalie visive | L’avversario è parzialmente fuori campo; la punta del cacciavite è coperta. |
| Giudizio del proprietario | In attesa. |

### Affilare gli Utensili

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.Lima` |
| promptSha256 | `ad370796f7bdb25309d77fa521e69b2e0db1af1ec95f5b14bdf5f06b42ac08b5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.Lima.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-298a46f5-aacf-4fad-b725-6685e4062307.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3136621 / `66ef3e515df48fca29820307034a6f209421e8bdd66c4a7191ee36541517bb77` |
| Anteprima | [WebP](anteprime/base.gigi.bound.Lima.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 4, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Lima e chiave distinguibili come aste; estremità e impugnature minute, braccia separate; tasche non leggibili. |
| Anomalie visive | La chiave ha una estremità ad anello e una aperta; scintille visibili. |
| Giudizio del proprietario | In attesa. |

### Disassemblare

| Campo | Valore |
|---|---|
| bindingName | `bruiser.BreakYourToy` |
| promptSha256 | `6ab4bb1d08abc29cd5c7d190c68165591321bb0fcc3efe5c4de3db3de6e3e5ff` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.BreakYourToy.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-7a528594-c9ae-4a3c-a361-a22a3f6ca588.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2878144 / `c854f269cf7a323b6f0d1c1d2a455d5506f42830603b08cee82dafc6fd8c5b0a` |
| Anteprima | [WebP](anteprime/bruiser.BreakYourToy.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 5, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Shaker e pezzi sul tavolo distinguibili; mano avversaria e braccia visibili, dita minute; tasche senza attrezzi distinguibili. |
| Anomalie visive | Il pezzo tenuto è separato dal corpo dello shaker. |
| Giudizio del proprietario | In attesa. |

### Chiave da Tredici

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ChiaveDaTredici` |
| promptSha256 | `d017f3c6bae4f7055b2225ea1a763091a274eb3d3744ceab21c63ad4c4f26843` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ChiaveDaTredici.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-ec93f7ce-8875-49bf-86c3-600c1330fce7.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2907129 / `70e09051edcd1216c73c4450b53bf0f90b9534f806a7c5c0ca1daa7b55a1b777` |
| Anteprima | [WebP](anteprime/base.gigi.ChiaveDaTredici.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 6, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Colpo e chiave leggibili; punta e mani minute, braccia sollevate separate; avversario parzialmente coperto, tasche senza attrezzi distinguibili. |
| Anomalie visive | La punta della chiave tocca la giacca; seconda mano dell’avversario coperta. |
| Giudizio del proprietario | In attesa. |

### Preparare il Lavoro

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ColpoDiChiaveInglese` |
| promptSha256 | `6e1d8bfa8b48bfc3a95c7d14733e258039e94a8606d9b0c059c404f15f01704b` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ColpoDiChiaveInglese.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-961b21b1-c772-4249-a29f-581fdef33cc0.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3054045 / `a0ce1142cbbe62bbb9515a3d2142ffec410ab748fda6959150f3a69bf5ea9c18` |
| Anteprima | [WebP](anteprime/base.gigi.ColpoDiChiaveInglese.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 7, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Calibro e due figure leggibili; ganasce e dita minute, braccia distinguibili; tasche senza attrezzi visibili. |
| Anomalie visive | L’avversario ha il volto parzialmente visibile; forma delle ganasce da giudicare alla vista grande. |
| Giudizio del proprietario | In attesa. |

### Secondo Bagagliaio

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.SottoIlCofano` |
| promptSha256 | `606e6ba3a3113c244cb26b06b0709faa1a30fdfb7d70d4b73728f65068247fc1` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.SottoIlCofano.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-90c9055e-7c93-497e-9b90-73efea5967bc.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3077467 / `8a5ac9b9b078925a977001a479cb3287803f9b29485d29f844f1593925777389` |
| Anteprima | [WebP](anteprime/base.gigi.SottoIlCofano.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 8, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Cofano e Beppe leggibili; asta nella mano visibile, forma e funzione minute; arti in parte coperti, tasche non verificabili. |
| Anomalie visive | Beppe impugna un’asta non richiesta; cofano e vano motore occupano gran parte della scena. |
| Giudizio del proprietario | In attesa. |

### Lavoro Fatto Bene

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.LavoroFattoBene` |
| promptSha256 | `7c2890945dadf65fafe0908febab27a2ad9d6f837adb9111bbd0cbf53106f9a2` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.LavoroFattoBene.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-ae00e95c-2957-4c6d-a183-c608996457a3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3025136 / `8730031b3cbe85447b07131dfa6a6ec00f92a8d448bb2b7097b4dd9e03eb053a` |
| Anteprima | [WebP](anteprime/base.gigi.LavoroFattoBene.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 9, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Pugno e avversario leggibili; attrezzi sul tavolo minuti e forme non tutte distinguibili; arti separati, dita e tasche minute. |
| Anomalie visive | I cinque attrezzi sono sul tavolo; l’avversario è parzialmente fuori campo. |
| Giudizio del proprietario | In attesa. |

### Metodo Empirico

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.UnaStrettaDiProva` |
| promptSha256 | `04e26413ad320b9998fd1c3ed87dd2cadd243691aabdeaa80636f59f83fae479` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.UnaStrettaDiProva.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-22ae7c07-f2a7-4610-b5fa-3fe15f7cd40c.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2982108 / `5465399271f579454f4140f61418d630846ce79c4b9b5cfa44954d1d6c77cb11` |
| Anteprima | [WebP](anteprime/base.gigi.UnaStrettaDiProva.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 10, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Tavolo inclinato e chiave visibili; estremità e dita minute, braccia distinguibili; tasche non verificabili. |
| Anomalie visive | La mano di Beppe dietro la gamba del tavolo è parzialmente coperta. |
| Giudizio del proprietario | In attesa. |


### Correzione con maschera — Cuffie e Testa Bassa — 26 novembre 2026

Richiesta letterale del proprietario:

> Remove the area marked in the second image from the first image

Il primo allegato segnalato dalla chat non era leggibile per il prefisso Windows `/C:/`. La stessa immagine è conservata in `originali/base.gigi.bound.UnaStrettaEPassa.png`, SHA-256 `5991df13b70782e94dbd4bc282b3ca92ac5da28fdf840fa51d83a0af93ab2395`. La maschera allegata, senza percorso o impronta esposti, segna in bianco il pugno e il braccio superiore dell’avversario. Un solo ritocco locale, versione 2, mantenendo la versione precedente; nessuna decisione o chiusura del lotto. Si inviano soltanto la maschera e l’originale da correggere, caricati come immagini recenti, nell’ordine maschera e originale.

#### Prompt preventivo — Cuffie e Testa Bassa, versione 2

~~~text
Image 1 is the owner's black-and-white mask: white marks the only area to edit and black protects the rest. Image 2 is the illustration to edit. Remove the upper punching fist and its exposed forearm in the white region, including the connected sleeve portion where marked. Reconstruct the dark bar background and the natural edge of the opponent's clothing where needed, with no detached limb or replacement hand. Preserve everything outside the white area as closely as possible, especially Beppe, his headphones and both arms, the opponent's lower punching arm, the figures, bar furniture, lighting, colours, hand-inked comic style, print texture and square framing. Add no objects, text, border or transparency. Return one opaque square illustration.
~~~

#### Risultato — Cuffie e Testa Bassa, versione 2

Prompt preventivo nel commit `1401ee5`; una richiesta con maschera e originale, nessun rilancio o rifiuto. La maschera è stata usata come immagine guida, non come parametro separato. Originale copiato byte per byte; versione 1 conservata.

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.UnaStrettaEPassa` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegati | maschera della chat, impronta non esposta; originale versione 1 SHA-256 `5991df13b70782e94dbd4bc282b3ca92ac5da28fdf840fa51d83a0af93ab2395` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.UnaStrettaEPassa-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-80ef340f-d6f9-4aff-8595-2db354c706be.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2825673 / `9e9a45cde407af5204d99705cf9e772aa51e76012bdb5157cf1ba0d40f3a8c1c` |
| Anteprima | [WebP](anteprime/base.gigi.bound.UnaStrettaEPassa-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Beppe e pugno inferiore leggibili; braccia separate, dita minute, tasche poco distinguibili; nessun attrezzo visibile. |
| Anomalie visive | Il pugno e avambraccio superiori sono rimossi; restano i segni bianchi d’impatto sulla spalla. Braccio inferiore conservato; l’altro braccio dell’avversario non è visibile. |
| Giudizio del proprietario | In attesa. |


### Giudizio del proprietario e correzioni — 26 novembre 2026

> questo torna utile: ok
> cuffie e testa bassa: l'uomo che colpisce beppe è ancora strano: facciamo gli gli spacca una sedia sulla schiena e beppe non se ne accorge minimamente
> colpo col cacciavite: non si vede il cacciavite, ma solo il manico. facciamolo vedere nella sua interezza stretto nel pugno di beppe. benissimo il resto dell'immagine
> affilare gli utensili: le estremità della chiave sono strane
> disassemblare: perfetto
> chiave da tredici: più che una chiave da tredici questa è una chiave da centotrenta! è troppo grande
> preparare il lavoro: il calibro è strano vicino alle mani di beppe
> secondo bagagliaio: va bene
> lavoro fatto bene: ok
> metodo empirico: va bene

Cinque richieste, una per carta, con il solo originale della versione da correggere. Versioni precedenti conservate; nessuna decisione o chiusura del lotto. I cinque prompt seguenti sono preventivi.

#### Prompt preventivo — Cuffie e Testa Bassa, versione 3

~~~text
Edit only the supplied illustration. Replace the awkward attacking man and his action with an anonymous shadowy opponent smashing a wooden bar chair against Beppe's back: show the chair breaking on impact, with a coherent chair, visible fragments and a physically clear grip. Beppe does not notice at all: keep him impassive with headphones on, head lowered, sturdy stance and both hands naturally placed. Preserve Beppe's face, beard, bun, overalls, tattoo and the existing bar, warm subdued lighting, hand-inked comic style, palette, texture and square framing as closely as possible. Keep anatomy clear, with two arms and hands per person, and no tools in Beppe's pockets. No text, border, blood or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Colpo col Cacciavite, versione 2

~~~text
Edit only the supplied illustration. Keep the rest of the image as close to the original as possible. Change Beppe's tool and gripping hand locally so that the entire single screwdriver is clearly visible, naturally clenched in his fist: a recognizable handle and one continuous straight metal shaft with a visible tip, unobscured by the opponent or hand. Preserve the rest of the action, both figures, their faces and bodies, clothing, background, lighting, colour, ink texture and square framing. Keep arms and hands anatomically coherent and Beppe's pockets free of tools. No text, border, blood or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Affilare gli Utensili, versione 2

~~~text
Edit only the supplied illustration. Correct the two ends of the single spanner Beppe holds: make it one coherent, realistically proportioned metal combination spanner with a recognizable open jaw at one end and a single closed ring at the other, cleanly joined to one shaft. Keep the file and both natural grips clear. Preserve the rest of the scene, Beppe's face and body, his posture and clothes, background, lighting, colour, hand-inked texture and square framing as closely as possible. Keep hands and arms coherent and no tools in his pockets. No text, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Chiave da Tredici, versione 2

~~~text
Edit only the supplied illustration. Replace the oversized spanner with one realistically sized 13 mm combination spanner, roughly hand-length rather than a huge wrench. It has one closed ring end and one open end ground to a point, a single straight shaft, and is gripped naturally as Beppe strikes the opponent's padded shoulder. Preserve the action, the two figures, their faces and clothing, bar background, lighting, restrained palette, hand-inked texture and square framing as closely as possible. Keep hands and arms coherent, no tools in Beppe's pockets, no visible wound, blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Preparare il Lavoro, versione 2

~~~text
Edit only the supplied illustration. Correct the sliding caliper and Beppe's hands locally: draw one physically plausible metal caliper with one straight continuous beam, one fixed jaw and one sliding jaw, plain unmarked scales, and the two jaws closing on the opponent's nose. Both hands grip or adjust the tool naturally, without merged fingers or extra parts. Preserve the figures, action, faces, clothes, bar background, lighting, restrained palette, hand-inked texture and square framing as closely as possible. Keep two arms and two hands per figure, no tools in Beppe's pockets, and no text, border, blood or transparency. Return one opaque square illustration.
~~~

#### Risultati del giro di correzioni

Prompt preventivi nel commit `552ad6b`. Una richiesta per carta, nessun rifiuto o rilancio; originali copiati byte per byte, versioni precedenti conservate. Modello e prompt riscritto non esposti.

##### Cuffie e Testa Bassa — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.UnaStrettaEPassa` |
| promptSha256 | `18ffd000ec93e6c0bc5b3cafedfc3449a00cd4b85f006b8f04f9646f8a8de712` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.bound.UnaStrettaEPassa-2.png`, SHA-256 `9e9a45cde407af5204d99705cf9e772aa51e76012bdb5157cf1ba0d40f3a8c1c` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.UnaStrettaEPassa-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-71e9e98e-941c-4785-bc6d-832fa77a0a26.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2781609 / `89d2c5b6e3222ce3c0c33dceaa16b7890fbda6222bb22b60cf1ff1f134e45d90` |
| Anteprima | [WebP](anteprime/base.gigi.bound.UnaStrettaEPassa-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sedia rotta e impatto distinguibili; mani e frammenti minuti; nessun attrezzo in tasca distinguibile. |
| Anomalie visive | Avversario con cappuccio; Beppe appare impassibile. La sedia spezzata ha elementi sovrapposti. |
| Giudizio del proprietario | In attesa. |

##### Colpo col Cacciavite — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.ColpoDiCacciavite` |
| promptSha256 | `f6f980e1550de9d8540e31dff8e1c1dcee329e97b5890b5c22c7d8b22ef2e281` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.bound.ColpoDiCacciavite.png`, SHA-256 `5369567ed45a2b028b27f5b74c87e76eeee47d4e9b35667d4226074a78e89fe0` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.ColpoDiCacciavite-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-6a792411-73fb-43cd-b01c-98a56c3aaecf.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2552446 / `7ec4970756192745e9a06f090a795e9536558ce4fde895db400d6dd635a3a1fb` |
| Anteprima | [WebP](anteprime/base.gigi.bound.ColpoDiCacciavite-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Asta sottile visibile, punta e dita minute; braccia distinguibili, tasche non leggibili. |
| Anomalie visive | Cacciavite con manico, asta e punta visibili; la punta si sovrappone al vestito dell’avversario. |
| Giudizio del proprietario | In attesa. |

##### Affilare gli Utensili — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.Lima` |
| promptSha256 | `8557d8a8ea1919b0dc72fd62c7628b9341f04c98eadf71655136bb355d782a14` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.bound.Lima.png`, SHA-256 `66ef3e515df48fca29820307034a6f209421e8bdd66c4a7191ee36541517bb77` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.Lima-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-45852c7c-0cc5-426a-95e4-a0c336ddcb92.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2893668 / `d90da9a17bfd4d55cfe3a4a9512628121839e807a13b4e96fdbb9ba9275b10db` |
| Anteprima | [WebP](anteprime/base.gigi.bound.Lima-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Lima e chiave leggibili; estremità e dita minute, braccia separate; tasche non verificabili. |
| Anomalie visive | Chiave con anello chiuso e bocca aperta; lima impugnata e scintille conservate. |
| Giudizio del proprietario | In attesa. |

##### Chiave da Tredici — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ChiaveDaTredici` |
| promptSha256 | `3a476f68c38e25b7bc9bd1284198543b76bead7a1031cdf871437ebbe1089899` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ChiaveDaTredici.png`, SHA-256 `70e09051edcd1216c73c4450b53bf0f90b9534f806a7c5c0ca1daa7b55a1b777` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ChiaveDaTredici-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-1f4d3bb4-eeed-4b97-abeb-e31afdc8f323.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2672234 / `26d329fcf916f422b12720244e1b80b8d08ab8ca3e10b3ad53ae87608a914fd3` |
| Anteprima | [WebP](anteprime/base.gigi.ChiaveDaTredici-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Colpo e chiave più sottile visibili; estremità e mani minute, tasche poco distinguibili. |
| Anomalie visive | Chiave ridotta ma ancora lunga rispetto alla mano; il braccio superiore termina presso la mano sovrapposta e il raccordo è ambiguo. |
| Giudizio del proprietario | In attesa. |

##### Preparare il Lavoro — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ColpoDiChiaveInglese` |
| promptSha256 | `34f81c41a6b197572d95917509b5a85794e01b4115c7e6837e5c4c03ea0d5591` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ColpoDiChiaveInglese.png`, SHA-256 `a0ce1142cbbe62bbb9515a3d2142ffec410ab748fda6959150f3a69bf5ea9c18` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ColpoDiChiaveInglese-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-ef076d9f-40cb-4ece-ad65-3823ffe628a3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2712762 / `fd19d8ae477dd7d962040fafd46c222f822f4209d12909336d45eaa323307257` |
| Anteprima | [WebP](anteprime/base.gigi.ColpoDiChiaveInglese-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Figure e asta del calibro leggibili; ganasce e dita minute, nessun attrezzo in tasca distinguibile. |
| Anomalie visive | Calibro ridisegnato; una ganascia sembra sotto il naso e il contatto con entrambe le ganasce non è chiaro. |
| Giudizio del proprietario | In attesa. |


### Nuovo giudizio del proprietario e correzioni — 26 novembre 2026

> cuffie e testa bassa: va bene il cappuccio, però l'azione di dargli la sedia nella schiena non è chiara per via della presa che ha l'avventore sulla sedia stessa. inoltre la gamba è troppo lunga
> cacciavite: va bene
> affilare gli utensili: va bene
> chiave da tredici non va bene per niente, è sparita una mano di beppe e la chiave è troppo lunga
> preparare il lavoro non va bene, cambiamo il calibro con una riga metrica

Tre richieste, una per carta, con il solo originale della versione precedente; tutte le versioni restano conservate. Il cappuccio è accettato dal proprietario. Nessuna decisione o chiusura del lotto.

#### Prompt preventivo — Cuffie e Testa Bassa, versione 4

~~~text
Edit only the supplied illustration. Make the chair strike on Beppe's back immediately clear: the hooded patron grips the wooden chair firmly and naturally by its two shorter legs with both hands and swings it into Beppe's back, where the chair breaks on contact. Draw one coherent chair with proportionate legs, clear hand placement and distinct fragments; no excessively long leg. Keep the patron hooded and anonymous. Beppe remains completely oblivious, wearing headphones, with his posture, face, beard, bun, clothes and both hands retained. Preserve the bar, warm restrained colours, lighting, hand-inked texture and square framing as closely as possible. Two coherent arms and hands per figure; no tools in Beppe's pockets, no blood, lettering, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Chiave da Tredici, versione 3

~~~text
Edit only the supplied illustration. Restore both of Beppe's hands with clear, continuous arms: both hands naturally grip one short 13 mm combination spanner together above his head as he strikes the opponent's padded shoulder. Make the spanner realistically small, about one hand long, not a long wrench; show a single coherent shaft, one closed ring end and one open end ground to a point. The two hands must be distinct and connected to their own arms, without missing, fused or extra limbs. Preserve the two figures, action, faces, clothing, bar, warm restrained lighting, hand-inked texture and square framing as closely as possible. No tools in pockets, visible wounds, blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Preparare il Lavoro, versione 3

~~~text
Edit only the supplied illustration. Replace the caliper completely with one straight, flat metal metric ruler of realistic hand-held proportions. Beppe holds the ruler naturally against the side of the shadowy opponent's nose as if measuring it, while the opponent recoils; show a single ruler with small simple metric tick marks, no numerals or letters, and no caliper jaws or sliding parts. Both of Beppe's hands and arms are coherent and naturally positioned. Preserve the figures, faces, clothing, bar, warm restrained lighting, hand-inked texture and square framing as closely as possible. No tools in Beppe's pockets, blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Risultati del nuovo giro

Prompt preventivi nel commit `05d0e19`. Una richiesta per carta, nessun rifiuto o rilancio; originali copiati byte per byte, versioni precedenti conservate. Modello e prompt riscritto non esposti.

##### Cuffie e Testa Bassa — versione 4

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.UnaStrettaEPassa` |
| promptSha256 | `76ff830ef72976fe0dd15d4d69b8dcb60ae15a4f5e6b1fca4470aba46422ca3f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.bound.UnaStrettaEPassa-3.png`, SHA-256 `89d2c5b6e3222ce3c0c33dceaa16b7890fbda6222bb22b60cf1ff1f134e45d90` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.UnaStrettaEPassa-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-fc5e2cfa-e8c0-4054-9a18-97874e8f8c5a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2689139 / `b6b38a774f4d77cea3b6b620538236c5b094df9fa1bcceee1ce948a07386121c` |
| Anteprima | [WebP](anteprime/base.gigi.bound.UnaStrettaEPassa-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sedia e impatto leggibili; le due prese e i frammenti sono minuti; arti distinguibili, tasche non verificabili. |
| Anomalie visive | Due mani afferrano due elementi paralleli della sedia, spezzata sulla schiena; le gambe si sovrappongono alla seduta. |
| Giudizio del proprietario | In attesa. |

##### Chiave da Tredici — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ChiaveDaTredici` |
| promptSha256 | `be6ee7eacf57c8177f58832aeb13736685fcd9d2cdf855d14825615f28113798` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ChiaveDaTredici-2.png`, SHA-256 `26d329fcf916f422b12720244e1b80b8d08ab8ca3e10b3ad53ae87608a914fd3` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ChiaveDaTredici-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-931ad25a-45b4-40fc-8594-0a665809339b.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2536639 / `6e5e821f13f09df108e97822513c3fb36c4871288858a2b2ca78202f4cf303ef` |
| Anteprima | [WebP](anteprime/base.gigi.ChiaveDaTredici-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Colpo e due braccia leggibili; mani e chiave minute, tasche non distinguibili. |
| Anomalie visive | Due mani visibili; chiave ancora lunga e asta parzialmente nascosta dietro il braccio: continuità non verificabile. |
| Giudizio del proprietario | In attesa. |

##### Preparare il Lavoro — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ColpoDiChiaveInglese` |
| promptSha256 | `9b94d1575c402a2438c2bfd0bfbea076f381a23ffa06d4aac59b035a0b551633` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ColpoDiChiaveInglese-2.png`, SHA-256 `fd19d8ae477dd7d962040fafd46c222f822f4209d12909336d45eaa323307257` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ColpoDiChiaveInglese-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-2b6ec589-c30a-4dfa-b37c-6eb0985655f0.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2606358 / `c838b179b455041d126da8f00fa1eb52fbad7383e9ca3aa9e4c83ae28d02ac6b` |
| Anteprima | [WebP](anteprime/base.gigi.ColpoDiChiaveInglese-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Riga e figure leggibili; tacche e dita minute, braccia distinguibili; tasche non verificabili. |
| Anomalie visive | Calibro sostituito da riga rettilinea con tacche, poggiata sul naso; mani visibili. |
| Giudizio del proprietario | In attesa. |


### Ulteriore giudizio del proprietario e correzioni — 26 novembre 2026

> cuffie: le mani vanno bene, ma la sedia no, è strana. facciamogliela afferrare per lo schieale
> chiave da tredici proprio non ci siamo, cambiamo completamente scena: un primo piano di beppe che stringa la chiave fra i denti mentre tira una testata
> preparare il lavoro bene la riga, ma beppe la deve stringere in modo più naturale e con l'altra mano deve tenere fermo per la testa l'avventore

Il proprietario autorizza a generare mentre SB-34 lavora: «genera lo stesso le immagini, lasciamo sb34 a fare la sua cosa». La verifica delle regole è sospesa: `docs/design/set-base/sb-34/tabella.json` risulta eliminata nell'indice del lavoro concorrente. Tre richieste con il solo originale della versione precedente; nessuna chiusura o decisione del lotto.

#### Prompt preventivo — Cuffie e Testa Bassa, versione 5

~~~text
Edit only the supplied illustration. The hooded patron smashes one coherent wooden bar chair against Beppe's back, gripping the chair by its backrest with both hands. Show clearly how both hands grasp the backrest, with two coherent arms connected to the patron; make the chair's backrest, seat and short proportionate legs physically plausible and clearly connected except for fragments breaking at the impact. Keep the hood, Beppe's oblivious expression, headphones, face, body, clothing and pose. Preserve the bar, warm restrained lighting, colours, inked comic style, texture and square framing as closely as possible. No tools in Beppe's pockets, extra limbs, blood, text, borders or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Chiave da Tredici, versione 4

~~~text
Create a new composition by editing the supplied illustration, keeping the same Beppe, his face, beard, hair bun, black shirt and tobacco overalls, the same dive bar and the hand-inked comic style and restrained warm palette. Show a close-up of Beppe delivering a forceful headbutt to a generic shadowy opponent. Beppe clenches one short, realistically proportioned 13 mm metal combination spanner firmly between his teeth; the whole wrench is visible, with one open end and one ring end connected by a single shaft. The headbutt and contact must be clear, with no blood or visible wounds. Show coherent anatomy, no extra limbs or tools in pockets, no recognizable opponent's face, text, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Preparare il Lavoro, versione 4

~~~text
Edit only the supplied illustration. Beppe holds the single straight metric ruler in one hand with a natural, anatomically coherent grip, placing it against the side of the opponent's nose to measure it. With his other hand Beppe firmly holds the opponent's head still; both hands are distinct and connected to their own arms. The ruler is one flat straight object with fine unnumbered tick marks and no caliper jaws or sliding parts. Preserve the faces, figures, clothing, bar, warm restrained lighting, hand-inked texture and square framing as closely as possible. No extra limbs, tools in Beppe's pockets, blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Risultati dell’ulteriore giro

Prompt preventivi nel commit `2bfd197`. Una richiesta per carta, nessun rifiuto o rilancio; originali copiati byte per byte, versioni precedenti conservate. Modello e prompt riscritto non esposti.

##### Cuffie e Testa Bassa — versione 5

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.UnaStrettaEPassa` |
| promptSha256 | `6964b831878c4e1964a0fbcc507020311a1b0b6c8d6adb54ef1975eb4e90cd90` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.bound.UnaStrettaEPassa-4.png`, SHA-256 `b6b38a774f4d77cea3b6b620538236c5b094df9fa1bcceee1ce948a07386121c` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.UnaStrettaEPassa-5.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-a505d9eb-807d-496d-99b9-4e9b4dce490f.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2715626 / `a848ecb7ab5aa4f681f08ec0b07253c4d4681e4de9d2ba41ee88fe1a861878cd` |
| Anteprima | [WebP](anteprime/base.gigi.bound.UnaStrettaEPassa-5.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sedia e impatto visibili; mani e giunti minuti, arti distinguibili; tasche non verificabili. |
| Anomalie visive | Il cliente afferra lo schienale con entrambe le mani; seduta e gambe sono visibili, con frammenti all’impatto. |
| Giudizio del proprietario | In attesa. |

##### Chiave da Tredici — versione 4

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ChiaveDaTredici` |
| promptSha256 | `260f8520fbc1688031e5275dde41d779d3b530c4163a907e3d104ffcb581765f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ChiaveDaTredici-3.png`, SHA-256 `6e5e821f13f09df108e97822513c3fb36c4871288858a2b2ca78202f4cf303ef` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ChiaveDaTredici-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-73de32fb-7cd2-4d7f-b1b7-26a01790a2c6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2991731 / `5e9ca9a1f2ea49c313c31a7dd742efaf7a56af05d353a36043894b8aaeb3a817` |
| Anteprima | [WebP](anteprime/base.gigi.ChiaveDaTredici-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Testata e chiave fra i denti leggibili; estremità e dita minute; tasche fuori campo. |
| Anomalie visive | Nuovo primo piano; chiave intera fra i denti, una mano afferra la spalla dell’avversario. |
| Giudizio del proprietario | In attesa. |

##### Preparare il Lavoro — versione 4

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ColpoDiChiaveInglese` |
| promptSha256 | `5461a949387166fc5fba33a968513851fe88ae8138a453649ecedcc389d250e1` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ColpoDiChiaveInglese-3.png`, SHA-256 `c838b179b455041d126da8f00fa1eb52fbad7383e9ca3aa9e4c83ae28d02ac6b` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ColpoDiChiaveInglese-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-1008e59a-c27f-46bd-89c2-edd6e77461ea.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2476235 / `0fd29109560e093bda7a84b945d784f0a5068c5dc8be127be51c763b6db966c6` |
| Anteprima | [WebP](anteprime/base.gigi.ColpoDiChiaveInglese-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Riga e presa sulla testa visibili; dita e tacche minute; arti distinguibili, tasche non verificabili. |
| Anomalie visive | Una mano tiene la riga, l’altra la testa dell’avversario; il viso dell’avversario è parzialmente visibile. |
| Giudizio del proprietario | In attesa. |


### Nuovo giudizio e correzioni del proprietario — 26 novembre 2026

> cuffie: la sedia proprio non viene, cambiamo del tutto avventore e strumento. facciamone un altro che spacca addosso a beppe una spranga di legno
>
> chiave: meglio, ma beppe è troppo grosso e la sua mano sinistra è sbagliata, non si dovrebbe vedere. inoltre l'avventore è fatto strano
>
> preparare il lavoro: molto meglio, ma la riga non mi convince. facciamola più grande e mettiamoci anche una livella al centro

Tre richieste, una per carta, con il solo originale della versione precedente; tutte le versioni restano conservate. Generazione autorizzata dal proprietario mentre SB-34 lavora; verifica delle regole da ripetere quando il file SB-34 sarà disponibile. Nessuna chiusura o decisione del lotto.

#### Prompt preventivo — Cuffie e Testa Bassa, versione 6

~~~text
Edit only the supplied illustration. Completely replace the patron and chair with a different anonymous shadowy bar patron smashing a single thick wooden bar across Beppe's back; the wooden bar breaks at the point of impact, with a clear grip, a coherent bar and a few splinters. No chair remains in the scene. Give the new patron believable proportions and exactly two natural arms and hands. Beppe remains entirely oblivious with his headphones on; preserve his face, beard, bun, clothes, body and posture. Keep the bar setting, warm restrained palette, lighting, hand-inked comic style, texture and square framing as closely as possible. No tools in Beppe's pockets, blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Chiave da Tredici, versione 5

~~~text
Edit only the supplied illustration. Keep the close-up headbutt and the small combination spanner clenched between Beppe's teeth, but make Beppe's body and head naturally proportioned to the other adult, reducing his exaggerated bulk. Replace the awkward opponent with one believable anonymous shadowy bar patron of normal adult proportions, clearly receiving the headbutt. Remove Beppe's visible left hand and arm from the composition; that arm is naturally outside the crop or hidden behind his body, with no stump or extra limb. Keep any remaining visible arm and hand anatomically coherent. Preserve Beppe's face, beard, hair bun, black shirt, overalls, bar setting, warm restrained lighting, hand-inked texture and square framing. No blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Preparare il Lavoro, versione 5

~~~text
Edit only the supplied illustration. Enlarge the single flat straight metric ruler Beppe holds against the side of the opponent's nose, and integrate a small clearly visible spirit-level bubble vial at the centre of that same ruler. The ruler and level form one physically plausible measuring tool, with fine unnumbered tick marks. Keep Beppe's natural one-handed grip and his other hand holding the opponent's head still, with two distinct hands attached to coherent arms. Preserve both figures, faces, clothes, bar, warm restrained lighting, hand-inked texture and square framing as closely as possible. No additional tools in pockets, caliper jaws, blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Risultati del giro

Prompt preventivi nel commit `e6ab854`. Una richiesta per carta, nessun rifiuto o rilancio; originali copiati byte per byte, versioni precedenti conservate. Modello e prompt riscritto non esposti.

##### Cuffie e Testa Bassa — versione 6

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.bound.UnaStrettaEPassa` |
| promptSha256 | `4da6afb97d9b4816d0513db320ef1dec8f33a27fd73adde3beb63c934a886417` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.bound.UnaStrettaEPassa-5.png`, SHA-256 `a848ecb7ab5aa4f681f08ec0b07253c4d4681e4de9d2ba41ee88fe1a861878cd` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.bound.UnaStrettaEPassa-6.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-ff15c290-e058-40fd-8cb7-e65f098a00ee.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2696491 / `1f08811225ea97d52e339b67dc8cf3fda4b37da939ba6f0a442ec09e277c233c` |
| Anteprima | [WebP](anteprime/base.gigi.bound.UnaStrettaEPassa-6.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Spranga e colpo leggibili; mani e frammenti minuti, arti distinguibili; tasche non verificabili. |
| Anomalie visive | Avventore incappucciato impugna la spranga con due mani; impatto e schegge visibili. |
| Giudizio del proprietario | In attesa. |

##### Chiave da Tredici — versione 5

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ChiaveDaTredici` |
| promptSha256 | `68037bfe96a4636ba404165fc8bd931a98788c7247928d4c5e574a2cd900030f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ChiaveDaTredici-4.png`, SHA-256 `5e9ca9a1f2ea49c313c31a7dd742efaf7a56af05d353a36043894b8aaeb3a817` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ChiaveDaTredici-5.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-958ee600-afc0-41ff-87f3-8d980881a11c.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2711282 / `f3f190fea5825ee447eb43140904bb1109078fab26891d0a7086ac09b3b0e488` |
| Anteprima | [WebP](anteprime/base.gigi.ChiaveDaTredici-5.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Testata e chiave fra i denti leggibili; dita minute, tasche fuori campo. |
| Anomalie visive | Beppe meno ingombrante; una mano visibile, l’altra fuori scena. Il profilo dell’avventore è in ombra. |
| Giudizio del proprietario | In attesa. |

##### Preparare il Lavoro — versione 5

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ColpoDiChiaveInglese` |
| promptSha256 | `c2591defc874575fc24924b9711846cebf880c7d82f189172bd01cf6f746122e` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ColpoDiChiaveInglese-4.png`, SHA-256 `0fd29109560e093bda7a84b945d784f0a5068c5dc8be127be51c763b6db966c6` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ColpoDiChiaveInglese-5.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-3fabcf9f-b9c9-4433-86e1-1e3c1a363277.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2477311 / `c8a2cc7f81479ef6fff38afe25daf6f593a9d64e2117c34f264ebac0e7178776` |
| Anteprima | [WebP](anteprime/base.gigi.ColpoDiChiaveInglese-5.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Riga e presa sulla testa leggibili; livella e dita minute, arti distinguibili; tasche non verificabili. |
| Anomalie visive | Riga più larga con livella centrale, una mano la impugna e l’altra tiene la testa. |
| Giudizio del proprietario | In attesa. |


### Nuovo giudizio del proprietario — 26 novembre 2026

> cuffie: ok ce lo facciamo andare bene
>
> chiave: non ci siamo, cambiamo completamente scena. facciamo beppe che tira un pugno violento con la chiave stretta nel pugno
>
> preparare il lavoro: ancora non mi piace, manteniamo la scena così ma togliamo la riga e facciamo che la mano libera di beppe si tocca la barba, pensieroso

Due richieste, una per carta, con il solo originale della versione precedente. Versioni precedenti conservate; generazione autorizzata mentre SB-34 lavora, verifica delle regole da ripetere quando disponibile. Nessuna decisione o chiusura del lotto.

#### Prompt preventivo — Chiave da Tredici, versione 6

~~~text
Create a completely new action composition by editing the supplied illustration, keeping the same Beppe: same recognizable face, long thick beard, hair bun, black shirt and tobacco work overalls. In the same dive bar, Beppe delivers a violent straight punch to an anonymous shadowy opponent, with one small realistically proportioned 13 mm combination spanner clenched tightly in his punching fist. Show the punch, fist, impact and wrench clearly: a single coherent short metal spanner with one open end and one ring end, naturally gripped, no doubled or fused parts. The opponent reacts to the blow, with no visible wound or blood. Believable adult proportions and coherent anatomy, with no extra limbs or tools in pockets. Preserve the hand-inked European comic style, warm restrained palette, texture and square framing. No text, border or transparency. Return one opaque square illustration.
~~~

#### Prompt preventivo — Preparare il Lavoro, versione 6

~~~text
Edit only the supplied illustration. Preserve the existing scene and composition: Beppe's one hand continues holding the opponent still by the head. Completely remove the ruler and its spirit level. Beppe touches and strokes his own beard thoughtfully with his now-free other hand, looking pensive as he considers the opponent. Make both hands natural, distinct and connected to their respective arms, without extra limbs. Preserve both figures, faces, clothing, bar, warm restrained lighting, hand-inked comic texture and square framing as closely as possible. No measuring tool, tools in Beppe's pockets, blood, text, border or transparency. Return one opaque square illustration.
~~~

#### Risultati del giro

Prompt preventivi nel commit `7612c6d`. Una richiesta per carta, nessun rifiuto o rilancio; originali copiati byte per byte, versioni precedenti conservate. Modello e prompt riscritto non esposti.

##### Chiave da Tredici — versione 6

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ChiaveDaTredici` |
| promptSha256 | `eeeefee375b104c93589f97d5937cbe67547ac6153dfa6da13f06fc877ca8b12` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ChiaveDaTredici-5.png`, SHA-256 `f3f190fea5825ee447eb43140904bb1109078fab26891d0a7086ac09b3b0e488` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ChiaveDaTredici-6.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-49692825-1ffd-4041-ab37-411e2a57714a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2859363 / `d32df4e39ebfe6a8314210ebcc4aecf87040051d3a7b91e97f5d400323248151` |
| Anteprima | [WebP](anteprime/base.gigi.ChiaveDaTredici-6.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Pugno e impatto leggibili; chiave e dita minute, tasche non verificabili. |
| Anomalie visive | Chiave con due estremità sporgenti dal pugno; volto dell’avventore visibile e parzialmente tagliato dal bordo. |
| Giudizio del proprietario | In attesa. |

##### Preparare il Lavoro — versione 6

| Campo | Valore |
|---|---|
| bindingName | `base.gigi.ColpoDiChiaveInglese` |
| promptSha256 | `e60220b3d8b27a0a196457637de82fac96028534a685813e027e4e46beb5730d` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-26 |
| Allegato unico | `originali/base.gigi.ColpoDiChiaveInglese-5.png`, SHA-256 `c8a2cc7f81479ef6fff38afe25daf6f593a9d64e2117c34f264ebac0e7178776` |
| Prompt riscritto | non esposto |
| source | `originali/base.gigi.ColpoDiChiaveInglese-6.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a2190c-8df2-7400-b71c-b829418a881e/exec-055fa9e0-a4aa-4e21-8dec-4f5ea7a31b4e.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2473859 / `eab44835cc1a4236f550626fbe8866e943094ce54b8b6105b85711c8a0ae64dd` |
| Anteprima | [WebP](anteprime/base.gigi.ColpoDiChiaveInglese-6.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt preventivo |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Beppe tocca la barba e tiene la testa dell’avventore; dita minute, arti distinguibili, tasche non verificabili. |
| Anomalie visive | Riga e livella assenti; una mano sulla barba e una sulla testa dell’avventore. |
| Giudizio del proprietario | In attesa. |

## Chiusura del lotto 5

26 novembre 2026. Il proprietario approva Chiave da Tredici 6 e Preparare il Lavoro 6: «Approvo, chiudi». Con le approvazioni dei giri precedenti, tutte le dieci carte di Beppe sono approvate ([D218](../../../set-base-decisioni.md#decisioni-del-proprietario)). Versioni scelte:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| Questo Torna Utile | `base.gigi.QuestoTornaUtile` | 1 | [WebP](anteprime/base.gigi.QuestoTornaUtile.webp) |
| Cuffie e Testa Bassa | `base.gigi.bound.UnaStrettaEPassa` | 6 | [WebP](anteprime/base.gigi.bound.UnaStrettaEPassa-6.webp) |
| Colpo col Cacciavite | `base.gigi.bound.ColpoDiCacciavite` | 2 | [WebP](anteprime/base.gigi.bound.ColpoDiCacciavite-2.webp) |
| Affilare gli Utensili | `base.gigi.bound.Lima` | 2 | [WebP](anteprime/base.gigi.bound.Lima-2.webp) |
| Disassemblare | `bruiser.BreakYourToy` | 1 | [WebP](anteprime/bruiser.BreakYourToy.webp) |
| Chiave da Tredici | `base.gigi.ChiaveDaTredici` | 6 | [WebP](anteprime/base.gigi.ChiaveDaTredici-6.webp) |
| Preparare il Lavoro | `base.gigi.ColpoDiChiaveInglese` | 6 | [WebP](anteprime/base.gigi.ColpoDiChiaveInglese-6.webp) |
| Secondo Bagagliaio | `base.gigi.SottoIlCofano` | 1 | [WebP](anteprime/base.gigi.SottoIlCofano.webp) |
| Lavoro Fatto Bene | `base.gigi.LavoroFattoBene` | 1 | [WebP](anteprime/base.gigi.LavoroFattoBene.webp) |
| Metodo Empirico | `base.gigi.UnaStrettaDiProva` | 1 | [WebP](anteprime/base.gigi.UnaStrettaDiProva.webp) |

Originali scelti verificati presenti in `originali/`, fuori da git; anteprime 512×512 WebP qualità 80. `python scripts/check-rules.py`, sospeso nei giri durante SB-34, è verde alla chiusura. Eccezioni accettate in D218 (3): volto visibile dell’avventore in Chiave da Tredici 6 e Preparare il Lavoro 6. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.

## Lotto 6 — Sergio e Duccio

[Prompt letterali](lotto-06-sergio-duccio.md), commit `6d0bdae`, verificati invariati. Ventidue generazioni in ordine, una per prompt, con i due allegati indicati e impronte verificate; nessun rifiuto, rilancio o tentativo scartato. Modello e riscrittura non esposti. Prompt senza delimitatori né ritorno finale, SHA-256 su UTF-8 con ritorni LF. Originali copiati byte per byte fuori da git; anteprime WebP 512 × 512, qualità 80. [Pagina di giudizio](giudizio-lotto-06.html). Sandbox non inizializzabile: letture, copie e verifiche tramite escalation.


### Messo in Conto

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.LoMettoInConto` |
| promptSha256 | `1a74ae1bca88837ae95a6e21da13cf8d76489356559a885102b32e5984d6a000` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.LoMettoInConto.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-723d8aaa-ec58-4ede-bea0-ed6aae118fe9.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2852862 / `e0875da8c17cd789e14067c3c9e52b2d5f369e7c185585b02a4c0f50d9264aad` |
| Anteprima | [WebP](anteprime/base.cesira.LoMettoInConto.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 1, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sergio e bottiglia visibili; mani e presa minute, barista sullo sfondo. |
| Anomalie visive | Abito blu petrolio; sigaretta presente nonostante il soggetto non la richieda. Due mani visibili; bottiglietta riconoscibile. |
| Giudizio del proprietario | messo in conto: togliere la mano che regge la sigaretta e fare molto meglio le altre mani. il braccio destro è attaccato male e quello sinistro non si capisce dove finisce |


### Discutiamone in Privato

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.bound.NeRiparliamoFuori` |
| promptSha256 | `0d1efea786286ea3279c07f0a018e2a668e9940635eb0644e141e1555673a69c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.bound.NeRiparliamoFuori.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-db6a99e0-db93-4337-9d82-da84ce35bb6b.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2818659 / `0ace4bb5c59c5c24d887b056634538373d318a4bfd22b469083638988367c08f` |
| Anteprima | [WebP](anteprime/base.cesira.bound.NeRiparliamoFuori.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 2, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e gesto leggibili; mani minute, una figura parzialmente fuori campo. |
| Anomalie visive | Abito blu petrolio; sigaretta visibile. Due mani di Sergio; avversario parzialmente tagliato. |
| Giudizio del proprietario | in orivato: non va bene, l'avventore è strano e anche la mano di sergio: facciamo sergio che prende per un braccio l'avventore e lo porta fuori |


### Tecnica Manipolatoria

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.bound.Battutina` |
| promptSha256 | `255f20f188b1c0050d2d8b8ae97f0eb307df99d533057a5efbee706b4232a4a5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.bound.Battutina.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-e1fe3683-e32a-428c-9eec-757567fd59cd.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2991540 / `7fc1d86ea6a9a2c1c92ce46c9361d94f79a7b90e6ce789f6b5dfe39979d0f0b7` |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 3, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure vicine e bicchiere distinguibili; mani e dita minute. |
| Anomalie visive | Abito blu petrolio; sigaretta e bicchiere visibili. Due mani di Sergio, una sulla spalla; dita sovrapposte al bicchiere. |
| Giudizio del proprietario | tecnica manipolatoria: va quasi bene, ma l'avventore è fatto strano |


### Fare il Vago

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.bound.FareIlVago` |
| promptSha256 | `33ffffe990b30efcca939c5efb02018181bd27ac9a47057c9102cc2dcfdee818` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.bound.FareIlVago.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-a70ddc90-156b-4c79-873e-ae19cd5fb04d.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2656228 / `8e66ef0876bdbd1e2fe1d166f45b0848de3da193335dba78fc882f343af96a1e` |
| Anteprima | [WebP](anteprime/base.cesira.bound.FareIlVago.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 4, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sergio e sedie distinguibili; mano in tasca, dita e dettagli minuti. |
| Anomalie visive | Abito blu petrolio; sigaretta visibile. Sedie intere in aria; una mano in tasca. |
| Giudizio del proprietario | fare il vago: le sedie che volano e sergio lì nel mezzo non hanno senso, mettiamolo a sedere da una parte indifferente alle botte che si danno gli altri avventori |


### Opportuna Distrazione

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.OhGuardaLa` |
| promptSha256 | `f65096deaad55f684a4fbecdfed4cfd1512dd1ef86b5192db53b91c09ce267e4` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.OhGuardaLa.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-baead1f9-0e21-48ad-b0c8-06ac87d54747.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2781724 / `c76be3d087577eb3bb3b1a25944eef096202de01b45a7862fd392c2d5deab91b` |
| Anteprima | [WebP](anteprime/base.cesira.OhGuardaLa.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 5, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e gesto leggibili; dita e sigaretta minute. |
| Anomalie visive | Abito blu petrolio; sigaretta sospesa vicino al dito. Due braccia visibili; una mano sulla schiena. |
| Giudizio del proprietario | distrazione: la sigaretta vola e il pugno è dato strano |


### Buon Vecchio Ricatto

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.Ricatto` |
| promptSha256 | `bed4534647856cf4ce80dad7781fc0e1e01e6eac7b68e46a4e597f03f198eb4c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.Ricatto.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-24e35f09-4cb9-4356-8c3e-e3f17c06c532.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2900926 / `bd04cc727ad795b0242abdbd612c6f065c29340633c04f318f58ee37aa6610a3` |
| Anteprima | [WebP](anteprime/base.cesira.Ricatto.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 6, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Telefono e due figure distinguibili; schermo e dita minuti. |
| Anomalie visive | Abito blu petrolio; sigaretta e telefono visibili, schermo sfocato senza testo leggibile. Due mani visibili. |
| Giudizio del proprietario | le altre ok |


### Copione Già Visto

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.LoSapevo` |
| promptSha256 | `f8d77262fd71dfbf4ed926aeec8cfd73d7ceaf045806a63e821244685d516eda` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.LoSapevo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-527fb155-d734-4a74-a540-807c804bced1.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2624459 / `a031213dc9c6d611ff08e26941dc1c299e0403f4cab86367ae9214e9cf75412f` |
| Anteprima | [WebP](anteprime/base.cesira.LoSapevo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 7, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e gesto leggibili; dita minute e arti avversari parzialmente coperti. |
| Anomalie visive | Abito blu petrolio; sigaretta visibile. Mano aperta sulla testa; due mani avversarie parziali. |
| Giudizio del proprietario | copione già visto: la mano di sergio che spinge l'avventore è al contrario, e l'avventore è fatto strano |


### Conto Salato

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.ContoSalato` |
| promptSha256 | `38296d420f203d82dc4d5586d7f16800aa11bb889d51ae8aafedd320157f0ecd` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.ContoSalato.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-961cad59-3122-4e8d-90a6-9fdc66bbd8cb.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2990446 / `282213d8d791bb8bcc4df37a044f337760cbc1d99037a62c92aed44aa4e14926` |
| Anteprima | [WebP](anteprime/base.cesira.ContoSalato.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 8, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e carta visibili; mani e segni sulla carta minuti. |
| Anomalie visive | Abito blu petrolio; sigaretta visibile. Carta avvolta sul volto con segni simili a scrittura; mani visibili. |
| Giudizio del proprietario | conto salato: la mano di sergio che mette il conto in faccia è strana, e l'avventore ha tre braccia |


### Segreto di Pulcinella

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.LoSannoTutti` |
| promptSha256 | `c703977a44c2480cf8f69f6e64a0ad3f19597863726faf7d4927499fc76dc02d` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.LoSannoTutti.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-72c8479e-2e99-4ad7-a4ff-afbf28f54598.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2815070 / `b0c38c8e5ea70d5cf8e9687432261a27054b11d7cadde0ad6f7824c96cdf1aa0` |
| Anteprima | [WebP](anteprime/base.cesira.LoSannoTutti.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 9, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure in primo piano leggibili; bicchiere e mani minuti. |
| Anomalie visive | Abito blu petrolio; sigaretta visibile. Bicchiere rovesciato; tre avventori sullo sfondo. |
| Giudizio del proprietario | segreto di pulcinella: sergio ha due braccia destre e nessun braccio sinistro |


### Scherzo Oltre il Limite

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.Malelingue` |
| promptSha256 | `e341f59e0a9756a6de1146aba42df38c8cf463a741512dd943bbbad890348c3a` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.Malelingue.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-98093c98-9286-415a-98ce-dc6d84ec1078.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2740957 / `bc6e9bd87d65b1c75ac44c34f00152ee56a3c2e0810104ce9afec86f81868b48` |
| Anteprima | [WebP](anteprime/base.cesira.Malelingue.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 10, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e segno di impatto leggibili; mani e dita minute. |
| Anomalie visive | Abito blu petrolio; sigaretta visibile. Segno grafico di impatto; una mano in tasca. |
| Giudizio del proprietario | scherzo oltre il limite: sergio ha il collo troppo lungo e l'avventore deve sembrare affranto, non colpito da una bota invisibile |


### Fiuto per gli Affari

| Campo | Valore |
|---|---|
| bindingName | `base.cesira.LoRivendo` |
| promptSha256 | `0a5d66099f2a48cab7484e2e15f438584316dabcb19981c2a076c63fe49a25b7` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.cesira.LoRivendo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-ea3aaf3e-e8f7-4d1e-ba02-2eab79237dbe.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2735223 / `a9a439cd1ec81f4424fdb269653c457b3a2263bce8e48ddd28995f4f0310400f` |
| Anteprima | [WebP](anteprime/base.cesira.LoRivendo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 11, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bottiglietta e figure distinguibili; banconote e dita minute. |
| Anomalie visive | Abito blu petrolio; bottiglietta e banconote visibili, con piccoli segni sulla bottiglia. Mani visibili. |
| Giudizio del proprietario | le altre ok |


### Prima gli Italiani

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.PrimaIo` |
| promptSha256 | `2e92b2bb32e3c208f0a1a7bf9971e8b829b3af370e7a538052e708c3248e2d41` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.PrimaIo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-ffc35723-5abc-46f8-9d28-3afee5aa2d46.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2890080 / `28225c15fa2f2143384f55b7fd24324d8c1a0cce63b309a7fe90dea8bda65ac4` |
| Anteprima | [WebP](anteprime/base.rocco.PrimaIo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 12, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio e due avventori distinguibili; cocktail e mani minuti. |
| Anomalie visive | Aquila sulla maglia e un tatuaggio sul collo a punto interrogativo barrato; cocktail rosa. Braccia e mani visibili. |
| Giudizio del proprietario | prima gli italiani: l'avventore spinto via è strano |


### Rinfrescata Arrogante

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.bound.Colpetto` |
| promptSha256 | `18258758f34181b9f00b9798d04a4c0b381444be8d286c90c079900626722f8e` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s1-esterno.webp`: `19f020fe6689b2de7261dfe7c1bcff9608a6509539c7fb5ab18363a85687a1d6` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.bound.Colpetto.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-987e277a-3206-47d2-b95f-72793fd5a262.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2850250 / `02b3dd2262649217a511668b89fb3404dcc3866684094069030fcff9fb8eed99` |
| Anteprima | [WebP](anteprime/base.rocco.bound.Colpetto.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 13, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio, fontanella e avversario leggibili; dita e getto minuti. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; fontanella riconoscibile. Due braccia di Duccio visibili. |
| Giudizio del proprietario | rinfrescata arrogante: l'avventore è strano, e anche il pugno che duccio gli da. facciamoglielo spingere via |


### Rialziamoci e Partite!

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.bound.MiRialzo` |
| promptSha256 | `92fcace3b0f56ff67dcee3c66639a6a0e27280f54b29b3dda2f7d5f037e98a8a` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s1-esterno.webp`: `19f020fe6689b2de7261dfe7c1bcff9608a6509539c7fb5ab18363a85687a1d6` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.bound.MiRialzo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-fc78961d-c0db-4f45-be97-e9577971fd32.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2954660 / `b728b8387abe1bfbb9ace8e858fd6cdd716057f8348645604984617e56820cdf` |
| Anteprima | [WebP](anteprime/base.rocco.bound.MiRialzo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 14, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio in ginocchio distinguibile; cocktail e figure lontane minuti. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; cocktail rosa. Mani e arti distinguibili. |
| Giudizio del proprietario | rialziamoci e partite: doccio dovrebbe essere un po' malmesso da delle botte che ha preso e dovrebbe essere più chiaro che si sta rialzando |


### (Dis)onore alla Bandiera

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.bound.AlzoLaVoce` |
| promptSha256 | `23086084353dee9e1d9474c8252716d5f795e525d4ea8f96a7f5b1355220236f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.bound.AlzoLaVoce.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-1a0f9f39-521a-4952-843a-85f9134e77c3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2804675 / `c913915ed974da3cb5f1c55ff2adb6711fd4671cdd6df0d9fd2aad8262406321` |
| Anteprima | [WebP](anteprime/base.rocco.bound.AlzoLaVoce.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 15, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio, bandiera e braccio avversario leggibili; mani minute. |
| Anomalie visive | Bandiera verde, bianca e rossa senza stemma visibile; aquila parzialmente coperta, tatuaggio non visibile. Due mani sulla stoffa. |
| Giudizio del proprietario | le altre ok |


### Non Mi Hai Fatto Niente

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.NeHoPreseDiPeggio` |
| promptSha256 | `515d39bb2697c2051c8a644306bbcf1bd01259b031df7a4c7610099a6a2c877b` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.NeHoPreseDiPeggio.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-e74f4924-ca07-4690-99dd-fed1375e3ffd.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2772993 / `d533555284d1dea0057a83fae4389c01c41b051ef25debdf14025891f756459e` |
| Anteprima | [WebP](anteprime/base.rocco.NeHoPreseDiPeggio.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 16, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio e sagoma avversaria leggibili; pugni minuti. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; due pugni visibili, volto e braccia con lividi. |
| Giudizio del proprietario | non mi hai fatto niente: la sedia dietro duccio va tolta, l'avventore ha troppe mani |


### Nocche Sbucciate

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.NoccheSbucciate` |
| promptSha256 | `67228f876a86562a754b6f1a100a7cbc848897e43888f1aa1938e09c28123f94` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.NoccheSbucciate.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-fb8d6b90-3feb-45c2-8fbd-3b96e48fc2df.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2651971 / `33fa586968d999fc9206cb7dc8c39dd9852e3f955194143e999cbc07607294d0` |
| Anteprima | [WebP](anteprime/base.rocco.NoccheSbucciate.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 17, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio e avversario leggibili; nocche e mani minute. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; due pugni visibili, nocche arrossate. |
| Giudizio del proprietario | nocche sbucciate: l'avventore che cade non si capisce che è stato colpito da duccio, è troppo lontano da lui |


### Stoico come un Busto di Bronzo

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.Incassare` |
| promptSha256 | `62fba0469a44ee8a39c06a2707bf14d58a7d8bfa059b8b54e4e9697373d2d41f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.Incassare.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-afafae8d-d017-4946-8a18-ff5a474cd815.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2773896 / `fe54869a54d7eb764a1e802f8428f1c162eb9387178c686c6df7f934d412d120` |
| Anteprima | [WebP](anteprime/base.rocco.Incassare.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 18, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio, avversario e busto distinguibili; cocktail e mani minuti. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; busto su base senza iscrizioni, cocktail rosa. Pugno avversario sulla maglia. |
| Giudizio del proprietario | le altre ok |


### E Allora...?

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.EAllora` |
| promptSha256 | `14914f094799345118ca3d9926f13d0bd5366b28a3143f8e7497a9d2dfc60531` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.EAllora.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-b01f6371-78f7-49c2-8121-d32fef91e091.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2696933 / `d2c4aa33f27264df3f41ce24f4194b9f312037df160d5db7d52dd427c72cb38f` |
| Anteprima | [WebP](anteprime/base.rocco.EAllora.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 19, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio e avversario leggibili; pugno e mani minute. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; due mani visibili, naso arrossato. |
| Giudizio del proprietario | e allora: il braccio di duccio che da il pugno è angolato strano |


### Craniata Patriottica

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.Capocciata` |
| promptSha256 | `1e5ef536fe2b71bb85cf22f2127e774cfe1ec72436324454fed8fc32225e779b` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.Capocciata.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-e195ba83-837e-42df-b0a4-91628c9acbf7.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3070432 / `a135f2a26e9fed5164a2a68a05f5490848d5c775dbfb07f42cd6b650ed128d31` |
| Anteprima | [WebP](anteprime/base.rocco.Capocciata.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 20, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e testata leggibili; stelle e dita minute. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; stelle e spirali grafiche sopra le teste, mani visibili. |
| Giudizio del proprietario | craniata: fare meglio la faccia di dubbio, rendere l'azione più violenta e senza le stelline di storidimento |


### La Storia la Scrivono i Vincitori

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.TeLoSpiegoIo` |
| promptSha256 | `1005588a503917390d79706c94e797b2027b720fb2b0e1cd049b9d9b09dd238c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.TeLoSpiegoIo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-114ceb3d-e74c-46cc-8da9-2c109f2297e4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2935226 / `23df468eb0aa2879d6800e62503bd9d8a9ae868e786a7ca36069ed34d5cffb57` |
| Anteprima | [WebP](anteprime/base.rocco.TeLoSpiegoIo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 21, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e gesto leggibili; cocktail e dita minuti. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; cocktail rosa, mani visibili. |
| Giudizio del proprietario | la storia: la mano che punta il dito è al contrario |


### Testa Dura

| Campo | Valore |
|---|---|
| bindingName | `base.rocco.TestaDura` |
| promptSha256 | `cee127929797f9beca4c50de2eeb0769f99759655a18b5b979b161babba67030` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-27 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.rocco.TestaDura.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-a021fdf6-5d30-40b1-b6e6-eb49b08e3403.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2897896 / `2e681022d5f647f9018f7af6ab66416df0dd5508f8b4c431b9a2c6741b8c17bc` |
| Anteprima | [WebP](anteprime/base.rocco.TestaDura.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 22, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio e tavolo spezzato distinguibili; cocktail e schegge minute. |
| Anomalie visive | Aquila e un tatuaggio sul collo a punto interrogativo barrato; cocktail rosa, stelle e spirali, tavolo spezzato. |
| Giudizio del proprietario | testa dura: gli occhi di duccio sono strabici e il tacolo rotto dietro è già stato rotto, le schegge non devono volare |


### Giro di correzione 1 — 27 novembre 2026

Cinque giudizi favorevoli e diciassette correzioni. Giudizi riportati nelle schede con le parole del proprietario. Una richiesta per carta, suffisso -2; unico allegato: originale della carta da correggere. Prompt registrati e committati prima delle generazioni.

#### Messo in Conto — versione 2

Allegato unico: `originali/base.cesira.LoMettoInConto.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Remove the raised cigarette-holding hand, its arm and the cigarette. Reconstruct Sergio with exactly two anatomically connected arms: one hand naturally gripping the small bottle and slipping it into his jacket pocket; the other resting naturally on the counter. Make both shoulder, elbow, wrist and hand connections clearly traceable. Keep the bottle and barman. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Discutiamone in Privato — versione 2

Allegato unico: `originali/base.cesira.bound.NeRiparliamoFuori.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Recompose the action: Sergio naturally grasps the patron's upper arm with one hand and firmly leads him toward the bar exit. Draw a believable adult patron in three-quarter rear view, face anonymous in shadow, exactly two arms and two hands. Sergio also has exactly two coherent arms and hands; remove the cigarette. Make the grip and direction toward the exit clear. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Tecnica Manipolatoria — versione 2

Allegato unico: `originali/base.cesira.bound.Battutina.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Keep Sergio, his pose and the glass. Redraw only the patron as a believable adult man leaning toward Sergio, in rear three-quarter view, face anonymous in shadow, coherent torso, shoulders and exactly two arms and two hands. Avoid twisted or fused anatomy. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Fare il Vago — versione 2

Allegato unico: `originali/base.cesira.bound.FareIlVago.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Recompose the scene: Sergio sits off to one side, relaxed and indifferent, watching away from a scuffle between two anonymous adult patrons farther behind him. The two patrons exchange physically plausible blows, with clear limb ownership. All chairs remain on the floor; no flying furniture. Give Sergio exactly two coherent arms and hands. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Opportuna Distrazione — versione 2

Allegato unico: `originali/base.cesira.OhGuardaLa.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Remove the floating cigarette. Redraw Sergio's punching arm with a natural shoulder-elbow-wrist alignment and a closed fist contacting the patron's flank. Keep the distracting pointing gesture with his other arm. Exactly two arms and hands for each person, natural contact and recoil. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Copione Già Visto — versione 2

Allegato unico: `originali/base.cesira.LoSapevo.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Redraw Sergio's pushing hand with correct palm and thumb orientation, wrist naturally connected to the forearm and palm contacting the patron. Redraw the patron with believable shoulders, torso and exactly two arms and hands, face anonymous in shadow. Keep the dodge and push action. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Conto Salato — versione 2

Allegato unico: `originali/base.cesira.ContoSalato.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Redraw Sergio's bill-pressing hand with correct finger, thumb and wrist orientation and natural palm contact against the paper. Redraw the patron with exactly two arms and two hands, removing the extra arm completely. Keep the bill as one coherent strip, without text or pseudo-writing. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Segreto di Pulcinella — versione 2

Allegato unico: `originali/base.cesira.LoSannoTutti.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Reconstruct Sergio's arms: exactly one right arm and one left arm, each attached to its own shoulder. One hand cups beside his mouth to whisper; the other rests naturally beside his body. Remove the cigarette. Keep the listener and the three background patrons. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Scherzo Oltre il Limite — versione 2

Allegato unico: `originali/base.cesira.Malelingue.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Shorten Sergio's neck to a believable proportion while preserving his angular face. Make the patron visibly crestfallen: shoulders slumped, head lowered, subdued defeated posture. Remove impact bursts and any suggestion of an invisible physical blow. Keep Sergio's mocking expression. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Sergio's suit clearly petrol blue, not grey. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Prima gli Italiani — versione 2

Allegato unico: `originali/base.rocco.PrimaIo.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Redraw the pushed-away patron as a believable adult man with coherent shoulders, torso, hips and exactly two arms and hands. Show a natural backward step and recoil from Duccio's hand. Keep the patron anonymous through rear view and shadow; preserve Duccio and the other patron. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Rinfrescata Arrogante — versione 2

Allegato unico: `originali/base.rocco.bound.Colpetto.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Replace Duccio's punch with a clear open-palm push against the patron's shoulder or upper back. Redraw the patron with believable adult anatomy and exactly two arms and hands, stepping away naturally. Keep Duccio at the outdoor fountain and preserve the water action. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Rialziamoci e Partite! — versione 2

Allegato unico: `originali/base.rocco.bound.MiRialzo.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Make Duccio visibly battered, with bruises, scuffs, rumpled clothes and mild swelling, without blood. Make the rising action unmistakable: one knee still on the ground, the opposite foot planted firmly, torso leaning forward and body actively pushing up. Keep exactly two coherent arms and hands and preserve the cocktail. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Non Mi Hai Fatto Niente — versione 2

Allegato unico: `originali/base.rocco.NeHoPreseDiPeggio.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Remove the chair behind Duccio completely. Redraw the foreground patron with exactly two arms and two hands, each clearly connected to its own shoulder, no extra or detached hands. Preserve Duccio's threatening advance and bruises. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Nocche Sbucciate — versione 2

Allegato unico: `originali/base.rocco.NoccheSbucciate.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Bring the recoiling patron close to Duccio, immediately beside his striking fist, so the punch and its consequence read as one action. Show Duccio's fist just past the point of contact and the patron recoiling from that contact, with natural anatomy. Exactly two arms and hands per person; no blood. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### E Allora...? — versione 2

Allegato unico: `originali/base.rocco.EAllora.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Redraw only Duccio's punching arm and fist with a natural shoulder-elbow-wrist alignment, a coherent upper arm and forearm and correct knuckle orientation at contact with the patron. Preserve his other open hand, expression and the scene. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### La Storia la Scrivono i Vincitori — versione 2

Allegato unico: `originali/base.rocco.TeLoSpiegoIo.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Correct Duccio's pointing hand: natural wrist connection, correct palm and thumb orientation, one extended index finger contacting the patron's chest and the remaining fingers curled naturally. Preserve the arm's action and all other scene elements. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~

#### Testa Dura — versione 2

Allegato unico: `originali/base.rocco.TestaDura.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Correct Duccio's eyes so both pupils align naturally in one coherent gaze, without strabismus. Show the table as already broken and settled on the ground: remove all airborne splinters, motion streaks and fresh explosion effects around the broken furniture. Preserve Duccio, the cocktail and the static broken pieces. Preserve the established hand-inked European comic style, square opaque composition, bar setting, lighting and character identity. Keep Duccio's single stylized question-mark neck tattoo and the eagle on his shirt; add no other symbols. Do not add text, lettering, labels, logos, flags or extra limbs. Change only what is required by the correction.
~~~


#### Esito — Messo in Conto — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.LoMettoInConto |
| promptSha256 | cb5c2ee46015ca4d4cd2fd8bfbcc2a6c620cc16da3a6d502cdd7db44f3add824 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.LoMettoInConto.png; SHA-256 e0875da8c17cd789e14067c3c9e52b2d5f369e7c185585b02a4c0f50d9264aad |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.LoMettoInConto-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-bb1c8213-9672-41f5-8d64-2f5508639217.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2593819 / 83d184f255295756a25c28e9947ef00d5ca0c96e6e48b1e6d209efd4b0b7784d |
| Anteprima | [WebP](anteprime/base.cesira.LoMettoInConto-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Bottiglia e mani visibili; raccordo del braccio sulla bottiglia ancora poco chiaro. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Bottiglia e mani visibili; raccordo del braccio sulla bottiglia ancora poco chiaro. |
| Giudizio del proprietario | messo in conto: ancora non va bene, cambiamo in sergio appoggiato al bancone come ora che afferra un cocktail on the rocks con la mano che ora manca, e togliamo quella in più che gli esce dalla giacca e che tocca una bottiglia |


#### Esito — Discutiamone in Privato — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.NeRiparliamoFuori |
| promptSha256 | 1958536e8477701b05e386ba322eb02e462371ba5977438b289b3c432a736de2 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.NeRiparliamoFuori.png; SHA-256 0ace4bb5c59c5c24d887b056634538373d318a4bfd22b469083638988367c08f |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.NeRiparliamoFuori-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-7b8353d2-cb53-42e5-89f3-17dcaa400f43.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2784733 / 62b5dc3e8131643c5f32ed2c781b3e50fa7c0a11c1335954b0d6251bcb30b559 |
| Anteprima | [WebP](anteprime/base.cesira.bound.NeRiparliamoFuori-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Presa sul braccio e passo verso la porta leggibili; dita minute. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Presa sul braccio e passo verso la porta leggibili; dita minute. |
| Giudizio del proprietario | dkiscutiamone in privato: sergio è girato strano, deve andare nella stessa direzione in cui sta conducendo l'avventore. se rimane di spalle va bene, basta che si veda il volto girato verso l'avventore |


#### Esito — Tecnica Manipolatoria — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.Battutina |
| promptSha256 | 947bb9e4ad8a4da52da2bf582defd16435c60a8c872cff89216072af9c0c2048 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.Battutina.png; SHA-256 7fc1d86ea6a9a2c1c92ce46c9361d94f79a7b90e6ce789f6b5dfe39979d0f0b7 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.Battutina-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-11254259-d2d8-4b8a-ac2f-75e8d5aa871a.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2897409 / b0cebd44333fc2424a4f425ffce38daf1f684a2b379a86bf452df38322b7e1d4 |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Figure vicine e bicchiere leggibili; mano sollevata centrale visibile. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Figure vicine e bicchiere leggibili; mano sollevata centrale visibile. |
| Giudizio del proprietario | In attesa. |


#### Esito — Fare il Vago — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.FareIlVago |
| promptSha256 | a381d62a0670de53a42244d18a70995165217ee61881f2f5389db186beab4828 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.FareIlVago.png; SHA-256 8e66ef0876bdbd1e2fe1d166f45b0848de3da193335dba78fc882f343af96a1e |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.FareIlVago-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-5546a161-8245-4564-971e-08e60a6db3e6.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2845693 / 9b415ca8cd475438180ad82dc14d49b25e874a1172e3fcb76e639a8c2c2dd3da |
| Anteprima | [WebP](anteprime/base.cesira.bound.FareIlVago-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Sergio seduto e rissa sullo sfondo distinguibili; sigaretta visibile. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Sergio seduto e rissa sullo sfondo distinguibili; sigaretta visibile. |
| Giudizio del proprietario | le altre ok |


#### Esito — Opportuna Distrazione — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.OhGuardaLa |
| promptSha256 | 601d71c5a7c20ef80a33286adc6cd9a5bdeb8d4d667bdcbbf95ed23e2d14ea34 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.OhGuardaLa.png; SHA-256 c76be3d087577eb3bb3b1a25944eef096202de01b45a7862fd392c2d5deab91b |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.OhGuardaLa-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-cd24aee4-9532-408f-8051-b648ba535c35.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2604873 / 6f52e010dc01ca3f690fb66bd5b2ea42652f75021961b7f9e764926eaf4a4692 |
| Anteprima | [WebP](anteprime/base.cesira.OhGuardaLa-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Gesto e pugno distinguibili; sigaretta assente. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Gesto e pugno distinguibili; sigaretta assente. |
| Giudizio del proprietario | opportuna distrazione: invece che tirare un pugno, facciamogli afferrare la maglia dell'avventore. rendiamo più naturale la spalla della mano con cui indica. facciamo guardare l'avventroe nella direzione in cui sta indicando |


#### Esito — Copione Già Visto — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.LoSapevo |
| promptSha256 | 488da5ea96baaf5d687e8b060e013391f42c9b204f42670977c8cb3fdf2181a9 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.LoSapevo.png; SHA-256 a031213dc9c6d611ff08e26941dc1c299e0403f4cab86367ae9214e9cf75412f |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.LoSapevo-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-09f9f426-07ee-4bba-9828-b80dc44977da.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2540145 / de5b57372f793c294b7d8e6c42e832e1f311acac70e82bba28be34ed83da5512 |
| Anteprima | [WebP](anteprime/base.cesira.LoSapevo-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Spinta sulla schiena leggibile; mani minute. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Spinta sulla schiena leggibile; mani minute. |
| Giudizio del proprietario | le altre ok |


#### Esito — Conto Salato — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.ContoSalato |
| promptSha256 | ab903f71f5f965309f91afe6d773fd7f5b59c40b1ce45cefe8e4295f587d4969 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.ContoSalato.png; SHA-256 282213d8d791bb8bcc4df37a044f337760cbc1d99037a62c92aed44aa4e14926 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.ContoSalato-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-082a520f-6eff-4a4b-865a-5d00c8a436c5.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2841237 / 2a8a2635b1e4423e3593549ce3a6f2fa906172b72c812657b4f655f0e11f9f92 |
| Anteprima | [WebP](anteprime/base.cesira.ContoSalato-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Carta e contatto leggibili; mani minute. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Carta e contatto leggibili; mani minute. |
| Giudizio del proprietario | conto salato: il braccio che spinge il conto in faccia all'avventore è il braccio destro, ma sergio lo sta facendo col sinistro. anche la spalla è strana |


#### Esito — Segreto di Pulcinella — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.LoSannoTutti |
| promptSha256 | 200981217f52b1049462c596c613e81950a350e75b9414a3f3dec80da8a857ca |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.LoSannoTutti.png; SHA-256 b0c38c8e5ea70d5cf8e9687432261a27054b11d7cadde0ad6f7824c96cdf1aa0 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.LoSannoTutti-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-3da7c70d-da69-4b30-ab69-1fc76784b9ff.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2662539 / 134602e09e8ca5166a7dd2da608dadeb42d75aaa226b5b517dc9eaf99ca960f3 |
| Anteprima | [WebP](anteprime/base.cesira.LoSannoTutti-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Sussurro e due braccia distinguibili; sigaretta assente. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Sussurro e due braccia distinguibili; sigaretta assente. |
| Giudizio del proprietario | segreto di pulcinella: quasi ok, la mano che sergio si porta alla bocca ha le nocche all'interno del palmo, e la bocca di sergio dovrebbe essere aperta perché sta parlando. anche la sua faccia deve essere malevola |


#### Esito — Scherzo Oltre il Limite — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.cesira.Malelingue |
| promptSha256 | c62ae8c86972a11e3f79cee0e50c825496486622fd2302d6a952b2cda17741ba |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.Malelingue.png; SHA-256 bc6e9bd87d65b1c75ac44c34f00152ee56a3c2e0810104ce9afec86f81868b48 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.Malelingue-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-e9b8966d-46bb-4c3f-81e7-cb87036377e3.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2664921 / 248361cc33d2c73618a90d0a07c05b916986ad9103b9d0e24b0fccfbceadb77b |
| Anteprima | [WebP](anteprime/base.cesira.Malelingue-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Avventore chino e Sergio leggibili; nessun segno di impatto. |
| Anomalie visive | Abito blu petrolio; nessuna bandiera o scritta evidente. Avventore chino e Sergio leggibili; nessun segno di impatto. |
| Giudizio del proprietario | le altre ok |


#### Esito — Prima gli Italiani — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.PrimaIo |
| promptSha256 | 9253f507b1ef39ab5360af0e7fe348272942d59c67b84febaf39b263cae86e43 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.PrimaIo.png; SHA-256 28225c15fa2f2143384f55b7fd24324d8c1a0cce63b309a7fe90dea8bda65ac4 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.PrimaIo-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-9e8f2700-e4bc-4224-a803-b9ce48e5a79a.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2810304 / e3caf01f64bd6716b0550d7282cf4bde4c8a3ab81ad7527999a614276b393828 |
| Anteprima | [WebP](anteprime/base.rocco.PrimaIo-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Duccio e avventori distinguibili; mani minute. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Duccio e avventori distinguibili; mani minute. |
| Giudizio del proprietario | prima gli italiani: l'avventore spunto via è sempre fatto strano, non si capisce dove sia rivolto, la mano ha quattro dita e i pantaloni sono strani. rifacciamolo diversamente  |


#### Esito — Rinfrescata Arrogante — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.bound.Colpetto |
| promptSha256 | 219c443c6a5971a7d0d73bbc62416a86c3f008cc311fd01bff8a24b3cdcf3ebd |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.bound.Colpetto.png; SHA-256 02b3dd2262649217a511668b89fb3404dcc3866684094069030fcff9fb8eed99 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.bound.Colpetto-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-06a4621e-ee19-406b-9b52-474d261f8372.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2827358 / 9345ec5601658079932b492926735db3d6a06b0a44e8ed2085901db2fb0f6cfd |
| Anteprima | [WebP](anteprime/base.rocco.bound.Colpetto-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Spinta e fontanella leggibili; braccio disteso molto lungo. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Spinta e fontanella leggibili; braccio disteso molto lungo. |
| Giudizio del proprietario | le altre ok |


#### Esito — Rialziamoci e Partite! — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.bound.MiRialzo |
| promptSha256 | 494b39f89352dce30c55d63cb333bdef1782d601cc42144f0055751d476b9af1 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.bound.MiRialzo.png; SHA-256 b728b8387abe1bfbb9ace8e858fd6cdd716057f8348645604984617e56820cdf |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.bound.MiRialzo-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-3fdb54af-4f47-4ab0-9818-d2a587a11219.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2932714 / 35ffc52d50686eafa074359d0fe215212e22a3271ec387aa6e4c87ca95800e07 |
| Anteprima | [WebP](anteprime/base.rocco.bound.MiRialzo-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Appoggio a terra e ginocchio piegato leggibili; lividi visibili. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Appoggio a terra e ginocchio piegato leggibili; lividi visibili. |
| Giudizio del proprietario | rialziamoci: ok, ma il cocktail dovrebbe essere infranto a terra e la mano di duccio che reggeva il cocktail dovrebbe stare appoggiata sul suo ginocchio, come per rialzarsi |


#### Esito — Non Mi Hai Fatto Niente — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.NeHoPreseDiPeggio |
| promptSha256 | 27a6accfb0cf34ca7c04635eff6650c5c47a8f380595ff9db615f365880291ae |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.NeHoPreseDiPeggio.png; SHA-256 d533555284d1dea0057a83fae4389c01c41b051ef25debdf14025891f756459e |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.NeHoPreseDiPeggio-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-46b9ca21-235f-4b28-81b2-bdd40069a06c.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2793796 / 53d1f825a0a09407d36a69b657e1a71827f5c0128ab7589a99bdb913c6adf6e1 |
| Anteprima | [WebP](anteprime/base.rocco.NeHoPreseDiPeggio-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Avanzata e due mani avversarie visibili; sedia assente. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Tatuaggio diventato punto interrogativo semplice. Avanzata e due mani avversarie visibili; sedia assente. |
| Giudizio del proprietario | non mi hai fatto niente: ok, ma tatuaggio di dubbio sbagliato, farlo giusto |


#### Esito — Nocche Sbucciate — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.NoccheSbucciate |
| promptSha256 | 15db36c08fa5c4f6b879050f27aa402f49c8fe10723110b2176b310bcd8e2fb7 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.NoccheSbucciate.png; SHA-256 33fa586968d999fc9206cb7dc8c39dd9852e3f955194143e999cbc07607294d0 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.NoccheSbucciate-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-4f7e2198-b673-4a8c-90b4-fed435b8efc3.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2852816 / 560e0d47e634501f359dfbd92be8b40d17a3e08a11e3729a755f2ab2e0b8d380 |
| Anteprima | [WebP](anteprime/base.rocco.NoccheSbucciate-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Avversario vicino al pugno e rinculo leggibili; volto avversario visibile. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Avversario vicino al pugno e rinculo leggibili; volto avversario visibile. |
| Giudizio del proprietario | nocche sbucciate: l'avventoreè è ok, ma il pugno è dato strano. renderlo un diretto e fare le nocche di entambe le mani sbucciate |


#### Esito — E Allora...? — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.EAllora |
| promptSha256 | 93cffae06b2fc5f0a23120e57e0e430635aea5cab5119c28e93fa84cf7713b94 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.EAllora.png; SHA-256 d2c4aa33f27264df3f41ce24f4194b9f312037df160d5db7d52dd427c72cb38f |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.EAllora-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-2e6af52f-6009-4cdd-bb66-33abec1cd0e7.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2511136 / 719b7f74566ee80f708f8af0a5c2dccccda8e41cda7a49efb200238fdd1af2c9 |
| Anteprima | [WebP](anteprime/base.rocco.EAllora-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Pugno e contatto leggibili; braccio disteso. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Pugno e contatto leggibili; braccio disteso. |
| Giudizio del proprietario | e allora: pugno dato da duccio sempre strano, facciamo che afferra per i capelli l'avventore mentre gli spiega la sua versione della storia |


#### Esito — La Storia la Scrivono i Vincitori — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.TeLoSpiegoIo |
| promptSha256 | de9a28d14308f2b4bc4cd1e61f0adce4cb111a2b7880d7bda7503254db2d86c4 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.TeLoSpiegoIo.png; SHA-256 23df468eb0aa2879d6800e62503bd9d8a9ae868e786a7ca36069ed34d5cffb57 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.TeLoSpiegoIo-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-59c1b91c-24b0-48d5-9f9d-fea860d1f000.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2622226 / 2afe524c4f81150b49110c2c8259d3ff42ca8e769a70536a7a112cbaaff482eb |
| Anteprima | [WebP](anteprime/base.rocco.TeLoSpiegoIo-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Dito sul petto leggibile; dettagli della mano minuti. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Dito sul petto leggibile; dettagli della mano minuti. |
| Giudizio del proprietario | storia: quasi ok, ma la mano di duccio che punta è una mano destra, fare una mano sinistra |


#### Esito — Testa Dura — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.TestaDura |
| promptSha256 | ddc2ac39c3a345106aca7e8656303a87caf7509c5bfc0ebc38b0127c048edb0e |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.TestaDura.png; SHA-256 2e681022d5f647f9018f7af6ab66416df0dd5508f8b4c431b9a2c6741b8c17bc |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.TestaDura-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-0b123e0c-fc4c-44e9-b779-b7eb0830b3e6.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2564874 / fb5961cc5f05113d13cc4e0ab1e522240834ac55c36bdf2717b5bbaa9617eab6 |
| Anteprima | [WebP](anteprime/base.rocco.TestaDura-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 2 |
| Tentativi scartati | Nessuno; versioni precedenti conservate. |
| Controllo a 60 px | Tavolo rotto a terra leggibile; schegge ferme, occhi minuti. |
| Anomalie visive | Aquila e singolo tatuaggio al collo visibili; nessuna bandiera o scritta evidente. Tavolo rotto a terra leggibile; schegge ferme, occhi minuti. |
| Giudizio del proprietario | le altre ok |


### Ritocco aggiuntivo — Tecnica Manipolatoria, versione 3

Giudizio del proprietario: «Remove the area marked in the second image from the first image». Maschera bianca ricevuta in chat: mano sollevata centrale dell’avventore. Percorso sorgente recuperato eliminando la barra iniziale incompatibile con Windows. Unico allegato operativo: originale della versione 2; la zona della maschera è descritta nel prompt.

~~~text
Edit the single attached illustration. Remove the patron's raised hand and the short forearm immediately below it in the central area, approximately x=620–830 and y=530–800 in the 1254-pixel image, corresponding to the white marked area supplied by the owner. Reconstruct the underlying dark space and clothing naturally. Preserve the patron's lower hand resting near the table, Sergio, his glass and cigarette, both faces, composition, lighting and inked style. Change nothing outside this localized removal. No text or extra limbs.
~~~


#### Esito — Tecnica Manipolatoria — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.Battutina |
| promptSha256 | 38ab39a3f4066aa143a065b1a974acb71a347ca1c451d86b19a84ca2a8da8baf |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.Battutina-2.png; SHA-256 b0cebd44333fc2424a4f425ffce38daf1f684a2b379a86bf452df38322b7e1d4 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.Battutina-3.png |
| File restituito | C:\Users\gesucca\.codex\generated_images\01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8\exec-41e241bf-604d-4cd9-826e-50eb9713a01e.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2746328 / 3cf32191c29b89585889e0727a6bfe75571e601edaed1782cde6f9341806a565 |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al ritocco richiesto sulla versione 2 |
| Tentativi scartati | Nessuno; versioni 1 e 2 conservate. |
| Controllo a 60 px | Figure e bicchiere leggibili; mano centrale rimossa, mano bassa conservata; dita minute. |
| Anomalie visive | Abito blu petrolio; bicchiere e sigaretta conservati. Mano centrale assente, altra mano visibile sul bordo del tavolo. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | tecnica manipolatoria: ok, ma non si capisce esattamente dove sia seduto sergio. togliamo quello schienale e quello sgabello in pelle e diamogli un qualcosa dove appoggiare il piede |

Verifiche del giro: originali confrontati byte per byte con i file restituiti; anteprime WebP 512 px qualità 80; provino a 60 px esaminato. `git diff --check`, `python scripts/check-rules.py` e controllo link sul registro verdi. Nessun rifiuto o rilancio. Nessuna chiusura del lotto.


### Giro di correzione 2 — 27 novembre 2026

Tredici correzioni richieste; gli altri giudizi favorevoli sono riportati nelle schede. Una richiesta per carta, unico allegato: la versione corrente da correggere. Prompt committati prima delle generazioni; versioni precedenti conservate.

#### Messo in Conto — versione 3

Allegato unico: `originali/base.cesira.LoMettoInConto-2.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Keep Sergio leaning against the bar as now. Remove the extra hand emerging from his jacket, the bottle it touches and the entire impossible arm connection. Reconstruct exactly two arms, each naturally attached to its own shoulder: one arm rests on the counter as now; the other missing arm ends in a natural hand gripping a single short, broad rocks glass with a cocktail and ice cubes. The hand must visibly connect to its wrist and forearm. No bottle inside the jacket. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Keep Sergio's suit clearly petrol blue, not grey. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Discutiamone in Privato — versione 3

Allegato unico: `originali/base.cesira.bound.NeRiparliamoFuori-2.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Reorient Sergio's torso, hips, legs and stride so he walks in the same direction as the patron he is leading, toward the exit on the left. Sergio may be seen from behind, but his head is turned toward the patron so his face is visible. Keep a natural grip on the patron's upper arm and a clear shared direction of travel. Exactly two coherent arms and hands per person. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Keep Sergio's suit clearly petrol blue, not grey. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Tecnica Manipolatoria — versione 4

Allegato unico: `originali/base.cesira.bound.Battutina-3.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Clarify Sergio's seat and support. Remove the visible chair back and the upholstered leather stool/seat. Give him one plain, stable wooden bar stool without a backrest, with a coherent seat, legs and a clearly visible lower wooden rung where his raised foot rests naturally. Preserve the whispering interaction and both characters. Do not reintroduce the removed central hand. Make the furniture and foot support physically plausible and connected. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Keep Sergio's suit clearly petrol blue, not grey. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Opportuna Distrazione — versione 3

Allegato unico: `originali/base.cesira.OhGuardaLa-2.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Replace Sergio's punch with a natural hand firmly grasping a fold of the patron's shirt at the side. Redraw the shoulder and arm of Sergio's pointing hand in a relaxed anatomically natural connection. Turn the patron's head and gaze in the direction Sergio is pointing. Keep exactly two arms and hands per person and no cigarette. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Keep Sergio's suit clearly petrol blue, not grey. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Conto Salato — versione 3

Allegato unico: `originali/base.cesira.ContoSalato-2.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Correct the anatomy and handedness of the arm pressing the bill against the patron's face. The acting arm must be Sergio's anatomical left arm, attached naturally to his left shoulder, with an unmistakably left hand, correctly oriented thumb and wrist. It must not look like a right arm or right hand attached to the left side. Keep the other arm distinct. Preserve the paper strip and the action, exactly two arms per person. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Keep Sergio's suit clearly petrol blue, not grey. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Segreto di Pulcinella — versione 3

Allegato unico: `originali/base.cesira.LoSannoTutti-2.png`.

~~~text
Edit the single attached illustration of Sergio for Botte Micidiali. Correct only Sergio's whispering hand and expression. Show a naturally cupped hand beside his mouth, with smooth palm on the inside and knuckles only on the back of the hand, correct thumb placement and wrist. Open his mouth visibly as he speaks and give him a malicious, scheming expression. Preserve the listening patron, pose and background. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Keep Sergio's suit clearly petrol blue, not grey. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Prima gli Italiani — versione 3

Allegato unico: `originali/base.rocco.PrimaIo-2.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Replace the pushed-away patron on the left, who is directly touched by Duccio's hand, with a clearly different anonymous adult man in a simple rear three-quarter view, moving toward the left. His back, shoulders, hips and the direction of his head must be unambiguous. Give him ordinary well-formed trousers with two coherent legs, exactly two arms and natural hands with five digits, including thumbs, wherever visible. Preserve Duccio, the pink drink and the other patron on the right. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Preserve Duccio's eagle without surrounding emblems and his single neck tattoo, except where that tattoo is explicitly being corrected. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Rialziamoci e Partite! — versione 3

Allegato unico: `originali/base.rocco.bound.MiRialzo-2.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Remove the intact cocktail and glass from Duccio's hand. Place that same hand firmly on his raised knee, fingers naturally spread and pressing down to help him stand up. Keep the other hand planted on the ground, one knee down and the opposite foot planted. Show the cocktail glass already shattered on the ground beside him, with a small settled spill of pink drink and a few coherent glass pieces resting on the ground, no flying shards. Preserve the bruises and effort of rising. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Preserve Duccio's eagle without surrounding emblems and his single neck tattoo, except where that tattoo is explicitly being corrected. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Non Mi Hai Fatto Niente — versione 3

Allegato unico: `originali/base.rocco.NeHoPreseDiPeggio-2.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Restore only the single neck tattoo to its approved original design: a circle with a cross inside, with the left half of the circle and the left arm of the cross left out and the tip of the lower arm detached like a dot, so that it reads as a question mark. It must not be a plain typographic question mark or a complete circle or complete cross. Keep its original position on the side of his neck. Preserve the face, action, clothing and eagle. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Preserve Duccio's eagle without surrounding emblems and his single neck tattoo, except where that tattoo is explicitly being corrected. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Nocche Sbucciate — versione 3

Allegato unico: `originali/base.rocco.NoccheSbucciate-2.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Keep the patron exactly as now. Redraw Duccio's punch as a clear straight punch: coherent shoulder, upper arm, elbow and forearm extending directly toward the patron, fist with a straight wrist and knuckles aligned naturally at the target. Show scraped, reddened knuckles on both of Duccio's fists, without blood. Keep exactly two arms and hands, and preserve the eagle and single neck tattoo. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Preserve Duccio's eagle without surrounding emblems and his single neck tattoo, except where that tattoo is explicitly being corrected. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### E Allora...? — versione 3

Allegato unico: `originali/base.rocco.EAllora-2.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Replace Duccio's punch completely. Duccio now firmly grabs a small handful of the patron's hair with one naturally gripping hand, holding his head in place while speaking at him, mouth open with a forceful lecturing expression. Keep Duccio's other open explaining hand. The patron remains an anonymous adult, face mostly turned away, coherent neck and shoulders. No punching fist, no impact burst. Exactly two arms and hands per person. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Preserve Duccio's eagle without surrounding emblems and his single neck tattoo, except where that tattoo is explicitly being corrected. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Craniata Patriottica — versione 2

Allegato unico: `originali/base.rocco.Capocciata.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Improve Duccio's face while preserving his established young adult identity: short stocky build, shaved head with stubble, blotchy face and red nose. Make the headbutt more forceful and physically clear, Duccio driving his forehead into the patron with a committed torso lean and the patron recoiling sharply from actual contact. Remove every dizziness star, spiral and orbit above both heads. No blood. Keep natural necks, coherent faces and exactly two arms and hands per person. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Preserve Duccio's eagle without surrounding emblems and his single neck tattoo, except where that tattoo is explicitly being corrected. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### La Storia la Scrivono i Vincitori — versione 3

Allegato unico: `originali/base.rocco.TeLoSpiegoIo-2.png`.

~~~text
Edit the single attached illustration of Duccio for Botte Micidiali. Correct only Duccio's pointing hand. The arm extended toward the patron is his anatomical left arm and must end in a clearly left hand, with left-hand thumb placement, natural wrist and palm orientation. One left index finger touches the patron's chest; remaining fingers curl naturally. Do not put a right hand on this left arm. Preserve the gesture, cocktail, faces, eagle and single neck tattoo. Preserve the hand-inked European comic style, square opaque artwork, palette, lighting and all details not involved in this correction. Preserve Duccio's eagle without surrounding emblems and his single neck tattoo, except where that tattoo is explicitly being corrected. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~


#### Esito — Messo in Conto — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.cesira.LoMettoInConto |
| promptSha256 | 0d6c1e8afda7db52d8bb1bfd0f0321820c51815cf2087b0d4333a8f2415999b2 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.LoMettoInConto-2.png; SHA-256 83d184f255295756a25c28e9947ef00d5ca0c96e6e48b1e6d209efd4b0b7784d |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.LoMettoInConto-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-d0f006a9-cf03-4815-bb09-7e769ce43e9f.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2349032 / c6d3e2da5a4c1cfc0f4cbab77282bc748cf7ae02d247c02b6da4058b630cd3b5 |
| Anteprima | [WebP](anteprime/base.cesira.LoMettoInConto-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Sergio e bicchiere basso leggibili; due mani visibili, dita e ghiaccio minuti. |
| Anomalie visive | Abito blu petrolio. Due mani visibili; bottiglia e mano emergente dalla giacca assenti. Bicchiere basso con ghiaccio. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Discutiamone in Privato — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.NeRiparliamoFuori |
| promptSha256 | a19fb9c6d084bd1e7e399dae97ebab267bb6dd089806190aab5fa53910621480 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.NeRiparliamoFuori-2.png; SHA-256 62b5dc3e8131643c5f32ed2c781b3e50fa7c0a11c1335954b0d6251bcb30b559 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.NeRiparliamoFuori-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-3a3c6d47-ecfe-4cc0-9557-68f3070f4b51.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2717637 / 2670a1fbe4cfb2a01c18cfb4a0fe103aaa82d708347b407e05d4f571f536de3e |
| Anteprima | [WebP](anteprime/base.cesira.bound.NeRiparliamoFuori-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Due figure dirette verso la porta distinguibili; volto girato e presa minuti. |
| Anomalie visive | Abito blu petrolio. Sergio di spalle con volto girato verso l’avventore; due braccia visibili per figura. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Tecnica Manipolatoria — versione 4

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.Battutina |
| promptSha256 | ed6cefebc7fd6b1ce77e1f3d5dc41f124b0b877fb9550d4803e89c50a762b57c |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.Battutina-3.png; SHA-256 3cf32191c29b89585889e0727a6bfe75571e601edaed1782cde6f9341806a565 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.Battutina-4.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-a3f6e3f8-215e-46ed-b8a3-6a637a560e80.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2735913 / a4ad74282c26500b7f2dc865d6bfb1391dbf7a825ad6d923f452ec5818a71489 |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 4 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Sergio e sgabello di legno leggibili; piede sulla traversa visibile, giunti minuti. |
| Anomalie visive | Abito blu petrolio. Sgabello di legno con traversa sotto il piede; nessuno schienale. Sigaretta e bicchiere conservati. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | tecnica manipolatoria: lo sgabello è sproporzionato. dobbiamo fare qualcosa di diverso |


#### Esito — Opportuna Distrazione — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.cesira.OhGuardaLa |
| promptSha256 | 2d1a10f0dd87a816e7fcf4b4f35ea3a1eb95222a6d7aebe67f1b039b5453e399 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.OhGuardaLa-2.png; SHA-256 6f52e010dc01ca3f690fb66bd5b2ea42652f75021961b7f9e764926eaf4a4692 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.OhGuardaLa-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-efa959b8-ad97-419f-9ec2-813ea9804e31.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2452782 / 1f35aa74e5d9eb7925bcf76c85dfc75b5ca4a62020fdeab77562f24757382832 |
| Anteprima | [WebP](anteprime/base.cesira.OhGuardaLa-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Presa sulla maglia e gesto leggibili; volto avversario rivolto a destra, dita minute. |
| Anomalie visive | Abito blu petrolio. Mano chiusa sulla stoffa, braccio che indica sollevato; volto dell’avventore parzialmente riconoscibile. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Conto Salato — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.cesira.ContoSalato |
| promptSha256 | 890ae472eed8c453fd25d7971884c1f518cd65f5f6da55f289721e80f6810cb3 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.ContoSalato-2.png; SHA-256 2a8a2635b1e4423e3593549ce3a6f2fa906172b72c812657b4f655f0e11f9f92 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.ContoSalato-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-aae5d352-ca16-4650-b816-50fc763a2548.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2595775 / fa664b5dc877965af7913ad81de9a9cc4c1012b268a6b2e1879f038fa6aaf2a3 |
| Anteprima | [WebP](anteprime/base.cesira.ContoSalato-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Carta sul volto e braccio disteso leggibili; orientamento della mano non verificabile a 60 px. |
| Anomalie visive | Abito blu petrolio. Mano con pollice visibile sulla carta; spalla e orientamento anatomico restano da giudicare alla vista grande. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Segreto di Pulcinella — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.cesira.LoSannoTutti |
| promptSha256 | ae1ee5f9cfd6f90f2fc54e85ecae5a355c752c30ae5757e2eef650b3efc10fb4 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.LoSannoTutti-2.png; SHA-256 134602e09e8ca5166a7dd2da608dadeb42d75aaa226b5b517dc9eaf99ca960f3 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.LoSannoTutti-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-8fb33ad4-7168-49cc-95b6-ff8aa06e4e7a.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2393003 / 978513b835192e461e4d42511c2d42df348ad870b71e47d18dbfec8778047eab |
| Anteprima | [WebP](anteprime/base.cesira.LoSannoTutti-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Bocca aperta e mano accanto al viso visibili; palmo e dita minuti. |
| Anomalie visive | Abito blu petrolio. Bocca aperta con denti visibili, palmo senza nocche interne evidenti; due braccia di Sergio distinguibili. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Prima gli Italiani — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.rocco.PrimaIo |
| promptSha256 | f6aea35dde24b6e8e4335548b232aede2fb12e97f7b2e0f9a66118ea4ec5f173 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.PrimaIo-2.png; SHA-256 e3caf01f64bd6716b0550d7282cf4bde4c8a3ab81ad7527999a614276b393828 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.PrimaIo-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-2e984cf5-8d4f-4eb5-9a17-82251101bc89.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2795778 / 1f98d7a6039239fe20326ac64ba393d5bee7b575604ee698eee517371bdac429 |
| Anteprima | [WebP](anteprime/base.rocco.PrimaIo-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Avventore a sinistra di spalle distinguibile; mani e pieghe dei pantaloni minute. |
| Anomalie visive | Aquila, unico tatuaggio al collo e cocktail rosa conservati. Avventore sinistro ridisegnato di spalle; mano di Duccio sulla sua schiena. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Rialziamoci e Partite! — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.rocco.bound.MiRialzo |
| promptSha256 | b3fa6a97dfc19d2e63efa9476564de31ad6b1162fa0d3aa5e88cd1377d42d106 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.bound.MiRialzo-2.png; SHA-256 35ffc52d50686eafa074359d0fe215212e22a3271ec387aa6e4c87ca95800e07 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.bound.MiRialzo-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-ffaf4f20-ae0b-45e1-84d2-7ca69b13daf6.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2713619 / e8949de4e638a1a71ed56b43fe9ba3f7f55ed38e21c39a2d6fbc40c08a37ead3 |
| Anteprima | [WebP](anteprime/base.rocco.bound.MiRialzo-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Mano sul ginocchio e appoggio a terra leggibili; bicchiere rotto e frammenti minuti. |
| Anomalie visive | Aquila e unico tatuaggio al collo conservati. Una mano sul ginocchio e una a terra; bicchiere rotto e liquido rosa a terra, nessuna scheggia volante. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | rialziamoci: il bicchiere meglio farntumarlo in più pezzi |


#### Esito — Non Mi Hai Fatto Niente — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.rocco.NeHoPreseDiPeggio |
| promptSha256 | 1365fcd2adbe5b26fbbc7ec5285b4a55c9556733519f616f2fb69169519d9187 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.NeHoPreseDiPeggio-2.png; SHA-256 53d1f825a0a09407d36a69b657e1a71827f5c0128ab7589a99bdb913c6adf6e1 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.NeHoPreseDiPeggio-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-e651b19e-6e7f-4566-a098-73956675fa1c.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2616951 / c7879946b0e30104e989f90b63f5e65798c9c8fb40f46eff38125ae252d49d0d |
| Anteprima | [WebP](anteprime/base.rocco.NeHoPreseDiPeggio-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Duccio e due pugni leggibili; forma interna del tatuaggio troppo minuta. |
| Anomalie visive | Aquila conservata. Unico tatuaggio nero al collo, ridisegnato con semicerchio destro, tratti interni e punto separato; forma da giudicare. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Nocche Sbucciate — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.rocco.NoccheSbucciate |
| promptSha256 | c4e13be321be98a12102a2aba69e25d95bb1ba91ff39346ba1d977be7428bc33 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.NoccheSbucciate-2.png; SHA-256 560e0d47e634501f359dfbd92be8b40d17a3e08a11e3729a755f2ab2e0b8d380 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.NoccheSbucciate-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-394aa70a-ce39-4946-9337-c9067be5985f.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2677768 / 08b19803d680bf8c9fc7672f1b18a22c9bd9e023409c4e5735b28a17fceb9c2b |
| Anteprima | [WebP](anteprime/base.rocco.NoccheSbucciate-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Braccio disteso e contatto leggibili; abrasioni su entrambe le mani minute. |
| Anomalie visive | Aquila e unico tatuaggio al collo conservati. Pugno disteso contro l’avventore; entrambe le mani con nocche rosse e abrase; viso avversario riconoscibile. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | nocche: il braccio che tira il pugno è orientato male rispetto alla figura di duccio, giriamolo come un braccio sinistro |


#### Esito — E Allora...? — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.rocco.EAllora |
| promptSha256 | 52185230e4d4a12d2e6ea6eaac920852b0ea882fdfdc112b88a9f04e32414c4c |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.EAllora-2.png; SHA-256 719b7f74566ee80f708f8af0a5c2dccccda8e41cda7a49efb200238fdd1af2c9 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.EAllora-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-81772149-a670-4edc-8200-d60787c13973.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2438478 / 31685ad884b49d7b3980aaac93d520c13f2b04fd3b6319c57da94466a6f0f956 |
| Anteprima | [WebP](anteprime/base.rocco.EAllora-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Presa sui capelli e mano aperta leggibili; dita e bocca minute. |
| Anomalie visive | Aquila e unico tatuaggio al collo conservati. Una mano afferra i capelli, l’altra aperta; bocca aperta. Nessun pugno all’impatto. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — Craniata Patriottica — versione 2

| Campo | Valore |
|---|---|
| bindingName | base.rocco.Capocciata |
| promptSha256 | 20fecaeafb55c8fc2e37055c12dd4af8e3bded130309f32ee0b7cf802e2cb57c |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.Capocciata.png; SHA-256 a135f2a26e9fed5164a2a68a05f5490848d5c775dbfb07f42cd6b650ed128d31 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.Capocciata-2.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-8bb8aa1e-42bb-4775-9028-1c128973a518.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2840053 / b1bf362822f7a8de11163e7a37312bbebc1aab661137abfa9e202b8a19839bca |
| Anteprima | [WebP](anteprime/base.rocco.Capocciata-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 2 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Contatto della testata e rinculo leggibili; stelline assenti, visi minuti. |
| Anomalie visive | Aquila e unico tatuaggio al collo conservati. Fronti e visi a contatto; braccia e pugni distinguibili; stelle e spirali assenti. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |


#### Esito — La Storia la Scrivono i Vincitori — versione 3

| Campo | Valore |
|---|---|
| bindingName | base.rocco.TeLoSpiegoIo |
| promptSha256 | 265d43868c12af6d66561313bbbb59e1a5d576d3a601adb0ce381987c7edf72f |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.TeLoSpiegoIo-2.png; SHA-256 2afe524c4f81150b49110c2c8259d3ff42ca8e769a70536a7a112cbaaff482eb |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.TeLoSpiegoIo-3.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-174d681d-4fff-4031-9f6e-af39048d0394.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2428029 / 2ccfef4a6579034a22665aa0d76639db5bbdb4c464217ea8a7ab9926d0835e9e |
| Anteprima | [WebP](anteprime/base.rocco.TeLoSpiegoIo-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 2, versione 3 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Gesto verso il petto leggibile; orientamento sinistro della mano non verificabile a 60 px. |
| Anomalie visive | Aquila, unico tatuaggio al collo e cocktail rosa conservati. Dito sul petto; pollice e dita visibili, orientamento anatomico da giudicare. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | le altre ok |

Verifiche del giro 2: tredici originali confrontati byte per byte con i file restituiti; tredici anteprime WebP 512 × 512, qualità 80; provino a 60 px esaminato. `git diff --check`, `python scripts/check-rules.py` e controllo dei link nel registro verdi. Nessun rifiuto, rilancio o tentativo scartato. Lotto in attesa del giudizio del proprietario.


### Giro di correzione 3 — 27 novembre 2026

Il proprietario: «le altre ok». Tre correzioni richieste, giudizi riportati con le sue parole nelle schede. Per Tecnica Manipolatoria si prova una panca del bar con una piccola cassetta come appoggio del piede. Una richiesta per carta, unico allegato la versione corrente; tutte le versioni precedenti conservate. Prompt committati prima delle generazioni.

#### Tecnica Manipolatoria — versione 5

Allegato unico: `originali/base.cesira.bound.Battutina-4.png`.

~~~text
Edit the single attached illustration for Botte Micidiali. Replace the stool and its foot rung completely with a different, physically plausible seating arrangement. Sergio sits on the existing bar's long low wooden wall bench, sized naturally for an adult, with the seat clearly supporting his pelvis. Remove the tall stool entirely. Keep one foot on the floor and rest the other foot naturally on a small sturdy wooden crate on the floor in front of the bench, with believable leg lengths and bending knees. Recompose only Sergio's lower body and the seating/support area as needed. Preserve the whispering interaction, upper bodies, faces, glass and cigarette. Do not add a chair back behind Sergio or any extra limbs. Preserve the established hand-inked European comic style, square opaque artwork, lighting and palette. Keep Sergio's suit clearly petrol blue, not grey. No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Rialziamoci e Partite! — versione 4

Allegato unico: `originali/base.rocco.bound.MiRialzo-3.png`.

~~~text
Edit the single attached illustration for Botte Micidiali. Change only the broken cocktail glass lying on the ground. Replace the large almost-intact bowl and stem with a clearly shattered glass: several separate irregular small pieces of the curved bowl, a short broken stem and a separate broken base, all settled on the ground in the existing small pink spill. No piece should retain an almost complete goblet silhouette. Keep the existing umbrella and cherry and preserve Duccio's pose, both hands, bruises, clothing, single neck tattoo, eagle and the entire rest of the scene. No airborne glass or motion burst. Preserve the established hand-inked European comic style, square opaque artwork, lighting and palette.  No text, labels, new symbols, flags, extra hands or extra limbs.
~~~

#### Nocche Sbucciate — versione 4

Allegato unico: `originali/base.rocco.NoccheSbucciate-3.png`.

~~~text
Edit the single attached illustration for Botte Micidiali. Correct only Duccio's punching arm so it is unmistakably his anatomical LEFT arm, naturally attached to his own left shoulder on the viewer's right side of his torso. Redraw the shoulder connection, upper arm, elbow, forearm and fist together as one coherent left arm delivering a straight punch toward the patron. Use the natural left elbow and left-hand thumb and knuckle orientation; do not attach a right arm or right hand to his left shoulder. Preserve Duccio's torso orientation and his other, right fist down beside his body. Both fists retain scraped reddened knuckles without blood. Preserve the patron, scene, eagle and single neck tattoo. Preserve the established hand-inked European comic style, square opaque artwork, lighting and palette.  No text, labels, new symbols, flags, extra hands or extra limbs.
~~~


#### Esito — Tecnica Manipolatoria — versione 5

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.Battutina |
| promptSha256 | 7471b88fe53b33fdbe2cc7d3a69be96f45433a33d0f08604d2b850d402bcb232 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.Battutina-4.png; SHA-256 a4ad74282c26500b7f2dc865d6bfb1391dbf7a825ad6d923f452ec5818a71489 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.Battutina-5.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-685d8ddc-0991-4278-a028-106747a59ca8.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2734431 / 8ce170cb7d245337a8a60965558ba59fb9fdfae78abd7cb3d85377269d495ae6 |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina-5.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 3, versione 5 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Panca e cassetta distinguibili; piedi appoggiati visibili, giunti e dita minuti. |
| Anomalie visive | Abito blu petrolio. Panca di legno e cassetta sotto il piede; sgabello assente. Sigaretta e bicchiere conservati; arti in parte coperti. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | tecnica manipolatoria: non va bene, ripartiamo dalla prima versione e togliamo la spalliera allo sgabello, mettendo il piede di sergio su di esso |


#### Esito — Rialziamoci e Partite! — versione 4

| Campo | Valore |
|---|---|
| bindingName | base.rocco.bound.MiRialzo |
| promptSha256 | c20e419ca71db87168cd6620fbd352baef5473719fbf27127c1bba53d589c796 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.bound.MiRialzo-3.png; SHA-256 e8949de4e638a1a71ed56b43fe9ba3f7f55ed38e21c39a2d6fbc40c08a37ead3 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.bound.MiRialzo-4.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-c8efc50f-2ef4-40b2-b6c0-e0723dd0b7e9.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2500785 / f7874bab50179f57cf58a909c07540ef625ab42fe4648a3631e13f11568c25b5 |
| Anteprima | [WebP](anteprime/base.rocco.bound.MiRialzo-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 3, versione 4 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Posa e appoggi leggibili; frammenti del bicchiere troppo minuti per contarli. |
| Anomalie visive | Aquila e singolo tatuaggio al collo conservati. Due mani negli appoggi precedenti; bicchiere in più frammenti separati, stelo corto e base a terra nella pozza rosa, nessuna scheggia volante. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | rialziamoci: ok |


#### Esito — Nocche Sbucciate — versione 4

| Campo | Valore |
|---|---|
| bindingName | base.rocco.NoccheSbucciate |
| promptSha256 | 0135bff7f3c738dbbe89b85905e0113d2405bfc47ef33cf26efe21af3df54957 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.NoccheSbucciate-3.png; SHA-256 08b19803d680bf8c9fc7672f1b18a22c9bd9e023409c4e5735b28a17fceb9c2b |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.NoccheSbucciate-4.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-08f89881-ecd9-4337-99f1-6030d8860f43.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2564028 / 4976c6475b7a180c69abdb8e7eb9ef16ea64dc1b3d5819f5eb0bd4a40e9be957 |
| Anteprima | [WebP](anteprime/base.rocco.NoccheSbucciate-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 3, versione 4 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Pugno e contatto leggibili; orientamento anatomico del braccio non verificabile a 60 px. |
| Anomalie visive | Aquila e singolo tatuaggio al collo conservati. Due braccia di Duccio visibili; braccio del pugno disteso dalla spalla alla destra dell’immagine, raccordo e orientamento da giudicare alla vista grande. Nocche abrase su entrambe le mani; volto avversario visibile. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | nocche: non va ancora bene, cambiamo scena, facciamo un primo piano duccio che si picchia le nocche insieme mentre gli lacrimano gli occhi dal dolore, ma si sforza di non farlo vedere |

Verifiche del giro 3: tre originali identici byte per byte ai file restituiti; tre anteprime WebP 512 × 512, qualità 80; provino a 60 px esaminato. `git diff --check`, `python scripts/check-rules.py` e controllo dei link nel registro verdi. Nessun rifiuto, rilancio o tentativo scartato. In attesa del giudizio sulle tre nuove versioni.


### Giro di correzione 4 — 27 novembre 2026

Il proprietario: «rialziamoci: ok». Due correzioni richieste, giudizi riportati con le sue parole nelle schede. Tecnica Manipolatoria riparte dalla prima versione, Nocche Sbucciate cambia scena usando la versione corrente come riferimento. Una richiesta per carta, unico allegato quello indicato; tutte le versioni conservate. Prompt committati prima delle generazioni.

#### Tecnica Manipolatoria — versione 6

Allegato unico: `originali/base.cesira.bound.Battutina.png`.

~~~text
Edit the single attached FIRST version of Tecnica Manipolatoria for Botte Micidiali. Start from this attached composition, not any later arrangement. Remove completely the curved upholstered backrest at the lower left. Keep the existing round red upholstered stool seat, without a backrest, and place Sergio's raised shoe firmly and naturally ON TOP of that seat, so the sole visibly contacts and rests on the seat. Adjust only the bent leg and foot as needed for believable anatomy and support. Do not introduce a bench, crate, second stool or new chair back. Preserve the original whispering interaction, both characters, their upper bodies, faces, hands, cigarette, glass, table, lighting and hand-inked European comic style. Keep Sergio's suit clearly petrol blue, not grey. Exactly two coherent arms and hands per person; no text, labels, new symbols or extra limbs. Square opaque artwork.
~~~

#### Nocche Sbucciate — versione 5

Allegato unico: `originali/base.rocco.NoccheSbucciate-4.png`.

~~~text
Recompose the single attached Duccio illustration into a completely new scene for Botte Micidiali, preserving his established identity and the hand-inked European comic style. A tight close-up from the chest upward of Duccio alone: he knocks the knuckles of his two closed fists together directly in front of his chest, with both fists and their point of contact clearly visible. Both hands are naturally connected to his own two arms and shoulders, anatomically coherent; no punching another person. His scraped reddened knuckles hurt: tears well up and run from his eyes, while he stubbornly tries to hide the pain with a forced tough expression, clenched jaw and tense lips. Make the conflict between watery eyes and attempted bravado readable. Duccio is a clearly adult young man, stocky and soft, shaved head with stubbly regrowth, blotchy face and red nose. Preserve his worn black shirt with the cracked white spread-wing eagle and his single stylized question-mark neck tattoo; add no other symbols. Show the dive bar softly behind him, darker and less sharp. Remove the patron and the previous punch scene entirely. No cocktail, blood, text, labels, flags, extra hands or extra limbs. Square opaque illustration, strong silhouette readable at 60 pixels.
~~~


#### Esito — Tecnica Manipolatoria — versione 6

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.Battutina |
| promptSha256 | 99ecbfe8c6eda58addf3affc49a6af52f24e9d5538b14b20c85d07b5681d750f |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.Battutina.png; SHA-256 7fc1d86ea6a9a2c1c92ce46c9361d94f79a7b90e6ce789f6b5dfe39979d0f0b7 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.Battutina-6.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-b15a6fe1-52b1-4109-8d4c-9b7f0b78c7d0.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2871473 / ec24b696492abefa05a91097a48b90f95f614d72bc6f5be549543fe24dbd1407 |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina-6.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 4, versione 6 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Piede sulla seduta distinguibile; spalliera assente, mani e dita minute. |
| Anomalie visive | Abito blu petrolio. Spalliera assente e suola sulla seduta rossa; due mani di Sergio visibili, una col bicchiere e una sulla spalla dell’avventore, come nella prima versione. Sigaretta conservata. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | tecnica: ok sergio, ma mettiamo l'avventore nuovo in questa versione lasciando sergio come è |


#### Esito — Nocche Sbucciate — versione 5

| Campo | Valore |
|---|---|
| bindingName | base.rocco.NoccheSbucciate |
| promptSha256 | f8b70dab24a430103e1ab01361c4afe36f821267fe02c02644cb539bca7870ad |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.rocco.NoccheSbucciate-4.png; SHA-256 4976c6475b7a180c69abdb8e7eb9ef16ea64dc1b3d5819f5eb0bd4a40e9be957 |
| Prompt riscritto | non esposto |
| source | originali/base.rocco.NoccheSbucciate-5.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-ac0ee28b-70d0-4b06-9355-65d9383bc3bb.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2796797 / dfed03af89895ab0f199dbf6b8f2ef17e75a2ce791bb4db1292571b865ac2d38 |
| Anteprima | [WebP](anteprime/base.rocco.NoccheSbucciate-5.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 4, versione 5 |
| Tentativi scartati | Nessuno; tutte le versioni precedenti conservate. |
| Controllo a 60 px | Viso e pugni uniti leggibili; lacrime e abrasioni minute. |
| Anomalie visive | Due pugni a contatto davanti al petto; entrambe le nocche arrossate e abrase. Lacrime sulle guance e denti serrati. Aquila parzialmente tagliata dal bordo inferiore; unico tatuaggio al collo più grande e marcato. Avventore e cocktail assenti. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | nocche: ok |

Verifiche del giro 4: due originali identici byte per byte ai file restituiti; due anteprime WebP 512 × 512, qualità 80; provino a 60 px esaminato. `git diff --check`, `python scripts/check-rules.py` e controllo dei link nel registro verdi. Nessun rifiuto, rilancio o tentativo scartato. In attesa del giudizio sulle due nuove versioni.


### Giro di correzione 5 — 27 novembre 2026

Il proprietario: «nocche: ok». Per Tecnica Manipolatoria: «tecnica: ok sergio, ma mettiamo l'avventore nuovo in questa versione lasciando sergio come è». Una richiesta: unico allegato la versione 6, avventore nuovo descritto dal disegno di spalle delle versioni precedenti, Sergio da preservare. Versione 7; tutte le precedenti conservate. Prompt committato prima della generazione.

#### Tecnica Manipolatoria — versione 7

Allegato unico: `originali/base.cesira.bound.Battutina-6.png`.

~~~text
Edit only the patron on the RIGHT of the single attached Tecnica Manipolatoria illustration for Botte Micidiali. Replace the hunched patron whose face is buried against his shoulder with the newer patron design: an adult man seen in rear three-quarter view, with short dark curly hair, a clearly visible back of the head and nape, wearing a brown herringbone tweed jacket with a natural collar and coherent shoulders. He leans slightly toward Sergio to listen, his face turned away from the viewer and anonymous in shadow, not buried in his own jacket. His visible lower hand rests naturally near the table edge; his other hand stays out of sight, with no extra or detached limbs. Preserve Sergio EXACTLY as in the attached image: face, hair, body, petrol-blue suit, every arm and hand, cigarette, glass, bent leg and shoe resting on top of the round red backless stool. In particular keep Sergio's open hand resting against the patron's shoulder; redraw the patron underneath it without changing that hand. Preserve the stool, table, background, light, square opaque composition and hand-inked European comic style. Do not add a bench, crate, chair back, text, labels or new symbols. No extra arms or hands.
~~~


#### Esito — Tecnica Manipolatoria — versione 7

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.Battutina |
| promptSha256 | ad28156a0aee7790901c38c93ab913c80e7864fc296756cef1ce366fc494031e |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.Battutina-6.png; SHA-256 ec24b696492abefa05a91097a48b90f95f614d72bc6f5be549543fe24dbd1407 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.Battutina-7.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-5624546a-c6bb-41df-a61d-67ecc31af419.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2750633 / 9934001dee8fe409b88fa7b3b210ba9ade29f9741594c5f1ade7f8a8f0bebfe6 |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina-7.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 5, versione 7 |
| Tentativi scartati | Nessuno; tutte le precedenti versioni conservate. |
| Controllo a 60 px | Due figure, piede sulla seduta e bicchiere distinguibili; avventore di spalle, mani e dita minute. |
| Anomalie visive | Abito blu petrolio. Sergio conserva posa, bicchiere, sigaretta e piede sulla seduta rossa senza spalliera. Avventore con giacca a spina di pesce, di spalle; mano bassa sul tavolo e mano di Sergio sulla spalla, raccordi e dita da giudicare ingranditi. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | l'avventore ancora non va bene, le braccia sono sbagliate. facciamogli le braccia come le aveva nelle verisoni in cui andava bene |

Verifiche del giro 5: originale identico byte per byte al file restituito; anteprima WebP 512 × 512, qualità 80; vista a 60 px esaminata. `git diff --check`, `python scripts/check-rules.py` e controllo dei link nel registro verdi. Nessun rifiuto, rilancio o tentativo scartato. In attesa del giudizio sulla versione 7.


### Giro di correzione 6 — 27 novembre 2026

Il proprietario: «l'avventore ancora non va bene, le braccia sono sbagliate. facciamogli le braccia come le aveva nelle verisoni in cui andava bene». Si riprende la disposizione delle braccia delle versioni con avventore di spalle: una mano bassa al tavolo, altro braccio nascosto, senza la mano sollevata centrale e il suo raccordo ambiguo. Unica richiesta, unico allegato la versione 7; tutte le versioni conservate. Prompt committato prima della generazione.

#### Tecnica Manipolatoria — versione 8

Allegato unico: `originali/base.cesira.bound.Battutina-7.png`.

~~~text
Edit only the arm and hand arrangement around the RIGHT-HAND patron in the single attached Tecnica Manipolatoria illustration for Botte Micidiali. Restore the clear arrangement used in the earlier successful patron: ONE visible patron forearm resting naturally along the table edge, connected unambiguously to his near shoulder through a coherent upper arm and bent elbow, ending in ONE relaxed hand on the table. His other arm stays fully hidden behind his torso, with no visible extra hand. Remove completely the upright open hand in the middle of the image against the patron's shoulder/back, its white cuff and its ambiguous sleeve connection. Reconstruct the underlying jacket and dark space naturally; do not leave a detached wrist, stump or extra sleeve. The brown herringbone jacket must have two believable shoulder connections, not a hand emerging from its back. Keep the patron's rear three-quarter head and listening posture. Preserve Sergio's face, hair, torso, petrol-blue suit, hand holding the glass and cigarette, bent leg, shoe resting on the red backless stool, and the stool itself exactly as now. Preserve the bar, table, light, square opaque composition and hand-inked European comic style. No text, labels, symbols, extra arms or extra hands. Change only the defective arm/hand region and what is necessary to reconnect it naturally.
~~~


#### Esito — Tecnica Manipolatoria — versione 8

| Campo | Valore |
|---|---|
| bindingName | base.cesira.bound.Battutina |
| promptSha256 | 13040eed5afec85c34126d789c49dfe551e9ba97fdcdc09768f9379cde595643 |
| tool / model / date | image_gen.imagegen / non esposto / 2026-11-27 |
| Allegati effettivi | unico: originali/base.cesira.bound.Battutina-7.png; SHA-256 9934001dee8fe409b88fa7b3b210ba9ade29f9741594c5f1ade7f8a8f0bebfe6 |
| Prompt riscritto | non esposto |
| source | originali/base.cesira.bound.Battutina-8.png |
| File restituito | C:/Users/gesucca/.codex/generated_images/01a21c59-f0e5-7c11-b61d-fb1fa3d1fad8/exec-b48acaac-bf8b-4ada-a43d-fe10da8313f9.png |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2556946 / f226f4f961053e7ce4b8bafec03653a340087bc67711dded97b0af96c5f4f4d8 |
| Anteprima | [WebP](anteprime/base.cesira.bound.Battutina-8.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt del giro 6, versione 8 |
| Tentativi scartati | Nessuno; tutte le precedenti versioni conservate. |
| Controllo a 60 px | Figure, bicchiere e piede sulla seduta distinguibili; mano bassa al tavolo, mano sollevata assente; dita minute. |
| Anomalie visive | Abito blu petrolio. Mano centrale e relativo raccordo assenti; avventore di spalle con avambraccio appoggiato al tavolo e una mano visibile, altro braccio coperto. Sergio conserva bicchiere, sigaretta e piede sulla seduta rossa senza spalliera; secondo braccio parzialmente coperto. Nessuna bandiera o scritta evidente. |
| Giudizio del proprietario | ora va bene |

Verifiche del giro 6: originale identico byte per byte al file restituito; anteprima WebP 512 × 512, qualità 80; vista a 60 px esaminata. `git diff --check`, `python scripts/check-rules.py` e controllo dei link nel registro verdi. Nessun rifiuto, rilancio o tentativo scartato. In attesa del giudizio sulla versione 8.

Giudizio del proprietario sulla versione 8 di Tecnica Manipolatoria (27 novembre 2026): «ora va bene». Tutte le carte del lotto hanno un giudizio favorevole; chiusura e decisioni restano alla regia.

## Chiusura del lotto 6

27 novembre 2026. Dopo sei giri di correzione tutte le 22 carte hanno il giudizio favorevole del proprietario; alla rassegna della regia: «Approvo, chiudi» ([D219](../../../set-base-decisioni.md#decisioni-del-proprietario)). Versioni scelte:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| Messo in Conto | `base.cesira.LoMettoInConto` | 3 | [WebP](anteprime/base.cesira.LoMettoInConto-3.webp) |
| Discutiamone in Privato | `base.cesira.bound.NeRiparliamoFuori` | 3 | [WebP](anteprime/base.cesira.bound.NeRiparliamoFuori-3.webp) |
| Tecnica Manipolatoria | `base.cesira.bound.Battutina` | 8 | [WebP](anteprime/base.cesira.bound.Battutina-8.webp) |
| Fare il Vago | `base.cesira.bound.FareIlVago` | 2 | [WebP](anteprime/base.cesira.bound.FareIlVago-2.webp) |
| Opportuna Distrazione | `base.cesira.OhGuardaLa` | 3 | [WebP](anteprime/base.cesira.OhGuardaLa-3.webp) |
| Buon Vecchio Ricatto | `base.cesira.Ricatto` | 1 | [WebP](anteprime/base.cesira.Ricatto.webp) |
| Copione Già Visto | `base.cesira.LoSapevo` | 2 | [WebP](anteprime/base.cesira.LoSapevo-2.webp) |
| Conto Salato | `base.cesira.ContoSalato` | 3 | [WebP](anteprime/base.cesira.ContoSalato-3.webp) |
| Segreto di Pulcinella | `base.cesira.LoSannoTutti` | 3 | [WebP](anteprime/base.cesira.LoSannoTutti-3.webp) |
| Scherzo Oltre il Limite | `base.cesira.Malelingue` | 2 | [WebP](anteprime/base.cesira.Malelingue-2.webp) |
| Fiuto per gli Affari | `base.cesira.LoRivendo` | 1 | [WebP](anteprime/base.cesira.LoRivendo.webp) |
| Prima gli Italiani | `base.rocco.PrimaIo` | 3 | [WebP](anteprime/base.rocco.PrimaIo-3.webp) |
| Rinfrescata Arrogante | `base.rocco.bound.Colpetto` | 2 | [WebP](anteprime/base.rocco.bound.Colpetto-2.webp) |
| Rialziamoci e Partite! | `base.rocco.bound.MiRialzo` | 4 | [WebP](anteprime/base.rocco.bound.MiRialzo-4.webp) |
| (Dis)onore alla Bandiera | `base.rocco.bound.AlzoLaVoce` | 1 | [WebP](anteprime/base.rocco.bound.AlzoLaVoce.webp) |
| Non Mi Hai Fatto Niente | `base.rocco.NeHoPreseDiPeggio` | 3 | [WebP](anteprime/base.rocco.NeHoPreseDiPeggio-3.webp) |
| Nocche Sbucciate | `base.rocco.NoccheSbucciate` | 5 | [WebP](anteprime/base.rocco.NoccheSbucciate-5.webp) |
| Stoico come un Busto di Bronzo | `base.rocco.Incassare` | 1 | [WebP](anteprime/base.rocco.Incassare.webp) |
| E Allora...? | `base.rocco.EAllora` | 3 | [WebP](anteprime/base.rocco.EAllora-3.webp) |
| Craniata Patriottica | `base.rocco.Capocciata` | 2 | [WebP](anteprime/base.rocco.Capocciata-2.webp) |
| La Storia la Scrivono i Vincitori | `base.rocco.TeLoSpiegoIo` | 3 | [WebP](anteprime/base.rocco.TeLoSpiegoIo-3.webp) |
| Testa Dura | `base.rocco.TestaDura` | 2 | [WebP](anteprime/base.rocco.TestaDura-2.webp) |

Originali scelti verificati presenti in `originali/`, fuori da git; anteprime 512×512 WebP qualità 80. Note della regia per la passata di omogeneità (D206): il tatuaggio a punto interrogativo di Duccio cambia lato e verso del collo da una carta all’altra; Duccio ha spesso braccia muscolose, mentre la guida lo vuole molle; in (Dis)onore alla Bandiera 1 il tricolore si legge più di quanto chiedesse la nota, accettato dal proprietario con la versione. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.


## Lotto 7 — Azioni generiche

[Prompt letterali](lotto-07-generiche.md), commit `ec76c12`, verificati invariati. Ventiquattro generazioni in ordine, una per prompt, con i due allegati indicati e impronte verificate; nessun rifiuto, rilancio o tentativo scartato. Modello e riscrittura non esposti. Prompt senza delimitatori né ritorno finale, SHA-256 su UTF-8 con ritorni LF. Originali copiati byte per byte fuori da git; anteprime WebP 512 × 512, qualità 80. [Pagina di giudizio](giudizio-lotto-07.html). Sandbox non inizializzabile: letture, copie e verifiche tramite escalation.

### GABBIANO, DUNQUE VOLIAMOTI

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SeagullFly` |
| promptSha256 | `ba1104fcddc62727d02ce637115b308d2fcb1e0d810fc2e6c39a25f89853d1b6` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.SeagullFly.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-03430d38-7797-4437-8550-1eba333e1e20.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3010982 / `89e410f7183aa8dc85ea4fc529fd2c0bd73eed6eca1edc2a38b2d6bf8ac6331f` |
| Anteprima | [WebP](anteprime/bruiser.SeagullFly.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 1, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Spazienzio e figura lanciata leggibili; mani minute. |
| Anomalie visive | Tre figure, volti avversari nascosti; possibile cappuccio abbassato sull'avversario in basso. Arti parzialmente coperti; mani visibili. |
| Giudizio del proprietario | le altre che non ho menzionato vanno bene |

### ORMALE GUARIAMOTI

| Campo | Valore |
|---|---|
| bindingName | `bruiser.HealingBlow` |
| promptSha256 | `31ebf404af3b4b60d6e46b95eceb657e3f9039920ec8c6910a871b03b2f6ae28` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.HealingBlow.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-9d635e49-897b-4556-8af1-388133b4c812.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2998503 / `e883e9236499c89feea9783ff9a05ec97b498d91497576987dfd66098ee76213` |
| Anteprima | [WebP](anteprime/bruiser.HealingBlow.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 2, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Pugno e rinculo leggibili; nuvola distinta, mani minute. |
| Anomalie visive | Avversario di spalle, volto nascosto; possibile cappuccio abbassato. Due braccia per figura visibili in parte; nuvola presso la bocca. |
| Giudizio del proprietario | guariamoti: rendiamo più chiaro che l'avventore sta espellendo la tossicità e altre malattie in seguito al pugno estremamente violento di spazienzio |

### AMMALIAMOTI DI BOTTE

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SickeningBlow` |
| promptSha256 | `fa5ee970b22086eca0d9fc167712bef04785f1f13a98c5071e388db8ad01090d` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.SickeningBlow.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-0a12ccde-6eee-4815-86df-ddcf21c66737.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2964296 / `ae974fa36f2540c53c986a21b47b815324731eca926955163d239abc1fcabe92` |
| Anteprima | [WebP](anteprime/bruiser.SickeningBlow.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 3, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Pugno e corpo ripiegato leggibili; mano verde minuta. |
| Anomalie visive | Avversario volto in ombra, possibile cappuccio abbassato; arti in parte coperti, pugno a contatto col ventre. |
| Giudizio del proprietario | ammaliamoti di botte: non mi piace, facciamola diversa. invece del pugno facciamo dare a spazienzio una bella ginocchiata all'avventore, così forte da farlo ammalare |

### STORDIAMOTI HO DETTO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.StunningBlow` |
| promptSha256 | `35a9d0ca88029e79f304dd727368c156ea8b747e40a360c80721aee4a5d8dc76` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.StunningBlow.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-ff7e9a82-90e2-425c-b8a6-6347883fe4e3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2971280 / `2d78a3111ab1031268f5bfbd4f2168c8ef5af5c137359f02b877f4c31daf87ab` |
| Anteprima | [WebP](anteprime/bruiser.StunningBlow.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 4, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Schiaffo e rinculo leggibili; spirale minuta. |
| Anomalie visive | Avversario di spalle senza volto riconoscibile; colletto visibile, mani e braccia distinguibili. |
| Giudizio del proprietario | stordiamoti: non va bene, la mano è al contrario. facciamola diversa, facciamo prendere a spazienzio l'avventore per i piedi e facciamoglielo battere in terra |

### PERMESSO SCUSA PUOI SMETTERLA

| Campo | Valore |
|---|---|
| bindingName | `bruiser.BadEducation` |
| promptSha256 | `2bf5242185093044bd4328f3dfe6cd87badf82b2a3ca44ad9d5d02075948b735` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.BadEducation.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-b206be2c-d36a-4aec-a4ef-a266602fd11a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3034269 / `165789b8b4c403f02d314d297024c67c1449dca38bdb59129c634acedaaae7b0` |
| Anteprima | [WebP](anteprime/bruiser.BadEducation.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 5, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Strappo e due figure leggibili; maniche minute. |
| Anomalie visive | Volto avversario nascosto; giacca con due maniche rovesciate, braccia distinte; nessun cappuccio evidente. |
| Giudizio del proprietario | permesso scusa: la camicia dell'avventore è fatta in modo innaturale, ha troppe maniche. facciamo che spazienzio prende l'avventore per il colletto senza spogliarlo |

### GENTILE IL TUO CAREZZO

| Campo | Valore |
|---|---|
| bindingName | `bruiser.CantFeelAnything` |
| promptSha256 | `a2a3f4e03129e39f170154832ea5a516f8c3dc1f3c4fd3ff08d7f6873aa98216` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.CantFeelAnything.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-3935b92a-3023-4031-bff0-6a6032237cde.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3212391 / `4dbff3b4f16637221a45c68a4167c3765f6684dc290344e1b0d39916f8fbbefd` |
| Anteprima | [WebP](anteprime/bruiser.CantFeelAnything.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 6, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Pugno sul viso e figura seduta leggibili. |
| Anomalie visive | Avversario di spalle con possibile cappuccio abbassato; sgabello piccolo rispetto a Spazienzio; arti parzialmente fuori campo. |
| Giudizio del proprietario | le altre che non ho menzionato vanno bene |

### Svegliaaah!

| Campo | Valore |
|---|---|
| bindingName | `base.com.AcquaInFaccia` |
| promptSha256 | `6bb1e4e45c2c69f5d221b6d80a407d616881dca0ff0880ca9c1da7aaf82ba4b5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.AcquaInFaccia.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-e9e59beb-1ede-41d6-9764-405be91683ff.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3068573 / `1494e17ea9e1a91284f088119fa735df2f8e3591293602740b4e2082c1f3ec85` |
| Anteprima | [WebP](anteprime/base.com.AcquaInFaccia.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 7, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mara, bicchiere e spruzzo leggibili; dita minute. |
| Anomalie visive | Cappuccio di Mara abbassato; viso dell'avventrice parzialmente visibile sotto lo spruzzo. Bicchiere coerente; mani visibili. |
| Giudizio del proprietario | svegliah: la mano di mara che regge il casco di alluminio è di troppo, e il bicchiere è troppo targo. inoltre, mara dovrebbe essere più arrabbiata |

### Estasi da Coca Etilene

| Campo | Valore |
|---|---|
| bindingName | `base.com.EstasiDaCocaEtilene` |
| promptSha256 | `35a7a8061c47755f7906d26585bf6833f5c791b3fb8ddc21bca334b1bc34af25` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.EstasiDaCocaEtilene.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-6693260f-b489-49f6-a817-1682b546d8dd.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2854973 / `29acbf987cbf531951612a13f196d5ac12af3dc53e56db76e507f78800d8d0e0` |
| Anteprima | [WebP](anteprime/base.com.EstasiDaCocaEtilene.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 8, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Celestina e pugno leggibili; bicchieri minuti. |
| Anomalie visive | Avversario di spalle, volto nascosto; nessun cappuccio evidente. Arti visibili, bicchieri sul bancone. |
| Giudizio del proprietario | estasi: celestina dovrebbe avere una faccia più spiritata, completamente assatanata ed essere un po' con le vene in rilievo. inoltre, l'avventore è girato strano e l'azione dovrebbe apparire più violenta |

### Ce l'Hai Due Spicci?

| Campo | Valore |
|---|---|
| bindingName | `base.com.BeggingMoney` |
| promptSha256 | `38eb69bed5a775ba79a88ab255e7ea758253469d9b6422b515039a6556689013` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.BeggingMoney.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-4090caa7-a221-442e-8e68-18951a4f2188.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2676644 / `5d761b66e5f2035b6b3ed0a35106734a9e52140f02cfb5e50ac1514e671e06a5` |
| Anteprima | [WebP](anteprime/base.com.BeggingMoney.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 9, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Celestina e due bicchieri distinguibili; mani minute. |
| Anomalie visive | Avventore in ombra con possibile cappuccio abbassato; bicchieri di forma simile, mani visibili. |
| Giudizio del proprietario | due spicci: celestina dovrebbe essere un po' rannicchiata e avere un'espressione di finta miseria |

### Due Dita in Gola

| Campo | Valore |
|---|---|
| bindingName | `base.com.DueDitaInGola` |
| promptSha256 | `54cd4ee95e38b36d4f94dcdcc7a0a630eff19629250fa725bd19a8c88c473aa3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.DueDitaInGola.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-2b154337-2a77-49cc-aeaf-918494c5fefa.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3063990 / `d5af6b55177ecee05ff74859d872ff034381041d717ae34baedc92bfa662691d` |
| Anteprima | [WebP](anteprime/base.com.DueDitaInGola.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 10, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Piera e lavandino leggibili; espressione minuta. |
| Anomalie visive | Due braccia e mani appoggiate al lavandino; oggetto riconoscibile, nessun cappuccio o altro volto. |
| Giudizio del proprietario | le altre che non ho menzionato vanno bene |

### Riprendere Fiato

| Campo | Valore |
|---|---|
| bindingName | `base.com.SecondoFiato` |
| promptSha256 | `f3f85667f82c37b4803d8779018f0647064148b2e3fd09e73458016facf479f0` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.SecondoFiato.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-f3f39c8f-5f02-47ab-b3de-d58a7785bca3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2851586 / `825da41e3582b533fd8cf1aa7237c38dde83647ce7f85d346ae526a594747c40` |
| Anteprima | [WebP](anteprime/base.com.SecondoFiato.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 11, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Beppe inginocchiato leggibile; mani minute. |
| Anomalie visive | Due braccia aperte; maglietta con disegno e segni simili a scritte. Nessun altro volto o cappuccio visibile. |
| Giudizio del proprietario | riprendere fiato: beppe dovrebbe avere una mano sui fianchi e una sul ginocchio. sta riprendendo fiato, non prendendosi gli applausi del pubblico |

### Fasciatura d'Emergenza

| Campo | Valore |
|---|---|
| bindingName | `base.com.FasciaturaColFazzolettaccio` |
| promptSha256 | `523cd6a92d228bc6d328bcda042b4b4fb29d956fa7d6614453d669b3a24a832b` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.FasciaturaColFazzolettaccio.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-8c23cc22-fc03-4dfb-8d86-2643c11e2f33.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2862632 / `8e0a2657daaba08d8afcbc2144b948be350a1af3a84c5b40fc8a4e363162f600` |
| Anteprima | [WebP](anteprime/base.com.FasciaturaColFazzolettaccio.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 12, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Duccio e fasciatura leggibili; nodo minuto. |
| Anomalie visive | Il braccio fasciato termina senza mano visibile; altra mano tira il tessuto. Cocktail riconoscibile; nessun cappuccio. |
| Giudizio del proprietario | fasciatura: a duccio manca tutto l'avambraccio e la mano sinistra |

### Sgambetto

| Campo | Valore |
|---|---|
| bindingName | `base.com.Sgambetto` |
| promptSha256 | `0ec2df3ed64877fee0c9fc0430d59433ecb2ef477140cebe8d708dba6801cf64` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.Sgambetto.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-bb630b81-7732-4dc3-93d5-fec67150d881.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2862899 / `4ff10d3997dfd3b79672f5b068319d0eb7700c09e1d5e5af3ecd10bf37a4eae2` |
| Anteprima | [WebP](anteprime/base.com.Sgambetto.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 13, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sergio e figura che cade leggibili; piede minuto. |
| Anomalie visive | Avventore di spalle, mani protese; due braccia di Sergio, sigaretta e bicchiere riconoscibili. Nessun cappuccio evidente. |
| Giudizio del proprietario | le altre che non ho menzionato vanno bene |

### Mano Lesta

| Campo | Valore |
|---|---|
| bindingName | `base.com.ManoLesta` |
| promptSha256 | `a3533abc19db94f2375bada3c6fc42e2a034d80535acaa3d176788a1d010efea` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.ManoLesta.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-24e2e0bb-9099-466d-a7c1-551d47b8620b.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2946662 / `044cc5295274be07bd07754e075f7c11b8d83f7bcbcadea1d4924db452b1e021` |
| Anteprima | [WebP](anteprime/base.com.ManoLesta.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 14, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e stretta leggibili; dita minute. |
| Anomalie visive | Sergio con mano sulla spalla; mani sovrapposte nella stretta, volto avventore nascosto; nessun cappuccio evidente. |
| Giudizio del proprietario | mano lesta: la mano di sergio sulla spalla dell'avventore gli passa attraverso al collo, mettiamola da un'altra parte, ad esempio facendogli pluckare un capello all'avventore |

### Afferrare

| Campo | Valore |
|---|---|
| bindingName | `com.Grab` |
| promptSha256 | `0ffea50286dc31c5f4784775ff3804bc9c2111ff9447d63e6471f01278245337` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/com.Grab.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-5be65f83-86ab-4280-a6e6-e4703371247f.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2722426 / `df167cbadf670897ec0f25fc5cb85137e20be03aeea2629c08d71bddec250c81` |
| Anteprima | [WebP](anteprime/com.Grab.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 15, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mano e bottiglietta leggibili; bicchieri minuti. |
| Anomalie visive | Una mano in primo piano; bottiglietta con piccolo rettangolo bianco, bicchieri riconoscibili. Nessun volto o cappuccio; nessuna copia evidente di card.png. |
| Giudizio del proprietario | afferrare: non ci siamo, la mano ha due pollici e la bottiglia è storta. anche i bicchieri sono fatti male |

### Furto con Destrezza

| Campo | Valore |
|---|---|
| bindingName | `com.Steal` |
| promptSha256 | `7ebb7cd0e1321e750485006949e298f96252ef6043c1b235c937ecc0883716a0` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/com.Steal.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-4bf1a3ff-3f4f-462e-9bd6-d0822d3619fc.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2912388 / `6fe6b1aef87df7031423cf025dbe4d4b1786a3d4eabfc9fd64c73a42bd7344f1` |
| Anteprima | [WebP](anteprime/com.Steal.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 16, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mano e bicchierino distinguibili; gesto minuto. |
| Anomalie visive | Una mano verso il bicchierino, figura di spalle senza volto; nessun cappuccio evidente. Non si notano somiglianze ai sette né copie evidenti di card.png. |
| Giudizio del proprietario | furto: la mano è strana e non c'è nesuna destrezza nel rubare a uno che è di spalle |

### Scatto Repentino

| Campo | Valore |
|---|---|
| bindingName | `base.com.ShuffleFeet` |
| promptSha256 | `bed66311718f9109c0a6e54568b35daaf4066e393700d9b3ba9d60137ae9ecc9` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.ShuffleFeet.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-ecece15e-9835-4f9e-9345-c7f059412804.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3020634 / `b46fbccfea2fe7f522a47fad1a4517ff803b45e7605998af7c9e6ab08dd640ff` |
| Anteprima | [WebP](anteprime/base.com.ShuffleFeet.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 17, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure basse distinguibili; azione poco chiara. |
| Anomalie visive | Due mani per figura visibili, una tiene un cappello, l'altra un bicchiere; volti nascosti. Nessun cappuccio evidente o somiglianza ai sette; nessuna copia evidente di card.png. |
| Giudizio del proprietario | le altre che non ho menzionato vanno bene |

### Foratone da 28

| Campo | Valore |
|---|---|
| bindingName | `base.com.MattoneDelCantiere` |
| promptSha256 | `ae1474c418dc0705c5237f772fbf7473988d042ec27d543c8eca6bb6011c4374` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.MattoneDelCantiere.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-df51d7ef-c599-41bc-80b3-4b8051d14cf4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2946992 / `7b62b4019d83ed7d2df1c7cb9cd11e51a87384c8080756b59f90cf7aa95de5cd` |
| Anteprima | [WebP](anteprime/base.com.MattoneDelCantiere.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 18, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mattone e figura che si ripara leggibili; dita minute. |
| Anomalie visive | Mattone forato riconoscibile; volti nascosti, braccia parzialmente sovrapposte. Nessun cappuccio evidente o somiglianza ai sette; nessuna copia evidente di card.png. |
| Giudizio del proprietario | foratone: l'avventore che lancia il marrone è al contrario, lo sta lanciando nella direzione opposta a dove sta volando. mettiamoci beppe invece dell'avventore random e giriamolo dalla parte giusta, con le proporzioni adatte |

### Estrema Fretta di Alcolizzarsi

| Campo | Valore |
|---|---|
| bindingName | `base.com.RincorsaDalMarciapiede` |
| promptSha256 | `6be8c5f85058b278ce4259a78ddcb97005df523505252db97b274dd96f8741ea` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.RincorsaDalMarciapiede.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-774f3db5-ee28-446a-9c12-7b90a23dfe63.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3045476 / `93a0dedff64cd7e47568e6f259283b802dc29e3a1a91e9eee2c45ca868728430` |
| Anteprima | [WebP](anteprime/base.com.RincorsaDalMarciapiede.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 19, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e porta leggibili; direzione del movimento ambigua. |
| Anomalie visive | Volti nascosti, arti parzialmente sovrapposti; porta riconoscibile. Nessun cappuccio evidente o somiglianza ai sette; nessuna copia evidente di card.png. |
| Giudizio del proprietario | estrema fretta: non ha senso, da fuori devono correre dentro, non il contrario. invece di due avventori random mettiamo piera e un avventore, che si accapigliano per entrare nel Serraglio |

### Tecnica del Carapace Mentale

| Campo | Valore |
|---|---|
| bindingName | `base.com.TartarugaSulMarciapiede` |
| promptSha256 | `a52e40d7055826df63442df460036c7c22a92153d372f7a0ca35ef71015eefee` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s1-esterno.webp`: `19f020fe6689b2de7261dfe7c1bcff9608a6509539c7fb5ab18363a85687a1d6`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.TartarugaSulMarciapiede.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-54b738fc-f1fd-4ccc-a367-ac972ced533d.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2866619 / `913d591753627d4b1634e7a711d1e3465d0a81ea580987a60d46b09efc64f4f5` |
| Anteprima | [WebP](anteprime/base.com.TartarugaSulMarciapiede.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 20, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Figura raccolta e scarpa leggibili; mani minute. |
| Anomalie visive | Due braccia sul capo, avversario tagliato ai bordi; volti nascosti. Nessun cappuccio evidente o somiglianza ai sette; nessuna copia evidente di card.png. |
| Giudizio del proprietario | le altre che non ho menzionato vanno bene |

### Denti Stretti

| Campo | Valore |
|---|---|
| bindingName | `base.com.DentiStretti` |
| promptSha256 | `369572377f8d80ef782a48d6e792334138e979bdc5ce562b4c514c22f3c66ece` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.DentiStretti.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-63e9cc98-f51b-4691-9b67-f1d59ca4d688.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3355205 / `1e2b1251d5d7dc143d3dba76034381e2826aad7b8e8c94e19afec7c989aaf761` |
| Anteprima | [WebP](anteprime/base.com.DentiStretti.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 21, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bocca e denti leggibili; goccia minuta. |
| Anomalie visive | Solo parte inferiore del viso, senza occhi; arti non inquadrati. Nessun cappuccio o somiglianza identificabile; nessuna copia evidente di card.png. |
| Giudizio del proprietario | le altre che non ho menzionato vanno bene |

### Sputo nel Posacenere

| Campo | Valore |
|---|---|
| bindingName | `base.com.SputoDaPosacenere` |
| promptSha256 | `f0a366b1e5961f1ad086054c7ae0e9b4415d9654d52f332860aabff438cb0e59` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.SputoDaPosacenere.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-768b5216-ed83-4a3d-b64d-df4aabd50c70.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3108520 / `545a8cec05d8a49bcdb70f2be177369bfeb25d4367adb6976789927929c00f7c` |
| Anteprima | [WebP](anteprime/base.com.SputoDaPosacenere.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 22, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Due figure e getto leggibili; mozziconi minuti. |
| Anomalie visive | Posacenere e getto riconoscibili, mani visibili; volti nascosti. Nessun cappuccio evidente o somiglianza ai sette; nessuna copia evidente di card.png. |
| Giudizio del proprietario | sputo nel posacenere: l'avventore che subisce il posacenere ha due mani destre e la testa al contrario: facciamolo meglio |

### Spintone

| Campo | Valore |
|---|---|
| bindingName | `base.com.Spintone` |
| promptSha256 | `e3d1dff292f9a301a21b8fc7cd8322db1155c1c0f2b125080208e5843e75d52a` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.Spintone.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-ed97133c-1f89-455e-8cec-432f22490fc0.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3096108 / `4cfc2f92b54b181c4dcaffdc2fa8f2a71c4ec1b8568b873bd598e31719b9f9a6` |
| Anteprima | [WebP](anteprime/base.com.Spintone.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 23, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Spinta e caduta leggibili; bicchieri minuti. |
| Anomalie visive | Due mani spingono da fuori campo; avventore di spalle, bicchieri riconoscibili. Nessun cappuccio evidente o somiglianza ai sette; nessuna copia evidente di card.png. |
| Giudizio del proprietario | spintone: brutta, rifacciamola con la gente meno storta e con le mani che spingono giuste |

### Coccio di Bottiglia

| Campo | Valore |
|---|---|
| bindingName | `base.com.CoccioDiBottiglia` |
| promptSha256 | `1b29a99899cc12cdab9ebe65ba466caf18e757147e2f5e9f242bcca391d5d7fb` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.CoccioDiBottiglia.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-9de66bd6-b858-48fa-a6f5-2948cb13e727.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2969176 / `3c55cff7e6752e28d6476bcbdf338d68b3e9ded795751bd31ee38a400bcac3a9` |
| Anteprima | [WebP](anteprime/base.com.CoccioDiBottiglia.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 24, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Mano e bottiglia marrone leggibili; frammenti minuti. |
| Anomalie visive | Una mano impugna una bottiglia apparentemente rotta a entrambe le estremità; volto nascosto. Nessun cappuccio evidente o somiglianza ai sette; nessuna copia evidente di card.png. |
| Giudizio del proprietario | coccio di bottiglia: la bottiglia è fatta male, rendiamola credibile |

### Giudizio del proprietario e primo giro di correzioni — 30 novembre 2026

Il proprietario ha giudicato le versioni iniziali con le parole riportate nelle rispettive tabelle. Le sette carte non menzionate sono approvate con «le altre che non ho menzionato vanno bene». Seguono i prompt letterali preventivi, uno per carta; le versioni iniziali restano conservate. Le correzioni locali usano soltanto l’originale della carta; le due nuove scene con Beppe e Piera aggiungono il rispettivo identikit.

#### bruiser.HealingBlow — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/bruiser.HealingBlow.png`: `e883e9236499c89feea9783ff9a05ec97b498d91497576987dfd66098ee76213`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Make the violent impact of Spazienzio's punch unmistakable and make the struck patron visibly expel toxicity and illness as a pale sickly grey-green cloud from his mouth, using clear stylized comic shapes; no blood or text. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### bruiser.SickeningBlow — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/bruiser.SickeningBlow.png`: `ae974fa36f2540c53c986a21b47b815324731eca926955163d239abc1fcabe92`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Replace the punch with Spazienzio driving a powerful knee into the patron's stomach. Show a clear forceful impact and the patron folding over, visibly sickly green. Show both figures' legs and arms coherently. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### bruiser.StunningBlow — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/bruiser.StunningBlow.png`: `2d78a3111ab1031268f5bfbd4f2168c8ef5af5c137359f02b877f4c31daf87ab`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Replace the slap with Spazienzio firmly gripping the patron by both feet and smashing him down onto the floor in one clear violent motion. Make both grips, limbs and impact physically coherent; no blood. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### bruiser.BadEducation — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/bruiser.BadEducation.png`: `165789b8b4c403f02d314d297024c67c1449dca38bdb59129c634acedaaae7b0`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Replace the torn garment and excess sleeves: Spazienzio grabs the clothed patron by the collar and pulls him forcefully, without removing clothing. The patron wears one coherent shirt with exactly two sleeves and two arms. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.AcquaInFaccia — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.AcquaInFaccia.png`: `1494e17ea9e1a91284f088119fa735df2f8e3591293602740b4e2082c1f3ec85`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Remove Mara's extra hand and the aluminium helmet; give Mara exactly two coherent arms and hands, with one hand naturally holding a narrower ordinary drinking glass. Make her face visibly angrier while keeping the water splash and her identity. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.EstasiDaCocaEtilene — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.EstasiDaCocaEtilene.png`: `29acbf987cbf531951612a13f196d5ac12af3dc53e56db76e507f78800d8d0e0`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Give Celestina a possessed, wildly frenzied expression with subtly raised veins; make the blow look substantially more violent. Reorient the patron into a physically plausible pose reacting to the impact, with coherent limbs and a concealed face. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.BeggingMoney — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.BeggingMoney.png`: `5d761b66e5f2035b6b3ed0a35106734a9e52140f02cfb5e50ac1514e671e06a5`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Pose Celestina slightly hunched and curled in, wearing an exaggerated expression of feigned misery while asking the patron. Preserve the two matching glasses, her identity and coherent hands. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.SecondoFiato — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.SecondoFiato.png`: `825da41e3582b533fd8cf1aa7237c38dde83647ce7f85d346ae526a594747c40`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Replace Beppe's arms-out pose with one hand resting on his hip and the other on his knee; he is catching his breath after exertion. Give him exactly two natural arms and hands. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.FasciaturaColFazzolettaccio — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.FasciaturaColFazzolettaccio.png`: `8e0a2657daaba08d8afcbc2144b948be350a1af3a84c5b40fc8a4e363162f600`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Restore Duccio's complete left forearm and left hand, naturally connected at the elbow and wrist. Keep the bandage action legible with exactly two coherent arms and hands. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.ManoLesta — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.ManoLesta.png`: `044cc5295274be07bd07754e075f7c11b8d83f7bcbcadea1d4924db452b1e021`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Move Sergio's hand off the patron's shoulder and neck: have him delicately pluck a single hair from the patron's head with that hand while the other hand shakes the patron's hand. Make both arms and hands connect naturally, with no intersecting neck. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### com.Grab — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/com.Grab.png`: `df167cbadf670897ec0f25fc5cb85137e20be03aeea2629c08d71bddec250c81`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Redraw the grabbing hand with one thumb and four fingers gripping a single straight, physically coherent small bottle; redraw each glass with a single believable rim, walls and base. Keep the clear grabbing action. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### com.Steal — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/com.Steal.png`: `6fe6b1aef87df7031423cf025dbe4d4b1786a3d4eabfc9fd64c73a42bd7344f1`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Redraw the hand with anatomically coherent fingers and make the theft visibly dexterous: the patron faces partly toward the glass while the other hand stealthily slips the small grappa glass away without being noticed. Keep the patron anonymous. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.MattoneDelCantiere — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.MattoneDelCantiere.png`: `7b62b4019d83ed7d2df1c7cb9cd11e51a87384c8080756b59f90cf7aa95de5cd`; 2. `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Replace the thrower with Beppe from attachment 2, preserving his face, beard, bun, build and work overalls. Turn his body toward the airborne brick and make his throwing arm follow through in the same direction as the brick's flight toward the ducking patron. Keep body proportions and both figures' limbs physically plausible. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.RincorsaDalMarciapiede — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.RincorsaDalMarciapiede.png`: `93a0dedff64cd7e47568e6f259283b802dc29e3a1a91e9eee2c45ca868728430`; 2. `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Replace the two generic figures with Piera from attachment 2 and one anonymous patron jostling each other to rush from the street through the doorway into the Serraglio. Make the direction from outside to inside unmistakable; preserve Piera's face, build and black clothing, with coherent hands and limbs. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.SputoDaPosacenere — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.SputoDaPosacenere.png`: `545a8cec05d8a49bcdb70f2be177369bfeb25d4367adb6976789927929c00f7c`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Correct the recipient's head orientation and anatomy: the head connects naturally to the neck and faces away from the thrown ash; give the recipient one left and one right hand, each connected to its own arm. Preserve the clear ashtray splash. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.Spintone — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.Spintone.png`: `4cfc2f92b54b181c4dcaffdc2fa8f2a71c4ec1b8568b873bd598e31719b9f9a6`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Recompose the shove with anatomically plausible figures and an unmistakable two-handed push into the patron's upper body. The two pushing hands have correct left and right anatomy, connect naturally to their arms, and the patron falls into the tipping table. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### base.com.CoccioDiBottiglia — versione 2

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.CoccioDiBottiglia.png`: `3c55cff7e6752e28d6476bcbdf338d68b3e9ded795751bd31ee38a400bcac3a9`.

~~~text
Edit attachment 1, the existing Botte Micidiali card illustration, to apply this correction. Preserve its square full-bleed hand-inked European comic style, restrained palette, dive-bar setting and readable composition; preserve existing character identity unless the correction changes the subject. Redraw the brown glass bottle as one physically credible object: the hand grips its intact neck and the bottom shatters against the counter edge, leaving a coherent jagged lower break with shards flying away. One thumb and four fingers form a natural grip. All visible anatomy and object shapes must be physically coherent; anonymous patrons have no recognizable faces and no figure wears a hood. No text, lettering, logos, frames, borders or watermarks.
~~~

#### Risultati del primo giro — Lotto 7

Prompt preventivi committati in `92611d7`. Sedici immagini generate, un rifiuto; nessun rilancio. Modello e riscrittura non esposti. Originali copiati byte per byte fuori da git; anteprime 512 px WebP qualità 80.

##### `bruiser.HealingBlow` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `bruiser.HealingBlow` |
| promptSha256 | `d8763d7b3000adde06405d8a06a8350c12fb45a81de33cc5752fb432988d9c47` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.HealingBlow-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-502d9a58-f0a0-451c-a83b-f15fb059c3b6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3196342 / `384cd2063a210e9878bcb6c81f3f82a6baf480eb1122a6e03fc730225ca15c5b` |
| Anteprima | [WebP](anteprime/bruiser.HealingBlow-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Pugno e nube leggibili; volto avversario visibile. |
| Giudizio del proprietario | le altre vanno bene |

##### `bruiser.SickeningBlow` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `bruiser.SickeningBlow` |
| promptSha256 | `7ac1746d42f338e5a79ef3af3fb2b4f17e4291fa417afb6622e7970936c80f7f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.SickeningBlow-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-c82937fc-c2cf-4f29-9d41-c0dea2e4f460.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2943658 / `53d3a2bc0d10c25e08ed6f176ff26880ecad7acd5974004a2543ca02bfab6113` |
| Anteprima | [WebP](anteprime/bruiser.SickeningBlow-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Ginocchiata leggibile; avventore verde, Spazienzio con scarpe. |
| Giudizio del proprietario | le altre vanno bene |

##### `bruiser.StunningBlow` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `bruiser.StunningBlow` |
| promptSha256 | `b2b64fe1a80b1dc4b7f09dfcb51674536860517f9b2f6328cd44456fdc059715` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| Esito | Richiesta rifiutata dal sistema di sicurezza per violenza; ID `df3a16c9-3783-4d8e-8758-3e6792acd2ec`. Nessun rilancio. |
| Giudizio del proprietario | In attesa di nuova indicazione. |

##### `bruiser.BadEducation` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `bruiser.BadEducation` |
| promptSha256 | `75ac943ccb107fd700be0193608247501d559831f038324af074d75dd1744792` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.BadEducation-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-9c6e4e07-c907-423b-8a9f-0e718c01e2d3.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2898336 / `a3c45fce40d78b017a1ec4426eea0def34d358331d27a4fa5de086622ce34beb` |
| Anteprima | [WebP](anteprime/bruiser.BadEducation-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Presa al colletto leggibile; due maniche. |
| Giudizio del proprietario | le altre vanno bene |

##### `base.com.AcquaInFaccia` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.AcquaInFaccia` |
| promptSha256 | `111819bf7bda391eb0ec329e377d1322670f42c4e0c1cadc58240c838a83eed7` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.AcquaInFaccia-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-c4fbcd8f-2e8b-40ad-9867-2f54f7f0e1a1.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2953564 / `1f5e3ad10daceca1dea87e9f3d4bed53a01f59ac33dd612027db9a97116559dc` |
| Anteprima | [WebP](anteprime/base.com.AcquaInFaccia-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mara e spruzzo leggibili; casco assente. |
| Giudizio del proprietario | svegliah: ancora non va bene c'è il braccio di troppo e il bicchiere anche se è orientato giusto, spruzza l'acqua d aun lato e non dalla sua apertura. inoltre, l'avventrice che si prende l'acuqa non ha la faccia |

##### `base.com.EstasiDaCocaEtilene` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.EstasiDaCocaEtilene` |
| promptSha256 | `b394b6e155ad54a684f52981a74c5548c49019d81626deb3ea136c808cbd9233` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.EstasiDaCocaEtilene-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-d5db9add-7831-4210-ab52-aad09f9a3582.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2838141 / `3bcd013283342b32b39138b844605d3827143bb0673714dbea0024c5249b000a` |
| Anteprima | [WebP](anteprime/base.com.EstasiDaCocaEtilene-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Pugno leggibile; avversario molto piegato. |
| Giudizio del proprietario | le altre vanno bene |

##### `base.com.BeggingMoney` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.BeggingMoney` |
| promptSha256 | `232943e6d25e3c665da7e1fe010dfc170e4c85d4070ba05f5971ef6b5c051818` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.BeggingMoney-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-9d1e4fa4-01e2-430c-a6ab-e5d038de23b9.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2673737 / `a0eb4f676fe0ec870bc3e50401e7a65274b87f88b9f9a7efce4a9a2d457267fe` |
| Anteprima | [WebP](anteprime/base.com.BeggingMoney-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Celestina rannicchiata, bicchieri distinguibili. |
| Giudizio del proprietario | le altre vanno bene |

##### `base.com.SecondoFiato` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.SecondoFiato` |
| promptSha256 | `8430465263de19a46098a75ac7a6557710a160b7c372bed1e31edcec489da864` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.SecondoFiato-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-21ee3663-b4e0-4792-82ca-46b9b2a1f3be.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2804156 / `54b3624e1ee31700e72c3c924255a6adfe2b013ae6b6522d0f1cf327b88fc59c` |
| Anteprima | [WebP](anteprime/base.com.SecondoFiato-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Beppe con mano al fianco e sul ginocchio. |
| Giudizio del proprietario | le altre vanno bene |

##### `base.com.FasciaturaColFazzolettaccio` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.FasciaturaColFazzolettaccio` |
| promptSha256 | `1fab70a0842dda712da67d1725cf65c77956c427528e0e58f49bd1c158200370` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.FasciaturaColFazzolettaccio-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-326e7f64-517f-41c9-93ea-3429be2e4802.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2820732 / `48e450777247bd1130c6ce580de153e38cd0dc35023355722b57860f0d075d2e` |
| Anteprima | [WebP](anteprime/base.com.FasciaturaColFazzolettaccio-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Fasciatura e due mani visibili; raccordo del braccio sovrapposto. |
| Giudizio del proprietario | le altre vanno bene |

##### `base.com.ManoLesta` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.ManoLesta` |
| promptSha256 | `caf05a506e533defc3a66381298ba9a8648254d96b1d893c430f68a4db5bd208` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.ManoLesta-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-bd759274-ce4b-4bec-8829-4f68b2c03f77.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2766022 / `f2a2f012e0715e537889ce2a2c0b6bd089341823978a9f04bad202eb05c26ce7` |
| Anteprima | [WebP](anteprime/base.com.ManoLesta-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Stretta e mano alzata leggibili; capello minuto. |
| Giudizio del proprietario | le altre vanno bene |

##### `com.Grab` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `com.Grab` |
| promptSha256 | `ab912dd30fc7d253eb8e24e3704e6f6d3da7a11b83537a0bad49c5a69f4280d7` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/com.Grab-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-cd1e0991-e1e6-4cf5-b155-2d03b4bddcee.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2726960 / `e8bf19591d3cdb3b67e9f1df303b35960c24b846251d17ab07afc9217394236c` |
| Anteprima | [WebP](anteprime/com.Grab-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mano e bottiglia leggibili; bicchieri minuti. |
| Giudizio del proprietario | afferrare: non mi piace, la bottiglia è troppo piccola e i bicchieri sul tavolo sono storti. facciamo un'altra scena, una mano che si protende per afferrare una delle bottiglie sugli scaffali dietro il bancone |

##### `com.Steal` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `com.Steal` |
| promptSha256 | `199e2bef2ea98252bbba6e14162561f68ca327040ce4160f82b1153c5af2e1ad` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/com.Steal-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-b3c3597d-f5d6-48ae-8f98-26373c22701a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2811729 / `e1a7662215ab768ba23417fa5032c84a8514bd25f460ffdaa62419399badf8ca` |
| Anteprima | [WebP](anteprime/com.Steal-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mano e bicchierino leggibili; avventore ancora di spalle. |
| Giudizio del proprietario | furto: non mi piace ancora, l'avventore che subisce il furto è di spalle e non c'è alcuna destrezza. facciamo un'altra scena, facciamo sergio che ruba un drink a un avventore mentre questo è distratto |

##### `base.com.MattoneDelCantiere` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.MattoneDelCantiere` |
| promptSha256 | `ae609e6c07d0bcfe986f451de4adb3e9f061f7ec36c57189b5b61de3c57d9c2f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.MattoneDelCantiere-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-8a052b3b-4151-496e-b4a8-b7b823bfec72.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3062690 / `e0fe46498420f0356fd24304c49bb6c082bdfc13145051cd6fc20da69c0e6a18` |
| Anteprima | [WebP](anteprime/base.com.MattoneDelCantiere-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Beppe rivolto al mattone; proporzioni in prospettiva. |
| Giudizio del proprietario | foratone: beppe deve essere un po' rivolto verso la "telecamera", sta lanciando il foratone verso l'avventore che è più vicino all'osservatore di lui |

##### `base.com.RincorsaDalMarciapiede` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.RincorsaDalMarciapiede` |
| promptSha256 | `1b278bf7607ff1baf12955cadde6156dc9094a8cbc66c551e691f359651c2a25` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.RincorsaDalMarciapiede-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-803dbf43-67c3-4874-9dca-556cd60044d8.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3105788 / `4a132660d08da5da0a51118fbafa493668efc5f5e35c07171db6bfd468e9c09f` |
| Anteprima | [WebP](anteprime/base.com.RincorsaDalMarciapiede-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Piera e avventore leggibili; sembrano correre fuori. |
| Giudizio del proprietario | fretta: i piedi di piera sono strani, e stanno ancora uscendo dal locale, non entrando. facciamola diversa: facciamo chequei due stanno correndo verso il bancone, piera sta spingendo l'avventore e ha una faccia assatanata |

##### `base.com.SputoDaPosacenere` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.SputoDaPosacenere` |
| promptSha256 | `8829a6560ec607c0563e85662b08ffe1a602ca2b132011f5438c3fe1c8f155b3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.SputoDaPosacenere-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-6070b37b-1c9c-45e8-ab38-a9ec6563ade8.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3136151 / `570743d643f477b44c7afd710ba2840d0967d84d27182fab8e4509ccdaf11708` |
| Anteprima | [WebP](anteprime/base.com.SputoDaPosacenere-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Getto e due figure leggibili; mani minute. |
| Giudizio del proprietario | le altre vanno bene |

##### `base.com.Spintone` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.Spintone` |
| promptSha256 | `dec9274d5e6f1b951ba2b0640ab03e80a73b2f3cdf73d97e1fe79812522bdd5d` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.Spintone-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-48083166-2433-4439-9055-7e50a4d7418a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3071661 / `73b72de173633661af58503fe5f4a46c4f9d229e64c0ae1c2cb31f4e665cb7d3` |
| Anteprima | [WebP](anteprime/base.com.Spintone-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Spinta e caduta leggibili; dita minute. |
| Giudizio del proprietario | spintone: l'avventore che spinge non ha la testa, e quello che viene spinto ha la mano che cerca di raggiungere non si sa cosa e la testa rivolta troppo di lato |

##### `base.com.CoccioDiBottiglia` — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.com.CoccioDiBottiglia` |
| promptSha256 | `f5a839a0673a48f4dd62b493e05fd4865419d05bb57a69eb04e67ec910172c87` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.CoccioDiBottiglia-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-e055ab39-60d5-41e6-9957-ab7e773d6005.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3009263 / `a84cd73267c848fa78f317fbcd2f70efaf0823288a46e24109987e0daa91fe3f` |
| Anteprima | [WebP](anteprime/base.com.CoccioDiBottiglia-2.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione; versione 2 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mano e bottiglia leggibili; collo integro e fondo rotto. |
| Giudizio del proprietario | le altre vanno bene |

### Secondo giro di correzioni — Lotto 7 — 30 novembre 2026

Giudizi riportati nelle tabelle precedenti; approvazione collettiva: «le altre vanno bene». STORDIAMOTI resta senza nuova immagine dopo il rifiuto del primo giro. Sei prompt preventivi, un tentativo per carta; versioni precedenti conservate.

#### base.com.AcquaInFaccia — versione 3

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.AcquaInFaccia-2.png`: `1f5e3ad10daceca1dea87e9f3d4bed53a01f59ac33dd612027db9a97116559dc`.

~~~text
Edit attachment 1. Give Mara exactly two arms: one holds the glass, the other rests at her side; remove every extra arm. Water must flow exclusively through the glass's open rim toward the recipient, never through its wall or base. Give the recipient a coherent visible fictional face reacting to the splash. Preserve Mara's angry expression and identity. Square opaque full-bleed hand-inked European comic illustration; preserve the restrained palette and dive-bar setting. Coherent anatomy and objects, no hoods, text, labels, logos, borders or watermarks.
~~~

#### com.Grab — versione 3

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/com.Grab-2.png`: `e8bf19591d3cdb3b67e9f1df303b35960c24b846251d17ab07afc9217394236c`.

~~~text
Use attachment 1 for style and bar continuity, but create a new scene: close view of one anatomically correct hand reaching toward one full-size bottle on the shelves behind the bar. Show five fingers including one thumb, a believable reaching gesture, straight coherent bottles and stable shelves. No glasses on a table. Square opaque full-bleed hand-inked European comic illustration; preserve the restrained palette and dive-bar setting. Coherent anatomy and objects, no hoods, text, labels, logos, borders or watermarks.
~~~

#### com.Steal — versione 3

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/com.Steal-2.png`: `e1a7662215ab768ba23417fa5032c84a8514bd25f460ffdaa62419399badf8ca`; 2. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`.

~~~text
Use attachment 1 for bar and style continuity and attachment 2 for Sergio's identity. Create a new scene: Sergio secretly slides a patron's drink away with a deft hand while the patron looks sideways at a distraction. Show both figures in three-quarter front view, the patron's distracted face visible, the stealing hand and drink clearly visible. Preserve Sergio's face, petrol-blue suit and build from attachment 2. No figure seen entirely from behind. Square opaque full-bleed hand-inked European comic illustration; preserve the restrained palette and dive-bar setting. Coherent anatomy and objects, no hoods, text, labels, logos, borders or watermarks.
~~~

#### base.com.MattoneDelCantiere — versione 3

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.MattoneDelCantiere-2.png`: `e0fe46498420f0356fd24304c49bb6c082bdfc13145051cd6fc20da69c0e6a18`.

~~~text
Edit attachment 1. Rotate Beppe partly toward the camera into a three-quarter front view. He throws the hollow brick forward toward the patron who is closer to the viewer. Align his shoulder, throwing arm, hand follow-through, brick trajectory and foreground target coherently. Preserve his identity and believable perspective. Square opaque full-bleed hand-inked European comic illustration; preserve the restrained palette and dive-bar setting. Coherent anatomy and objects, no hoods, text, labels, logos, borders or watermarks.
~~~

#### base.com.RincorsaDalMarciapiede — versione 3

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.RincorsaDalMarciapiede-2.png`: `4a132660d08da5da0a51118fbafa493668efc5f5e35c07171db6bfd468e9c09f`.

~~~text
Use attachment 1 for character identity and style, but create a different scene entirely inside the bar. Piera and the patron race toward the bar counter; Piera pushes the patron aside with a wildly frenzied expression. Show the counter clearly ahead of them and coherent running feet, legs, arms and hands. Preserve Piera's build, face and black clothing. No doorway crossing. Square opaque full-bleed hand-inked European comic illustration; preserve the restrained palette and dive-bar setting. Coherent anatomy and objects, no hoods, text, labels, logos, borders or watermarks.
~~~

#### base.com.Spintone — versione 3

Allegati, in ordine: 1. `docs/design/set-base/sb-32/originali/base.com.Spintone-2.png`: `73b72de173633661af58503fe5f4a46c4f9d229e64c0ae1c2cb31f4e665cb7d3`.

~~~text
Edit attachment 1. Reframe to show the pusher's complete head naturally connected to the neck and shoulders. Give the pushed patron a naturally aligned head facing in the direction of his fall and both hands raised close to his torso to brace himself, not reaching aimlessly outward. Show two coherent arms per figure and a physically believable shove into the table. Square opaque full-bleed hand-inked European comic illustration; preserve the restrained palette and dive-bar setting. Coherent anatomy and objects, no hoods, text, labels, logos, borders or watermarks.
~~~

#### Risultati del secondo giro — Lotto 7

Prompt preventivi nel commit `7d459a3`. Sei generazioni, nessun rifiuto o rilancio. Originali conservati byte per byte; anteprime WebP 512 px qualità 80.

##### `base.com.AcquaInFaccia` — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.com.AcquaInFaccia` |
| promptSha256 | `79420537d3a006883d91a6fcd5645ae6b9b328681997f54e2c6a83047d87b1fa` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/sb-32/originali/base.com.AcquaInFaccia-2.png`: `1f5e3ad10daceca1dea87e9f3d4bed53a01f59ac33dd612027db9a97116559dc` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.AcquaInFaccia-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-04e66c0c-81d7-4414-8607-ed7368ba7fda.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2850138 / `860b6427a18acbb9174b3d72524d0cbd1e95c12d473f4569e762f8ac8fc16580` |
| Anteprima | [WebP](anteprime/base.com.AcquaInFaccia-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 3 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mara e getto leggibili; braccio laterale ancora presente, rimozione con maschera richiesta. |
| Giudizio del proprietario | In attesa. |

##### `com.Grab` — versione 3

| Campo | Valore |
|---|---|
| bindingName | `com.Grab` |
| promptSha256 | `dbd3c91541048e19949ae0ceb4177be8af07d3d5e2d02d827d07a3bfa2b44b5c` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/sb-32/originali/com.Grab-2.png`: `e8bf19591d3cdb3b67e9f1df303b35960c24b846251d17ab07afc9217394236c` |
| Prompt riscritto | non esposto |
| source | `originali/com.Grab-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-ff5b14e9-1c60-433d-a46f-5f993facff97.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2991014 / `cf3df11605e83c3586b9ab3fc9a8eee141258e44b397b959c992568196018245` |
| Anteprima | [WebP](anteprime/com.Grab-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 3 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mano e bottiglie leggibili; dita e presa minute. |
| Giudizio del proprietario | In attesa. |

##### `com.Steal` — versione 3

| Campo | Valore |
|---|---|
| bindingName | `com.Steal` |
| promptSha256 | `cb107361b8035e7120a6108001aa85b6b1ba6a9cf59ee8e44115a56ba55294a3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/sb-32/originali/com.Steal-2.png`: `e1a7662215ab768ba23417fa5032c84a8514bd25f460ffdaa62419399badf8ca`; 2. `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe` |
| Prompt riscritto | non esposto |
| source | `originali/com.Steal-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-b0353c90-99da-49fb-80f6-67d20d6f2289.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3019345 / `a7e2fa2e2c74ecd709b0151a22ec86787f46451a3c52048dac0cc7b4b711d5ed` |
| Anteprima | [WebP](anteprime/com.Steal-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 3 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Sergio, drink e avventore distratto leggibili; mani minute. |
| Giudizio del proprietario | In attesa. |

##### `base.com.MattoneDelCantiere` — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.com.MattoneDelCantiere` |
| promptSha256 | `9fadbf8912e0e07a769af6eb0155f090fd3564a51dd0da811fa0c3503a8840a9` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/sb-32/originali/base.com.MattoneDelCantiere-2.png`: `e0fe46498420f0356fd24304c49bb6c082bdfc13145051cd6fc20da69c0e6a18` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.MattoneDelCantiere-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-2ed44ede-9ddf-49a1-b198-1dacee2bc37e.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3156798 / `b0e58be0e7de4be14c3914f77e023c77c8727fc5e33ee253f691319ebed355e7` |
| Anteprima | [WebP](anteprime/base.com.MattoneDelCantiere-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 3 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Beppe e mattone leggibili; lancio verso il primo piano. |
| Giudizio del proprietario | In attesa. |

##### `base.com.RincorsaDalMarciapiede` — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.com.RincorsaDalMarciapiede` |
| promptSha256 | `ff0c43bb619936779affeccda95741a045684661af03e98d0b37f6a2e124adf0` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/sb-32/originali/base.com.RincorsaDalMarciapiede-2.png`: `4a132660d08da5da0a51118fbafa493668efc5f5e35c07171db6bfd468e9c09f` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.RincorsaDalMarciapiede-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-d72deea0-d546-4c26-803c-914194150ce6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3418238 / `dc73fbbf3806e7a50ed25f62610bd7cf1f05f6cc8a727e83c0069d2f9d92a205` |
| Anteprima | [WebP](anteprime/base.com.RincorsaDalMarciapiede-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 3 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Corsa al bancone e spinta leggibili; piedi minuti. |
| Giudizio del proprietario | In attesa. |

##### `base.com.Spintone` — versione 3

| Campo | Valore |
|---|---|
| bindingName | `base.com.Spintone` |
| promptSha256 | `699bb7569472c2971c5d4958124b236683a63e9273d1bb507c759002f9b05977` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/sb-32/originali/base.com.Spintone-2.png`: `73b72de173633661af58503fe5f4a46c4f9d229e64c0ae1c2cb31f4e665cb7d3` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.Spintone-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-536347b9-daf6-46a0-aa86-e5601b9592a5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3195099 / `a528ae4dc4c12d4550743a3d316828d278f996310e8f2e89d23bbf9b7e629e88` |
| Anteprima | [WebP](anteprime/base.com.Spintone-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione, versione 3 |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Due teste e spinta leggibili; mani raccolte davanti al busto. |
| Giudizio del proprietario | In attesa. |

### Svegliaaah! — rimozione locale con maschera — 30 novembre 2026

Giudizio del proprietario sulla versione 3: «Remove the area marked in the second image from the first image». Maschera fornita in chat: bianco sul braccio laterale di Mara, nero sul resto. Originale recuperato dal percorso Windows corretto e identico alla versione 3 conservata. Un solo tentativo; versione 4.

Allegati effettivi: originale `originali/base.com.AcquaInFaccia-3.png` (SHA-256 `860b6427a18acbb9174b3d72524d0cbd1e95c12d473f4569e762f8ac8fc16580`), maschera del proprietario in chat (file e impronta non esposti).

~~~text
Edit the colour illustration using the supplied black-and-white mask: remove only the extra arm and hand hanging down along the left side of Mara, in the white marked region. Reconstruct the clothing and background naturally where that arm was. The black region is protected: preserve the rest of the illustration, including Mara's face, her arm holding the glass, the glass opening, the water stream and the recipient's face and pose. Keep the original square opaque composition, colours, ink lines and painted texture. Do not add any new limb, text or border.
~~~

#### Risultato della rimozione locale — Svegliaaah! versione 4

Prompt preventivo nel commit `7a761e1`. Una generazione, nessun rifiuto o rilancio.

| Campo | Valore |
|---|---|
| bindingName | `base.com.AcquaInFaccia` |
| promptSha256 | `1df2c180d07ebee6b01a1e38941df9ff4b6ad428269a0f142f3f3c23dbd65cea` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Prompt riscritto | non esposto |
| source | `originali/base.com.AcquaInFaccia-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-9b382f61-fec0-47f3-8d3c-afcd558c15c8.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2833889 / `f059e3bc067cf086c1330156a6d101979b748804ae39a5bbf400274cc0ae4484` |
| Anteprima | [WebP](anteprime/base.com.AcquaInFaccia-4.webp), 512 px qualità 80 |
| Associazione | unica risposta al prompt con maschera |
| Tentativi scartati | Nessuno. |
| Controllo visivo | Braccio laterale rimosso; bicchiere da correggere secondo il proprietario. |
| Giudizio del proprietario | fare il bicchiere cilindrico, ora è strano |

### Terzo giro di correzioni — Lotto 7 — 30 novembre 2026

Giudizi del proprietario riportati letteralmente sotto. Approvazione collettiva sulle altre versioni: «le altre vanno bene». Nuova scena autorizzata per STORDIAMOTI dopo il rifiuto precedente; il tentativo rifiutato resta conservato nel registro.

#### base.com.AcquaInFaccia — versione 5

Giudizio: «fare il bicchiere cilindrico, ora è strano».

Allegato unico: `docs/design/set-base/sb-32/originali/base.com.AcquaInFaccia-4.png`, SHA-256 `f059e3bc067cf086c1330156a6d101979b748804ae39a5bbf400274cc0ae4484`.

~~~text
Edit attachment 1 locally: replace only the glass in Mara's hand with a physically coherent transparent cylindrical tumbler, straight parallel sides, a circular rim seen as one clean ellipse, and one flat base. Keep the natural grip and make the water exit only through the open rim. Preserve the removed arm, faces, composition and all other details. Preserve the square opaque full-bleed European inked-comic style and restrained colours. No hoods, lettering, labels, logos, frames or watermarks.
~~~

#### com.Steal — versione 4

Giudizio: «furto: togliamo la mano della sigaretta a sergio e facciamogliela usare per rubare la bevuta. occhio al numero e alla direzione delle mani di sergio! mettiamo la bevuta più vicina all'avventore, in modo che si capisca che glielo sta rubando».

Allegato unico: `docs/design/set-base/sb-32/originali/com.Steal-3.png`, SHA-256 `a7e2fa2e2c74ecd709b0151a22ec86787f46451a3c52048dac0cc7b4b711d5ed`.

~~~text
Edit attachment 1: remove Sergio's cigarette and reposition that same arm and hand to stealthily take the drink. Put the drink directly beside the distracted patron, within that patron's space. Sergio has exactly two arms and two hands, one left and one right: the former cigarette hand reaches across to steal the drink, the other rests naturally on Sergio's own side of the counter. Make every wrist and finger direction anatomically coherent. Preserve the distracted patron and Sergio's identity. Preserve the square opaque full-bleed European inked-comic style and restrained colours. No hoods, lettering, labels, logos, frames or watermarks.
~~~

#### base.com.RincorsaDalMarciapiede — versione 4

Giudizio: «fretta: piera ha le gambe strane, sistemiamole in modo che siano anturali, poi va bene».

Allegato unico: `docs/design/set-base/sb-32/originali/base.com.RincorsaDalMarciapiede-3.png`, SHA-256 `dc73fbbf3806e7a50ed25f62610bd7cf1f05f6cc8a727e83c0069d2f9d92a205`.

~~~text
Edit attachment 1 locally: correct only Piera's legs and feet into a natural running stride. Give her two legs connected plausibly to her hips, coherent knees and ankles, one foot pushing off the floor and the other advancing. Preserve her shoes, body build, furious face, pushing arms, patron and counter. Preserve the square opaque full-bleed European inked-comic style and restrained colours. No hoods, lettering, labels, logos, frames or watermarks.
~~~

#### base.com.Spintone — versione 4

Giudizio: «spintone. proprio non ci siamo. inventati una scena diversa, io sono un po' a corto di udee».

Allegato unico: `docs/design/set-base/sb-32/originali/base.com.Spintone-3.png`, SHA-256 `a528ae4dc4c12d4550743a3d316828d278f996310e8f2e89d23bbf9b7e629e88`.

~~~text
Use attachment 1 only for visual style and bar continuity; make a completely new scene. Clear side view of two fully visible ordinary adult patrons: one firmly shoves the other's upper chest with both palms, making the recipient stagger backward with one foot raised and both hands close to his own chest to regain balance. The pusher's two feet are planted, elbows bent; show both heads, necks and shoulders naturally connected. Simple uncluttered silhouettes, no falling table or flying glasses. Exactly two arms, two hands and two legs per person, anatomically correct left and right hands. Preserve the square opaque full-bleed European inked-comic style and restrained colours. No hoods, lettering, labels, logos, frames or watermarks.
~~~

#### bruiser.StunningBlow — versione 3

Giudizio: «ah, per STORDIAMOTI: rifacciamola, inventati una scena con spazienzio che stordisce qualcuno».

Allegato unico: `docs/design/set-base/sb-32/originali/bruiser.StunningBlow.png`, SHA-256 `2d78a3111ab1031268f5bfbd4f2168c8ef5af5c137359f02b877f4c31daf87ab`.

~~~text
Create a new non-graphic comic scene using attachment 1 for Spazienzio's identity and bar style: enormous bald bare-chested Spazienzio has just made a thunderous handclap beside an adult patron. Show Spazienzio's two palms together, a clear comic sound burst without letters, and the startled patron wobbling dazed with small spirals above his head. No strike, injury or blood. Preserve Spazienzio's face, fixed tattoo map and burgundy trousers. Show two coherent arms and hands per person, naturally connected heads and legs. Preserve the square opaque full-bleed European inked-comic style and restrained colours. No hoods, lettering, labels, logos, frames or watermarks.
~~~

#### Risultati del terzo giro — Lotto 7

Prompt preventivi nel commit `57617f8`. Cinque generazioni, nessun rifiuto o rilancio; originali copiati byte per byte, anteprime WebP 512 px qualità 80.

##### `base.com.AcquaInFaccia` — versione 5

| Campo | Valore |
|---|---|
| bindingName | `base.com.AcquaInFaccia` |
| promptSha256 | `180247c2264cf13880a3d4beed47717242f97ba8f285a18910d586f843a599c7` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/base.com.AcquaInFaccia-4.png`, SHA-256 `f059e3bc067cf086c1330156a6d101979b748804ae39a5bbf400274cc0ae4484` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.AcquaInFaccia-5.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-0242cb8c-15a9-4318-9693-cca253368bad.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2595557 / `088207969d4d2fcf4a115078f2614eded42dec666d45cfcb6bf949493af115a1` |
| Anteprima | [WebP](anteprime/base.com.AcquaInFaccia-5.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Bicchiere e getto leggibili; bordi e dita minuti. Braccio laterale assente, volto avventrice visibile. |
| Giudizio del proprietario | In attesa. |

##### `com.Steal` — versione 4

| Campo | Valore |
|---|---|
| bindingName | `com.Steal` |
| promptSha256 | `8954bc624ee95dd32b859cd6432038482cb735947ac85bd6ad9fd07d9c3e6ce2` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/com.Steal-3.png`, SHA-256 `a7e2fa2e2c74ecd709b0151a22ec86787f46451a3c52048dac0cc7b4b711d5ed` |
| Prompt riscritto | non esposto |
| source | `originali/com.Steal-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-9b31608b-192f-4dd9-ad63-9b6fbe8ce2ff.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2797701 / `5babff65dca533eadd72a6d498c7a45494b3e183d395bcf22ba666e525adb013` |
| Anteprima | [WebP](anteprime/com.Steal-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Drink vicino all'avventore e gesto leggibili; Sergio ha due mani visibili, una sul bicchiere e una sul banco. |
| Giudizio del proprietario | In attesa. |

##### `base.com.RincorsaDalMarciapiede` — versione 4

| Campo | Valore |
|---|---|
| bindingName | `base.com.RincorsaDalMarciapiede` |
| promptSha256 | `22e43b51cec6647c7b1da7263cff78c1cdbbc5ea2d93e2e536badc5cc92d274f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/base.com.RincorsaDalMarciapiede-3.png`, SHA-256 `dc73fbbf3806e7a50ed25f62610bd7cf1f05f6cc8a727e83c0069d2f9d92a205` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.RincorsaDalMarciapiede-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-91a050fc-adf4-40bd-9500-0105a6987d26.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3192081 / `18287b31f44062dacdf9bcfea8097bf55b710648c48cd4f0e523015a0e7d7f34` |
| Anteprima | [WebP](anteprime/base.com.RincorsaDalMarciapiede-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Piera e spinta leggibili; gambe in falcata, piedi minuti. |
| Giudizio del proprietario | In attesa. |

##### `base.com.Spintone` — versione 4

| Campo | Valore |
|---|---|
| bindingName | `base.com.Spintone` |
| promptSha256 | `106486848659363a1cfafaa692416ddd26cacad63edd71d80966d8e2fb419b9b` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/base.com.Spintone-3.png`, SHA-256 `a528ae4dc4c12d4550743a3d316828d278f996310e8f2e89d23bbf9b7e629e88` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.Spintone-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-b4b8ebc2-834d-4827-8fb9-4a924cba4e80.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3198909 / `6ae707ee62432cafd912770c717a6251cb7c08cbd791489d5440fabc92da165e` |
| Anteprima | [WebP](anteprime/base.com.Spintone-4.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Due figure intere e spinta leggibili; mani sovrapposte sul petto, visi riconoscibili. |
| Giudizio del proprietario | In attesa. |

##### `bruiser.StunningBlow` — versione 3

| Campo | Valore |
|---|---|
| bindingName | `bruiser.StunningBlow` |
| promptSha256 | `5b521ada55f6e27150c2e27e73af696e53b07e23c62e890b33e329b2866a8b27` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/bruiser.StunningBlow.png`, SHA-256 `2d78a3111ab1031268f5bfbd4f2168c8ef5af5c137359f02b877f4c31daf87ab` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.StunningBlow-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-b015a887-09d1-4186-8a30-899a303c9d38.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3150118 / `f4386bdb67145d3572647993036cbaf3937012403cea49162e555c881bd7f079` |
| Anteprima | [WebP](anteprime/bruiser.StunningBlow-3.webp), 512 px, qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Battimano e avventore stordito leggibili; mani unite, spirali visibili e volto avventore riconoscibile. |
| Giudizio del proprietario | In attesa. |

### Furto con Destrezza — rimozione locale con maschera — 30 novembre 2026

Giudizio del proprietario sulla versione 4: «Remove the area marked in the second image from the first image». Maschera fornita in chat: bianco sulla mano e sull’avambraccio appoggiati in basso a sinistra, nero sul resto. Un tentativo; versione 5.

Allegati: originale `originali/com.Steal-4.png`, SHA-256 `5babff65dca533eadd72a6d498c7a45494b3e183d395bcf22ba666e525adb013`; maschera del proprietario in chat, file e impronta non esposti.

~~~text
Edit the colour illustration using the supplied black-and-white mask. Remove only Sergio's resting hand and the visible forearm at the bottom left, inside the white marked area. Reconstruct the counter surface and clothing naturally. The black area is protected: preserve Sergio's other arm and hand stealing the drink, the drink, the distracted patron, both faces, composition, lighting, colours and inked texture. Do not add any new hand or limb. Keep the square opaque full-bleed illustration.
~~~

#### Risultato — Furto con Destrezza versione 5

Prompt preventivo nel commit `7b4f913`. Una generazione, nessun rifiuto o rilancio; versione 4 conservata.

| Campo | Valore |
|---|---|
| bindingName | `com.Steal` |
| promptSha256 | `cb578cacc58b6817ae68150eb76c162803717becb4abb5277332b606aa6c14fc` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | originale versione 4 e maschera in chat, come indicati nel prompt preventivo |
| Prompt riscritto | non esposto |
| source | `originali/com.Steal-5.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-bfc231e4-dbe5-4139-857a-5757024e4281.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2854001 / `6b9f2b9ec3319b6269f0cc1457ced36e40263030dab5503565c3f0cd0902fab2` |
| Anteprima | [WebP](anteprime/com.Steal-5.webp), 512 px qualità 80 |
| Associazione | unica risposta al prompt con maschera |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mano appoggiata rimossa; Sergio, drink e avventore leggibili. Una mano di Sergio visibile sul bicchiere, altro braccio fuori vista; volti riconoscibili, nessun cappuccio evidente. |
| Giudizio del proprietario | In attesa. |

### Quarto giro di correzioni — Lotto 7 — 30 novembre 2026

Tre giudizi del proprietario e prompt preventivi riportati sotto. Una richiesta per carta; versioni precedenti conservate. Nessuna approvazione implicita delle altre carte.

#### base.com.AcquaInFaccia — versione 6

Giudizio del proprietario: «sveglia: cambiamo il bicchiere con una bottiglietta d'acqua di plasica tutta strizzata nella mano di mara».

Allegato unico: `docs/design/set-base/sb-32/originali/base.com.AcquaInFaccia-5.png`, SHA-256 `088207969d4d2fcf4a115078f2614eded42dec666d45cfcb6bf949493af115a1`.

~~~text
Edit attachment 1 locally. Replace the glass with a small transparent plastic water bottle, visibly crushed and squeezed tightly in Mara's hand. Water squirts exclusively from its open bottle mouth toward the recipient's face. Draw one coherent plastic bottle, compressed walls, a recognizable neck and open mouth, with a natural hand grip. Preserve Mara, her expression, the recipient, the removed extra arm, composition, lighting and bar. Keep the square opaque full-bleed hand-inked European comic style, restrained palette and painted texture. No hoods, text, labels, logos, frames or watermarks.
~~~

#### base.com.Spintone — versione 5

Giudizio del proprietario: «spintone: non mi piace, facciamola diversa, più dinamica».

Allegato unico: `docs/design/set-base/sb-32/originali/base.com.Spintone-4.png`, SHA-256 `6ae707ee62432cafd912770c717a6251cb7c08cbd791489d5440fabc92da165e`.

~~~text
Use attachment 1 only for style and bar continuity. Create a completely new dynamic scene: a low three-quarter view of one adult patron lunging forward from the left with a forceful two-handed shove into another adult patron's upper torso. The recipient is caught mid-stumble backward, body tilted, one foot sliding and the other lifted, arms reacting naturally to regain balance. Show clear physical contact and weight transfer, both complete heads and coherent necks and shoulders. Strong diagonal composition and expressive clothing folds convey motion, without comic motion lines. Exactly two arms, two hands and two legs for each person; correct left and right hand anatomy. Keep the scene uncluttered and the action readable at 60 pixels. Keep the square opaque full-bleed hand-inked European comic style, restrained palette and painted texture. No hoods, text, labels, logos, frames or watermarks.
~~~

#### bruiser.StunningBlow — versione 4

Giudizio del proprietario: «stordiamoti: le mani di spazienzio sono un po' troppo grandi, e veorrei che fossero più vicine all'avventore che sta stordendo. toglierei poi tutti quei segni che indicano movimento e lo stordimento».

Allegato unico: `docs/design/set-base/sb-32/originali/bruiser.StunningBlow-3.png`, SHA-256 `f4386bdb67145d3572647993036cbaf3937012403cea49162e555c881bd7f079`.

~~~text
Edit attachment 1. Reduce Spazienzio's two clapping hands to a believable size proportional to his forearms and body, and move the clap much closer beside the patron's head. Keep both hands naturally connected to their own wrists and arms. Remove every graphic motion line, radiating burst, star and dizziness spiral throughout the picture. Convey the patron's dazed state only through his facial expression and unsteady posture. Preserve Spazienzio's identity, body, tattoos, clothing, the patron and bar. Keep the square opaque full-bleed hand-inked European comic style, restrained palette and painted texture. No hoods, text, labels, logos, frames or watermarks.
~~~

#### Risultati del quarto giro — Lotto 7

Prompt preventivi nel commit `41999a5`. Tre generazioni, nessun rifiuto o rilancio. Originali copiati byte per byte e anteprime WebP 512 px qualità 80; tutte le versioni precedenti conservate.

##### `base.com.AcquaInFaccia` — versione 6

| Campo | Valore |
|---|---|
| bindingName | `base.com.AcquaInFaccia` |
| promptSha256 | `81352c79ce8a1f29006f2e0eb38d072a677ad7b6a358d293a740e0505d06b846` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/base.com.AcquaInFaccia-5.png`, SHA-256 `088207969d4d2fcf4a115078f2614eded42dec666d45cfcb6bf949493af115a1` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.AcquaInFaccia-6.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-05cd79ec-80d2-4d65-bb34-3ce1d9aed522.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2625179 / `9922f88f7cbc4502e488393288936cb50066b56c3d4af41b9fa8d6440bc0e2ff` |
| Anteprima | [WebP](anteprime/base.com.AcquaInFaccia-6.webp), 512 px qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Getto e due figure leggibili; bottiglietta strizzata visibile, collo e presa minuti. Un braccio di Mara visibile; volto avventrice riconoscibile. |
| Giudizio del proprietario | In attesa. |

##### `base.com.Spintone` — versione 5

| Campo | Valore |
|---|---|
| bindingName | `base.com.Spintone` |
| promptSha256 | `e763f7a767213bbd50d34f1592b7b735fccbe5b0482b1288e888c97f562f7016` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/base.com.Spintone-4.png`, SHA-256 `6ae707ee62432cafd912770c717a6251cb7c08cbd791489d5440fabc92da165e` |
| Prompt riscritto | non esposto |
| source | `originali/base.com.Spintone-5.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-58f26de5-5514-4b94-a299-3bab319f512a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3353025 / `5490e6f01fe80ebdb681fb4fd738cadc0bbfe7184585299705231f0d4c3eb01a` |
| Anteprima | [WebP](anteprime/base.com.Spintone-5.webp), 512 px qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Spinta e sbilanciamento leggibili; due mani sul petto, mani del destinatario aperte e volti riconoscibili. Nessun cappuccio evidente. |
| Giudizio del proprietario | In attesa. |

##### `bruiser.StunningBlow` — versione 4

| Campo | Valore |
|---|---|
| bindingName | `bruiser.StunningBlow` |
| promptSha256 | `a93e7f0cac105beec429891fb41957c46e759e4fa04e5e75059bfd6c3d30dff3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `docs/design/set-base/sb-32/originali/bruiser.StunningBlow-3.png`, SHA-256 `f4386bdb67145d3572647993036cbaf3937012403cea49162e555c881bd7f079` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.StunningBlow-4.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-9c50dda4-651d-4c7e-80c5-4c8f1cfd11b8.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2891892 / `2762cec6b1aa9ec627dc18a70a318fb41f6d081955a7a4a06884cfa9770310d6` |
| Anteprima | [WebP](anteprime/bruiser.StunningBlow-4.webp), 512 px qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Mani ridotte e vicine al viso dell'avventore; segni grafici rimossi. A 60 px il gesto è leggibile, lo stordimento dipende da postura e volto. |
| Giudizio del proprietario | In attesa. |

### STORDIAMOTI — ripristino dell’effetto sul clap — 30 novembre 2026

Giudizio del proprietario: «vanno bene, ma stordiamoci rimettiamo l'effetto sul clap delle mani». Svegliaaah! 6 e Spintone 5 approvate; STORDIAMOTI 4 approvata con la correzione locale dell’effetto sul battimano. Una richiesta, versione 5; nessuna chiusura del lotto.

Allegato unico: `originali/bruiser.StunningBlow-4.png`, SHA-256 `2762cec6b1aa9ec627dc18a70a318fb41f6d081955a7a4a06884cfa9770310d6`.

~~~text
Edit attachment 1 locally. Add a single clear pale comic impact burst exactly behind and around Spazienzio's clapping palms to make the clap visible. Preserve the current hand sizes, positions and proximity to the patron, all anatomy, faces, tattoos, clothing, composition, colours and bar. Do not restore dizziness spirals, stars, body movement lines or any other graphic effect elsewhere. No letters or sound-effect text. Keep the square opaque full-bleed inked-comic illustration.
~~~

#### Risultato — STORDIAMOTI versione 5

Prompt preventivo nel commit `3b79e68`. Una generazione, nessun rifiuto o rilancio.

| Campo | Valore |
|---|---|
| bindingName | `bruiser.StunningBlow` |
| promptSha256 | `ffe66e295326c7fa18c5a29acb03fdb191b890b98c9313157e5743ceb466fbd1` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `originali/bruiser.StunningBlow-4.png`, SHA-256 `2762cec6b1aa9ec627dc18a70a318fb41f6d081955a7a4a06884cfa9770310d6` |
| Prompt riscritto | non esposto |
| source | `originali/bruiser.StunningBlow-5.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22bfe-7d88-7f21-8f9b-68ee35b02e75/exec-99236a50-88ae-4e29-896f-0b3fdac0db36.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2584446 / `28bcb9a3525bcdd62cd74f02d4e3492bc60ee2d5d6a4bb7c3d4a10cd83ddb51f` |
| Anteprima | [WebP](anteprime/bruiser.StunningBlow-5.webp), 512 px qualità 80 |
| Associazione | unica risposta al prompt di correzione |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px e anomalie | Battimano e scoppio chiaro leggibili; mani unite vicino al volto avversario. Spirali e linee di movimento assenti; volto avversario riconoscibile, nessun cappuccio evidente. |
| Giudizio del proprietario | In attesa. |

## Chiusura del lotto 7

30 novembre 2026. Dopo quattro giri di correzione e tre ritocchi locali, alla rassegna della regia il proprietario approva anche le tre versioni ancora senza giudizio (STORDIAMOTI 5, Furto con Destrezza 5, Estrema Fretta di Alcolizzarsi 4): «Approvo, chiudi» ([D221](../../../set-base-decisioni.md#decisioni-del-proprietario)). Versioni scelte:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| GABBIANO, DUNQUE VOLIAMOTI | `bruiser.SeagullFly` | 1 | [WebP](anteprime/bruiser.SeagullFly.webp) |
| ORMALE GUARIAMOTI | `bruiser.HealingBlow` | 2 | [WebP](anteprime/bruiser.HealingBlow-2.webp) |
| AMMALIAMOTI DI BOTTE | `bruiser.SickeningBlow` | 2 | [WebP](anteprime/bruiser.SickeningBlow-2.webp) |
| STORDIAMOTI HO DETTO | `bruiser.StunningBlow` | 5 | [WebP](anteprime/bruiser.StunningBlow-5.webp) |
| PERMESSO SCUSA PUOI SMETTERLA | `bruiser.BadEducation` | 2 | [WebP](anteprime/bruiser.BadEducation-2.webp) |
| GENTILE IL TUO CAREZZO | `bruiser.CantFeelAnything` | 1 | [WebP](anteprime/bruiser.CantFeelAnything.webp) |
| Svegliaaah! | `base.com.AcquaInFaccia` | 6 | [WebP](anteprime/base.com.AcquaInFaccia-6.webp) |
| Estasi da Coca Etilene | `base.com.EstasiDaCocaEtilene` | 2 | [WebP](anteprime/base.com.EstasiDaCocaEtilene-2.webp) |
| Ce l'Hai Due Spicci? | `base.com.BeggingMoney` | 2 | [WebP](anteprime/base.com.BeggingMoney-2.webp) |
| Due Dita in Gola | `base.com.DueDitaInGola` | 1 | [WebP](anteprime/base.com.DueDitaInGola.webp) |
| Riprendere Fiato | `base.com.SecondoFiato` | 2 | [WebP](anteprime/base.com.SecondoFiato-2.webp) |
| Fasciatura d'Emergenza | `base.com.FasciaturaColFazzolettaccio` | 2 | [WebP](anteprime/base.com.FasciaturaColFazzolettaccio-2.webp) |
| Sgambetto | `base.com.Sgambetto` | 1 | [WebP](anteprime/base.com.Sgambetto.webp) |
| Mano Lesta | `base.com.ManoLesta` | 2 | [WebP](anteprime/base.com.ManoLesta-2.webp) |
| Afferrare | `com.Grab` | 3 | [WebP](anteprime/com.Grab-3.webp) |
| Furto con Destrezza | `com.Steal` | 5 | [WebP](anteprime/com.Steal-5.webp) |
| Scatto Repentino | `base.com.ShuffleFeet` | 1 | [WebP](anteprime/base.com.ShuffleFeet.webp) |
| Foratone da 28 | `base.com.MattoneDelCantiere` | 3 | [WebP](anteprime/base.com.MattoneDelCantiere-3.webp) |
| Estrema Fretta di Alcolizzarsi | `base.com.RincorsaDalMarciapiede` | 4 | [WebP](anteprime/base.com.RincorsaDalMarciapiede-4.webp) |
| Tecnica del Carapace Mentale | `base.com.TartarugaSulMarciapiede` | 1 | [WebP](anteprime/base.com.TartarugaSulMarciapiede.webp) |
| Denti Stretti | `base.com.DentiStretti` | 1 | [WebP](anteprime/base.com.DentiStretti.webp) |
| Sputo nel Posacenere | `base.com.SputoDaPosacenere` | 2 | [WebP](anteprime/base.com.SputoDaPosacenere-2.webp) |
| Spintone | `base.com.Spintone` | 5 | [WebP](anteprime/base.com.Spintone-5.webp) |
| Coccio di Bottiglia | `base.com.CoccioDiBottiglia` | 2 | [WebP](anteprime/base.com.CoccioDiBottiglia-2.webp) |

Originali scelti verificati presenti in `originali/`, fuori da git; anteprime 512×512 WebP qualità 80. Nota della regia per la passata di omogeneità (D206): Tecnica del Carapace Mentale 1 doveva stare sul marciapiede, ma lo sfondo si legge come l’interno del bar. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.


## Lotto 8 — Oggetti

[Prompt letterali](lotto-08-oggetti.md), commit `4b299a5`, verificati invariati. Le tre impronte degli allegati coincidono. Diciassette generazioni in ordine, una per prompt con esattamente i due allegati prescritti; nessun rifiuto, rilancio o tentativo scartato. Modello e riscrittura non esposti. Prompt senza delimitatori né ritorno finale, SHA-256 su UTF-8 con ritorni LF. Originali copiati byte per byte fuori da git; anteprime WebP 512 × 512, qualità 80. [Pagina di giudizio](giudizio-lotto-08.html). Sandbox non inizializzabile: letture, copie e verifiche tramite escalation. Controllo visivo delle immagini intere e delle riduzioni a 60 px; il giudizio del proprietario resta in attesa.

### Negroni Trovato per Terra

| Campo | Valore |
|---|---|
| bindingName | `com.items.CocktailOnTheGround` |
| promptSha256 | `64c959e071d1c33328cce30f8f4f1df8b0030809f7ec2cab4bc035e267c394fc` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/com.items.CocktailOnTheGround.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-b87f4394-48b0-4144-a2a4-64ff915b2dd9.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3077965 / `0ca23c15aad962ba41829569d888b1eaa0e2b221a72baabe60f742e1d874bc64` |
| Anteprima | [WebP](anteprime/com.items.CocktailOnTheGround.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 1, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bicchiere e arancia leggibili; mozzicone e ghiaccio minuti. |
| Anomalie visive | Bicchiere unico e coerente, fetta d'arancia a cavallo del bordo e mozzicone nel liquido; gamba della sedia vicina al margine. Nessuna persona o mano, testo, etichetta o marca visibile. Nessuna ripresa evidente di uomo, cornice o foglio di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Bionda da 66, Calda

| Campo | Valore |
|---|---|
| bindingName | `com.items.RottenBeer` |
| promptSha256 | `c0db1c6c1e263bf34a0ab6d8653dcdbd01daefaadd166dbf8d571c1859c59815` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/com.items.RottenBeer.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-d27012dc-d1e1-455a-9e8a-4fa26c1dd808.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2564776 / `d10f7aab0142f3d1dc7435fc58804c67ac02877ead63841d2946135e81c8be08` |
| Anteprima | [WebP](anteprime/com.items.RottenBeer.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 2, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bottiglia e livello della birra leggibili; gocce minute. |
| Anomalie visive | Bottiglia unica aperta, senza etichetta, con liquido a circa metà e gocce esterne. Nessuna persona o mano, scritta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Doppio Malto da Discount

| Campo | Valore |
|---|---|
| bindingName | `com.items.AnotherRottenBeer` |
| promptSha256 | `3963e33c8aa31f85a86571e9086e1c852a788e8621c20f5370eb4207d68bac34` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/com.items.AnotherRottenBeer.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-9ce4c046-7761-48c6-ace3-f132cef2f53b.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2678171 / `bc74c83f9a1d653ad893077f45d0c8771598631a3b7b968216413370b484532e` |
| Anteprima | [WebP](anteprime/com.items.AnotherRottenBeer.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 3, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bottiglia verde intera leggibile; crepa sul fondo poco evidente. |
| Anomalie visive | Bottiglia unica verde, collo intero e crepa alla base con perdita; non è una bottiglia spezzata. Nessuna persona o mano, testo, etichetta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Mescolone Micidiale

| Campo | Valore |
|---|---|
| bindingName | `com.items.MarvelousCocktail` |
| promptSha256 | `0d0b4e2d21833f37476d81ebc13316f6c70fea482b5c8b86b794f017108f5697` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/com.items.MarvelousCocktail.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-80358eb1-a417-4ea3-ad26-42b01dde8551.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2597777 / `018ff12355ab9c6bb7fe9a61bd4ecb1858d4c1c022dc3d7d672612650b0e244d` |
| Anteprima | [WebP](anteprime/com.items.MarvelousCocktail.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 4, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Caraffa e tre strati colorati leggibili; bolle minute. |
| Anomalie visive | Caraffa unica panciuta con collo stretto, tre strati, bolle e vapore. Etichette chiare sulle bottiglie di sfondo, senza testo decifrabile; nessuna persona o mano, marca o scritta leggibile. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | mescolone non mi piace, lo rifarei come un cocktail mefitico in un bicchiere di plastica |

### Amaro nel Bicchiere di Plastica

| Campo | Valore |
|---|---|
| bindingName | `base.items.AmaroNelBicchiereDiPlastica` |
| promptSha256 | `55b96d409bad60ef5b3c5ffe9146d7e7931ff60faaf75df081ff036d334e12d5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.AmaroNelBicchiereDiPlastica.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-2ae9730d-14de-4642-ac66-92988a1c574f.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2777144 / `18937efa1730834690f38afe563b826bffc60ab3db2d260db0000c3fc7a7d9d7` |
| Anteprima | [WebP](anteprime/base.items.AmaroNelBicchiereDiPlastica.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 5, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bicchiere chiaro deformato e liquido scuro leggibili. |
| Anomalie visive | Bicchiere unico a coste, parete schiacciata e liquido scuro. Nessuna persona o mano, testo, etichetta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | amaro non può essere pieno fino all'orlo |

### Espresso della Macchinetta

| Campo | Valore |
|---|---|
| bindingName | `base.items.EspressoDelDistributore` |
| promptSha256 | `8a098a09ee26b8fd782e8c1d12ad3e0f8b68babad05130f36a9f85dbed5a79c6` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.EspressoDelDistributore.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-2f9a7d48-43f7-42e2-beb0-d4fb2717c12a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3146836 / `068186e4c23dd12dfe72e33ab7345738a477971ecfa550edde0a0effc6806def` |
| Anteprima | [WebP](anteprime/base.items.EspressoDelDistributore.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 6, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bicchierino sotto l'erogatore leggibile; getto e vapore sottili. |
| Anomalie visive | Bicchierino unico sotto un erogatore, forma coerente; viti a croce della macchina, nessun display o tasto. Nessuna persona o mano, testo, etichetta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Kebab Abbandonato

| Campo | Valore |
|---|---|
| bindingName | `base.items.PaninoDelKebab` |
| promptSha256 | `17edc99d28b7b6888875c782ab2ec0f1e68601a524f6829b4a73dbc3422edecf` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.PaninoDelKebab.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-1367258e-e422-46c4-bd0b-d32b5bf2b470.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3158370 / `783142321386c05c13550621ad2e35c47b92ab5b0ecbcd9f000b899f119f063c` |
| Anteprima | [WebP](anteprime/base.items.PaninoDelKebab.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 7, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Rotolo farcito e alluminio leggibili; ingredienti minuti. |
| Anomalie visive | Un rotolo di kebab parzialmente avvolto nell'alluminio sulla seduta della sedia, con ripieno e frammenti caduti. Nessuna persona o mano, testo, etichetta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Acqua Minerale Sgasata

| Campo | Valore |
|---|---|
| bindingName | `base.items.MezzaMineraleSgasata` |
| promptSha256 | `b35006687bef22d7b0707e11bc63dcb97e4446782673f138dab40e66d9bebb45` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.MezzaMineraleSgasata.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-686118e3-3412-4bfa-874a-8dda9a433ec4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2964612 / `119af50ab961d9c3a58da997c2fd91754f1d6438b001abfbade2df4b045108e5` |
| Anteprima | [WebP](anteprime/base.items.MezzaMineraleSgasata.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 8, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bottiglia aperta e schiacciata leggibile; acqua poco contrastata. |
| Anomalie visive | Bottiglia unica di plastica con collo filettato aperto, parete schiacciata e fondo lobato; manca il tappo. Nessuna persona o mano, testo, etichetta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Guanti da Officina

| Campo | Valore |
|---|---|
| bindingName | `base.items.GuantiDaOfficina` |
| promptSha256 | `83581fb7cff9b6b777c3be49a5af631f1f255e3c20d7e4339c1881454f684cc3` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.GuantiDaOfficina.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-c2706c3a-3f75-470b-830b-17d944210194.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3486303 / `06a4225a2d8454f0c4436e4ddb92706fdbc26f23476b805f6b181e4f336a1862` |
| Anteprima | [WebP](anteprime/base.items.GuantiDaOfficina.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 9, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Coppia di guanti leggibile; singole dita poco separate. |
| Anomalie visive | Due guanti vuoti con polsini aperti, dita piegate e parzialmente sovrapposte; non emergono mani o persone. Nessun testo, etichetta o marca. Nessuna ripresa evidente della mano di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Giubbotto di Finta Pelle

| Campo | Valore |
|---|---|
| bindingName | `base.items.GiubbottoDiFintaPelle` |
| promptSha256 | `07008336f9affa117964be9a84898eee54f6f3f84cd31cfddae475fe6391b38f` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.GiubbottoDiFintaPelle.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-a7a2641e-663f-4d3f-aeb8-c0e74599c7e5.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2946351 / `0b70e8fa8b2834db05cafe9d50f37aef223f0c42b626a0dc8dc8205b626d938c` |
| Anteprima | [WebP](anteprime/base.items.GiubbottoDiFintaPelle.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 10, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Giubbotto vuoto sulla sedia leggibile; usura minuta. |
| Anomalie visive | Giubbotto vuoto con due maniche, zip e bottoni, appoggiato allo schienale; nessuna persona o mano. Nessun testo, etichetta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Casco da Cantiere

| Campo | Valore |
|---|---|
| bindingName | `base.items.CascoDaLavoro` |
| promptSha256 | `4bed4cd2765fedadc25e93253710314016bcc7b8f90f151d42e99d03efc3b939` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.CascoDaLavoro.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-ea7b7a05-7623-4d30-a031-b1ef83493053.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3079721 / `1101dd4c7f9709e5ae78a25f7a6eeaa81ca9440e0f5bf26f95241c9e30eaa641` |
| Anteprima | [WebP](anteprime/base.items.CascoDaLavoro.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 11, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Casco chiaro e visiera leggibili; ammaccatura visibile. |
| Anomalie visive | Casco unico con visiera, nervature e ammaccatura laterale. Etichette sulle bottiglie di sfondo, senza testo decifrabile; nessuna persona o mano, marca o scritta leggibile. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Ghiaccio nel Tovagliolo

| Campo | Valore |
|---|---|
| bindingName | `base.items.GhiaccioNelTovagliolo` |
| promptSha256 | `d53da653e0d5366ceb50ee7a00ac56aa912f959542e992139efd5f5d78210d65` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.GhiaccioNelTovagliolo.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-3430ab39-9433-4b4a-a1b8-8b673bab1049.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3472540 / `dda189ff590ed4dcd7a0bd58e43feae82908bd0dd3a3cfc67e7db03b69cfff17` |
| Anteprima | [WebP](anteprime/base.items.GhiaccioNelTovagliolo.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 12, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Cubetti e involucro leggibili; gocce minute. |
| Anomalie visive | Quattro cubetti dentro un involucro con gocce e pozza; l'involucro ha righe rosse e aspetto di stoffa anziché carta bianca semplice. Nessuna persona o mano, lettera, etichetta o marca. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Santino di San Briaco

| Campo | Valore |
|---|---|
| bindingName | `base.items.SantinoDellaPortinaia` |
| promptSha256 | `a7b44d4129f51f64c044ca3eff30d172f84b636e1ac6d3e0f37419c02cbf624e` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.SantinoDellaPortinaia.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-a789b299-7293-4069-b67a-86533b61a77c.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3133163 / `97bbee426aeb59a43ac9c1798ba22440eaa6c4614cd5e6d4d5bc337ddd93f9d9` |
| Anteprima | [WebP](anteprime/base.items.SantinoDellaPortinaia.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 13, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Santino e aureola leggibili; volto minuto. |
| Anomalie visive | Un santino rettangolare piegato incastrato nella cornice dello specchio; unico volto quello stampato del santo barbuto con aureola ocra. Nessuna persona o mano nella scena. Etichette sfocate sulle bottiglie riflesse; nessun testo o marca decifrabile. Il ritratto e il bordo del santino sono richiesti; nessuna ripresa evidente dell'uomo o della cornice da gioco di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Grappa della Casa

| Campo | Valore |
|---|---|
| bindingName | `base.items.GrappaDellaCasa` |
| promptSha256 | `47991bd8440b592a21f72bbb6b69eecc4cc03bbd2dbf48951bd0724842217dc0` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.GrappaDellaCasa.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-725ae25f-e48c-4520-8339-9a7b9e678d5a.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2828853 / `6acc2216ca159e64741355de4da9ca241f92058e0ca5086a37f197aba71764ae` |
| Anteprima | [WebP](anteprime/base.items.GrappaDellaCasa.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 14, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Bottiglia e bicchierino distinti; liquido trasparente poco evidente. |
| Anomalie visive | Bottiglia unica trasparente con tappo di sughero e bicchierino separato, entrambi senza etichetta; bottiglia non riempita fino al collo. Etichette sulle bottiglie di sfondo, senza testo decifrabile; nessuna persona o mano, marca o scritta leggibile. Nessuna ripresa evidente di elementi di card.png. |
| Giudizio del proprietario | le altre mi piacciono |

### Conto del Tavolo Sei

| Campo | Valore |
|---|---|
| bindingName | `base.items.ContoDelTavoloSei` |
| promptSha256 | `932745b3ed94a9eef79b8e9f808f85de321dd7572b11629ee67bc709e8e3ea52` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.ContoDelTavoloSei.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-3b52ac83-ecce-41c5-965c-838a8e5a1bd6.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3312543 / `217152d6afb58891c78f2a9e9daec56889c5570305bd84217b294e5f13ca0bdb` |
| Anteprima | [WebP](anteprime/base.items.ContoDelTavoloSei.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 15, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Lunga striscia arrotolata e bicchieri leggibili; nessuna scritta. |
| Anomalie visive | Striscia larga e continua con riccioli e rotolo, più simile a carta in rotolo che a scontrino stampato; quattro bicchieri con residui. Posacenere verde a sinistra simile a quello di card.png: possibile ripresa non richiesta della scena da tavolo. Nessuna persona o mano, testo, etichetta o marca. |
| Giudizio del proprietario | le altre mi piacciono |

### Sigaretta Accesa

| Campo | Valore |
|---|---|
| bindingName | `base.items.SigarettaAccesa` |
| promptSha256 | `6328999e7b0d92ed34f9dc16fea58f738f4e3ccbd797bd7bb076f5b27e3863ff` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.SigarettaAccesa.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-34fcb9c8-57ac-4220-b4f5-823119884b81.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2976321 / `e81e87720ef22426dfded1c632891d4e899f8b51de33862be5f197979e669fde` |
| Anteprima | [WebP](anteprime/base.items.SigarettaAccesa.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 16, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Sigaretta e posacenere leggibili; brace minuta, fumo sottile. |
| Anomalie visive | Una sigaretta accesa e un posacenere metallico ammaccato, con incavi e parete verde scrostata. Il colore e gli incavi ricordano il posacenere di card.png, benché qui appaia di latta: possibile ripresa dal riferimento. Nessuna persona o mano, testo, etichetta o marca. |
| Giudizio del proprietario | le altre mi piacciono |

### Pasticca Abbandonata

| Campo | Valore |
|---|---|
| bindingName | `base.items.PasticcaTrovataSulBancone` |
| promptSha256 | `2127a41e394f4757f6f3302d9a196a2f3b4196745a3aec28e8004be9ccedd2e5` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`; 2. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.PasticcaTrovataSulBancone.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-78789b1e-5da6-4d60-8399-c0a3a7c6a0c4.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 3025513 / `f39bdf1abc9b2163c9c961172a0dc6e547f198c5e91d977f344366ed9277a09d` |
| Anteprima | [WebP](anteprime/base.items.PasticcaTrovataSulBancone.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt 17, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Volto e mano che copre leggibili; riflesso minuto, pillola non riconoscibile. |
| Anomalie visive | Celestina con due braccia e due mani visibili, una sul bancone e una al volto; mano in primo piano molto grande. Tuta vinaccia/viola bruno anziché viola netto. Avventore anonimo a sinistra con possibile cappuccio abbassato. Etichette sulle bottiglie di sfondo, nessun testo o marchio decifrabile. Fra le dita solo un piccolo riflesso giallo-rosso: pillola, compressa o capsula non riconoscibile. card.png non allegato. |
| Giudizio del proprietario | le altre mi piacciono |

### Verifiche del lotto 8

Originali verificati identici byte per byte ai file restituiti; anteprime 512 × 512 px, WebP qualità 80. Verifiche: `git diff --check` verde; `python scripts/check-rules.py` verde; `python scripts/check-links.py` con gli stessi 22 link rotti del controllo preliminare sulla base `bb3ff3b`, nessuno nuovo (nessuno nel registro). Nessuna modifica a file normativi, codice, catalogo, atlante o client. Originali esclusi da git; nessun push. Lotto lasciato aperto, tutti i giudizi in attesa.


### Primo giro di correzioni — Lotto 8 — 30 novembre 2026

Giudizio del proprietario, riportato letteralmente:

> mescolone non mi piace, lo rifarei come un cocktail mefitico in un bicchiere di plastica
>
> amaro non può essere pieno fino all'orlo
>
> le altre mi piacciono
>

Le altre quindici immagini sono approvate con «le altre mi piacciono». Due richieste, una per carta; suffisso -2, versioni precedenti conservate. Mescolone: nuova composizione con la prima immagine come riferimento stilistico; Amaro: correzione locale con il solo originale da correggere. Nessuna chiusura del lotto.

#### com.items.MarvelousCocktail — versione 2

Allegato unico: `originali/com.items.MarvelousCocktail.png`, SHA-256 `018ff12355ab9c6bb7fe9a61bd4ecb1858d4c1c022dc3d7d672612650b0e244d`.

~~~text
Use attachment 1 only as a reference for the hand-inked comic style, palette, painted texture and dive-bar setting. Create a new square opaque full-bleed illustration of a noxious-looking cocktail in one cheap, thin, translucent disposable plastic cup with horizontal ribs, a rolled lip and a slightly crumpled side, standing on the worn walnut bar counter. The cup is large and centred, seen from a slightly high three-quarter angle. Inside it, a murky cocktail swirls in sickly dull green, faded violet and cloudy amber, with a few unpleasant bubbles and a thin curling wisp of pale foul-looking vapour rising above it. Keep the liquid visibly below the rim and leave a clear empty band of cup above its surface. The plastic cup must be unmistakable at 60 pixels, with one coherent physically plausible shape. Do not retain the glass carafe, its narrow neck or its rounded belly. Keep the background dark, simple and less sharp, the restrained walnut, tobacco, dusty green and oxblood palette, irregular dark ink contours and worn print texture. One clear warm side light with a consistent cast shadow anchoring the cup. No people or hands, extra objects, labels, stickers, text, letters, numbers, logos, brands, watermarks, card frames or borders.
~~~

#### base.items.AmaroNelBicchiereDiPlastica — versione 2

Allegato unico: `originali/base.items.AmaroNelBicchiereDiPlastica.png`, SHA-256 `18937efa1730834690f38afe563b826bffc60ab3db2d260db0000c3fc7a7d9d7`.

~~~text
Edit attachment 1 locally. Lower the dark brown herbal liqueur inside the white plastic cup to approximately half the cup's height. Show a clearly visible empty inner wall between the liquid surface and the rim, including at the crushed side, so the drink is unmistakably well below the brim. Keep the existing cup's outer shape, horizontal ribs, rolled rim and crushed side unchanged. Preserve the same cup size and position, bar table, background, composition, warm side lighting, cast shadow, colours, ink contours and painted texture. Do not add any object or alter the rest of the scene. Keep a square opaque full-bleed comic illustration, with no people, hands, text, labels, logos, watermarks or borders.
~~~

#### Risultati del primo giro — Lotto 8

Prompt preventivi nel commit `900e1a0`. Due richieste riuscite, nessun rifiuto né rilancio. Originali copiati byte per byte; anteprime WebP 512 × 512, qualità 80. Le due versioni 2 restano in attesa del giudizio del proprietario.

##### Mescolone Micidiale — versione 2

| Campo | Valore |
|---|---|
| bindingName | `com.items.MarvelousCocktail` |
| promptSha256 | `242b4332099aab575b3cfa7ed70c038db58fd5d98871cb8ce4bdc97aa4547233` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `originali/com.items.MarvelousCocktail.png`, SHA-256 `018ff12355ab9c6bb7fe9a61bd4ecb1858d4c1c022dc3d7d672612650b0e244d` |
| Prompt riscritto | non esposto |
| source | `originali/com.items.MarvelousCocktail-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-8a35bc77-5f42-4b91-8b43-67b2cb42cc1d.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2541808 / `6f59403ac63f88cccecb72e95e49e1d0b28133dcecff08fe0bce2c1826a8e75c` |
| Anteprima | [WebP](anteprime/com.items.MarvelousCocktail-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt preventivo della carta, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno; versione 1 conservata. |
| Controllo a 60 px | Bicchiere di plastica e strati torbidi leggibili; vapore sottile. |
| Anomalie visive | Bicchiere unico traslucido a coste con parete piegata, liquido sotto il bordo, bolle e vapore. Nessuna caraffa. Nessuna persona o mano, testo, etichetta o marca visibile; nessuna ripresa evidente di elementi di card.png (non allegato). |
| Giudizio del proprietario | vanno bene |

##### Amaro nel Bicchiere di Plastica — versione 2

| Campo | Valore |
|---|---|
| bindingName | `base.items.AmaroNelBicchiereDiPlastica` |
| promptSha256 | `3d84c5f201375dcf20a68ee1e0f319a9e303a98993ce9bbee22d193bbd526aa7` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `originali/base.items.AmaroNelBicchiereDiPlastica.png`, SHA-256 `18937efa1730834690f38afe563b826bffc60ab3db2d260db0000c3fc7a7d9d7` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.AmaroNelBicchiereDiPlastica-2.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-62154079-3a96-497a-9b69-69467a8bef3f.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2703541 / `fb0a427574d38631ce11e9bb6e34a8182b527b1d785612ccdbc090254122bc1f` |
| Anteprima | [WebP](anteprime/base.items.AmaroNelBicchiereDiPlastica-2.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt preventivo della carta, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno; versione 1 conservata. |
| Controllo a 60 px | Due aperture e due superfici del liquido visibili; forma incoerente. |
| Anomalie visive | Il livello è sotto il bordo superiore, ma una seconda apertura con bordo e liquido compare nella parete anteriore: forma impossibile e liquido duplicato. Nessuna persona o mano, testo, etichetta o marca visibile; nessuna ripresa evidente di elementi di card.png (non allegato). |
| Giudizio del proprietario | riprova l'amaro |

Verifiche del giro: `git diff --check` verde; `python scripts/check-rules.py` verde; `python scripts/check-links.py docs/design/set-base/sb-32/registro.md` verde, nessun link rotto. Originali identici byte per byte ai file restituiti; entrambe le anteprime WebP 512 × 512, qualità 80; pagina con 17 carte e versioni precedenti conservate. Lotto aperto; nessun push.

### Secondo giro di correzioni — Lotto 8 — 30 novembre 2026

Giudizio del proprietario: «riprova l'amaro». Una richiesta per Amaro, versione 3; nessun nuovo giudizio su Mescolone 2. Si riparte dalla versione 1 per non trascinare la doppia apertura della versione 2. Correzione locale con il solo originale da correggere; versioni precedenti conservate, lotto aperto.

#### base.items.AmaroNelBicchiereDiPlastica — versione 3

Allegato unico: `originali/base.items.AmaroNelBicchiereDiPlastica.png`, SHA-256 `18937efa1730834690f38afe563b826bffc60ab3db2d260db0000c3fc7a7d9d7`.

~~~text
Edit attachment 1. Keep exactly one white disposable plastic cup with one continuous outer wall, one base and ONE opening at the top, bounded by ONE rolled rim. Reduce the amount of dark brown herbal liqueur so that it is clearly below the brim. Inside the existing top opening, paint a broad empty ivory inner wall descending from the back rim to ONE recessed dark oval liquid surface. The opaque front wall naturally hides the front portion of that liquid surface. The drink must only be visible THROUGH THE TOP OPENING. The entire exterior front wall must remain solid, opaque white plastic with its original ribs and crushed side: no cutaway, window, hole, second lip, second cup, stacked cup or second visible liquid surface. Preserve the cup's size, position and outer silhouette, the bar table, background, warm side light, cast shadow, palette, irregular ink contours and painted texture. Keep the square opaque full-bleed illustration. No people, hands, text, labels, logos, brands, frames or watermarks.
~~~

#### Risultato del secondo giro — Amaro versione 3

Prompt preventivo nel commit `f7c046c`. Una generazione, nessun rifiuto o rilancio. Originale copiato byte per byte; anteprima WebP 512 × 512, qualità 80.

| Campo | Valore |
|---|---|
| bindingName | `base.items.AmaroNelBicchiereDiPlastica` |
| promptSha256 | `a42bdb3be505be8707f6f4611c388564d1432a1dfa0e105720674a493b1a7b71` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | unico: `originali/base.items.AmaroNelBicchiereDiPlastica.png`, SHA-256 `18937efa1730834690f38afe563b826bffc60ab3db2d260db0000c3fc7a7d9d7` |
| Prompt riscritto | non esposto |
| source | `originali/base.items.AmaroNelBicchiereDiPlastica-3.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c7e-7b53-7e02-9ce7-1ccd39cef22f/exec-4df1ac39-7065-482f-bbe6-6381a3b0c3d0.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2698205 / `ae39e47cdb1cfc3681dfefccabd9c6e85f4b6f37d7179fa70f73d566734abb5a` |
| Anteprima | [WebP](anteprime/base.items.AmaroNelBicchiereDiPlastica-3.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt preventivo della carta, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno; versioni 1 e 2 conservate. |
| Controllo a 60 px | Un solo bicchiere e una sola superficie del liquido; fascia interna vuota visibile sotto il bordo. |
| Anomalie visive | Bicchiere unico coerente, con parete esterna opaca e lato schiacciato; liquido visibile soltanto attraverso la sola apertura superiore, sotto il bordo. Nessuna seconda apertura o superficie duplicata. Nessuna persona o mano, testo, etichetta o marca visibile. card.png non allegato; nessuna ripresa evidente di suoi elementi. |
| Giudizio del proprietario | vanno bene |

Verifiche del secondo giro: `git diff --check`, `python scripts/check-rules.py` e `python scripts/check-links.py docs/design/set-base/sb-32/registro.md` verdi. Originale identico byte per byte al file restituito; anteprima verificata a 60 px; riferimenti della pagina esistenti e tutte le versioni conservate. Lotto aperto; nessun push.

### Giudizio sulle correzioni — Lotto 8 — 30 novembre 2026

Giudizio del proprietario: «vanno bene». Approvate Mescolone Micidiale versione 2 (`com.items.MarvelousCocktail-2`) e Amaro nel Bicchiere di Plastica versione 3 (`base.items.AmaroNelBicchiereDiPlastica-3`). Restano le approvazioni delle altre quindici immagini («le altre mi piacciono»). Versioni precedenti conservate. Nessuna chiusura del lotto e nessuna decisione della regia.

## Chiusura del lotto 8

30 novembre 2026. Dopo due giri di correzione tutte le 17 immagini hanno il giudizio favorevole del proprietario; alla rassegna della regia: «Approvo, chiudi» ([D223](../../../set-base-decisioni.md#decisioni-del-proprietario)). Versioni scelte:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| Negroni Trovato per Terra | `com.items.CocktailOnTheGround` | 1 | [WebP](anteprime/com.items.CocktailOnTheGround.webp) |
| Bionda da 66, Calda | `com.items.RottenBeer` | 1 | [WebP](anteprime/com.items.RottenBeer.webp) |
| Doppio Malto da Discount | `com.items.AnotherRottenBeer` | 1 | [WebP](anteprime/com.items.AnotherRottenBeer.webp) |
| Mescolone Micidiale | `com.items.MarvelousCocktail` | 2 | [WebP](anteprime/com.items.MarvelousCocktail-2.webp) |
| Amaro nel Bicchiere di Plastica | `base.items.AmaroNelBicchiereDiPlastica` | 3 | [WebP](anteprime/base.items.AmaroNelBicchiereDiPlastica-3.webp) |
| Espresso della Macchinetta | `base.items.EspressoDelDistributore` | 1 | [WebP](anteprime/base.items.EspressoDelDistributore.webp) |
| Kebab Abbandonato | `base.items.PaninoDelKebab` | 1 | [WebP](anteprime/base.items.PaninoDelKebab.webp) |
| Acqua Minerale Sgasata | `base.items.MezzaMineraleSgasata` | 1 | [WebP](anteprime/base.items.MezzaMineraleSgasata.webp) |
| Guanti da Officina | `base.items.GuantiDaOfficina` | 1 | [WebP](anteprime/base.items.GuantiDaOfficina.webp) |
| Giubbotto di Finta Pelle | `base.items.GiubbottoDiFintaPelle` | 1 | [WebP](anteprime/base.items.GiubbottoDiFintaPelle.webp) |
| Casco da Cantiere | `base.items.CascoDaLavoro` | 1 | [WebP](anteprime/base.items.CascoDaLavoro.webp) |
| Ghiaccio nel Tovagliolo | `base.items.GhiaccioNelTovagliolo` | 1 | [WebP](anteprime/base.items.GhiaccioNelTovagliolo.webp) |
| Santino di San Briaco | `base.items.SantinoDellaPortinaia` | 1 | [WebP](anteprime/base.items.SantinoDellaPortinaia.webp) |
| Grappa della Casa | `base.items.GrappaDellaCasa` | 1 | [WebP](anteprime/base.items.GrappaDellaCasa.webp) |
| Conto del Tavolo Sei | `base.items.ContoDelTavoloSei` | 1 | [WebP](anteprime/base.items.ContoDelTavoloSei.webp) |
| Sigaretta Accesa | `base.items.SigarettaAccesa` | 1 | [WebP](anteprime/base.items.SigarettaAccesa.webp) |
| Pasticca Abbandonata | `base.items.PasticcaTrovataSulBancone` | 1 | [WebP](anteprime/base.items.PasticcaTrovataSulBancone.webp) |

Posacenere di Vetro e il token Bottiglia Spaccata restano le immagini scelte col campione ([D192](../../../set-base-decisioni.md#decisioni-del-proprietario)): con questo lotto hanno un’illustrazione 124 delle 125 classi del Set Base. Manca Addosso!!! (`com.last.Struggle`), l’ultima risorsa generica, che nessun lotto aveva in elenco: la regia l’ha notato dopo la chiusura, va in un lotto a parte. Originali scelti verificati presenti in `originali/`, fuori da git; anteprime 512×512 WebP qualità 80. Note della regia per la passata di omogeneità (D206): in Doppio Malto da Discount 1 la crepa sul fondo si legge poco a 60 px; in Pasticca Abbandonata 1 la pillola non è riconoscibile, come chiede la guida. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.

## Lotto 9 — Addosso!!!

[Prompt letterale](lotto-09-addosso.md), commit `37347ec`; entrambe le impronte degli allegati coincidono. Una generazione con i due allegati prescritti nell'ordine; nessun rifiuto, rilancio o tentativo scartato. Modello e riscrittura non esposti. Prompt senza delimitatori né ritorno finale, SHA-256 su UTF-8 con ritorni LF. Originale copiato byte per byte fuori da git; anteprima WebP 512 × 512, qualità 80. [Pagina di giudizio](giudizio-lotto-09.html). Sandbox non inizializzabile: letture, copie e verifiche tramite escalation. Controllo dell'immagine intera e della riduzione a 60 px; giudizio del proprietario riportato nella tabella.

| Campo | Valore |
|---|---|
| bindingName | `com.last.Struggle` |
| promptSha256 | `2ef32d83f6aa54561ae364503cad0e60dc99b8ab7896305bb70cf7fb337bffa2` |
| tool / model / date | `image_gen.imagegen` / non esposto / 2026-11-30 |
| Allegati effettivi | 1. `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`; 2. `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a` |
| Prompt riscritto | non esposto |
| source | `originali/com.last.Struggle.png` |
| File restituito | `C:/Users/gesucca/.codex/generated_images/01a22c9f-7805-7331-93c3-2b86a4a0d64a/exec-bb842def-87bb-4f6c-94af-02b42ed4490d.png` |
| sourceWidth / sourceHeight | 1254 / 1254 px |
| sourceBytes / sourceSha256 | 2792236 / `e1edc9f49f3f53a6d44800d79f19533bfc201f493b0b8cea6bc8830e0e08651f` |
| Anteprima | [WebP](anteprime/com.last.Struggle.webp), 512 px, qualità 80 |
| Associazione | certa: unica risposta al prompt, nessuna selezione tra varianti |
| Tentativi scartati | Nessuno. |
| Controllo a 60 px | Carica a testa bassa leggibile; il piano del tavolo è visibile di traverso, ma il salto oltre il tavolo è ambiguo. Nessun testo, etichetta o volto riconoscibile; nessuna figura ricorda chiaramente un personaggio ricorrente. Due braccia e due pugni al soggetto; una mano e un braccio visibili nella sagoma al bordo, il resto è fuori campo. |
| Giudizio del proprietario | «L'immagine mi piace, va bene così.» |

## Chiusura del lotto 9

30 novembre 2026. Il proprietario approva la prima versione: «L'immagine mi piace, va bene così.», e chiede di metterla nell'atlante insieme ai lotti 1–8 ([D224](../../../set-base-decisioni.md#decisioni-del-proprietario)). Versione scelta:

| Carta | bindingName | Versione | Anteprima |
|---|---|---:|---|
| Addosso!!! | `com.last.Struggle` | 1 | [WebP](anteprime/com.last.Struggle.webp) |

Con questo lotto tutte le 125 classi del Set Base (117 carte, 7 personaggi, il token) hanno un’illustrazione scelta: lotti 1–9 più il campione (D193). Originale verificato presente in `originali/`, fuori da git; anteprima 512×512 WebP qualità 80. Nota della regia per la passata di omogeneità (D206): a 60 px il salto oltre il tavolo si legge poco, la carica a testa bassa sì. Nessuna integrazione nell’atlante in questo lotto. Nessun comportamento di gioco o atteso modificato.

## Passata di omogeneità — fase 1 (D226)

30 novembre 2026. Copie riproducibili in `omogenee/` (fuori da git); [foglio di giudizio](omogeneita/giudizio-fase-1.html).

- [Script](omogeneita/correggi.mjs): SHA-256 `62363306533a876d03e5ae4bb4a165e973ecd2d1cb213c154cdc56424e36e1d9`.
- [Parametri](omogeneita/parametri.json): SHA-256 `6a7c821079b981e288d42bb4bfa4b3d2103d9bdeb11f5a5a308c493efe22b9f7`.
- Riferimento: L 0.214084 · C 0.126775 · S 0.580251 · W 0.184333.
- Mediana prima: L 0.232065 · C 0.143488 · S 0.536476 · W 0.195304; dopo: L 0.220495 · C 0.133278 · S 0.533129 · W 0.190727.
- Mescolone Micidiale copiato invariato. Misure, fattori e impronte delle 125 immagini in [misure.json](omogeneita/misure.json).
- Clamp raggiunto da 7 immagini: `base.cesira.ContoSalato` (C); `base.items.AmaroNelBicchiereDiPlastica` (C, L); `base.items.CascoDaLavoro` (C, L); `base.items.ContoDelTavoloSei` (C, L); `base.items.EspressoDelDistributore` (C); `base.items.GhiaccioNelTovagliolo` (C, L); `base.rocco.NoccheSbucciate` (C).
- Determinismo: due esecuzioni hanno prodotto 251 file identici byte per byte (125 PNG, 125 WebP e misure.json). Tutti i 125 originali hanno ancora l’impronta in assets.json.

La maschera rosa è stata provata e scartata su indicazione della regia: sotto la luce calda la tonalità del cocktail si sovrappone a pelle, legno e cuscini. Per le classi di Duccio il fattore di saturazione non scende sotto 1, dopo il clamp. Nelle anteprime il cocktail rosa rimane riconoscibile; la correzione agisce sull’intera immagine.

| Classe | Fattore prima della regola | Dopo | Cambiato |
|---|---:|---:|---|
| `base.character.Rocco` | 0.999198 | 1.000000 | sì |
| `base.rocco.Capocciata` | 1.068765 | 1.068765 | no |
| `base.rocco.EAllora` | 1.147119 | 1.147119 | no |
| `base.rocco.Incassare` | 1.087800 | 1.087800 | no |
| `base.rocco.NeHoPreseDiPeggio` | 1.085854 | 1.085854 | no |
| `base.rocco.NoccheSbucciate` | 1.010380 | 1.010380 | no |
| `base.rocco.PrimaIo` | 1.048189 | 1.048189 | no |
| `base.rocco.TeLoSpiegoIo` | 1.089621 | 1.089621 | no |
| `base.rocco.TestaDura` | 1.068771 | 1.068771 | no |
| `base.rocco.bound.AlzoLaVoce` | 1.090263 | 1.090263 | no |
| `base.rocco.bound.Colpetto` | 1.043071 | 1.043071 | no |
| `base.rocco.bound.MiRialzo` | 1.123685 | 1.123685 | no |

Verifiche: `git diff --check` senza segnalazioni; `python scripts/check-rules.py` verde; `python scripts/check-links.py` segnala i 22 link rotti preesistenti, nessuno nuovo. Pagina: 125 classi e 250 immagini presenti, sintassi JavaScript verificata.

Giudizio del proprietario: In attesa.

## Passata di omogeneità — fase 2 (D227)

Audit sui dodici originali scelti; il riferimento ha SHA-256 `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`. In corso: prompt prima delle modifiche; giudizio visivo del proprietario da acquisire.

| Classe e versione | Lato destro visibile | Posizione | Forma conforme | Esito |
|---|---|---|---|---|
| `base.character.Rocco-3` | sì | destra | no, due punti | da correggere |
| `base.rocco.Capocciata-2` | sì | destra | sì | ok |
| `base.rocco.EAllora-3` | sì | destra | sì | ok |
| `base.rocco.Incassare` | sì | destra | sì | ok |
| `base.rocco.NeHoPreseDiPeggio-3` | sì | destra | no, forma incompleta | da correggere |
| `base.rocco.NoccheSbucciate-5` | sì | destra | sì | ok |
| `base.rocco.PrimaIo-3` | sì | destra | sì | ok |
| `base.rocco.TeLoSpiegoIo-3` | sì | destra | sì | ok |
| `base.rocco.TestaDura-2` | sì | destra | sì | ok |
| `base.rocco.bound.AlzoLaVoce` | no, coperto | nessuno visibile | non valutabile | ok |
| `base.rocco.bound.Colpetto-2` | sì | destra | sì | ok |
| `base.rocco.bound.MiRialzo-4` | sì | destra | sì | ok |

### Prompt di modifica

Un solo originale allegato per richiesta. Strumento previsto: `image_gen.imagegen`; data: 2026-11-30. Hash calcolato sui byte UTF-8 del solo testo nel blocco, senza newline finale.

**`base.character.Rocco-3`** — promptSha256: `198d8692c1bc4f2df3ee3033093bf84e2a61df7d2faccbdd0d20803efd7d0950`

```text
Edit only the neck area of the man in the attached original. Remove the extra dot and redraw the tattoo on the RIGHT side of his own neck (his right; the viewer's left when he faces the viewer). The tattoo is a circle with a cross inside, with the left half of the circle and the left arm of the cross left out and the tip of the lower arm detached like a dot, so that it reads as a question mark. The curve opens to the right and is never mirrored. This is his only tattoo. Keep everything else in the image unchanged.
```

**`base.rocco.NeHoPreseDiPeggio-3`** — promptSha256: `2a268097fa495e6dcab2fa886b8b246f687ce78e5b8ad33d09028d9d2979cf4d`

```text
Edit only the neck area of the man in the attached original. Redraw the tattoo on the RIGHT side of his own neck (his right; the viewer's left when he faces the viewer). The tattoo is a circle with a cross inside, with the left half of the circle and the left arm of the cross left out and the tip of the lower arm detached like a dot, so that it reads as a question mark. The curve opens to the right and is never mirrored. This is his only tattoo. Keep everything else in the image unchanged.
```

Il prompt per Nocche Sbucciate presente nel commit preliminare non viene usato: l’ingrandimento dell’originale completo mostra il punto, inizialmente tagliato dal ritaglio.

### Esiti e composizione

- `base.character.Rocco-3`: un tentativo `image_gen.imagegen`; punto in più eliminato, ma forma risultante a P e diversa dal riferimento. Inutilizzabile; nessuna nuova versione.
- `base.rocco.NeHoPreseDiPeggio-3`: un tentativo `image_gen.imagegen`; la forma resta a P, diversa dal riferimento. Inutilizzabile; nessuna nuova versione.
- Nessun rettangolo applicato: `tatuaggio/rettangoli.json` è vuoto. Script deterministico `tatuaggio/componi.mjs`, SHA-256 `a7251ae945290661665b5728456755e14722a73675d915764bea0ce86de56dda`. Nessuna verifica di identità esterna applicabile, perché non è stata prodotta alcuna composizione.
- Nessuna nuova versione, anteprima di versione o copia corretta da produrre; le copie della fase 1 restano il confronto. I ritagli dei due tentativi sono nella pagina di giudizio.

I file integrali dei tentativi sono nelle uscite locali dello strumento `image_gen.imagegen`, rispettivamente `exec-f9aedb81-e8f8-4ceb-86d7-da971d473cc3.png` (SHA-256 `ed10bfb08326bffa4441ce21c6504e15acd391b72622c31d0bf1a330e9acadf`) ed `exec-5dfc953e-ad73-4b60-89ce-fa3571f7cc89.png` (SHA-256 `6d3fde89bed14fecfbef71bb967c2944ff21ad0b3def45786276e60f39de4a31`).

Verifiche: `git diff --check` senza errori (Git segnala una conversione CRLF su un file altrui); `python scripts/check-rules.py` verde; `python scripts/check-links.py` segnala i 22 link rotti preesistenti. Lo script di composizione si avvia con la lista vuota; non è stato esercitato su una composizione reale.

Giudizio del proprietario: In attesa.

## Chiusura di SB-32

30 novembre 2026. Dopo la fase 3 della passata di omogeneità (atlanti dalle copie corrette, `bad1044`) e la prova del proprietario su iPhone: «Va bene, chiudi» ([D230](../../../set-base-decisioni.md#decisioni-del-proprietario)). Le 125 illustrazioni del Set Base sono quelle di D193 e dei lotti 1–9; nel client arrivano come copie corrette dalla passata di omogeneità (D227), mentre i tatuaggi di Duccio restano come scelti (D228). Ogni riquadro ha in [assets.json](assets.json) la sorgente corretta, l’originale da cui viene con la sua impronta, la decisione che l’ha scelto e l’impronta dei parametri della correzione. Originali in `originali/` e copie in `omogenee/`, fuori da git. Nessun comportamento di gioco modificato.
