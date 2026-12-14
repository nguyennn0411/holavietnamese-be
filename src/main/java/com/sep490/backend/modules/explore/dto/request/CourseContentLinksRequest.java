/**
 * Dữ liệu thay nội dung liên kết của khóa học.
 */
package com.sep490.backend.modules.explore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Payload cap nhat danh sach noi dung (tu vung, dia diem, van hoa) lien ket truc tiep voi khoa hoc. */
public record CourseContentLinksRequest(
        @NotNull @Size(max = 500) List<@NotNull @Positive Long> vocabularyIds,
        @NotNull @Size(max = 200) List<@NotNull @Positive Long> destinationIds,
        @NotNull @Size(max = 200)
                List<@NotBlank @Size(max = 200) @Pattern(regexp = "[A-Za-z0-9_-]+") String>
                        cultureArticleIds) {}
