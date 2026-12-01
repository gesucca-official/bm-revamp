package com.gsc.bm.model.game.bot;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * SB-30b V2 (D229 (4)): the policy of a Difficile or Maestro computer as the live game carries it. The game is copied by
 * serialization at every command, and the policies of these two levels hold the public card text, which is not Serializable:
 * the game carries only the level, the character, the archive name and, for the Maestro, its {@link PublicMemory} (one per
 * computer player). The policy that decides is {@code transient}: {@link ComPolicies#attach} recreates it from the live set
 * after every copy, with this memory. Choosing while detached is an error, never a different choice.
 */
public final class LivePolicy implements BotPolicy {

    private static final long serialVersionUID = 1L;

    private final ComLevel level;
    private final String character;
    private final String archiveName;
    /** The Maestro's memory of the match; null for the Difficile. */
    private PublicMemory memory;
    private transient BotPolicy attached;

    LivePolicy(ComLevel level, String character, String archiveName, PublicMemory memory) {
        this.level = Objects.requireNonNull(level);
        this.character = Objects.requireNonNull(character);
        this.archiveName = Objects.requireNonNull(archiveName);
        this.memory = memory;
    }

    public ComLevel level() { return level; }

    public String character() { return character; }

    /** For the match archive: the policy's name, without attaching it. */
    public String archiveName() { return archiveName; }

    /** The Maestro's memory, carried by the game; null for the Difficile. */
    public PublicMemory memory() { return memory; }

    /** Whether a decision policy is attached (false after a copy, until {@link ComPolicies#attach}). */
    public boolean isAttached() { return attached != null; }

    /**
     * V2: after the Maestro decided on a copy of the game, the live game keeps the copy's memory, which read that turn's view.
     * The copy is then discarded: the memory is never shared.
     */
    public void adoptMemory(PublicMemory read) {
        if (memory == null) throw new IllegalStateException("Solo il Maestro ha una memoria: " + level);
        memory = Objects.requireNonNull(read);
        attached = null; // the attached policy holds the old memory: attach again before choosing
    }

    void attach(BotPolicy policy) { this.attached = Objects.requireNonNull(policy); }

    @Override
    public LegalMove choose(BotView view, List<LegalMove> legalMoves, Random random) {
        if (attached == null)
            throw new IllegalStateException("Politica del computer non agganciata (" + level + ", " + character + "): dopo una copia "
                    + "la fabbrica la ricrea dal set vivo");
        return attached.choose(view, legalMoves, random);
    }
}
