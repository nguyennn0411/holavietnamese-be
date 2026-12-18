package com.sep490.backend.modules.explore.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.sep490.backend.modules.explore.service.DestinationExploreService;
import com.sep490.backend.support.ContentApiTestSupport;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Kiểm thử quan hệ điểm đến, từ gốc và biến thể vùng miền trên database.
 * Loại kiểm thử: Integration Test. Bao gồm dùng chung từ giữa điểm đến
 * và phân trang theo nhóm từ gốc thay vì số biến thể.
 */
class DestinationVocabularyRelationshipIntegrationTests extends ContentApiTestSupport {
    @Autowired DestinationExploreService explore;

    // Trường hợp: Hai điểm đến Bắc/Nam dùng chung một từ, chỉ miền Nam có biến thể;
    // sau đó xóa liên kết từ điểm đến Bắc.
    // Mong đợi: Cả hai ban đầu thấy từ, biến thể chỉ ở Nam; xóa một liên kết
    // không ảnh hưởng điểm đến Nam hoặc xóa từ gốc trong database.
    @Test
    void onePublishedMasterIsSharedAcrossDestinationsAndRemovingOneLinkPreservesTheOther() {
        String suffix = UUID.randomUUID().toString();
        long north = destination("NORTH", "north-shared-" + suffix);
        long south = destination("SOUTH", "south-shared-" + suffix);
        String word = "shared-vocabulary-" + suffix;
        jdbc.update("INSERT INTO vocabularies(word,search_word,part_of_speech,status) "
                + "VALUES(?,?,'noun','PUBLISHED')", word, word);
        long vocabularyId = jdbc.queryForObject(
                "SELECT id FROM vocabularies WHERE word=?", Long.class, word);
        jdbc.update("INSERT INTO destination_vocabularies(destination_id,vocabulary_id,display_order) "
                + "VALUES(?,?,1),(?,?,1)", north, vocabularyId, south, vocabularyId);
        jdbc.update("INSERT INTO regional_vocabularies(vocabulary_id,region,word,meaning,status) "
                + "VALUES(?,'SOUTH',?,'regional meaning','PUBLISHED')",
                vocabularyId, "regional-" + suffix);

        var northContent = explore.content(north, false);
        var southContent = explore.content(south, false);
        assertThat(northContent.vocabulary()).extracting(item -> item.id())
                .containsExactly(vocabularyId);
        assertThat(southContent.vocabulary()).extracting(item -> item.id())
                .containsExactly(vocabularyId);
        assertThat(northContent.regionalVariants()).isEmpty();
        assertThat(southContent.regionalVariants()).extracting(item -> item.vocabularyId())
                .containsExactly(vocabularyId);

        jdbc.update("DELETE FROM destination_vocabularies WHERE destination_id=? AND vocabulary_id=?",
                north, vocabularyId);
        assertThat(explore.content(north, false).vocabulary()).isEmpty();
        assertThat(explore.content(south, false).vocabulary()).extracting(item -> item.id())
                .containsExactly(vocabularyId);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM vocabularies WHERE id=?",
                Integer.class, vocabularyId)).isEqualTo(1);
    }

    // Trường hợp: Điểm đến có hai từ gốc, từ đầu có hai biến thể và từ sau có một.
    // Mong đợi: Trang kích thước 1 tính tổng 2 nhóm từ gốc/2 trang;
    // trang đầu có hai biến thể, trang sau một biến thể.
    @Test
    void regionalPagingCountsMasterGroupsEvenWhenOneMasterHasMultipleVariants() {
        String suffix = UUID.randomUUID().toString();
        long destination = destination("SOUTH", "group-page-" + suffix);
        long first = master("first-" + suffix);
        long second = master("second-" + suffix);
        jdbc.update("INSERT INTO destination_vocabularies(destination_id,vocabulary_id,display_order) "
                + "VALUES(?,?,1),(?,?,2)", destination, first, destination, second);
        for (String variant : new String[] {"variant-a-", "variant-b-"}) {
            jdbc.update("INSERT INTO regional_vocabularies(vocabulary_id,region,word,meaning,status) "
                    + "VALUES(?,'SOUTH',?,'meaning','PUBLISHED')", first, variant + suffix);
        }
        jdbc.update("INSERT INTO regional_vocabularies(vocabulary_id,region,word,meaning,status) "
                + "VALUES(?,'SOUTH',?,'meaning','PUBLISHED')", second, "variant-c-" + suffix);

        var firstPage = explore.content(destination, false, 0, 1);
        assertThat(firstPage.vocabulary()).extracting(item -> item.id()).containsExactly(first);
        assertThat(firstPage.regionalVariants()).hasSize(2);
        assertThat(firstPage.regionalTotalElements()).isEqualTo(2);
        assertThat(firstPage.regionalTotalPages()).isEqualTo(2);

        var secondPage = explore.content(destination, false, 1, 1);
        assertThat(secondPage.vocabulary()).extracting(item -> item.id()).containsExactly(second);
        assertThat(secondPage.regionalVariants()).hasSize(1);
    }

    private long master(String word) {
        jdbc.update("INSERT INTO vocabularies(word,search_word,part_of_speech,status) "
                + "VALUES(?,?,'noun','PUBLISHED')", word, word);
        return jdbc.queryForObject("SELECT id FROM vocabularies WHERE word=?", Long.class, word);
    }

    private long destination(String region, String slug) {
        jdbc.update("INSERT INTO destinations(name_vi,name_en,slug,region,status) "
                + "VALUES(?,?,?,?,'PUBLISHED')", slug, slug, slug, region);
        return jdbc.queryForObject("SELECT id FROM destinations WHERE slug=?", Long.class, slug);
    }
}
