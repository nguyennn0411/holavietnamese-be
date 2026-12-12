package com.sep490.backend.modules.culture.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.sep490.backend.modules.culture.service.CultureService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class CultureExploreLinkIntegrationTests {
    @Autowired JdbcTemplate jdbc;
    @Autowired CultureService culture;

    @Test
    void thirtyRegionalArticlesHaveExactActiveScenarioAndPublishedDestination() {
        Integer linked = jdbc.queryForObject(
                "SELECT COUNT(*) FROM culture_articles c "
                        + "JOIN ai_scenarios s ON s.id=c.primary_scenario_id "
                        + "JOIN destination_explore_references cr ON cr.target_id=c.id AND cr.content_type='CULTURE' "
                        + "JOIN destination_explore_references sr ON sr.destination_id=cr.destination_id "
                        + "AND sr.target_id=s.id AND sr.content_type='SCENARIO' "
                        + "JOIN destinations d ON d.id=cr.destination_id "
                        + "WHERE c.status='PUBLISHED' AND s.status='ACTIVE' AND d.status='PUBLISHED'",
                Integer.class);
        assertThat(linked).isEqualTo(30);

        assertThat(culture.getArticle("tet-truyen-thong-ha-noi").getPrimaryScenario().id())
                .isEqualTo("mua-canh-dao-ngay-tet-ha-noi");
        assertThat(culture.getArticle("tet-truyen-thong-sai-gon").getPrimaryScenario().id())
                .isEqualTo("chuc-tet-gia-dinh-sai-gon");
        assertThat(culture.getArticle("bao-ton-bien-rua-bien-con-dao").getPrimaryScenario().id())
                .isEqualTo("trao-doi-bao-ton-rua-bien-con-dao");
    }

    @Test
    void imageCreditsAreSeparateAndBodyIsIntact() {
        Integer moved = jdbc.queryForObject(
                "SELECT COUNT(*) FROM culture_articles c "
                        + "JOIN destination_explore_references r ON r.target_id=c.id AND r.content_type='CULTURE' "
                        + "WHERE c.cover_image_attribution_vi IS NOT NULL "
                        + "AND c.cover_image_attribution_en IS NOT NULL "
                        + "AND c.content_vi NOT LIKE CONCAT('%',CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Ảnh: %')",
                Integer.class);
        assertThat(moved).isEqualTo(30);
        var article = culture.getArticle("bao-ton-bien-rua-bien-con-dao");
        assertThat(article.getContentVi()).contains("rùa biển");
        assertThat(article.getCoverImageAttributionVi()).contains("CC BY-SA");
        assertThat(article.getLinkedDestinations()).extracting(destination -> destination.slug())
                .containsExactly("con-dao");
    }
}
