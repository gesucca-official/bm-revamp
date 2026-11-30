# SB-32 — Lotto 8: prompt letterali degli oggetti

Allegare soltanto, in quest’ordine, i due file indicati sotto il titolo di ogni carta. Impronte SHA-256 da verificare:

- `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`
- `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`
- `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a`

I blocchi seguenti sono i testi letterali da inviare, senza modifiche. Diciassette oggetti; identificatori dal file del set, congelati da [D213](../../../set-base-decisioni.md#decisioni-del-proprietario); soggetti dalle note d’illustrazione della [griglia](../griglia.md). Posacenere di Vetro e il token Bottiglia Spaccata sono già scelti nel campione (Posacenere 1 e Bottiglia Spaccata 3, [D192](../../../set-base-decisioni.md#decisioni-del-proprietario)) e non si rigenerano: con questo lotto ogni carta del set ha la sua illustrazione. La parte comune è quella dell’oggetto del campione, con allegati `s2-interno.webp` e `card.png` come chiede la [guida di stile](guida-stile.md); dai lotti successivi aggiunge le ombre coerenti con la luce e la forma unica e coerente dell’oggetto ([D214](../../../set-base-decisioni.md#decisioni-del-proprietario) (2)). Pasticca Abbandonata è l’unico oggetto con un personaggio: allega il riferimento di Celestina e riprende descrizione e divieti dal lotto 3.

Scelte della regia:

- Doppio Malto da Discount: bottiglia verde intera e in piedi, con la sola crepa sul fondo, per non confondersi col token Bottiglia Spaccata.
- Sigaretta Accesa: posacenere di latta ammaccato, per non confondersi con Posacenere di Vetro.
- Mescolone Micidiale: i «colori impossibili» restano spenti, unica eccezione alla palette.
- Santino di San Briaco: santo inventato e generico, aureola ocra sbiadita invece dell’oro, nessuna scritta.
- Espresso della Macchinetta: si vede solo la parte bassa del distributore, senza tasti con simboli né display.
- Pasticca Abbandonata: la mano che copre e la manica viola sono il centro; fra le dita solo un riflesso colorato, come dice la guida.

## 1. Negroni Trovato per Terra

`com.items.CocktailOnTheGround`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A short, heavy tumbler of deep red-orange cocktail stands on the sticky floorboards of the bar beside the leg of a chair, abandoned. Its ice cubes are half melted, a slice of orange droops on the rim, and a cigarette butt floats in the drink.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; a cocktail garnish other than one orange slice; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 2. Bionda da 66, Calda

`com.items.RottenBeer`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A large 66 cl brown glass beer bottle without any label stands on the walnut bar counter, half full of pale, flat, lukewarm beer; tired beads of condensation slide down its sides and leave a wet ring on the wood.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 3. Doppio Malto da Discount

`com.items.AnotherRottenBeer`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: An intact, upright green glass bottle of dark strong beer without any label stands on a scarred bar table; a thin crack runs across its base, and a small dark puddle of beer seeps out under it.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; a broken or shattered bottle; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 4. Mescolone Micidiale

`com.items.MarvelousCocktail`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory, with the murky colours of the drink as the only exception, kept dull. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A big glass carafe on the bar counter is filled to the brim with a murky drink in impossible, unmixed layers of sickly green, dull violet and cloudy amber; a thin wisp of pale vapour curls up from its mouth.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 5. Amaro nel Bicchiere di Plastica

`base.items.AmaroNelBicchiereDiPlastica`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A small white plastic cup, half crushed on one side, stands on a sticky bar table, full to the brim with a dark brown herbal liqueur.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 6. Espresso della Macchinetta

`base.items.EspressoDelDistributore`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A small plastic cup of steaming espresso sits in the dispensing bay of a battered, dented old coffee vending machine, right under its spout; only the lower part of the machine, around the bay, is in the frame.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; buttons with symbols, displays or screens on the machine; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 7. Kebab Abbandonato

`base.items.PaninoDelKebab`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A half-eaten kebab wrap, half unwrapped from crumpled aluminium foil, lies abandoned on the seat of a wooden bar chair, a few shreds of lettuce and onion fallen beside it.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 8. Acqua Minerale Sgasata

`base.items.MezzaMineraleSgasata`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A clear plastic bottle of still mineral water, half empty, slightly dented and without its cap, stands on the bar counter; no bubbles in the water.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; a cap on the bottle; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 9. Guanti da Officina

`base.items.GuantiDaOfficina`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A pair of greasy, worn work gloves lies on a bar table, palms down, the fingers slightly curled like two tired hands resting after a long shift.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 10. Giubbotto di Finta Pelle

`base.items.GiubbottoDiFintaPelle`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A black faux-leather jacket, cracked and peeling at the seams and elbows, hangs from the back of a wooden bar chair, empty and limp.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; a person wearing the jacket; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 11. Casco da Cantiere

`base.items.CascoDaLavoro`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A dirty white construction hard hat, dented and scratched, rests on the walnut bar counter.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 12. Ghiaccio nel Tovagliolo

`base.items.GhiaccioNelTovagliolo`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A handful of ice cubes bundled in a white paper napkin lies on a bar table, the napkin soaked through and dripping water into a small puddle.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 13. Santino di San Briaco

`base.items.SantinoDellaPortinaia`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory, with a faded ochre halo instead of shiny gold. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands in the scene; only the small printed saint on the holy card.

Subject: A small, creased and worn holy card with an invented, generic bearded saint and a faded ochre halo is tucked into the corner of the frame of a stained bar mirror; the card has no writing on it.

Avoid: people, hands or faces outside the small printed image of the saint; labels, stickers or printed marks on any object; the likeness of any real saint or real person; shiny gold; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 14. Grappa della Casa

`base.items.GrappaDellaCasa`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: An unlabelled clear glass bottle full of a transparent spirit stands on the bar counter, with a small, full shot glass beside it.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 15. Conto del Tavolo Sei

`base.items.ContoDelTavoloSei`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A very long paper receipt, curling and partly rolled up, lies draped across a bar table crowded with empty glasses; the receipt is plain paper with only faint grey smudges, no readable print.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; readable print on the receipt; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 16. Sigaretta Accesa

`base.items.SigarettaAccesa`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: use it for the surface, palette and light. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture. Palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory. Warm, dirty light from one side, one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred object, large, filling most of the frame, seen from a slightly high three-quarter angle, with a clear silhouette that still reads at 60 pixels wide; strong value contrast against a dark, simplified background; nothing essential in the outer 5% of the image. Cast shadows consistently with the direction of the light, anchoring the object to its surface. Draw the object as one coherent, physically plausible thing with a single recognizable shape, no doubled, fused or impossible parts. No people and no hands.

Subject: A lit cigarette balances on the edge of a small, dented tin ashtray on a bar table, its glowing tip in the air and a thin spiral of smoke rising from it.

Avoid: people, hands or faces; labels, stickers or printed marks on any object; a thick greenish glass ashtray; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands; card frames, borders or interface; clutter of other objects; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## 17. Pasticca Abbandonata

`base.items.PasticcaTrovataSulBancone`

Allegati, in ordine: `celestina.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the object artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind her, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: a close framing on the counter, with Celestina's covering hand large and centred and her face and shoulders above it, a clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Cast shadows consistently with the direction of the light. Make the anatomy of arms and hands coherent: she has exactly two arms and two hands, and no extra or detached limb appears anywhere.

Subject: Leaning over the bar counter, Celestina covers something small with her cupped hand, glancing sideways with a sly look as if no one should see it; between her fingers only a tiny coloured glint shows, nothing recognizable. Her hand and her violet tracksuit sleeve are the centre of the image.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: a visible pill, tablet or capsule; syringes, powders, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~
