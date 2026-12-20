# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

**Оюутан:** Т. Амармэнд
**Оюутны код:** B232270036
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)
**Репозитор:** https://github.com/Nonsense727/lab16-sqat
**GitHub хэрэглэгч:** Nonsense727

## Ажлын орчин (`results/versions.txt`)

```
openjdk version "21.0.12.1" 2026-08-18
OpenJDK Runtime Environment Homebrew (build 21.0.12.1)
OpenJDK 64-Bit Server VM Homebrew (build 21.0.12.1, mixed mode, sharing)
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: /opt/homebrew/Cellar/maven/3.10.0/libexec
Java version: 21.0.12.1, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@21/21.0.12.1/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "mac os x", version: "27.2.1", arch: "aarch64", family: "mac"
```

CI (`.github/workflows/ci.yml`) нь Temurin JDK 17 дээр `mvn -B verify` ажиллуулдаг.

## Хэсэг 1: Тест дизайн (тестээс өмнө)

`test-design.md` нь Javadoc спецификациас EP ангиуд (E1–E6, F1–F6), BVA заагууд
(-1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1 ба 9/10, weekend false/true) болон
18 төлөвлөгөөт тесттэйгээр бөглөгдсөн бөгөөд **тестүүдээс өмнө** тусдаа commit
(`e0fab81`, PR #1-ийн эхний commit) хийгдсэн. Хүлээгдэх утгуудыг зөвхөн спецификациас тооцов.

Эхлэлийн байдал (`results/mvn-verify-start.txt`, `results/jacoco-start.csv`,
`results/pit-start.txt`): **8 тест ногоон, 0 Checkstyle violations, LINE_MISSED = 0
(100% line coverage)**, гэхдээ PIT **Generated 31, Killed 23 (74%)** — код алдаатай.

## Хэсэг 2: Репо + хамгаалагдсан main

`protect-main` ruleset (active, `main`) болон classic branch protection идэвхтэй:
PR шаардлагатай (approvals 0 — ганцаарчилсан ажил), `build` status check шаардлагатай
(strict), force push хориотой, bypass жагсаалт хоосон. Шууд push-ийн татгалзалт
(`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

## Хэсэг 3: PR #1 — тестүүд алдааг илчилнэ

**PR #1:** https://github.com/Nonsense727/lab16-sqat/pull/1 (`feature/spec-tests`, merge хийгдсэн; түүх: дизайн → улаан тестүүд → алдаа бүрд тусдаа fix commit → ногоон)

Локал улаан гаралт `results/mvn-test-red.txt`: **Tests run: 39, Failures: 11**, 0 Checkstyle violations. Засварын дараа `results/mvn-verify-fixed.txt`: **Tests run: 39, Failures: 0**, coverage met.

### Алдааны хүснэгт

| Алдаа № | Мөр / код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` — `if (age <= 6) return 0;` | 0–5 үнэгүй, 6–17 хүүхэд 5000 | `basePriceAtBoundaries` (нас 6): `expected: <5000> but was: <0>`; мөн `finalPriceGroupAndAgeBoundaries` (6,false,1): 5000/0 | зааг (off-by-one) |
| 2 | `TicketPricing.java:42` — `if (age > 65) return 4000;` | 65–120 ахмад 4000 | `basePriceAtBoundaries` (нас 65): `expected: <4000> but was: <10000>`; мөн (65,false,1): 4000/10000, (65,false,10): 3400/8500 | зааг (off-by-one) |
| 3 | `TicketPricing.java:55` — `price = price + price / 20;` | weekend бол +20% | `finalPriceWeekendSurcharge`: (30,true,1) `expected: <12000> but was: <10500>`; мөн 6000/5250, 4800/4200, (30,true,10) 10200/8925, (12,true,10) 5100/4462 | тогтмол (20 биш 5) |

Засвар бүр тусдаа commit-аар, зөвхөн `src/main`-ийг өөрчилж хийсэн: `aac27d7`
(алдаа 1: `age <= 5`), `17e11d4` (алдаа 2: `age >= 65`), `bf0bc61` (алдаа 3:
`price * 20 / 100`). Эхлэлийн 8 тестийг регресс байдлаар хадгалсан.

**Self-review (PR #1, 2 inline сэтгэгдэл):** эхлэлийн `weekendCostsMore` сул тест
(assertTrue) болон (30,true,10)=10200 тест дарааллыг ялгаж чадах эсэх гэсэн хоёр
асуултыг checklist-ийн 2 ба 1-р чиглэлээр бичиж, мөр бүрд нь хариулсан
(discussion_r4992986673, discussion_r4992986754).

## Хэсэг 4: PR #2 — mutation score

**PR #2:** https://github.com/Nonsense727/lab16-sqat/pull/2 (`feature/mutation`, merge хийгдсэн)

| Үе шат | Generated | Killed | Score | Лог |
|---|---|---|---|---|
| Эхлэл (starter 8 тест) | 31 | 23 | 74% | `results/pit-start.txt` |
| PR #2 өмнөх (PR #1-ийн 39 тест) | 32 | 32 | 100% | `results/pit-before.txt` |
| PR #2 дараах (+property тестүүд) | 32 | 32 | 100% | `results/pit-after.txt` |

Generated тоо 31 → 32 болж өссөн нь алдаа 3-ын засвар (`price / 20` → `price * 20 / 100`) нь нэмэлт Math үйлдэл оруулсантай холбоотой. Эхлэлийн амьд мутантуудын ихэнх нь ConditionalsBoundary төрлийнх байсан (7-generated-ээс 5 нь амьд) — яг зааг утгын тест дутсаны шинж. PR #1-ийн BVA тестүүд анги бүрийн хоёр талыг шалгасан тул бүгдийг алж, өмнөх оноо аль хэдийн 100% болсон; амьд мутант үлдээгүй тул PR #2-т оноог өсгөх тест нэмэх боломжгүй байсан. Үүний оронд бүрэн хослолын зааг тестүүд (17/18, 120 нас × weekend × бүлэг) болон доорх property тестүүдийг нэмж, баталгааны түвшинг өсгөв. Эцсийн `main` дээр локал `mvn -B clean verify`: **0 violations, Tests run: 44, All coverage checks have been met**.

## Нэмэлт даалгавар (б): property-based шинжүүд

`finalPricePropertiesHoldForRandomCases` тест нь тогтоосон `Random(42)` үрээр 300
санамсаргүй тохиолдлыг (нас 0–120, weekend хоёр утга, groupSize 1–20) шалгадаг.
Шалгадаг шинжүүд: үнэ хэзээ ч сөрөг биш; бүлгийн хөнгөлөлтийн үнэ (groupSize=10)
хөнгөлөлтгүйгээс (groupSize=9) ихгүй; weekend үнэ weekday-ээс багагүй. Эдгээр шинжүүд
тодорхой утгуудаас харагдахгүй хослолуудад ч зөрүү илрүүлж чадах тул BVA тестүүдийг
нэмэлтээр хамгаална. Шинжүүд 44 тестэд бүгд ногоон гарч байгаа нь одоогийн хэрэгжүүлэлт
спецификацийн эдгээр үр дагаврыг хангаж буйг батална.

## Дүгнэлт

EP/BVA техник гурван алдааг бүгдийг барьсан: зааг дээрх насны тестүүд 5/6 ба 64/65-ын off-by-one-ийг, яг тоон weekend тестүүд 5%-ийн оронд 20% байх тогтмолын алдааг илрүүлсэн. Эхлэлийн 8 "ногоон" тест юу ч олоогүй шалтгаан нь бүгд ангиудын дундын аюулгүй утгуудаас (3, 12, 30, 70 нас) сонгогдсон ба weekend тестийн assertTrue нь зөвхөн чиглэлийг шалгаж, хэмжээг шалгаагүй сул тест байсантай холбоотой. Хамралт ба mutation score-ийн ялгаа энэ лабын гол сургамж байлаа: эхлэлийн код 100% line coverage-той (LINE_MISSED=0) боловч PIT ердөө 74% (23/31) байсан тул мөрийн хамралт тестүүд зөв утгуудыг шалгаж байгааг баталгаажуулж чаддаггүй. Харин PIT-ийн амьд мутантууд, ялангуяа 5 ConditionalsBoundary мутант, яг ямар зааг тест дутаж буйг зааж өгсөн. Тестийг кодоос өмнө (design commit) бичиж улаан төлөвөөр нь PR нээсэн нь "тест түрүүлж, код дараа нь" гэсэн дарааллыг Checks-ийн түүхээр баталгаажуулсан. Засвар бүрийг алдаа бүрд нэг commit болгон салгасан нь юу, яагаад өөрчлөгдсөнийг түүхээс шууд унших боломж олгосон. PR #2-т амьд мутант үлдээгүй тул оноо өмнөх/дараах хоёуланд 100% хэвээрээ байсан нь PR #1-ийн BVA тестүүд бүрэн байсныг харуулж байна. Эндээс цааш бодит ажилд энэ урсгалыг — спецификациас дизайн, BVA тест, улаан→ногоон PR, дараа нь mutation score шалгалт гэсэн дарааллаар — хэрэглэх бөгөөд хамралтын хувьдаа бус, алдааг барих чадвартаа тулгуурлан тестээ үнэлнэ.

## Тоон нэгтгэл (программын гаралттай таарсан тоо)

| Үе шат | Checkstyle | Тест | PIT / JaCoCo |
|---|---|---|---|
| Эхлэл (`mvn-verify-start`, `pit-start`) | 0 violations | 8 green | LINE_MISSED=0; PIT 31/23 (74%) |
| PR #1 улаан (`mvn-test-red`) | 0 violations | 39 run, 11 failures | BUILD FAILURE |
| PR #1 зассан (`mvn-verify-fixed`) | 0 violations | 39 green | coverage met |
| PR #2 өмнөх/дараах (`pit-before`/`pit-after`) | 0 violations | 39 → 44 green | PIT 32/32 (100%) / 32/32 (100%) |
| Эцсийн `main` локал verify | 0 violations | 44 green | coverage met, BUILD SUCCESS |
