-- Data only. Corrects IPA in the dictionary, its copies in learner notebooks and regional entries.
-- 1. The Hanoi "ngã" tone breaks in the middle of the vowel, not after it.
-- 2. "anh" and "ach" have a short vowel with a glide, not the long vowel of "ang" and "ac".
UPDATE vocabularies
SET pronunciation = REPLACE(REPLACE(REPLACE(pronunciation, '˧˥ʔ', '˧ˀ˥'), 'aːŋ̟', 'ajŋ̟'), 'aːk̟', 'ajk̟')
WHERE pronunciation IS NOT NULL;

UPDATE vocabulary_entries
SET pronunciation = REPLACE(REPLACE(REPLACE(pronunciation, '˧˥ʔ', '˧ˀ˥'), 'aːŋ̟', 'ajŋ̟'), 'aːk̟', 'ajk̟')
WHERE pronunciation IS NOT NULL;

-- 3. Regional "nặng" tone was written as "huyền" (Central) or with the Northern contour (Southern).
UPDATE regional_vocabularies SET pronunciation = '/maː˨˩ʔ/'
WHERE word = 'mạ' AND region = 'CENTRAL' AND pronunciation = '/maː˨˩/';

UPDATE regional_vocabularies SET pronunciation = '/kɛk̚˨˩˨ sɛ˧/'
WHERE word = 'kẹt xe' AND region = 'SOUTH' AND pronunciation = '/kɛk̚˨˩ sɛ˧/';
