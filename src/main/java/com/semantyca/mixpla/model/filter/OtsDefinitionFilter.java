package com.semantyca.mixpla.model.filter;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class OtsDefinitionFilter implements IFilter {
    private boolean activated = false;
    private String searchTerm;

    public boolean isActivated() {
        return activated || hasAnyFilter();
    }

    public boolean hasAnyFilter() {
        return searchTerm != null && !searchTerm.trim().isEmpty();
    }
}
