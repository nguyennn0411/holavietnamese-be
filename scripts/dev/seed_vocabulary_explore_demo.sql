-- Local development/UAT seed. Safe to run repeatedly; never run against production.
SET NAMES utf8mb4;

INSERT INTO courses(code,slug,title,title_vi,description,description_vi,level,estimated_duration,status,learning_outcomes,is_free)
VALUES('DEMO-A2-HANOI','demo-a2-kham-pha-ha-noi','Explore Hanoi in Vietnamese','A2 – Khám phá Hà Nội bằng tiếng Việt','Practice Vietnamese through Hanoi places, food and everyday travel.','Luyện tiếng Việt qua địa điểm, ẩm thực và tình huống du lịch Hà Nội.','A2',120,'PUBLISHED','Đọc mô tả địa điểm; nghe và gọi món; hỏi đường, giá vé và giờ mở cửa.',TRUE)
ON DUPLICATE KEY UPDATE title=VALUES(title),title_vi=VALUES(title_vi),description=VALUES(description),description_vi=VALUES(description_vi),level=VALUES(level),status='PUBLISHED',learning_outcomes=VALUES(learning_outcomes);
SET @course_id=(SELECT id FROM courses WHERE code='DEMO-A2-HANOI');

INSERT INTO course_units(course_id,code,title_en,title_vi,description_en,description_vi,sort_order,status)
VALUES(@course_id,'DEMO-A2-HANOI-U1','Hanoi through language','Hà Nội qua ngôn ngữ','Three practical culture-based lessons.','Ba bài học tiếng Việt dựa trên bối cảnh văn hóa.',1,'PUBLISHED')
ON DUPLICATE KEY UPDATE course_id=VALUES(course_id),title_en=VALUES(title_en),title_vi=VALUES(title_vi),status='PUBLISHED';
SET @unit_id=(SELECT id FROM course_units WHERE code='DEMO-A2-HANOI-U1');

INSERT INTO lessons(course_id,unit_id,code,slug,title,title_vi,description,description_vi,lesson_order,unit_sort_order,content,estimated_duration,published,publication_status,lesson_type,learning_objective,learning_objective_vi)
VALUES
(@course_id,@unit_id,'DEMO-A2-HN-L1','demo-a2-gioi-thieu-ha-noi','Introducing Hanoi','Giới thiệu Hà Nội','Read and describe a famous place.','Đọc và mô tả một địa điểm nổi tiếng.',1,1,'Hanoi is the capital of Vietnam and has many historic places.',30,TRUE,'PUBLISHED','NORMAL','Describe a place using location and characteristic phrases.','Mô tả địa điểm bằng cấu trúc chỉ vị trí và đặc điểm.'),
(@course_id,@unit_id,'DEMO-A2-HN-L2','demo-a2-am-thuc-ha-noi','Hanoi food','Ẩm thực Hà Nội','Listen and order familiar Hanoi dishes.','Nghe và gọi các món ăn quen thuộc của Hà Nội.',2,2,'Practice ordering phở and bún chả politely.',40,TRUE,'PUBLISHED','NORMAL','Order food and ask for common table items.','Gọi món và hỏi xin các đồ dùng trên bàn ăn.'),
(@course_id,@unit_id,'DEMO-A2-HN-L3','demo-a2-tham-quan-ha-noi','Visiting a Hanoi attraction','Tham quan địa điểm Hà Nội','Ask for directions, ticket prices and opening hours.','Hỏi đường, giá vé và giờ mở cửa.',3,3,'Practice a short visit to Văn Miếu.',40,TRUE,'PUBLISHED','NORMAL','Ask and understand practical visitor information.','Hỏi và hiểu thông tin thực tế khi tham quan.')
ON DUPLICATE KEY UPDATE unit_id=VALUES(unit_id),title=VALUES(title),title_vi=VALUES(title_vi),description=VALUES(description),description_vi=VALUES(description_vi),content=VALUES(content),published=TRUE,publication_status='PUBLISHED',learning_objective=VALUES(learning_objective),learning_objective_vi=VALUES(learning_objective_vi);
SET @l1=(SELECT id FROM lessons WHERE code='DEMO-A2-HN-L1');
SET @l2=(SELECT id FROM lessons WHERE code='DEMO-A2-HN-L2');
SET @l3=(SELECT id FROM lessons WHERE code='DEMO-A2-HN-L3');

INSERT INTO vocabularies(word,search_word,pronunciation,part_of_speech,cefr_level,topic,status,published_at)
SELECT x.word,x.search_word,x.pronunciation,x.part_of_speech,x.cefr_level,x.topic,'PUBLISHED',CURRENT_TIMESTAMP FROM (
 SELECT 'nằm ở' word,'nam o' search_word,'/nằm ɤː/' pronunciation,'verb' part_of_speech,'A2' cefr_level,'TRAVEL' topic UNION ALL
 SELECT 'nổi tiếng','noi tieng','/nɔj˧˩ tiəŋ˧˥/','adjective','A2','CULTURE' UNION ALL
 SELECT 'lịch sử','lich su','/lik̟˧˨ʔ sɯ˧˩/','noun','A2','HISTORY' UNION ALL
 SELECT 'tham quan','tham quan','/tʰam˧ kwan˧/','verb','A2','TRAVEL' UNION ALL
 SELECT 'phở','pho','/fəː˧˩˧/','noun','A1','FOOD' UNION ALL
 SELECT 'bún chả','bun cha','/ɓun˧˥ caː˧˩˧/','noun','A2','FOOD' UNION ALL
 SELECT 'bát','bat','/ɓaːt̚˧˥/','noun','A1','FOOD' UNION ALL
 SELECT 'đũa','dua','/ɗuə˧˩˧/','noun','A1','FOOD' UNION ALL
 SELECT 'gọi món','goi mon','/ɣɔj˧˩˧ mɔn˧˥/','verb','A2','FOOD' UNION ALL
 SELECT 'hỏi đường','hoi duong','/hɔj˧˩˧ ɗɯəŋ˧˨/','verb','A2','TRANSPORTATION' UNION ALL
 SELECT 'giá vé','gia ve','/zaː˧˥ vɛ˧˥/','noun','A2','TRAVEL' UNION ALL
 SELECT 'giờ mở cửa','gio mo cua','/zɤː˨˩ mɤː˧˩˧ kɯə˧˩˧/','noun','A2','TRAVEL'
) x WHERE NOT EXISTS(SELECT 1 FROM vocabularies v WHERE v.word=x.word AND v.part_of_speech=x.part_of_speech);
UPDATE vocabularies v JOIN (SELECT 'nằm ở' word,'verb' pos,'A2' level,'TRAVEL' topic UNION ALL SELECT 'nổi tiếng','adjective','A2','CULTURE' UNION ALL SELECT 'lịch sử','noun','A2','HISTORY' UNION ALL SELECT 'tham quan','verb','A2','TRAVEL' UNION ALL SELECT 'phở','noun','A1','FOOD' UNION ALL SELECT 'bún chả','noun','A2','FOOD' UNION ALL SELECT 'bát','noun','A1','FOOD' UNION ALL SELECT 'đũa','noun','A1','FOOD' UNION ALL SELECT 'gọi món','verb','A2','FOOD' UNION ALL SELECT 'hỏi đường','verb','A2','TRANSPORTATION' UNION ALL SELECT 'giá vé','noun','A2','TRAVEL' UNION ALL SELECT 'giờ mở cửa','noun','A2','TRAVEL') x ON x.word=v.word AND x.pos=v.part_of_speech SET v.cefr_level=x.level,v.topic=x.topic,v.status='PUBLISHED',v.published_at=COALESCE(v.published_at,CURRENT_TIMESTAMP);

INSERT INTO vocabulary_meanings(vocabulary_id,definition_vi,translation_en,definition_en,display_order)
SELECT v.id,x.definition_vi,x.translation_en,x.definition_en,0
FROM vocabularies v JOIN (
 SELECT 'nằm ở' word,'Có vị trí tại một nơi.' definition_vi,'to be located in' translation_en,'To have a position in a place.' definition_en UNION ALL
 SELECT 'nổi tiếng','Được nhiều người biết đến.','famous','Known by many people.' UNION ALL
 SELECT 'lịch sử','Những sự kiện đã xảy ra trong quá khứ.','history','Events from the past.' UNION ALL
 SELECT 'tham quan','Đi xem và tìm hiểu một địa điểm.','to visit','To visit and learn about a place.' UNION ALL
 SELECT 'phở','Món nước truyền thống có bánh phở.','pho noodle soup','A Vietnamese noodle soup.' UNION ALL
 SELECT 'bún chả','Món bún ăn với thịt nướng và nước chấm.','grilled pork with noodles','Hanoi grilled pork served with noodles.' UNION ALL
 SELECT 'bát','Đồ đựng thức ăn dạng tròn.','bowl','A round container for food.' UNION ALL
 SELECT 'đũa','Đôi que dùng để gắp thức ăn.','chopsticks','A pair of sticks used for eating.' UNION ALL
 SELECT 'gọi món','Nói với nhân viên món muốn dùng.','to order food','To tell staff which dish you want.' UNION ALL
 SELECT 'hỏi đường','Hỏi cách đi đến một địa điểm.','to ask for directions','To ask how to reach a place.' UNION ALL
 SELECT 'giá vé','Số tiền phải trả để vào cửa.','ticket price','The amount paid for admission.' UNION ALL
 SELECT 'giờ mở cửa','Khoảng thời gian địa điểm đón khách.','opening hours','The time when a place receives visitors.'
) x ON x.word=v.word
WHERE NOT EXISTS(SELECT 1 FROM vocabulary_meanings m WHERE m.vocabulary_id=v.id);

INSERT IGNORE INTO lesson_vocabularies(lesson_id,vocabulary_id,display_order,learning_role,is_required)
SELECT @l1,id,ROW_NUMBER() OVER(ORDER BY id)-1,'NEW_WORD',TRUE FROM vocabularies WHERE word IN('nằm ở','nổi tiếng','lịch sử','tham quan');
INSERT IGNORE INTO lesson_vocabularies(lesson_id,vocabulary_id,display_order,learning_role,is_required)
SELECT @l2,id,ROW_NUMBER() OVER(ORDER BY id)-1,'CULTURE_TERM',TRUE FROM vocabularies WHERE word IN('phở','bún chả','bát','đũa','gọi món');
INSERT IGNORE INTO lesson_vocabularies(lesson_id,vocabulary_id,display_order,learning_role,is_required)
SELECT @l3,id,ROW_NUMBER() OVER(ORDER BY id)-1,'NEW_WORD',TRUE FROM vocabularies WHERE word IN('hỏi đường','giá vé','giờ mở cửa');

SET @hanoi=(SELECT id FROM destinations WHERE slug='ha-noi' LIMIT 1);
UPDATE destinations SET recommended_level='A2',topic='CULTURE' WHERE id=@hanoi;
INSERT IGNORE INTO destination_lessons(destination_id,lesson_id,display_order,is_required,relation_type)
VALUES(@hanoi,@l1,0,TRUE,'MAIN_CONTEXT'),(@hanoi,@l2,1,TRUE,'PRACTICE_CONTEXT'),(@hanoi,@l3,2,TRUE,'PRACTICE_CONTEXT');
INSERT IGNORE INTO course_destinations(course_id,destination_id,display_order)
VALUES(@course_id,@hanoi,0);
UPDATE culture_articles SET recommended_level='A2',topic='FOOD' WHERE id='bi-quyet-pho-ha-noi';
UPDATE culture_articles SET recommended_level='A2',topic='CULTURE' WHERE id='nghe-thuat-xung-ho-viet-nam';
INSERT IGNORE INTO lesson_culture_articles(lesson_id,culture_article_id,display_order,is_required)
VALUES(@l1,'nghe-thuat-xung-ho-viet-nam',0,FALSE),(@l2,'bi-quyet-pho-ha-noi',0,TRUE);

INSERT INTO lesson_activities(lesson_id,activity_type,title,title_vi,instruction,instruction_vi,content_json,order_index,is_required,max_score,status)
SELECT @l1,'READING','Read about Hanoi','Đọc giới thiệu Hà Nội','Read and identify location and description phrases.','Đọc và tìm các cụm từ chỉ vị trí, đặc điểm.',JSON_OBJECT('textVi','Hà Nội nằm ở miền Bắc Việt Nam. Thành phố nổi tiếng với Hồ Gươm và nhiều địa điểm lịch sử. Du khách có thể tham quan Văn Miếu.','body','Hanoi is in northern Vietnam. The city is famous for Hoan Kiem Lake and historic places.'),0,TRUE,0,'PUBLISHED'
WHERE NOT EXISTS(SELECT 1 FROM lesson_activities WHERE lesson_id=@l1 AND order_index=0);
INSERT INTO lesson_activities(lesson_id,activity_type,title,title_vi,instruction,instruction_vi,content_json,order_index,is_required,max_score,status)
SELECT @l2,'LISTENING','Ordering Hanoi food','Nghe hội thoại gọi món','Listen to the model dialogue and repeat.','Nghe hội thoại mẫu và đọc lại.',JSON_OBJECT('textVi','A: Cho tôi một bát phở và một suất bún chả. B: Bạn có cần đũa không? A: Có, cảm ơn bạn.','body','Practice polite food ordering. Audio may be added later; the transcript remains accessible.','accent','Giọng chuẩn Hà Nội'),0,TRUE,0,'PUBLISHED'
WHERE NOT EXISTS(SELECT 1 FROM lesson_activities WHERE lesson_id=@l2 AND order_index=0);
INSERT INTO lesson_activities(lesson_id,activity_type,title,title_vi,instruction,instruction_vi,content_json,order_index,is_required,max_score,status)
SELECT @l3,'READING','Plan a visit','Lập kế hoạch tham quan','Read and ask practical visitor questions.','Đọc và luyện hỏi thông tin tham quan.',JSON_OBJECT('textVi','Xin lỗi, Văn Miếu ở đâu? Giá vé bao nhiêu? Giờ mở cửa là mấy giờ?','body','Use these questions in a real visit: directions, ticket price and opening hours.'),0,TRUE,0,'PUBLISHED'
WHERE NOT EXISTS(SELECT 1 FROM lesson_activities WHERE lesson_id=@l3 AND order_index=0);

INSERT INTO quizzes(title,title_vi,description,description_vi,quiz_type,course_id,lesson_id,passing_score,time_limit_minutes,max_attempts,randomize_questions,status)
SELECT '[DEMO] Hanoi introduction check','[MẪU] Kiểm tra giới thiệu Hà Nội','Language comprehension check.','Kiểm tra đọc hiểu ngôn ngữ.', 'LESSON',@course_id,@l1,50,5,NULL,FALSE,'PUBLISHED'
WHERE NOT EXISTS(SELECT 1 FROM quizzes WHERE title='[DEMO] Hanoi introduction check');
INSERT INTO quizzes(title,title_vi,description,description_vi,quiz_type,course_id,lesson_id,passing_score,time_limit_minutes,max_attempts,randomize_questions,status)
SELECT '[DEMO] Hanoi food check','[MẪU] Kiểm tra ẩm thực Hà Nội','Listening transcript comprehension.','Kiểm tra hiểu hội thoại gọi món.', 'LESSON',@course_id,@l2,50,5,NULL,FALSE,'PUBLISHED'
WHERE NOT EXISTS(SELECT 1 FROM quizzes WHERE title='[DEMO] Hanoi food check');
INSERT INTO quizzes(title,title_vi,description,description_vi,quiz_type,course_id,lesson_id,passing_score,time_limit_minutes,max_attempts,randomize_questions,status)
SELECT '[DEMO] Hanoi visit check','[MẪU] Kiểm tra tham quan Hà Nội','Visitor language check.','Kiểm tra ngôn ngữ tham quan.', 'LESSON',@course_id,@l3,50,5,NULL,FALSE,'PUBLISHED'
WHERE NOT EXISTS(SELECT 1 FROM quizzes WHERE title='[DEMO] Hanoi visit check');

SET @qz1=(SELECT id FROM quizzes WHERE title='[DEMO] Hanoi introduction check');
SET @qz2=(SELECT id FROM quizzes WHERE title='[DEMO] Hanoi food check');
SET @qz3=(SELECT id FROM quizzes WHERE title='[DEMO] Hanoi visit check');
INSERT INTO questions(question_type,prompt,prompt_vi,explanation,explanation_vi,difficulty,topic,status)
SELECT 'MULTIPLE_CHOICE','Which phrase means “is located in”?','Cụm từ nào dùng để nói vị trí?','“Nằm ở” describes location.','“Nằm ở” dùng để mô tả vị trí.','EASY','DEMO_HANOI_L1','PUBLISHED' WHERE NOT EXISTS(SELECT 1 FROM questions WHERE topic='DEMO_HANOI_L1');
INSERT INTO questions(question_type,prompt,prompt_vi,explanation,explanation_vi,difficulty,topic,status)
SELECT 'MULTIPLE_CHOICE','What does the customer order?','Khách gọi món gì?','The customer orders phở and bún chả.','Khách gọi phở và bún chả.','EASY','DEMO_HANOI_L2','PUBLISHED' WHERE NOT EXISTS(SELECT 1 FROM questions WHERE topic='DEMO_HANOI_L2');
INSERT INTO questions(question_type,prompt,prompt_vi,explanation,explanation_vi,difficulty,topic,status)
SELECT 'MULTIPLE_CHOICE','Which question asks about admission cost?','Câu nào hỏi chi phí vào cửa?','“Giá vé bao nhiêu?” asks the ticket price.','“Giá vé bao nhiêu?” dùng để hỏi giá vé.','EASY','DEMO_HANOI_L3','PUBLISHED' WHERE NOT EXISTS(SELECT 1 FROM questions WHERE topic='DEMO_HANOI_L3');
SET @qn1=(SELECT id FROM questions WHERE topic='DEMO_HANOI_L1' LIMIT 1);
SET @qn2=(SELECT id FROM questions WHERE topic='DEMO_HANOI_L2' LIMIT 1);
SET @qn3=(SELECT id FROM questions WHERE topic='DEMO_HANOI_L3' LIMIT 1);
INSERT IGNORE INTO question_versions(question_id,version_number,question_type,prompt,prompt_vi,explanation,explanation_vi,difficulty,correct_answer_json,options_snapshot_json)
VALUES
(@qn1,1,'MULTIPLE_CHOICE','Which phrase means “is located in”?','Cụm từ nào dùng để nói vị trí?','“Nằm ở” describes location.','“Nằm ở” dùng để mô tả vị trí.','EASY',JSON_OBJECT('value','nằm ở'),JSON_ARRAY('nằm ở','nổi tiếng','tham quan')),
(@qn2,1,'MULTIPLE_CHOICE','What does the customer order?','Khách gọi món gì?','The customer orders phở and bún chả.','Khách gọi phở và bún chả.','EASY',JSON_OBJECT('value','phở và bún chả'),JSON_ARRAY('phở và bún chả','cà phê','cơm rang')),
(@qn3,1,'MULTIPLE_CHOICE','Which question asks about admission cost?','Câu nào hỏi chi phí vào cửa?','“Giá vé bao nhiêu?” asks the ticket price.','“Giá vé bao nhiêu?” dùng để hỏi giá vé.','EASY',JSON_OBJECT('value','Giá vé bao nhiêu?'),JSON_ARRAY('Giá vé bao nhiêu?','Mấy giờ rồi?','Bạn tên gì?'));
INSERT IGNORE INTO quiz_questions(quiz_id,question_id,order_index,points) VALUES(@qz1,@qn1,0,1),(@qz2,@qn2,0,1),(@qz3,@qn3,0,1);
INSERT INTO lesson_activities(lesson_id,activity_type,title,title_vi,instruction,instruction_vi,content_json,order_index,is_required,max_score,status,quiz_id)
SELECT @l1,'QUIZ','Hanoi introduction quiz','Quiz giới thiệu Hà Nội','Complete the short quiz.','Hoàn thành quiz ngắn.',JSON_OBJECT('quizId',@qz1),1,TRUE,1,'PUBLISHED',@qz1 WHERE NOT EXISTS(SELECT 1 FROM lesson_activities WHERE lesson_id=@l1 AND order_index=1);
INSERT INTO lesson_activities(lesson_id,activity_type,title,title_vi,instruction,instruction_vi,content_json,order_index,is_required,max_score,status,quiz_id)
SELECT @l2,'QUIZ','Hanoi food quiz','Quiz ẩm thực Hà Nội','Complete the short quiz.','Hoàn thành quiz ngắn.',JSON_OBJECT('quizId',@qz2),1,TRUE,1,'PUBLISHED',@qz2 WHERE NOT EXISTS(SELECT 1 FROM lesson_activities WHERE lesson_id=@l2 AND order_index=1);
INSERT INTO lesson_activities(lesson_id,activity_type,title,title_vi,instruction,instruction_vi,content_json,order_index,is_required,max_score,status,quiz_id)
SELECT @l3,'QUIZ','Hanoi visit quiz','Quiz tham quan Hà Nội','Complete the short quiz.','Hoàn thành quiz ngắn.',JSON_OBJECT('quizId',@qz3),1,TRUE,1,'PUBLISHED',@qz3 WHERE NOT EXISTS(SELECT 1 FROM lesson_activities WHERE lesson_id=@l3 AND order_index=1);
