package com.quickbite.auth.oauth2;

import java.util.Map;

/**
 * Normalises the wildly different attribute maps returned by Google, GitHub, etc.
 * so the rest of the code works with a single interface.
 */
public abstract class OAuth2UserInfo {

    protected final Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public Map<String, Object> getAttributes() { return attributes; }

    public abstract String getProviderId();
    public abstract String getName();
    public abstract String getEmail();
    public abstract String getImageUrl();
}