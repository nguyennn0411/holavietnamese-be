/**
 * Danh sách id khóa học liên quan.
 */
package com.sep490.backend.modules.explore.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Payload cap nhat danh sach khoa hoc lien ket truc tiep tu phia dia diem, van hoa hoac tu vung. */
public record RelatedCourseLinksRequest(
        @NotNull @Size(max = 200) List<@NotNull @Positive Long> courseIds) {}
