# Review of docs/ai/l4-testcases.md
Reviewers: ten101popo. Checked against the contract in ReleasePolicy.java, its partitions and boundary values (worksheet 2.1).

| บรรทัดในร่าง | ปัญหา | ตัดสิน: แก้ ตัด เพิ่ม หรือเก็บ |
|---|---|---|
| 10–11: `TC-02` (`1968-10-31 -> false`) และ `TC-03` (`1968-11-01 -> true`) ของ `requiresRating` | เป็นค่าขอบสองฝั่งของ `MPAA_START` ตรงตาม `@return true if and only if` ของ contract | เก็บ |
| 12: `\| TC-04 \| requiresRating \| 1968-11-02 \| true \| BV: one day after start \|` | ค่าขอบของกฎมีเพียงวันก่อนเริ่มและวันเริ่ม (`1968-10-31` กับ `1968-11-01`) วันที่ `1968-11-02` ซ้ำ partition `RP2` | ตัด |
| 13: `\| TC-05 \| requiresRating \| 1994-09-10 \| true \| RP2, typical on/after-start date \|` | เป็นค่ากลางของ partition หลังวันขอบ ช่วยตรวจพบโค้ดที่เทียบเฉพาะวันเดียว (`equals`) | เก็บ |
| 15–16: `TC-07` (`LocalDate.MIN`) และ `TC-08` (`LocalDate.MAX`) ของ `requiresRating` | เป็นค่าสุดขั้วของชนิดข้อมูล `LocalDate` ไม่ใช่ค่าขอบของ contract ในโดเมนภาพยนตร์ | ตัด |
| 17: `\| TC-09 \| requiresRating \| null \| NullPointerException \| RP3, invalid null date \|` | ตรงตาม `@throws NullPointerException if releaseDate is null` ใน contract | เก็บ |
| 20–21: `TC-12` (`1968-10-31, null -> true`) และ `TC-13` (`1968-10-31, NC-17 -> true`) ของ `isAllowed` | ครอบคลุมค่าขอบฝั่งก่อนวันเริ่มไขว้กับทั้งสอง partition ของ `rating` (ไม่มีและมี rating) ตาม `@return` | เก็บ |
| 22: `\| TC-14 \| isAllowed \| 1968-11-01, null \| false \| BV on start × RT1 \|` | `@return` ของ `isAllowed` เขียนเพียง `true if ...` สัญญาเฉพาะกรณี `true` ร่างคาดเดา `false` เองโดยไม่แจ้งว่า contract ไม่ได้สัญญา | แก้: แก้ contract ของ `isAllowed` เป็น `if and only if` แล้วเก็บ |
| 23: `\| TC-15 \| isAllowed \| 1968-11-01, G \| true \| BV on start × RT2 (G) \|` | เป็นค่าขอบวันเริ่มที่มี `rating` ตรงตาม `@return` ของ contract | เก็บ |
| 24–27: `TC-16` ถึง `TC-19` (`1968-11-01` กับ `PG, PG-13, R, NC-17`) | ซ้ำ partition `RT2` (มี rating) กับ `TC-15` เพราะ contract สนใจเพียงว่า `rating` มีค่าหรือเป็น `null` | ตัด |
| 28: `\| TC-20 \| isAllowed \| 1968-11-02, null \| false \| BV above start × RT1 \|` | `1968-11-02` ไม่ใช่ค่าขอบของ contract ซ้ำ partition `DP2 × RT1` กับ `TC-14` | ตัด |
| 32: `\| TC-24 \| isAllowed \| LocalDate.MAX, null \| false \| DP2 × RT1, extreme high value \|` | `LocalDate.MAX` เป็นค่าสุดขั้วของชนิดข้อมูล ไม่ใช่ค่าขอบของ contract | ตัด |
| 34: `\| TC-26 \| isAllowed \| null, G \| NullPointerException \| DP3 with a rating present \|` | ตรงตาม `@throws` ของ `isAllowed` แม้มี `rating` ส่งมาแต่ถ้า `releaseDate` เป็น `null` ต้องโยน `NullPointerException` (ไม่โดน short-circuit ข้าม) | เก็บ |
| 45: `- Extra extremes: LocalDate.MIN and LocalDate.MAX.` (ส่วนที่ 2) | นำค่าสุดขั้วของชนิดข้อมูลมาปนกับการวิเคราะห์ค่าขอบของ contract | ตัด |
| 55: `- Expected results by combination: ... DP2×RT1 → false ...` (ส่วนที่ 2) | สรุปว่า `DP2×RT1` ได้ `false` ทั้งที่ `@return` เดิมยังไม่ได้สัญญากรณี `false` | แก้: แก้ `@return` ใน contract ให้สัญญาทั้ง `true` และ `false` |
| 62: ส่วนที่ 3 ข้อ 2 เรื่องภาพยนตร์ปี 1900 และกฎปี 1930 ของ `Movie` | ระบุขอบเขตถูกต้องตาม Javadoc ของ class ว่ากฎปี 1930 เป็นหน้าที่ของ `Movie` ไม่ใช่ `ReleasePolicy` (ส่งต่อให้ทดสอบค่าขอบปี 1930 ใน `MovieTest`) | เก็บ |
| ไม่มีในส่วนที่ 3 (บรรทัด 58–77): กรณี `isAllowed` เมื่อ `releaseDate >= 1968-11-01` และ `rating == null` | `@return` เดิมของ `isAllowed` ใช้ `true if` สัญญาเฉพาะกรณี `true` จึงเป็นกรณีที่ contract เดิมไม่ตัดสิน แต่ร่างไม่ได้ระบุไว้ในหัวข้อ Undecided cases | เพิ่ม |

Kept: การแยก partition ของ `releaseDate` (ก่อน 1968-11-01, ตั้งแต่ 1968-11-01, และ `null`) ไขว้กับ partition ของ `rating` (`null` และมีค่า) รวมถึง `TC-26` (`isAllowed(null, G)`) เพราะยึดตาม `@param` และ `@throws` ของ contract และช่วยดักข้อผิดพลาดกรณี short-circuit `rating != null || ...` ก่อนตรวจ `null` ของ `releaseDate`
Counts: แก้ 2 ตัด 6 เพิ่ม 1 เก็บ 7
Contract changed: @return true if and only if {@code rating} is present or no rating is required on {@code releaseDate}
