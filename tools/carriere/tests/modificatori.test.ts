// CA-0e: il catalogo dei modificatori di incontro (docs/carriere/modificatori.md), la risoluzione dei nomi di [Modificatori: …], gli errori
// nuovi del formato 0.2 (F12) e i modificatori nei pacchetti (F13). Tutto in memoria, salvo il catalogo e le storie vere.
import test from 'node:test';
import assert from 'node:assert/strict';
import {mazzi, carriera, cast, catalogo, mdCatalogo, mdPrincipale, mdProva, mdTutorial} from './aiuto.ts';
import {converti} from '../src/converti.ts';
import {controllaGrafo} from '../src/grafo.ts';
import {controllaModificatori, leggiCatalogo, modificatoriUsati, PRIMITIVE, type Catalogo} from '../src/modificatori.ts';
import {improntaModificatori, serializza, costruisciPacchetto, type Pacchetto} from '../src/pacchetto.ts';
import {esaminaPacchetti, type Fonti} from '../src/pacchetti.ts';

const riga = (id: string, nome: string, primitiva: string, parametri: string, testo = 'Un testo.') =>
  `| \`${id}\` | ${nome} | ${testo} | ${primitiva} | \`${parametri}\` |`;
const mdCatalogoDi = (...righe: string[]) =>
  `# Catalogo di prova\n\nVersione **0.9 — 26 novembre 2026**.\n\n| Id | Nome | Testo | Primitiva | Parametri |\n|---|---|---|---|---|\n${righe.join('\n')}\n\n## Dopo\n`;
const leggi = (...righe: string[]) => leggiCatalogo(mdCatalogoDi(...righe), cast);
const errCatalogo = (...righe: string[]) => leggi(...righe).errori.join('\n');
const PESCA = riga('pesca-doppia', 'Pesca doppia', 'Pesca', 'chi: spazienzio; volte: 2');

/** La prova con dei modificatori dopo una partita: 1 è Mara contro Spazienzio (duello), 3 è Piera contro {alleato} (mara o spazienzio). */
const conModificatori = (partita: 1 | 3, nomi: string) => {
  const riga = partita === 1 ? '→ Partita 1: Mara (giocatore) contro Spazienzio\n' : '→ Partita 3: Piera (giocatore) contro {alleato}\n';
  assert.ok(mdProva.includes(riga));
  return mdProva.replace(riga, `${riga}\n[Modificatori: ${nomi}]\n`);
};
const statici = (md: string, cat: Catalogo) => controllaModificatori(carriera(md), cat);
const delGrafo = (md: string, cat: Catalogo) => controllaGrafo(carriera(md), undefined, cat).errori;

test('il catalogo vero ha i sei modificatori della principale e i quattro del tutorial, con le primitive di R08a e senza errori', () => {
  const r = leggiCatalogo(mdCatalogo, cast, mazzi);
  assert.deepEqual(r.errori, []);
  assert.equal(r.catalogo.versione, '0.4');  // CA-1m2: Bersagli e liste ffa-a della FFA del tutorial (DC46)
  assert.deepEqual(Object.keys(r.catalogo.voci), ['ce-l-hanno-tutti-con-te', 'il-cane-difende-le-sue-cose', 'la-cantina-e-buia',
    'ha-letto-i-tuoi-messaggi', 'ha-comprato-il-mazzo', 'societa-apri-e-chiudi', 'il-kebab-prima-di-tutto',
    'grappino-s-e-mangiato-mezzo-mazzo', 'sono-tutti-cotti', 'se-le-danno-fra-loro']);
  assert.deepEqual(PRIMITIVE, ['Vista', 'Pesca', 'Recupero', 'Bersagli', 'Protezione', 'Mazzo'], 'sei primitive, con Mazzo (R08a 2.7, DC40)');
  // CA-1m: ogni Mazzo porta le sue liste risolte per starter, come il server le legge nel pacchetto.
  const m = r.catalogo.voci;
  assert.deepEqual(Object.keys(m['il-kebab-prima-di-tutto'].liste ?? {}), ['starter-spazienzio']);
  assert.deepEqual(Object.keys(m['grappino-s-e-mangiato-mezzo-mazzo'].liste ?? {}), ['starter-spazienzio', 'starter-pino']);
  assert.deepEqual(Object.keys(m['sono-tutti-cotti'].liste ?? {}).sort(), ['starter-mara', 'starter-pino', 'starter-spazienzio']);
  assert.equal(m['ce-l-hanno-tutti-con-te'].liste, undefined, 'solo Mazzo ha le liste');
  assert.deepEqual([m['se-le-danno-fra-loro'].primitiva, m['se-le-danno-fra-loro'].parametri], ['Bersagli', {chi: ['computer'], verso: ['computer']}], 'DC46 (1)');
  // Il catalogo vero senza i mazzi del set non si controlla.
  assert.match(leggiCatalogo(mdCatalogo, cast).errori.join('\n'), /le liste di Mazzo si controllano solo coi mazzi del set/);
  const v = r.catalogo.voci;
  assert.deepEqual([v['societa-apri-e-chiudi'].primitiva, v['societa-apri-e-chiudi'].parametri], ['Recupero', {chi: ['sergio'], ogni: ['3']}], 'DC5 (3)');
  assert.deepEqual([v['la-cantina-e-buia'].primitiva, v['il-cane-difende-le-sue-cose'].primitiva], ['Vista', 'Protezione'], 'S1, lettura (a) (DC5 (2))');
});

test('la principale risolve ogni [Modificatori: …] nel catalogo e passa i controlli nuovi', () => {
  const c = carriera(mdPrincipale);
  assert.deepEqual(controllaModificatori(c, catalogo), []);
  assert.deepEqual(controllaGrafo(c, undefined, catalogo).errori, []);
  assert.equal(Object.keys(modificatoriUsati(c, catalogo)).length, 6);
});

test('righe del catalogo non valide: primitiva, parametri mancanti, in più, fuori dai limiti, posti sconosciuti, id', () => {
  assert.deepEqual(leggi(PESCA, riga('pesca-tripla', 'Pesca tripla', 'Pesca', 'chi: giocatore; volte: 3'),
    riga('ogni-due', 'Ogni due', 'Recupero', 'chi: computer; ogni: 2'), riga('ogni-cinque', 'Ogni cinque', 'Recupero', 'chi: sergio; ogni: 5')).errori, [], 'i limiti sono compresi');
  assert.match(errCatalogo(riga('mano-corta', 'Mano corta', 'Mano', 'chi: sergio; carte: 4')), /primitiva sconosciuta «Mano»/);
  assert.match(errCatalogo(riga('mazzo-corto', 'Mazzo corto', 'Mazzo', 'chi: sergio; carte: 12')), /carte/, 'Mazzo vuole chi e liste (2.7)');
  assert.match(errCatalogo(riga('pesca', 'Pesca', 'Pesca', 'chi: sergio; volte: 4')), /volte fuori dai limiti \(da 2 a 3\)/);
  assert.match(errCatalogo(riga('pesca', 'Pesca', 'Pesca', 'chi: sergio; volte: 1')), /volte fuori dai limiti/);
  assert.match(errCatalogo(riga('ogni', 'Ogni', 'Recupero', 'chi: sergio; ogni: 6')), /ogni fuori dai limiti \(da 2 a 5\)/);
  assert.match(errCatalogo(riga('ogni', 'Ogni', 'Recupero', 'chi: sergio; ogni: 1')), /ogni fuori dai limiti/);
  assert.match(errCatalogo(riga('pesca', 'Pesca', 'Pesca', 'chi: sergio')), /manca il parametro volte/);
  assert.match(errCatalogo(riga('scudo', 'Scudo', 'Protezione', 'chi: piera; volte: 2')), /parametro volte in più per Protezione/);
  assert.match(errCatalogo(riga('scudo', 'Scudo', 'Protezione', 'chi: gigi')), /posto sconosciuto gigi/);
  assert.match(errCatalogo(riga('scudo', 'Scudo', 'Protezione', 'chi: piera, mara')), /chi vuole un posto solo/);
  assert.match(errCatalogo(riga('scudo-rotto', 'Scudo', 'Protezione', 'chi: piera')), /l'id scudo-rotto non è il nome ridotto \(scudo\)/);
  assert.match(errCatalogo(PESCA, PESCA), /id doppio pesca-doppia/);
  assert.match(errCatalogo(riga('occhio', 'Occhio', 'Vista', 'chi: sergio; di: sergio; cosa: mano')), /chi e di sono lo stesso posto/);
  assert.match(errCatalogo(riga('occhio', 'Occhio', 'Vista', 'chi: sergio; di: giocatore; cosa: tutto')), /cosa vale mano o tavolo/);
  assert.match(errCatalogo(riga('mira', 'Mira', 'Bersagli', 'chi: giocatore; verso: sergio')), /mai il giocatore/);
  assert.match(leggiCatalogo('# Vuoto\n\nVersione **0.1 — oggi**.\n', cast).errori.join('\n'), /manca la tabella/);
});

test('un nome di [Modificatori: …] che non è nel catalogo è un errore', () => {
  const cat = leggi(PESCA).catalogo;
  assert.deepEqual(statici(conModificatori(1, 'pesca doppia'), cat), [], 'il nome si riduce come ogni identificativo');
  assert.match(statici(conModificatori(1, 'pesca doppia, non esiste'), cat).join('\n'), /partita al nodo nodo-b: modificatore sconosciuto non-esiste/);
});

test('Bersagli in un duello è un errore, in tutti contro tutti no', () => {
  const cat = leggi(riga('tutti-su-di-te', 'Tutti su di te', 'Bersagli', 'chi: spazienzio; verso: giocatore')).catalogo;
  assert.match(statici(conModificatori(1, 'tutti su di te'), cat).join('\n'), /tutti-su-di-te è Bersagli, che vale solo in tutti contro tutti/);
  // La FFA di III3b della principale ha Bersagli e passa (prova sopra); qui la stessa riga su una FFA della principale.
  const md = mdPrincipale.replace('[Modificatori: ce l\'hanno tutti con te]', '[Modificatori: tutti su di te]');
  const ffa = leggi(riga('tutti-su-di-te', 'Tutti su di te', 'Bersagli', 'chi: computer; verso: giocatore')).catalogo;
  assert.deepEqual(controllaModificatori(carriera(md), {...ffa, voci: {...catalogo.voci, ...ffa.voci}}), []);
});

test('due modificatori sullo stesso punto per lo stesso posto sono un errore; «computer» comprende ogni avversario', () => {
  const cat = leggi(PESCA, riga('pesca-ancora', 'Pesca ancora', 'Pesca', 'chi: spazienzio; volte: 3'),
    riga('pesca-di-tutti', 'Pesca di tutti', 'Pesca', 'chi: computer; volte: 2'), riga('pesca-mia', 'Pesca mia', 'Pesca', 'chi: giocatore; volte: 2'),
    riga('torna', 'Torna', 'Recupero', 'chi: spazienzio; ogni: 3'),
    riga('occhio', 'Occhio', 'Vista', 'chi: spazienzio; di: giocatore; cosa: mano'), riga('buio', 'Buio', 'Vista', 'chi: giocatore; di: spazienzio; cosa: tavolo'),
    riga('buio-su-piera', 'Buio su Piera', 'Vista', 'chi: giocatore; di: piera; cosa: tavolo'),
    riga('occhio-di-tutti', 'Occhio di tutti', 'Vista', 'chi: computer; di: giocatore; cosa: mano')).catalogo;
  const err = (nomi: string) => statici(conModificatori(1, nomi), cat).join('\n');
  assert.match(err('pesca doppia, pesca ancora'), /pesca-doppia e pesca-ancora derogano allo stesso punto \(Pesca\)/);
  assert.match(err('pesca doppia, pesca doppia'), /derogano allo stesso punto/);
  assert.match(err('pesca di tutti, pesca doppia'), /pesca-di-tutti e pesca-doppia derogano allo stesso punto/);
  assert.match(err('occhio, occhio di tutti'), /occhio e occhio-di-tutti derogano allo stesso punto \(Vista\)/);
  assert.equal(err('pesca doppia, torna'), '', 'primitive diverse');
  assert.equal(err('pesca mia, pesca di tutti'), '', 'il giocatore non è un computer');
  assert.equal(err('occhio, buio'), '', 'Vista: coppie chi e di diverse');
  assert.equal(err('buio, buio su piera'), '', 'Vista: stesso chi, di diversi');
});

test('un avversario nominato da un modificatore che non siede al tavolo su qualche percorso è un errore', () => {
  const cat = leggi(riga('cuccia-di-mara', 'Cuccia di Mara', 'Protezione', 'chi: mara'), riga('cuccia-di-piera', 'Cuccia di Piera', 'Protezione', 'chi: piera'),
    riga('cuccia-di-tutti', 'Cuccia di tutti', 'Protezione', 'chi: computer'), riga('occhio', 'Occhio', 'Vista', 'chi: giocatore; di: spazienzio; cosa: tavolo')).catalogo;
  // Partita 3: Piera contro {alleato}, cioè Mara o Spazienzio a seconda della strada.
  assert.ok(delGrafo(conModificatori(3, 'cuccia di mara'), cat).includes('partita al nodo nodo-d: il modificatore cuccia-di-mara nomina mara, che non siede al tavolo come avversario su qualche percorso'));
  assert.ok(delGrafo(conModificatori(3, 'cuccia di piera'), cat).some(e => /nomina piera, che non siede al tavolo/.test(e)), 'chi gioca non è un avversario');
  assert.deepEqual(delGrafo(conModificatori(3, 'cuccia di tutti'), cat), [], '«computer» c\'è sempre');
  assert.ok(delGrafo(conModificatori(1, 'cuccia di piera'), cat).some(e => /nodo-b: il modificatore cuccia-di-piera nomina piera/.test(e)));
  assert.deepEqual(delGrafo(conModificatori(1, 'occhio'), cat), [], 'Spazienzio è l\'avversario di Mara');
  assert.deepEqual(controllaGrafo(carriera(conModificatori(3, 'cuccia di mara'))).errori, [], 'senza catalogo il grafo non guarda i modificatori');
});

test('Bersagli: un avversario nominato può mancare da un tavolo se ne siedono uno di chi e uno di verso (catalogo 0.3, DC45 (2))', () => {
  const cat = leggi(riga('lasciato', 'Lasciato', 'Bersagli', 'chi: mara, spazienzio; verso: giocatore'),
    riga('piera-sugli-altri', 'Piera sugli altri', 'Bersagli', 'chi: piera; verso: mara, spazienzio'),
    riga('solo-mara', 'Solo Mara', 'Bersagli', 'chi: mara; verso: giocatore'),
    riga('verso-mara', 'Verso Mara', 'Bersagli', 'chi: piera; verso: mara'),
    riga('cuccia-di-mara', 'Cuccia di Mara', 'Protezione', 'chi: mara')).catalogo;
  // Partita 3 del tutorial: {tutorial_con} (Mara o Spazienzio) contro gli altri fra Mara, Spazienzio e Piera.
  const riga3 = '→ Partita 3: {tutorial_con} (giocatore) contro gli altri fra Mara, Spazienzio e Piera\n';
  assert.ok(mdTutorial.includes(riga3));
  const conMod = (nomi: string) => mdTutorial.replace(riga3, `${riga3}\n[Modificatori: ${nomi}]\n`);
  const ffa = (nomi: string) => delGrafo(conMod(nomi), cat);
  assert.deepEqual(ffa('lasciato, piera sugli altri'), [], 'su ogni percorso siede il computer lasciato e il bersaglio di Piera');
  assert.ok(ffa('solo mara').some(e => /il modificatore solo-mara nomina mara, che non siede al tavolo/.test(e)), 'chi vuoto quando Mara gioca');
  assert.ok(ffa('verso mara').some(e => /il modificatore verso-mara nomina mara, che non siede al tavolo/.test(e)), 'verso vuoto quando Mara gioca');
  assert.ok(ffa('cuccia di mara').some(e => /cuccia-di-mara nomina mara/.test(e)), 'le altre primitive come prima');
  assert.deepEqual(statici(conMod('lasciato, piera sugli altri'), cat), [], 'chi diversi: punti diversi');
});

test('il pacchetto porta i modificatori risolti e la loro impronta; cambiarne uno usato chiede di alzare la versione', () => {
  const md = conModificatori(1, 'pesca doppia');
  const cat1 = mdCatalogoDi(PESCA);
  const fonti = (catalogoMd: string, versione: number, committati: Record<string, string>, storia = md): Fonti =>
    ({manifest: {prova: {storia: 'prova.md', versione}}, cast, catalogo: catalogoMd, storia: () => storia,
      pacchetto: id => committati[id], pacchetti: () => Object.keys(committati)});
  const pacchetto = (catalogoMd: string, versione = 1, storia = md) =>
    costruisciPacchetto(storia, converti(storia, cast, 'prova.md').carriera, cast, versione, leggiCatalogo(catalogoMd, cast).catalogo);
  const p = pacchetto(cat1);
  assert.deepEqual(Object.keys(p.modificatori), ['pesca-doppia']);
  assert.deepEqual(p.modificatori['pesca-doppia'], {id: 'pesca-doppia', nome: 'Pesca doppia', testo: 'Un testo.', primitiva: 'Pesca', parametri: {chi: ['spazienzio'], volte: ['2']}});
  assert.equal(p.impronte.modificatori, improntaModificatori(p.modificatori));
  assert.notEqual(p.impronte.modificatori, improntaModificatori({}));
  const committati = {prova: serializza(p)};
  assert.deepEqual(esaminaPacchetti(fonti(cat1, 1, committati)).errori, []);

  // Il testo del modificatore usato cambia: senza alzare la versione è un errore, alzandola no.
  const cat2 = mdCatalogoDi(riga('pesca-doppia', 'Pesca doppia', 'Pesca', 'chi: spazienzio; volte: 2', 'Un altro testo.'));
  assert.match(esaminaPacchetti(fonti(cat2, 1, committati)).errori.join('\n'), /prova: cambiato i modificatori che usa senza alzare la versione/);
  assert.deepEqual(esaminaPacchetti(fonti(cat2, 2, committati), false).errori, []);
  // Un modificatore che la carriera non usa: l'impronta non cambia.
  const cat3 = mdCatalogoDi(PESCA, riga('scudo', 'Scudo', 'Protezione', 'chi: piera'));
  assert.deepEqual(esaminaPacchetti(fonti(cat3, 1, committati)).errori, []);
  // Un catalogo non valido ferma tutto, senza scrivere niente.
  const rotto = esaminaPacchetti(fonti(mdCatalogoDi(riga('pesca-doppia', 'Pesca doppia', 'Pesca', 'chi: spazienzio; volte: 9')), 1, committati), false);
  assert.match(rotto.errori.join('\n'), /catalogo dei modificatori non valido, nessun pacchetto: .*volte fuori dai limiti/);
  assert.deepEqual(rotto.scritture, {});
  // Un nome sconosciuto ferma il pacchetto di quella carriera.
  assert.match(esaminaPacchetti(fonti(mdCatalogoDi(riga('scudo', 'Scudo', 'Protezione', 'chi: piera')), 1, committati)).errori.join('\n'), /modificatore sconosciuto pesca-doppia/);
});

test('un pacchetto della forma 1, senza impronta dei modificatori: si rigenera, e la versione si alza solo se la carriera ne usa', () => {
  const vecchio = (p: Pacchetto) => {
    const v = JSON.parse(serializza(p)) as Record<string, unknown> & {impronte: Record<string, string>};
    delete v.modificatori; delete v.impronte.modificatori; v.pacchetto = 1;
    return {prova: JSON.stringify(v, null, 1) + '\n'};
  };
  const fonti = (storia: string, committati: Record<string, string>): Fonti =>
    ({manifest: {prova: {storia: 'prova.md', versione: 1}}, cast, catalogo: mdCatalogo, mazzi, storia: () => storia,
      pacchetto: id => committati[id], pacchetti: () => Object.keys(committati)});
  const pacchetto = (storia: string, cat = catalogo) => costruisciPacchetto(storia, converti(storia, cast, 'prova.md').carriera, cast, 1, cat);
  assert.deepEqual(esaminaPacchetti(fonti(mdProva, vecchio(pacchetto(mdProva)))).errori, ['prova: il pacchetto non è quello che si genera oggi, eseguire -Task Package']);
  // La stessa storia con un modificatore (il catalogo vero, con Spazienzio al posto di Sergio): il pacchetto vecchio non lo risolveva.
  const con = conModificatori(1, 'ha comprato il mazzo');
  const mdSpazienzio = mdCatalogo.replace('`chi: sergio; volte: 2`', '`chi: spazienzio; volte: 2`');
  const cat = leggiCatalogo(mdSpazienzio, cast, mazzi);
  assert.deepEqual(cat.errori, []);
  const f = {...fonti(con, vecchio(pacchetto(con, cat.catalogo))), catalogo: mdSpazienzio};
  assert.deepEqual(esaminaPacchetti(f).errori, ['prova: cambiato i modificatori che usa senza alzare la versione (1): alzarla in carriere.json (F13)']);
});

// CA-1m (regolamento 2.7, catalogo 0.2, DC43 (5)): la primitiva Mazzo e le liste di M4.
const conListe = (righe: string[], liste: string[]) =>
  `${mdCatalogoDi(...righe)}\n| Lista | Starter | N | Carte |\n|---|---|---|---|\n${liste.join('\n')}\n\n## Fine\n`;
const lista = (id: string, starter: string, n: number | string, carte: string) => `| \`${id}\` | \`${starter}\` | ${n} | \`${carte}\` |`;
const SPAZ8 = 'bruiser.SuperImpact: 2, bruiser.SeagullFly: 2, base.com.MattoneDelCantiere: 1, bruiser.YouStop: 1, bruiser.Glare: 1, base.com.DentiStretti: 1';
const MARA8 = 'base.mara.SorpassoInCurva: 2, base.mara.TraDueParaurti: 2, base.mara.Slalom: 2, base.mara.Sgommata: 1, base.com.Spintone: 1';

test('Mazzo: le liste di M4 contro le carte regolari degli starter, N e limiti, liste nominate e una per avversario nominato', () => {
  const ok = leggiCatalogo(conListe([riga('corto', 'Corto', 'Mazzo', 'chi: spazienzio; liste: s8')], [lista('s8', 'starter-spazienzio', 8, SPAZ8)]), cast, mazzi);
  assert.deepEqual(ok.errori, []);
  assert.deepEqual(ok.catalogo.voci.corto.liste, {'starter-spazienzio': {'bruiser.SuperImpact': 2, 'bruiser.SeagullFly': 2,
    'base.com.MattoneDelCantiere': 1, 'bruiser.YouStop': 1, 'bruiser.Glare': 1, 'base.com.DentiStretti': 1}});
  const err = (righe: string[], liste: string[]) => leggiCatalogo(conListe(righe, liste), cast, mazzi).errori.join('\n');
  const CORTO = riga('corto', 'Corto', 'Mazzo', 'chi: spazienzio; liste: s8');
  assert.match(err([CORTO], [lista('s8', 'starter-spazienzio', 9, SPAZ8)]), /N dice 9, le copie sono 8/);
  assert.match(err([CORTO], [lista('s8', 'starter-spazienzio', 5, 'bruiser.SuperImpact: 2, bruiser.Glare: 2, bruiser.YouStop: 1')]), /5 carte, fuori dai limiti \(da 6 a 19\)/);
  assert.match(err([CORTO], [lista('s8', 'starter-spazienzio', 8, SPAZ8.replace('bruiser.Glare: 1', 'base.mara.Slalom: 1'))]), /base\.mara\.Slalom non è una carta regolare di starter-spazienzio/);
  assert.match(err([CORTO], [lista('s8', 'starter-spazienzio', 8, SPAZ8.replace('base.com.DentiStretti: 1', 'base.com.MattoneDelCantiere: 2').replace('base.com.MattoneDelCantiere: 1, ', ''))]),
    /base\.com\.MattoneDelCantiere ha 2 copie, starter-spazienzio ne ha 1/);
  assert.match(err([CORTO], [lista('s8', 'starter-sergio', 8, SPAZ8)]), /lo starter starter-sergio non è fra i mazzi del set/);
  assert.match(err([riga('corto', 'Corto', 'Mazzo', 'chi: spazienzio; liste: s9')], [lista('s8', 'starter-spazienzio', 8, SPAZ8)]), /lista sconosciuta s9/);
  assert.match(err([riga('corto', 'Corto', 'Mazzo', 'chi: spazienzio; liste: s8, t8')], [lista('s8', 'starter-spazienzio', 8, SPAZ8), lista('t8', 'starter-spazienzio', 8, SPAZ8)]),
    /due liste per starter-spazienzio/);
  assert.match(err([riga('corto', 'Corto', 'Mazzo', 'chi: piera; liste: s8')], [lista('s8', 'starter-spazienzio', 8, SPAZ8)]), /manca la lista per starter-pino \(piera\)/);
  assert.match(err([riga('corto', 'Corto', 'Mazzo', 'chi: spazienzio')], [lista('s8', 'starter-spazienzio', 8, SPAZ8)]), /manca il parametro liste/);
  assert.match(leggiCatalogo(conListe([CORTO], [lista('s8', 'starter-spazienzio', 8, SPAZ8)]), cast).errori.join('\n'), /si controllano solo coi mazzi del set/);
});

test('Mazzo: nella carriera, una lista per ogni starter che può sedere nei posti chi, su ogni percorso (F12)', () => {
  // Partita 3 della prova: Piera (giocatore) contro {alleato}, che può essere Mara o Spazienzio; «computer» li comprende entrambi.
  const md = conModificatori(3, 'corto');
  const soloSpazienzio = leggiCatalogo(conListe([riga('corto', 'Corto', 'Mazzo', 'chi: computer; liste: s8')], [lista('s8', 'starter-spazienzio', 8, SPAZ8)]), cast, mazzi);
  assert.deepEqual(soloSpazienzio.errori, []);
  assert.match(controllaModificatori(carriera(md), soloSpazienzio.catalogo, cast).join('\n'), /corto è Mazzo e manca la lista per starter-mara/);
  const entrambi = leggiCatalogo(conListe([riga('corto', 'Corto', 'Mazzo', 'chi: computer; liste: s8, m8')],
    [lista('s8', 'starter-spazienzio', 8, SPAZ8), lista('m8', 'starter-mara', 8, MARA8)]), cast, mazzi);
  assert.deepEqual(entrambi.errori, []);
  assert.deepEqual(controllaModificatori(carriera(md), entrambi.catalogo, cast), []);
  // Il giocatore della partita 3 è Piera: «giocatore» chiede la lista del suo starter.
  const giocatore = leggiCatalogo(conListe([riga('corto', 'Corto', 'Mazzo', 'chi: giocatore; liste: s8')], [lista('s8', 'starter-spazienzio', 8, SPAZ8)]), cast, mazzi);
  assert.match(controllaModificatori(carriera(md), giocatore.catalogo, cast).join('\n'), /manca la lista per starter-pino/);
  // Due Mazzo sullo stesso posto derogano allo stesso punto (R08a (6)); senza il cast la lista non si controlla.
  assert.deepEqual(controllaModificatori(carriera(md), soloSpazienzio.catalogo), []);
});
