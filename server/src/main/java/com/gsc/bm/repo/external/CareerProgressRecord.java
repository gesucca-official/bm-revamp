package com.gsc.bm.repo.external;

import com.gsc.bm.career.engine.Account;
import com.gsc.bm.career.engine.Giro;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** CA-0f, F2: the saved state of a career for an account, with the package it was written with. */
@AllArgsConstructor
@Getter
public class CareerProgressRecord {

    private final String username;

    private final String career;

    private final int version;

    /** SHA-256 of the package file (career.model.Pacchetto). */
    private final String fingerprint;

    /** 1 when created, one more at every write. */
    private final int revision;

    private final Account account;

    private final Giro giro;
}
