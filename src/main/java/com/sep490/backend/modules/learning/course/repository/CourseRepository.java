package com.sep490.backend.modules.learning.course.repository;
import com.sep490.backend.modules.learning.course.enums.CourseStatus;
import com.sep490.backend.modules.learning.course.model.Course;
import com.sep490.backend.modules.learning.course.repository.CourseJpaRepository;
import com.sep490.backend.modules.learning.course.mapper.CourseMapper;


import java.util.*;
import org.springframework.stereotype.Repository;
import lombok.RequiredArgsConstructor;

/**
 * Kho khóa học (bọc JPA, trả model).
 */
@Repository 
@RequiredArgsConstructor
public class CourseRepository {
    private final CourseJpaRepository repository;
    public List<Course> findAvailable() { return repository.findByStatusOrderByIdAsc(CourseStatus.PUBLISHED).stream().map(CourseMapper::toDomain).toList(); }
    public Optional<Course> findById(Long id) { return repository.findById(id).map(CourseMapper::toDomain); }
    public int countPublishedLessons(Long id) { return repository.countPublishedLessons(id); }
    public long count() { return repository.count(); }
}
