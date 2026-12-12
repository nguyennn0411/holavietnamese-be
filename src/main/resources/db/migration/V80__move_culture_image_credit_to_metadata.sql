-- Research references remain in the original V69-V71 SQL comments. The 30
-- published regional articles carry a short, licensed Commons credit as their
-- final Markdown block; move only that exact block into display metadata.
ALTER TABLE culture_articles
    ADD COLUMN cover_image_attribution_vi TEXT NULL,
    ADD COLUMN cover_image_attribution_en TEXT NULL;

UPDATE culture_articles c
SET c.cover_image_attribution_vi = CONCAT('Ảnh: ', TRIM(TRAILING '*' FROM
        SUBSTRING_INDEX(c.content_vi, CONCAT(CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Ảnh: '), -1))),
    c.cover_image_attribution_en = CONCAT('Image: ', TRIM(TRAILING '*' FROM
        SUBSTRING_INDEX(c.content_en, CONCAT(CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Image: '), -1)))
WHERE c.id IN (SELECT target_id FROM destination_explore_references WHERE content_type='CULTURE')
  AND c.cover_image_attribution_vi IS NULL
  AND c.cover_image_attribution_en IS NULL
  AND c.content_vi LIKE CONCAT('%',CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Ảnh: %')
  AND c.content_en LIKE CONCAT('%',CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Image: %')
  AND RIGHT(TRIM(c.content_vi),1)='*'
  AND RIGHT(TRIM(c.content_en),1)='*';

UPDATE culture_articles c
SET c.content = SUBSTRING_INDEX(c.content,
        CONCAT(CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Ảnh: '),1),
    c.content_vi = SUBSTRING_INDEX(c.content_vi,
        CONCAT(CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Ảnh: '),1),
    c.content_en = SUBSTRING_INDEX(c.content_en,
        CONCAT(CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Image: '),1)
WHERE c.id IN (SELECT target_id FROM destination_explore_references WHERE content_type='CULTURE')
  AND c.cover_image_attribution_vi IS NOT NULL
  AND c.cover_image_attribution_en IS NOT NULL
  AND c.content_vi LIKE CONCAT('%',CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Ảnh: %')
  AND c.content_en LIKE CONCAT('%',CHAR(10),CHAR(10),'---',CHAR(10),CHAR(10),'*Image: %');
