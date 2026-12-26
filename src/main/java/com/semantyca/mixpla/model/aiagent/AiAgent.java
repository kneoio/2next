package com.semantyca.mixpla.model.aiagent;

import com.semantyca.core.model.SimpleReferenceEntity;
import com.semantyca.mixpla.model.cnst.LlmType;
import lombok.Getter;
import lombok.Setter;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
public class AiAgent extends SimpleReferenceEntity {
    private String name;
    private String slugName;
    private List<LanguagePreference> preferredLang;
    private ZoneId timeZone;
    private LlmType llmType;
    private UUID copilot;
    private TTSSetting ttsSetting;
    private List<UUID> labels;
    private String manner;
    private boolean enabled;
    private String description;
    private DjLook look;

    public AiAgent() {
        this.preferredLang = new ArrayList<>();
        this.labels = new ArrayList<>();
    }
}