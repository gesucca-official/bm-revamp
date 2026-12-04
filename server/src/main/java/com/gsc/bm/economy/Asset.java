package com.gsc.bm.economy;

/**
 * EC-1a (EC-1p §2): what a movement of ECO002_MOVEMENTS moves; the name is {@code T_ASSET}. A balance is the sum of the movements of an
 * asset, set and item. Earned and bought teeth are two currencies (E11, choice 1). EC-1a writes only {@link #STARTER} and {@link #COPIA};
 * the others are represented for EC-1b and EC-2.
 */
public enum Asset {
    TAPPI, DENTI_GUADAGNATI, DENTI_COMPRATI, JOLLY,
    /** A copy of a card or character: the item is its identifier (the binding of the set file). */
    COPIA,
    /** A pack to open: the item is {@code ordinaria} or {@code personaggio}, the set empty when it is chosen at opening. */
    BUSTA,
    /** +1 per pack opened: the counter of the jolly. */
    APERTURA,
    /** A starter owned: the item is the starter of the set file (e.g. {@code starter-mara}). */
    STARTER,
    MAZZO_PROVA, TITOLO
}
