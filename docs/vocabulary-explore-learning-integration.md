# Vocabulary & Explore learning integration

## Scope and rules

- Learner-facing APIs only return `PUBLISHED` Vocabulary, Destination and Culture content.
- CEFR level is the primary learning suitability signal. Region remains descriptive metadata and a Regional Vietnamese filter.
- Supported topics: `FOOD`, `TRAVEL`, `DAILY_LIFE`, `WORK`, `FAMILY`, `CULTURE`, `HISTORY`, `EDUCATION`, `TRANSPORTATION`, `SHOPPING`.
- Regional variants supplement a standard Vocabulary entry; they do not determine learner level.
- Opening a Destination never enrolls a learner or marks it complete.
- Vocabulary review data provides a summary to Learning Path but never raises or lowers learner level.

## Data relationships

- `lesson_vocabularies`: Lesson ↔ master Vocabulary, ordered and transactional.
- `destination_lessons`: Destination ↔ Lesson with a relation type.
- `lesson_culture_articles`: Lesson ↔ Culture Article.
- Existing `destination_vocabularies` and `destination_explore_references` remain the Explore content links.

## APIs

- `GET /api/vocabulary/search?keyword=&level=&topic=`
- `GET /api/destinations?region=&level=&topic=`
- `GET /api/learning-context/lessons/{lessonId}`
- `GET /api/learning-context/destinations/{destinationId}/lessons`
- `GET /api/learning-context/culture/{cultureId}/lessons`
- `GET /api/learning-context/vocabulary/{vocabularyId}/lessons`
- `GET /api/me/vocabulary/summary`
- Management link APIs are under `/api/admin/learning-content-links` and `/api/content/learning-content-links`.

## Mastery definitions

- `NEW`: notebook entry has no review state.
- `LEARNING`: review state exists with zero successful repetitions.
- `REVIEWING`: one or two successful repetitions.
- `MASTERED`: at least three successful repetitions.
- `WEAK`: at least one lapse and not yet mastered.
- `DUE`: no review state or `nextReviewAt` is not later than now.

These values summarize vocabulary memory only and do not change CEFR level.

## Local demo data

Run `scripts/dev/seed_vocabulary_explore_demo.sql` only against a local development database. It creates one published A2 Hanoi course, three lessons, twelve published vocabulary entries, Culture/Destination links, Reading/Listening activities and three quizzes. The script uses stable codes and is safe to run repeatedly.

## UAT flow

| ID | Preconditions | Steps | Expected result |
|---|---|---|---|
| UAT-VX-01 | Learner account; demo course published | Open the A2 Hanoi course and Lesson 1 | Lesson shows level-appropriate vocabulary and Hanoi/Culture cards |
| UAT-VX-02 | Lesson 2 open | Read/listen to the food activity, open a vocabulary card, save it | Word is stored in the learner notebook |
| UAT-VX-03 | Saved words are due | Open review and rate words | Review state and next review time update once |
| UAT-VX-04 | At least one rated word | Open vocabulary summary | New/learning/reviewing/mastered/weak/due counts are displayed by API |
| UAT-VX-05 | Hanoi Destination open | Select “Học nội dung này trong khóa học” | Correct course lesson opens; no automatic enrollment is created |
| UAT-VX-06 | Culture article open | Select the related lesson | Correct course lesson opens and linked culture content remains visible |

Actual result, date, tester, status and notes must only be filled after executing UAT.
