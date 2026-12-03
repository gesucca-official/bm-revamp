# CA-0g, fase G5 — Ritmo delle bocche e bacheca ferma

## Decisione del proprietario

Il 3 dicembre 2026 il proprietario ha approvato la correzione proposta per [DC21](../../ca-plan.md#decisioni): «Sì, scrivilo». Il rilievo era «le animazioni delle bocche mi sembra che vadano più veloci di come le avevamo fatte nel prototipo».

Durante la scrittura la bocca segue il solo ritmo di 1,75 aperture al secondo, col tempo del cast. Si chiude quando la scrittura si ferma, a fine pagina e agli stacchi. Nel prototipo la pausa sulla punteggiatura quasi mai interveniva perché l’indice del carattere era frazionario. I numeri di riferimento sono nel [rapporto G4](ca-0g-g4.md#decisione-del-proprietario).

## Stato del lavoro

- Base `14bd6e4`. Dopo il fetch, `main` è avanti di un commit rispetto a `origin/main`. Presenti i cinque file non tracciati già indicati nel prompt.
- Diagnosi e modifica: la scena passava l’ultimo carattere intero al ritratto e il ritmo lo usava per forzare la chiusura. L’atteso sulla punteggiatura è sostituito secondo DC21 con la prova dei semiperiodi interi sui tre tempi del cast e della chiusura quando il testo si ferma o chi parla diventa spalla. Scene e bocche, 19 prove Node verdi e [3 mutazioni su 3 rilevate](ca-0g-g5/mutazioni-bocche.json). La sonda Edge misura gli intervalli completi durante la scrittura.
- In attesa del turno esclusivo. Limite per ciascun giro del banco: 15 minuti, come in G4. Limite per ciascuna misura del ritmo: 5 minuti.
