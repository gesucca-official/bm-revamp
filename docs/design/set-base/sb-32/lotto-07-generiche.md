# SB-32 — Lotto 7: prompt letterali delle azioni generiche

Allegare soltanto, in quest’ordine, i due file indicati sotto il titolo di ogni carta. Impronte SHA-256 da verificare:

- `docs/design/set-base/identikit/riferimenti/spazienzio.png`: `c4fae42acbb44d618731ae2d8b6c43dd810af9e52e64afd1c8bf199fde54f7d3`
- `docs/design/set-base/identikit/riferimenti/mara.png`: `0b4482a42b502249e7484506c79adfdc684dd582ab1e1e4971690cc84648923d`
- `docs/design/set-base/identikit/riferimenti/celestina.png`: `5e0ff04816d65929762a3eb740ddeaa7a3d74d267423a47af13e37fff751d811`
- `docs/design/set-base/identikit/riferimenti/piera.png`: `8106e214afb0fb1cb05fa6eeeb060af9548b354a99eaa1d14af35f86d170d24c`
- `docs/design/set-base/identikit/riferimenti/beppe.png`: `238b9f7aba48483a9e572ca12d130ebcf8e1e9faa26b8b5761619fd1943b2d67`
- `docs/design/set-base/identikit/riferimenti/sergio.png`: `27ceebba2f27067cdcd10f2e6c2d96f50f73c7d0db7afdd962cf0c2f0c7e6cbe`
- `docs/design/set-base/identikit/riferimenti/duccio.png`: `07a0170824c935625c3af8fd491a196cf6ce5efe61b12c3ffc5a9fe94ab80779`
- `docs/design/carriere/asset/tutorial/sfondi/s2-interno.webp`: `00c36da84d6927842194e488ef1b9892cf4d8f1abdb3229a0b0600b1bb7e50a0`
- `docs/design/carriere/asset/tutorial/sfondi/s1-esterno.webp`: `19f020fe6689b2de7261dfe7c1bcff9608a6509539c7fb5ab18363a85687a1d6`
- `docs/design/client-c0/r1/card.png`: `4e575d0d7dc9ca43e410ccf7e94b9e16adffd32bafbd6fa7039b6aa5302f259a`

I blocchi seguenti sono i testi letterali da inviare, senza modifiche. Ventiquattro azioni generiche in due parti; identificatori dal file del set, congelati da [D213](../../../set-base-decisioni.md#decisioni-del-proprietario); soggetti dalle note d’illustrazione della [griglia](../griglia.md). Allegati secondo la [guida di stile](guida-stile.md): riferimento del personaggio più sfondo quando la nota nomina un personaggio, altrimenti sfondo più `card.png` (solo la finestra illustrata). La parte comune è quella del lotto 6. Le descrizioni dei personaggi e i loro divieti sono copiati dai lotti approvati (Spazienzio dal lotto 1, Mara dal 2, Celestina dal 3, Piera dal 4 senza Grappino, Beppe dal 5, Sergio e Duccio dal 6); a quelle dei lotti 1 e 2 si aggiungono le lezioni venute dopo: nessun cappuccio sugli avventori ([D208](../../../set-base-decisioni.md#decisioni-del-proprietario) (2)), e per Mara il cappuccio della felpa abbassato.

Scelte della regia:

- ORMALE GUARIAMOTI e AMMALIAMOTI DI BOTTE: le due note sono entrambe un pugno di Spazienzio; il primo diventa un gancio alla mascella con la nuvola di vapori d’alcol, il secondo resta il pugno allo stomaco.
- ORMALE GUARIAMOTI: la nuvola esce dalla bocca dell’avversario; il divieto di vapore resta per Spazienzio.
- STORDIAMOTI HO DETTO: «vede doppio» diventa spirali di stordimento, perché una testa sdoppiata contraddice la regola sulle forme coerenti.
- Ce l’Hai Due Spicci?: «qualcosa di uguale al suo» è un bicchiere identico a quello che l’avventore ha ancora in mano.
- Due Dita in Gola: Piera di fianco sul lavandino, si vede solo lo sforzo, niente nel lavandino.
- Mano Lesta: la nota dice solo la stretta di mano; l’altra mano di Sergio sta sulla spalla dell’avventore, nessun furto visibile.
- Afferrare e Furto con Destrezza: oggetti senza etichetta, una bottiglietta e un bicchierino di grappa.
- Tecnica del Carapace Mentale è sul marciapiede, con `s1-esterno.webp` al posto di `s2-interno.webp`.
- Denti Stretti: solo la metà inferiore del viso, senza occhi.
- Coccio di Bottiglia: bottiglia marrone, per non confondersi col token Bottiglia Spaccata, che è verde.
- Nella seconda parte i divieti nominano i tratti dei sette personaggi, perché nessun avventore generico ne prenda l’aspetto.

## Parte 1: azioni con un personaggio

### 1. GABBIANO, DUNQUE VOLIAMOTI

`bruiser.SeagullFly`

Allegati, in ordine: `spazienzio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face, body and fixed tattoo map. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: From beside the bar counter Spazienzio hurls a shadowy patron through the air at an opponent across the room; the thrown patron flies with both arms spread wide like a seagull's wings, and the opponent braces in alarm.

Spazienzio is bald, enormous and bare-chested, with a short bristly beard and the same fixed tattoo map as the reference, without lettering. He wears burgundy tracksuit trousers with stripes down the sides. Nothing comes out of his nose; anger is expressed by his face and posture, never steam. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face or tattoos; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing and bottles; recognizable faces on opponents; other cast members; crowds; blood; steam; anything coming out of the nose; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 2. ORMALE GUARIAMOTI

`bruiser.HealingBlow`

Allegati, in ordine: `spazienzio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face, body and fixed tattoo map. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Spazienzio lands a heavy hook on the jaw of a shadowy opponent, and the impact knocks a pale grey-green puff of alcohol fumes out of the opponent's mouth, which bursts into the air like a small cloud.

Spazienzio is bald, enormous and bare-chested, with a short bristly beard and the same fixed tattoo map as the reference, without lettering. He wears burgundy tracksuit trousers with stripes down the sides. Nothing comes out of his nose; anger is expressed by his face and posture, never steam. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face or tattoos; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing and bottles; recognizable faces on opponents; other cast members; crowds; blood; steam from Spazienzio; anything coming out of his nose; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 3. AMMALIAMOTI DI BOTTE

`bruiser.SickeningBlow`

Allegati, in ordine: `spazienzio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face, body and fixed tattoo map. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Spazienzio drives a fist deep into the stomach of a shadowy opponent, who folds in two around the blow, his visible cheek and hand turning a sickly green.

Spazienzio is bald, enormous and bare-chested, with a short bristly beard and the same fixed tattoo map as the reference, without lettering. He wears burgundy tracksuit trousers with stripes down the sides. Nothing comes out of his nose; anger is expressed by his face and posture, never steam. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face or tattoos; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing and bottles; recognizable faces on opponents; other cast members; crowds; blood; steam; anything coming out of the nose; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 4. STORDIAMOTI HO DETTO

`bruiser.StunningBlow`

Allegati, in ordine: `spazienzio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face, body and fixed tattoo map. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Spazienzio delivers a wide open-handed slap that spins a shadowy opponent's head around; the opponent staggers, dazed, with small comic swirls circling his head.

Spazienzio is bald, enormous and bare-chested, with a short bristly beard and the same fixed tattoo map as the reference, without lettering. He wears burgundy tracksuit trousers with stripes down the sides. Nothing comes out of his nose; anger is expressed by his face and posture, never steam. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face or tattoos; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing and bottles; recognizable faces on opponents; other cast members; crowds; blood; steam; anything coming out of the nose; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 5. PERMESSO SCUSA PUOI SMETTERLA

`bruiser.BadEducation`

Allegati, in ordine: `spazienzio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face, body and fixed tattoo map. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: With a mocking, theatrical bow Spazienzio rips the jacket off the back of a shadowy opponent in one tug, the sleeves turning inside out as it comes away; the opponent is spun half around by the pull.

Spazienzio is bald, enormous and bare-chested, with a short bristly beard and the same fixed tattoo map as the reference, without lettering. He wears burgundy tracksuit trousers with stripes down the sides. Nothing comes out of his nose; anger is expressed by his face and posture, never steam. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face or tattoos; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing and bottles; recognizable faces on opponents; other cast members; crowds; blood; steam; anything coming out of the nose; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 6. GENTILE IL TUO CAREZZO

`bruiser.CantFeelAnything`

Allegati, in ordine: `spazienzio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face, body and fixed tattoo map. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A shadowy opponent's fist lands squarely on Spazienzio's cheek, and Spazienzio, eyes closed, leans into it with a blissful smile as if receiving a caress; the opponent's arm buckles against his face.

Spazienzio is bald, enormous and bare-chested, with a short bristly beard and the same fixed tattoo map as the reference, without lettering. He wears burgundy tracksuit trousers with stripes down the sides. Nothing comes out of his nose; anger is expressed by his face and posture, never steam. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face or tattoos; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing and bottles; recognizable faces on opponents; other cast members; crowds; blood; steam; anything coming out of the nose; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 7. Svegliaaah!

`base.com.AcquaInFaccia`

Allegati, in ordine: `mara.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Mara flings a glass of water into the face of a tipsy woman patron slumped half asleep on a bar chair, who jolts awake with a start; the splash bursts across her face and hides it. Mara holds the empty glass in one hand and her foil helmet in the other.

Mara has long black hair and headphones; she wears a reflective sea-green vest over a dark hoodie with its hood down and a cubic delivery backpack. She holds her foil helmet in one hand, never on her head. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing her face; helmet on her head; delivery service brands; a raised hood on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 8. Estasi da Coca Etilene

`base.com.EstasiDaCocaEtilene`

Allegati, in ordine: `celestina.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: With wild, staring eyes Celestina throws a punch of impossible force for her thin frame, sending a much bigger shadowy opponent flying backward off his feet; behind her a row of empty glasses stands on the counter.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 9. Ce l'Hai Due Spicci?

`base.com.BeggingMoney`

Allegati, in ordine: `celestina.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Celestina walks away from a seated shadowy patron with a smug little grin, holding up a glass exactly identical to the one still in his hand; she still has her other palm held out toward him as if begging, and he stares from his glass to hers in confusion.

Celestina is about twenty-three and clearly adult, with a young face and tired skin, dark circles and a crooked little smirk; thin, crooked, all angles. She has red hair shaved at the sides with a longer faded tuft; she wears a baggy faded tracksuit clearly violet, not burgundy and not green, a belt bag stuffed with things picked up from the floor and mismatched shoes. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: syringes, powders, pills, lines, drug paraphernalia or any recognizable drug; mirroring the character; changing her face; a burgundy or green tracksuit; making her look middle-aged; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, logos or brands, including on clothing, wrappers and bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 10. Due Dita in Gola

`base.com.DueDitaInGola`

Allegati, in ordine: `piera.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same woman with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: this scene is set in the bar's cramped, shabby restroom, so use the attachment only for the palette, the warm dirty light and the worn surfaces; do not show the bar room.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory, with her all-black clothes as her own colour; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Piera, bent heavily over a chipped restroom sink, grips its edges with both hands, her shoulders heaving with effort, seen from the side; only the strain shows, nothing in the sink. Grappino the dog does not appear.

Piera is short, very fat and round, between fifty-five and sixty-five, with red cheeks and a red nose and a drowsy, serene expression; she is dressed all in black: a huge black sweatshirt, black leggings and black furry slippers. Her raven-black curly hair is gathered badly in a bun held up by a crooked pencil with a clearly sharpened wooden tip, resting in her hair without piercing her head; locks escape everywhere. Grappino the dog does not appear in this scene. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing her face; making her thin or young; any colour other than black on her clothes; a blunt or missing pencil point; a pencil piercing her head; an oversized, bench-like or unstable seat, or a seat with a backrest; any dog; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on bottles and glasses; recognizable faces on opponents; other cast members; crowds; blood; vomit; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 11. Riprendere Fiato

`base.com.SecondoFiato`

Allegati, in ordine: `beppe.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Beppe pushes himself up from one knee on the bar floor, taking a huge breath that swells his chest, his guard lowered and his fists open, steady and unhurried among toppled chairs.

Beppe is sturdy and planted, about forty-five, with a long thick beard and long hair gathered in a bun on top of his head. He wears tobacco-brown canvas work overalls with both straps up, shiny with grease at the knees, over a black T-shirt of an invented extreme metal band with an illegible logo made of thorns and roots; another illegible thorny logo is tattooed on his forearm. His pockets are empty: the only tools in sight are those the subject names, if any. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face; tools sticking out of his pockets; tools other than those the subject names; a readable band name or the logo of any real band; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, tools, bottles; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 12. Fasciatura d'Emergenza

`base.com.FasciaturaColFazzolettaccio`

Allegati, in ordine: `duccio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Duccio, bruised and sitting on the edge of a bar table, ties a dirty plain handkerchief around his upper arm, holding one end in his hand and pulling the knot tight with his teeth, wincing heroically. The handkerchief has no pattern or symbol.

Duccio is about twenty-two and clearly adult: short, stocky and soft, with short arms and a small potbelly showing under his T-shirt; he puffs out his chest, but there is nothing underneath. His head is shaved, with a little stubbly regrowth and an already receding hairline; his face is blotchy and red, with a red nose. He wears a tight, worn black short-sleeved T-shirt printed with a cracked white spread-wing eagle and nothing around it, camouflage cargo trousers and oversized black combat boots. On the side of his neck is his only tattoo: a circle with a cross inside, with the left half of the circle and the left arm of the cross left out and the tip of the lower arm detached like a dot, so that it reads as a question mark. His pink cocktail, in a tall curved glass with a paper umbrella, a cherry and a curly straw, held with the little finger raised, appears only where the subject mentions it. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: raised-arm salutes or any arm stretched straight up or forward with a flat hand; flags; runes; swastikas; fasces; complete Celtic crosses or any real political or hate symbol; any symbol around the eagle; tattoos other than the one on his neck; mirroring the character; changing his face; making him muscular, tall or older; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing and glasses; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 13. Sgambetto

`base.com.Sgambetto`

Allegati, in ordine: `sergio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory, with his petrol-blue suit as his own colour; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Sergio, seated at a bar table with his thin cigarette in one hand, casually stretches one leg out from under the table; a charging shadowy patron trips over his polished shoe and flies headlong forward through the air.

Sergio is tall and very thin, about forty-five, with a long neck and a sharp, angular face: pointed cheekbones and chin, a thin nose, a sarcastic half-smile and one raised eyebrow; he carries his chin high and looks down on everyone. He has short, wavy brown hair. He wears a well-cut suit, clearly petrol blue and not grey, with no tie and no waistcoat, over a white shirt with an open collar, a plain brown leather belt, polished pointed shoes with one shoelace untied, and mismatched socks, one argyle and one dark red. He is the only well-dressed man in the bar. His thin lit cigarette, held with disdain between two fingers, appears only where the subject mentions it; never a cigarette pack. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face; making him stocky, young or bearded; a grey or slate suit; a tie or waistcoat; a bunch of keys at his belt; a cigarette pack; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on bottles, glasses, paper and screens; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 14. Mano Lesta

`base.com.ManoLesta`

Allegati, in ordine: `sergio.png`, `s2-interno.webp`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved character reference: draw the same man with the same face and body. Do not copy its pose, framing or plain background. Attachment 2 is the approved interior of the same dive bar: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory, with his petrol-blue suit as his own colour; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Sergio pulls a shadowy patron into a firm handshake, smiling a wicked, too-wide smile; his other hand rests on the patron's shoulder, and the patron, caught off balance, leans away uneasily.

Sergio is tall and very thin, about forty-five, with a long neck and a sharp, angular face: pointed cheekbones and chin, a thin nose, a sarcastic half-smile and one raised eyebrow; he carries his chin high and looks down on everyone. He has short, wavy brown hair. He wears a well-cut suit, clearly petrol blue and not grey, with no tie and no waistcoat, over a white shirt with an open collar, a plain brown leather belt, polished pointed shoes with one shoelace untied, and mismatched socks, one argyle and one dark red. He is the only well-dressed man in the bar. His thin lit cigarette, held with disdain between two fingers, appears only where the subject mentions it; never a cigarette pack. Any opponent or patron is a generic shadowy figure without a recognizable face, anonymous through shadow and the turn of the head; no hood on any visible figure.

Avoid: mirroring the character; changing his face; making him stocky, young or bearded; a grey or slate suit; a tie or waistcoat; a bunch of keys at his belt; a cigarette pack; hoods on any figure; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on bottles, glasses, paper and screens; recognizable faces on opponents; other cast members; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

## Parte 2: azioni senza personaggi

### 15. Afferrare

`com.Grab`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A hand shoots in from one side and snatches a small unlabelled bottle, the last full thing left on a sticky bar table crowded with empty glasses; the glasses wobble at the speed of the grab.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 16. Furto con Destrezza

`com.Steal`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A quick hand slides a small glass of grappa off a neighbouring bar table while its owner, seated and seen from behind, looks the other way; the glass is mid-slide, already halfway out of his reach.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 17. Scatto Repentino

`base.com.ShuffleFeet`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Two patrons have just crashed into each other and are scrambling up from the bar floor, and each one is clutching the other's belongings: one holds the other's cap, the other holds his glass, neither has noticed yet.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 18. Foratone da 28

`base.com.MattoneDelCantiere`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A single hollow clay building brick, with the rectangular holes of a perforated brick, flies across the bar in a hard arc toward the head of a patron, who ducks in panic with his arms up.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 19. Estrema Fretta di Alcolizzarsi

`base.com.RincorsaDalMarciapiede`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A patron bursts in through the bar's door at a full sprint from the street, and bowls over another patron standing on the threshold, who topples backward; the door swings wide behind them.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 20. Tecnica del Carapace Mentale

`base.com.TartarugaSulMarciapiede`

Allegati, in ordine: `s1-esterno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved exterior of the same dive bar at night: set the scene on the pavement in front of its facade, with the door, the lit window and the wall lamps simplified, darker and less sharp than the subject; the sign above the door stays blank. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A patron curls up tight on the pavement in front of the bar, knees drawn in, arms wrapped over his head like a shell; a shadowy opponent's boot bounces harmlessly off his hunched back.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 21. Denti Stretti

`base.com.DentiStretti`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Extreme close-up of the lower half of an anonymous man's face: a stubbled jaw clenched hard, crooked yellowed teeth gritted together, the jaw muscles bulging with effort, a bead of sweat on the chin; small comic strain marks at the corners of the mouth.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; eyes or a whole face; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 22. Sputo nel Posacenere

`base.com.SputoDaPosacenere`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A patron flings the contents of a battered metal ashtray at an opponent: a greyish sludge of wet ash and butts splatters across the opponent's chest and shoulder as he flinches away.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 23. Spintone

`base.com.Spintone`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: A two-handed shove sends a patron flying backward into a bar table, which tips over under his weight, glasses tumbling off its edge; only the shover's arms reach in from the side of the frame.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~

### 24. Coccio di Bottiglia

`base.com.CoccioDiBottiglia`

Allegati, in ordine: `s2-interno.webp`, `card.png`.

~~~text
Create one new square illustration, 1024 x 1024 pixels or larger, aspect ratio 1:1, opaque, preferably an original PNG: the action artwork for a playing card of the original project Botte Micidiali. Full-bleed artwork only, not a card mockup: no frame, no border, no lettering.

Attachment 1 is the approved interior of the dive bar where the game takes place: show its shelves, bottles and lamp visibly behind the figures, simplified, darker and less sharp than the subject. Attachment 2 is the approved art-direction mockup: look only at the illustration inside the central card, for its close framing, bold readable shapes, inked contours and painted shading. Do not copy the man in it, the card frame, the paper sheet, the lettering or the table scene.

Style: hand-inked European comic, irregular dark contours, restrained painted shading, light worn print texture, slightly exaggerated features. Restrained palette: walnut and tobacco browns, dusty bottle green, oxblood burgundy, muted petrol, worn ivory; no oversaturated colours. Warm, dirty light from one clear direction, deep shadows that never become flat black.

Composition for a tiny card tile: one centred subject filling at least two thirds of the image height, with a large clear silhouette readable at 60 pixels. Keep the background darker, simpler and less sharp than the subject, with strong value contrast. Keep essential details out of the outer 5% of the image. Give characters and bar furniture a believable relative scale, and make any seat physically plausible for the character's weight. Cast shadows consistently with the direction of the light. Show a single clear, coherent action in motion with physical force and impact, not a posed figure. Make the anatomy of arms and hands coherent and their ownership unambiguous: every person has exactly two arms and two hands, and no extra or detached limb appears anywhere. Draw every tool and object as one coherent, physically plausible object with a single recognizable shape, no doubled, fused or impossible parts, held by a hand that grips it naturally.

Subject: Close-up of a hand smashing the bottom of a brown glass bottle against the edge of the wooden bar counter: shards burst away from the impact, and the jagged neck stays gripped in the fist, sharp.

Every person in this scene is a generic, anonymous patron of the bar in plain, worn clothes, without a recognizable face: faces are turned away, cropped or in shadow; no hood on any visible figure. None of them resembles the game's recurring characters.

Avoid: recognizable faces; hoods on any figure; any of the game's recurring characters, such as a huge bald bare-chested man, a rider in a reflective vest, a red-haired girl in a violet tracksuit, a round woman dressed all in black, a bearded man in work overalls, a man in a petrol-blue suit or a shaved-head youth in camouflage; a green bottle; text, letters, numbers, pseudo-lettering, signatures, watermarks, labels, logos or brands, including on clothing, bottles and glasses; crowds; blood; card frames, borders or interface; likeness of any real person; photographic or 3D-rendered style; oversaturated colours, dominant yellow-and-black, neon, gold ornament; Internet imagery or the look of any existing game.
~~~
