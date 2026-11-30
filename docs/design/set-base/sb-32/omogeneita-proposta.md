# SB-32 — Passata di omogeneità: proposta di metodo

30 novembre 2026. Proposta della regia per la passata di [D206](../../../set-base-decisioni.md#decisioni-del-proprietario): tutte le illustrazioni scelte si rivedono insieme e si portano a colori, saturazione, luminosità e contrasto comuni. Le versioni sono quelle dell’atlante accettato ([D225](../../../set-base-decisioni.md#decisioni-del-proprietario)). Lo strumento per guardarle è il [foglio affiancato](omogeneita/foglio.html): 125 anteprime per lotto, a 60, 96 o 160 px, ordinabili per luminosità, saturazione e calore.

## Misure

Misure sugli originali scelti, ridotti a 256 px. **L** è la luminosità media e **C** il contrasto (deviazione della luminosità). **S** è la saturazione media, **W** il calore (rosso meno blu); i valori vanno da 0 a 1. Riferimento: l’interno del bar approvato ([`s2-interno.webp`](../../carriere/asset/tutorial/sfondi/s2-interno.webp)), da cui la guida prende palette e luce.

| Gruppo | Immagini | L | C | S | W |
|---|---:|---:|---:|---:|---:|
| Interno del bar (riferimento) | 1 | 0,214 | 0,129 | 0,575 | 0,183 |
| Tutte, mediana | 125 | 0,230 | 0,144 | 0,538 | 0,195 |
| Campione (D193) | 10 | 0,229 | 0,142 | 0,597 | 0,199 |
| Lotto 1, Spazienzio (D204) | 10 | 0,244 | 0,156 | 0,626 | 0,247 |
| Lotto 2, Mara (D208) | 10 | 0,215 | 0,136 | 0,454 | 0,148 |
| Lotto 3, Celestina (D212) | 11 | 0,231 | 0,135 | 0,509 | 0,190 |
| Lotto 4, Piera (D214) | 10 | 0,203 | 0,134 | 0,493 | 0,160 |
| Lotto 5, Beppe (D218) | 10 | 0,219 | 0,138 | 0,540 | 0,197 |
| Lotto 6, Sergio e Duccio (D219) | 22 | 0,222 | 0,144 | 0,504 | 0,184 |
| Lotto 7, generiche (D221) | 24 | 0,237 | 0,150 | 0,542 | 0,223 |
| Lotto 8, oggetti (D223) | 17 | 0,246 | 0,152 | 0,607 | 0,234 |
| Lotto 9, Addosso!!! (D224) | 1 | 0,196 | 0,136 | 0,529 | 0,173 |

Le differenze dipendono più dal lotto che dalla singola carta, ed è questo il senso di «buttate lì» di D206:

- Spazienzio e gli oggetti sono i più saturi e caldi, con la pelle di Spazienzio che va all’arancio.
- Mara e Piera sono i più spenti e freddi.
- Gli oggetti sono anche più chiari e contrastati, perché sono primi piani su fondo chiaro.

Venticinque immagini escono di oltre due deviazioni dalla mediana in almeno una misura. Le più lontane sono:

- **più chiare e contrastate:** Conto del Tavolo Sei, Casco da Cantiere, Ghiaccio nel Tovagliolo, Amaro nel Bicchiere di Plastica;
- **più scure:** Sergio (il personaggio), SPEDIAMOTI DUNQUE IN O-AHIO, Duccio (il personaggio), Chiave da Tredici;
- **più sature:** le birre, il Negroni, la Bottiglia Spaccata, GARGANTUESCO IMPATTO SUL TU;
- **più calde:** VIOLENZAZIONE, Spazienzio (il personaggio), Nocche Sbucciate.

## Metodo proposto

**Fase 1 — correzione di colore con uno script, senza rigenerare.** Uno script deterministico, tracciato nel repository, legge ogni originale scelto e scrive una copia corretta in `omogenee/`. Come `originali/`, quella cartella sta fuori da git: è riproducibile dallo script e dagli originali. Per ogni immagine lo script:

- sposta calore, saturazione, contrasto e luminosità media verso il riferimento dell’interno del bar;
- lo fa solo per una parte della distanza (proposta: 60%), così ogni immagine tiene il suo carattere;
- non cambia mai una misura di oltre il 25% in più o il 20% in meno.

Restano fuori le eccezioni volute:

- il Mescolone Micidiale, spento di proposito;
- il rosa del cocktail di Duccio, unico colore fuori palette per la guida;
- le carte che il proprietario indica dal foglio.

Parametri ed esclusioni stanno in un file JSON tracciato, e `assets.json` registra per ogni riquadro la correzione e l’impronta dell’originale da cui viene. La [prova](omogeneita/prova.jpg) mostra nove anteprime prima e dopo, con questi parametri: Spazienzio perde l’arancio, gli oggetti scendono di tono, Mara si scalda appena.

Si giudica sull’insieme: un foglio prima e dopo, affiancato come questo, e il proprietario approva, cambia la forza o esclude carte.

**Fase 2 — ritocchi mirati, solo dove il colore non basta.** Per le carte che il proprietario indica, si usa una modifica locale con maschera o una rigenerazione, con prompt e provenienza registrati come nei lotti. Le note lasciate alle chiusure dei lotti sono candidate, non obblighi:

- la tuta di Celestina che tende al prugna (lotto 3) e i vestiti neri di Piera che tendono al marrone (lotto 4): probabilmente basta la fase 1, da verificare sul foglio;
- il tatuaggio di Duccio che cambia lato e verso (lotto 6): è identità del personaggio; la regia raccomanda di uniformarlo con modifiche locali;
- le braccia muscolose di Duccio e il tricolore di (Dis)onore alla Bandiera (lotto 6): accettati con le versioni; la regia raccomanda di lasciarli;
- lo sfondo di Tecnica del Carapace Mentale, che si legge come interno (lotto 7);
- la crepa di Doppio Malto da Discount (lotto 8) e il salto di Addosso!!! (lotto 9), poco leggibili a 60 px: la regia raccomanda di lasciarli.

**Fase 3 — atlante, prova e chiusura.** `assets.json` punta alle copie corrette e si rifanno gli atlanti con `./client-web/run.ps1 -Task Atlas`: stesse due immagini 2048×2048, nessun riquadro in più, e `Size` va rimisurato. Seguono le stesse verifiche di D225 e la prova di leggibilità sull’iPhone del proprietario; poi la chiusura di SB-32.

## Domande al proprietario

1. **Riferimento:** l’interno del bar approvato (raccomandato, perché è la base della guida) o la mediana delle 125 immagini? Sono vicini; il bar è un po’ più scuro e più saturo.
2. **Forza della fase 1:** 60% della distanza (raccomandato), più leggera (40%) o piena (100%)? Con 100% le immagini si somigliano di più ma perdono la differenza fra scene buie e primi piani.
3. **Eccezioni:** solo Mescolone e il cocktail di Duccio, o altre carte che dal foglio devono restare come sono?
4. **Fase 2:** fra le note sopra, quali ritocchi? Raccomandazione: solo il tatuaggio di Duccio, più quelle che il foglio dopo la fase 1 mostra ancora fuori.

Nessun comportamento di gioco, atteso o file del client cambia con questa proposta.
