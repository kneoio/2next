package com.semantyca.mixpla.model.aiagent;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

/** How a player writes the DJ's name. A missing value leaves the player's own. */
@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DjLook {
    private String font;
    /** #RRGGBB; the player adjusts it for contrast. */
    private String color;
    /** pen, typing, flicker or zoom. */
    private String effect;
    /** 1 is normal, 2 twice as fast. */
    private Double speed;
}
