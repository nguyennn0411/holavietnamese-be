/**
 * Tên các quyền (permission) dùng trong khu quản lý nội dung.
 */
package com.sep490.backend.common.security;

/** Authorities used by the Vocabulary and Explore content-management APIs. */
public final class ContentPermissions {
    public static final String VOCABULARY_READ = "VOCABULARY_READ";
    public static final String VOCABULARY_WRITE = "VOCABULARY_WRITE";
    public static final String VOCABULARY_IMPORT = "VOCABULARY_IMPORT";
    public static final String VOCABULARY_REVIEW = "VOCABULARY_REVIEW";
    public static final String VOCABULARY_PUBLISH = "VOCABULARY_PUBLISH";

    public static final String EXPLORE_READ = "EXPLORE_READ";
    public static final String EXPLORE_WRITE = "EXPLORE_WRITE";
    public static final String EXPLORE_LINK_WRITE = "EXPLORE_LINK_WRITE";
    public static final String EXPLORE_REVIEW = "EXPLORE_REVIEW";
    public static final String EXPLORE_PUBLISH = "EXPLORE_PUBLISH";

    public static final String CULTURE_READ = "CULTURE_READ";
    public static final String CULTURE_WRITE = "CULTURE_WRITE";
    public static final String CULTURE_REVIEW = "CULTURE_REVIEW";
    public static final String CULTURE_PUBLISH = "CULTURE_PUBLISH";

    public static final String VOCABULARY_READ_ACCESS =
            "hasAnyRole('CONTENT_CREATOR','ADMIN') or hasAnyAuthority('VOCABULARY_READ','VOCABULARY_WRITE','VOCABULARY_REVIEW','VOCABULARY_PUBLISH')";
    public static final String VOCABULARY_WRITE_ACCESS =
            "hasRole('CONTENT_CREATOR') or hasAuthority('VOCABULARY_WRITE')";
    public static final String VOCABULARY_IMPORT_ACCESS =
            "hasRole('CONTENT_CREATOR') or hasAuthority('VOCABULARY_IMPORT')";
    public static final String VOCABULARY_REVIEW_ACCESS =
            "hasRole('ADMIN') or hasAnyAuthority('VOCABULARY_REVIEW','VOCABULARY_PUBLISH')";
    public static final String EXPLORE_READ_ACCESS =
            "hasAnyRole('CONTENT_CREATOR','ADMIN') or hasAnyAuthority('EXPLORE_READ','EXPLORE_WRITE','EXPLORE_LINK_WRITE','EXPLORE_REVIEW','EXPLORE_PUBLISH')";
    public static final String EXPLORE_WRITE_ACCESS =
            "hasRole('CONTENT_CREATOR') or hasAuthority('EXPLORE_WRITE')";
    public static final String EXPLORE_LINK_ACCESS =
            "hasRole('CONTENT_CREATOR') or hasAuthority('EXPLORE_LINK_WRITE')";
    public static final String EXPLORE_MANAGEMENT_ACCESS =
            "(" + EXPLORE_WRITE_ACCESS + ") and (" + EXPLORE_LINK_ACCESS + ")";
    public static final String EXPLORE_REVIEW_ACCESS =
            "hasRole('ADMIN') or hasAnyAuthority('EXPLORE_REVIEW','EXPLORE_PUBLISH')";
    public static final String CULTURE_READ_ACCESS =
            "hasAnyRole('CONTENT_CREATOR','ADMIN') or hasAnyAuthority('CULTURE_READ','CULTURE_WRITE','CULTURE_REVIEW','CULTURE_PUBLISH')";
    public static final String CULTURE_WRITE_ACCESS =
            "hasRole('CONTENT_CREATOR') or hasAuthority('CULTURE_WRITE')";
    public static final String CULTURE_REVIEW_ACCESS =
            "hasRole('ADMIN') or hasAnyAuthority('CULTURE_REVIEW','CULTURE_PUBLISH')";

    private ContentPermissions() {
    }
}
