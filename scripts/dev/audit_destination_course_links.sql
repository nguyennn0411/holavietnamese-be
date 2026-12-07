-- Script SQL chi doc (khong tu y sua du lieu) giup Admin / Content Creator
-- ra soat toan bo lien ket destination_lessons cu, xac dinh Course tuong ung
-- va kiem tra tinh phu hop truoc khi tao hoac giu lien ket truc tiep trong course_destinations.

-- 1. Liet ke tung cap (Destination, Course) duoc tham chieu qua destination_lessons
--    kem danh sach bai hoc, trang thai Course/Destination va trang thai da co trong course_destinations hay chua.
SELECT
    d.id AS destination_id,
    d.slug AS destination_slug,
    d.name_vi AS destination_name_vi,
    d.status AS destination_status,
    c.id AS course_id,
    c.code AS course_code,
    c.title_vi AS course_title_vi,
    c.title AS course_title_en,
    c.level AS course_level,
    c.status AS course_status,
    COUNT(DISTINCT l.id) AS lesson_count,
    GROUP_CONCAT(DISTINCT CONCAT(l.id, ':', l.title, ' [published=', l.published, ']') ORDER BY l.lesson_order SEPARATOR ' | ') AS lesson_details,
    CASE
        WHEN EXISTS (
            SELECT 1 FROM course_destinations cd
            WHERE cd.destination_id = d.id AND cd.course_id = c.id
        ) THEN 'ALREADY_LINKED_DIRECT'
        ELSE 'NOT_DIRECT_LINKED'
    END AS direct_link_state,
    CASE
        WHEN c.status = 'ARCHIVED' THEN 'DO_NOT_LINK_ARCHIVED_COURSE'
        WHEN c.status <> 'PUBLISHED' THEN 'REVIEW_UNPUBLISHED_COURSE'
        WHEN d.status = 'ARCHIVED' THEN 'DO_NOT_LINK_ARCHIVED_DESTINATION'
        ELSE 'CANDIDATE_VERIFY_CONTENT_FIT'
    END AS review_recommendation
FROM destination_lessons dl
JOIN destinations d ON d.id = dl.destination_id
JOIN lessons l ON l.id = dl.lesson_id
JOIN courses c ON c.id = l.course_id
GROUP BY
    d.id, d.slug, d.name_vi, d.status,
    c.id, c.code, c.title_vi, c.title, c.level, c.status
ORDER BY d.id, c.id;

-- 2. Sau khi Content Creator / Admin xac nhan cap (course_id, destination_id) thuc su phu hop,
--    co the them truc tiep qua Studio/Course UI hoac chay cau lenh tuong minh cho tung cap da duyet:
-- INSERT IGNORE INTO course_destinations (course_id, destination_id, display_order) VALUES (<course_id>, <destination_id>, 0);
