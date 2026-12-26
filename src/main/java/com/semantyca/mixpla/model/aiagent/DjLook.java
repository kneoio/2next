package com.semantyca.mixpla.model.aiagent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/** How a player writes the DJ's name. A missing value leaves the player's own. */
@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DjLook {
    private String font;
    /** #RRGGBB; the player adjusts it for contrast. */
    private String color;
    /** 1 is normal, 2 twice as fast. */
    private Double speed;
    /** The recipe by which the letters arrive; only the players read it. */
    private Map<String, Object> animation;
}
