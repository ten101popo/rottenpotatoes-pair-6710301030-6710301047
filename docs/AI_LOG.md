# AI_LOG

| Date | Who | Tool | What it produced | How it was verified | Kept or rejected |
|---|---|---|---|---|---|
| 2026-11-18 | วิรัชสัณห์ (6710301047) | Antigravity | อธิบายขั้นตอน Lab L2, การสลับ branch, การเปิด PR และโครงสร้างของ MoviegoerTest | ตรวจเทียบกับสไลด์ Lab L2 และรันคำสั่ง .\mvnw.cmd -B verify | Kept |
| 2026-12-16 | ten101popo | none (instructor sample draft) | findByRating draft and 2 tests | 4 tests from the Javadoc, 3 red on the draft; mutant caught; ./mvnw -B verify green | rejected the body and the null test; kept 1 happy-path test and the @see idea |
| 2026-12-18 | ten101popo | Claude Code (Claude Sonnet 5.5) | MoviesController handlers index, newForm and create | 3 slice tests green on the draft; running app: GET /movies/1 was 404 and the rating list showed only -- choose --; our 2 tests for these were red on the draft and green after our fix | kept index, newForm and create; added show and ratings |
| 2026-12-18 | ten101popo | Claude Code (Claude Sonnet 5.5) | V2__add_reviews.sql, the reviews table, from the committed ReviewEntity and V1 | read line by line; ./mvnw -B test finds the table, movieSavedWithTwoReviewsReadsBackTwo stays red until the cascade | kept table, columns, check constraint and index; modified fk_reviews_movie to add ON DELETE CASCADE |
