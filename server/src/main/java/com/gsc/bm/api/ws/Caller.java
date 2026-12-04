package com.gsc.bm.api.ws;

import org.springframework.security.access.AccessDeniedException;

import java.security.Principal;

/**
 * QI-3a (QI-R20): a command acts only for the account of its connection. The destinations keep the player in the path or in the
 * body (docs/api.md), and {@code DestinationPolicy} already compares it with the account before the handlers; the handlers check
 * it again, so a frame that reached them by another way never acts for someone else.
 */
final class Caller {

    private Caller() {}

    /** The account of the connection, if it is {@code player}; otherwise the command is refused and nothing is done. */
    static String require(Principal principal, String player) {
        if (principal == null || principal.getName() == null || !principal.getName().equals(player)) {
            throw new AccessDeniedException("Command for another account");
        }
        return player;
    }
}
