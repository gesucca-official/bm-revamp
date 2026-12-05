package com.gsc.bm.repo.internal;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "CRD001_GUI")

@NoArgsConstructor
@Getter
@EqualsAndHashCode
public class CardsGuiRecord implements Serializable {

    @Id
    @Column(name = "C_REF_CLASS")
    private String clazz;

    @Column(name = "T_GUI_NAME")
    private String guiName;

    @Column(name = "T_GUI_DESCRIPTION")
    private String guiDescription;

    @Column(name = "T_GUI_IMAGE")
    private String guiImage;

    @Column(name = "T_GUI_SPRITE")
    private String guiSprite;

    // Descriptive only (regulation 1.7 R07a): no rule reads them.
    @Column(name = "T_GUI_ROLE")
    private String guiRole;

    @Column(name = "T_GUI_GAINS")
    private String guiGains;

    // Descriptive only (regulation 1.9 R07a): nominal damage types, no rule reads them.
    @Column(name = "T_GUI_DAMAGE")
    private String guiDamage;

    // Descriptive only (regulation 1.10 R07a): nominal damage amount to the target, no rule reads it.
    @Column(name = "T_GUI_DAMAGE_AMOUNT")
    private String guiDamageAmount;

    // Regulation 1.12 R02: character a basic or last resort is reserved to; null = generic. Read by deck validation.
    @Column(name = "C_EXCLUSIVE_TO")
    private String exclusiveTo;

    // EC-1b (EC-1p §4): COMMON, UNCOMMON or RARE, the rarity of the live set file; the economy draws the cards of a node from it.
    @Column(name = "C_RARITY")
    private String rarity;

}
