# Backend API + Offline Sync Integration Plan (v2 — full remediation)

Complete plan to fix **every** known app/API problem, add offline-first storage with
bidirectional sync, and finish the stubbed features (Contribute, Donations, Join, Profile,
notifications, admin).

- Backend source: `D:\#3 Kuliah\PAPB\#0 Project Akhir\Backend` (Express 5 + MongoDB + JWT + multer)
- Live API: `https://ralwa.honeyotu.my.id` (default in `app/build.gradle.kts`). Local dev can
  still use `-PapiBaseUrl=http://localhost:3000` with `adb reverse tcp:3000 tcp:3000`.
- Tunnel: `npm run tunnel` → `https://spoonshare-test-tunnel.loca.lt`
- Verified working server-side: register/login, `/api/me`, `/api/me/listings`, feed + search,
  detail with `contributor`, create (JSON + multipart photo), status machine, edit, admin verify,
  delete (+ photo cleanup), notification polling. All `401/403/400/409/404` paths behave.

---

## 0. Implementation status on this branch

| Phase | Status | Notes |
| --- | --- | --- |
| 0 — Contract | ✅ done · verified | `POST api/register`, `/api/me`, full `ApiUser`/listing DTOs, `User` model fields. Sign-up tested on device against `https://ralwa.honeyotu.my.id`. |
| 1 — Session | ✅ done · verified | Encrypted `TokenStore` (Keystore AES/GCM), OkHttp `AuthInterceptor` + 401 logout, `SessionRepository`, `AppContainer`, session-aware `AppRoot`, logout clears token + cached user. Verified: restart stays signed in, logout → Welcome, wrong password → 401 message. |
| 2 — Room foundation | ✅ done · verified | `users` / `listings` / `sync_state` + DAOs, schema v1 exported to `app/schemas`, repositories read DB Flows, `/api/me` cached. Verified: airplane-mode relaunch shows cached Home; `spoonshare.db` + WAL on device. |
| 3 — Feed parity + pull sync | ✅ done (with notes) · verified | Query params, 100/page pull loop, mapper fields (`quantity_unit`, `updated_at`, contributor, rejection reason), local search + debounced server `q`. Verified: 9 listings, `8 porsi`, `1 hasil untuk "sop"` online and offline. |
| 4 — Detail, contact, map UX | ✅ done · verified | `GET /api/foods/:id` on open (contact/verification merged over the lighter feed rows), “Dibagikan oleh …”, WhatsApp hidden when the contributor has no phone, Maps button guarded, rejection banner. Pins stay visible for list/detail sheets; only Contribute/Join hide them. Verified on device: Maya Lin contact + WhatsApp, a no-phone listing showing Maps only, pin visible above the expanded list. |
| 5 — Offline writes + outbox | ✅ done (with notes) · verified | Room v2 (outbox + pending-photo/error columns, real 1→2 migration), photo picker → copied/downscaled into app storage, optimistic client-`food_id` create, multipart `POST /api/foods`, outbox worker with network constraint + exponential backoff, `409` = synced, `404` delete = success, offline status/delete APIs, “Menunggu/Gagal sinkron” badges, and a pull guard so queued rows are not overwritten. Verified on device: airplane-mode create → local card + badge, server absent → reconnect → server listing created, badge cleared. |
| 6 — Donations management | ✅ done · verified | `/api/me/listings` sync (rejected/cancelled included, server rows absent after a complete pull are pruned), derived summary line, owner cards with reserve / picked-up / cancel, edit (pre-filled form, photos + coordinates preserved), delete with confirmation, retry for failed writes, rejection reason panel; Explore hides rejected/cancelled. Verified on device end-to-end. |
| 7 — Profile, stats, edit | ✅ done (read-only fallback) | Profile now reads the cached/latest `/api/me` (name, email, role + Admin chip, `personal_info`, submitted/approved stats) and the active-listing count from Room; fake `4.5` rating removed and the fake avatar URL replaced with `personal_info.avatar_url` + bundled fallback. Edit profile/avatar stay hidden until backend B2 exists (confirmed still missing: `PATCH /api/me` → 404 route). Opening Profile refreshes `/api/me` and `/api/me/listings`. |
| 8–11 | ⏳ not started | Notifications, Join, admin, hardening |

Verification run (22–23 Nov 2026, SM-A566B / Android 17): clean install → Welcome → in-app sign-up →
Home (9 listings) → search → detail sheet → relaunch (session kept) → Profile → Log Out →
wrong password → login with the app-created account → airplane-mode relaunch (cached feed +
offline search) → back online. No crashes in logcat. Unit tests: 28/28 green.
Phase 4 added: detail from `/api/foods/:id` (“Dibagikan oleh Maya Lin”, WhatsApp + Maps),
no-phone listing hides WhatsApp, pins visible with the expanded sheet, deleted listing removed
from the cache on the next pull.
Phase 5 added: offline create with a client-generated `food_id` → “Menunggu sinkron” badge →
outbox upload on reconnect → server had the listing and the badge disappeared; the v1→v2
migration ran on the existing install without data loss.
Phase 6 added: Donations showed `Total 2 • Menunggu 1 • Ditolak 1`; the rejected card displayed
“Ditolak admin / Foto tidak jelas” while Explore returned `0 hasil`; reserve → server `reserved`;
picked up → `picked_up`; edit → server title updated with photos/portions preserved; delete →
server `404` and the card/badge counts updated; a server-side deletion was reconciled on the
next Donations refresh.
Phase 7 verified on device: contributor profile showed `E2E` / real email / `0 Total Contribution` /
`0 Disetujui` / `Active Listing 0` with no fake rating, no `4.5`, no Edit button; adding one
listing via the API and reopening Profile showed `1`/`1` and “1 listing aktif di tab Donations”;
deleting it brought both back to `0`. Logging in as `alice@example.com` showed the `Admin` chip
with her identity. `/api/me` was verified for both roles, and `PATCH /api/me` still returns 404
(edit/avatar hidden until B2).


Deviations accepted in 2–3 (kept until the listed phase):

- **No FTS table yet**: the cached feed is small, so search runs over the Room-loaded list
  (`FoodSearch.kt`); server `q` results are merged into the cache. Revisit if the feed grows.
- **No UI paging**: the pull loop syncs all pages (cap 2,000 listings) into Room, so the sheet
  still renders one list. `hasMore`-driven infinite scroll lands with Phase 6 refinements.
- **No `updated_since`/tombstones**: still gated on backend B1; absence-based deletion is used
  only after a complete, unfiltered pull.
- **Destructive migration** is enabled during development; the schema JSON is exported and a
  real migration test is scheduled with Phase 11.
- Profile still renders its local mock data (Phase 7).
- The rejection banner is implemented but not reachable from Explore, because the feed hides
  rejected listings; it becomes visible with the owner listing view in Phase 6.
- Contact info is preserved across feed pulls by merging the existing row; real delta sync and
  tombstones still wait for backend B1.
- Offline `UPDATE` is wired in the outbox processor but has no edit UI yet (Phase 6 action).
  Conflict handling is "queued rows win until pushed" rather than an `updated_at` comparison,
  which is sufficient while the app is the only writer of its own listings.
- The photo path (picker → file copy → multipart) is implemented and covered by the processor
  tests, but the system picker interaction itself was not automated on-device; verify manually
  by contributing a photo.
- Donations summary counts are derived from the cached owner rows (they match the server
  `summary` after a sync), and `Muat ulang` replaces pull-to-refresh because the project pins
  Material3 1.2.1.


---

## 1. Problem register (traceability)

Every item below maps to a phase in §4 and is re-checked in the Definition of Done (§6).

| ID | Problem (today) | Fix phase |
| --- | --- | --- |
| P-01 | Sign-up posts `POST api/users` → live **404** (backend has `/api/register`) | 0 |
| P-02 | JWT from login discarded; no `Authorization` header → all protected calls impossible | 1 |
| P-03 | Log Out only navigates; token/state remain | 1 |
| P-04 | `ApiUser`/`User` lack `user_id`, `role`, `personal_info`, `stats` | 0 |
| P-05 | No global `401` handling (expired token loops in error states) | 1 |
| P-06 | Feed loads only page 1 (`limit` 20); `total/page/hasMore` ignored | 3 |
| P-07 | Search/filters are client-side over one page only | 3 |
| P-08 | DTO/model drift: no `quantity_unit`, `updated_at`, `rejection_reason`, `contributor` | 0/3 |
| P-09 | Detail never calls `/api/foods/:id`; WhatsApp uses demo `6281234567890` | 4 |
| P-10 | `portionText` hardcodes `"porsi"`; status tag duplicated in `tags` and `statusTags` | 3 |
| P-11 | Pins hidden whenever the sheet is expanded (Explore becomes list-only) | 4 |
| P-12 | Relative `photo_urls` must resolve against base URL (already done — keep covered by tests) | 3 |
| P-13 | Contribute form discards its values; no `POST /api/foods` | 5 |
| P-14 | No photo picker/upload (fake filenames) | 5 |
| P-15 | No edit / status / delete actions | 6 |
| P-16 | No offline writes or optimistic UI | 5 |
| P-17 | Donations tab is a static empty card (`/api/me/listings` unused) | 6 |
| P-18 | Rejection reason never shown (and rejected rows invisible in feed) | 6 |
| P-19 | Profile name/stats/avatar hardcoded; `/api/me` unused | 7 |
| P-20 | No profile edit (backend has no `PATCH /api/me`) | 7 + **B2** |
| P-21 | Rating is fake (`stats.rating` always 0) | 7 + **B4** |
| P-22 | No avatar upload endpoint | 7 + **B2** |
| P-23 | No notification polling, no local notifications, no permission handling | 8 |
| P-24 | Join/Volunteer form dead (no backend resource) | 9 + **B3** |
| P-25 | KTP upload UI fakes a filename; no upload path | 9 + **B3** |
| P-26 | No admin moderation UI (`PATCH /:id/verify` unused) | 10 |
| P-27 | No local database; every screen depends on the network | 2 |
| P-28 | No sync engine/outbox; no cursor/state tracking | 3/5 |
| P-29 | Backend has no `updated_since` and no delete tombstones → only full pulls can detect changes | **B1** (fallback: 3) |
| P-30 | No conflict policy (server edits vs local pending edits) | 5 |
| P-31 | No repository/DAO/sync tests | 11 |
| P-32 | Release config: cleartext allow-list, JWT secret, HTTPS base URL, R8 | 11 |
| P-33 | Duplicated/decayed code: `FormFieldInput` ×2, sheet drag logic ×3, `NGOFormBottomSheet` alias, unused `sp` import, duplicated isometric painter/active-listing card | 11 |
| P-34 | 1.17 MB PNG avatar + 250 KB JPG banner in `drawable/` | 11 |
| P-35 | `HomeScreenPreview` instantiates a real ViewModel (fires network in preview) | 11 |
| P-36 | Logout leaves cached DB rows, outbox items and photos behind | 1/5 |

---

## 2. Architecture (target)

```
UI (Compose) ──Flow──> Repository ──Flow──> Room (single source of truth)
                            │                    ▲
                            │ writes             │ upserts / tombstones
                            ▼                    │
                     Sync engine (WorkManager) ──┘
                       ├── Pull: /api/foods, /api/foods/:id, /api/me, /api/me/listings
                       ├── Push: outbox → POST/PATCH/DELETE (+ photos)
                       └── Connectivity + cursor/session-aware scheduling
```

**Stack:** Room (KSP) + Flow, WorkManager, EncryptedSharedPreferences (JWT), Coil (disk cache),
DataStore for policy flags. Manual DI via `AppContainer` (no Hilt required).

**Room schema v1**

| Entity | Key | Purpose |
| --- | --- | --- |
| `UserEntity` | `user_id` | `/api/me` cache: name, email, role, `personal_info`, `stats` |
| `ListingEntity` | `food_id` | Feed + own listings, `updated_at`, `sync_state`, `local_updated_at` |
| `ListingPhotoEntity` | (`food_id`,`position`) | Server URL or pending local `content://` URI |
| `ContributorEntity` | `user_id` | Contact block from `/api/foods/:id` |
| `OutboxEntity` | id | `CREATE/UPDATE/STATUS/DELETE`, payload JSON, attempts, last error |
| `SyncStateEntity` | `scope` | `feed_synced_at`, `feed_cursor`, `notification_cursor`, `me_synced_at` |
| `ListingFts` | `food_id` | FTS4 over title/description/category/address/tags |

`sync_state`: `SYNCED`, `PENDING_CREATE`, `PENDING_UPDATE`, `PENDING_STATUS`, `PENDING_DELETE`, `FAILED`.

**Sync rules**

- Reads always come from Room; first launch shows loading, then syncs.
- First sync: page `GET /api/foods` (100/page) to `hasMore == false`, upsert in one transaction,
  then `/api/me` + `/api/me/listings`.
- Refresh: `updated_since` once B1 lands; until then re-page the feed and mark absent rows
  `REMOTE_DELETED` (never drop rows with pending outbox work).
- Push order per listing: `CREATE → UPDATE/STATUS → DELETE`; client-generated `food_id`
  (accepted and unique on the server) makes creates idempotent.
- Conflicts: content = last-write-wins on `updated_at`; `status` server-authoritative (revert on
  400); `verification_status` server-only; `DELETE` tombstones, push-`404` = success;
  `409` on create = already exists; photos swapped for server URLs after upload.
- Triggers: app start, pull-to-refresh, connectivity regained, after each mutation, 15-min
  periodic WorkManager pull, expedited outbox flush, `401` → pause queue + prompt login.
- Retries: exponential backoff + jitter; `4xx` → `FAILED` (needs user action); `5xx`/IO → retry.
- Offline UX: “Menunggu sinkron” / “Gagal sinkron — coba lagi” badges, retry action, header sync
  indicator. Map tiles need network; pins/lists/details/Coil-cached photos work from DB.

---

## 3. Backend workstream (parallel track)

| ID | Task | Unblocks |
| --- | --- | --- |
| **B1** | `GET /api/foods?updated_since=<iso>` + `deleted_at` tombstones (`?deleted_since=` or `include_deleted`), optional `?ids=` batch read | P-29, efficient Phase 3/5 sync |
| **B2** | `PATCH /api/me` (`personal_info`: display_name, bio, phone) and avatar upload (`POST /api/me/avatar`, multipart, served from `/uploads/avatars`) | P-20, P-22 |
| **B3** | Volunteers: `POST /api/volunteers` (multipart: data JSON + `ktp`), `GET /api/volunteers/me`, `PATCH /api/volunteers/:id/review` (admin) | P-24, P-25 |
| **B4** | Reviews/ratings: `POST /api/foods/:id/reviews`, `GET /api/me` real `stats.rating` — **or** formally drop the rating field and hide it in the app | P-21 |
| **B5** | Idempotency audit: accept `Idempotency-Key` on POST/PATCH, or document that `food_id` + status no-op retries are the contract | Phase 5 retries |
| **B6** | Seed/demo hygiene: keep demo users out of `/api/me` stats; document cleanup for smoke accounts | Phase 11 |

Until B1/B2/B3/B4 land, the app ships the documented fallback (full pulls, read-only profile,
Join hidden, rating hidden). No phase below depends on more than one backend item at a time.

---

## 4. Phases (every problem covered)

### Phase 0 — Contract alignment (0.5 day) → P-01, P-04, P-08 (DTOs)
- `AuthApi.register` → `POST api/register`; remove `api/users`.
- Extend `AuthDtos`: `ApiUser { id, user_id, name, email, role, personal_info, stats }`;
  listing DTO adds `updated_at`, `quantity_unit`, `verification_details.rejection_reason`,
  `FoodListResponse { count,total,page,limit,hasMore,data }`, `contributor`.
- `notes/api-contract.md` snapshot + Postman smoke run.

**Done:** register `201`, duplicate `409`, login `200`, fields parsed into DTOs; unit test on the
register path.

### Phase 1 — Session & auth (1 day) → P-02, P-03, P-05, P-36 (app side)
- `TokenStore` (EncryptedSharedPreferences) + expiry; fail closed on missing/expired.
- `AuthInterceptor`; shared `401` handler (clear token, pause sync, nav Login, keep outbox).
- `SessionRepository` (`Flow<Session>`), `AppContainer`, session-aware start destination.
- Logout: clear token, `UserEntity`, scoped DB wipe policy (keep public feed optional), cancel
  workers, **confirm** before deleting pending outbox/photos.

**Done:** restart keeps session; `/api/me` requires and receives the token; logout returns to
Welcome with zero leftovers; expired token lands on Login with a message.

### Phase 2 — Room foundation (2 days) → P-27
- Entities/DAOs/converters, schema export, migration test; `ListingDao` Flow queries + transaction
  upserts; FTS sync.
- Split `FoodLocalDataSource` / `FoodRemoteDataSource`; repositories expose DB Flows only.
- Cache `/api/me`; first-launch initial sync; map/list render from DB.

**Done:** flight-mode restart still shows the last feed; schema JSON exported; DAO tests green.

### Phase 3 — Feed parity + pull sync (2 days) → P-06, P-07, P-08, P-10, P-12, P-28 (pull), P-29
- Mapper fixes (`quantity_portions + quantity_unit`, no duplicate tag, `updated_at`, verification).
- `FoodApi.getFoods(q, category, status, verification_status, lat, lng, radiusKm, page, limit)`.
- `SyncEngine.pullFeed()`: paged upsert loop; `updated_since` when B1 exists, else full pull +
  absence tombstones; expose `feed_synced_at`.
- Local FTS search over the same fields; online = debounced server `q`, offline = FTS; instant
  in-memory filter kept for typing feedback.
- Infinite scroll via `hasMore`; filter sheet wired to params; radius uses device location.

**Done:** > 100 items page smoothly; offline search works; server edits appear without duplicates;
`resolveApiUrl` covered for relative photos.

### Phase 4 — Detail, contact and map UX (1 day) → P-09, P-11
- Open detail via `GET /api/foods/:id`, upsert `ContributorEntity`; WhatsApp uses
  `contributor.phone` (hide button when empty); external map URL honored.
- Keep pins visible with the peek sheet; hide pins only for full-height form sheets; collapse
  button restores the map-first Explore view.
- Detail shows verification badge + rejection reason (owner view).

**Done:** WhatsApp opens the real number; empty phone hides the CTA; Explore keeps pins and list.

### Phase 5 — Offline writes + outbox (2.5–3 days) → P-13, P-14, P-16, P-30, P-36 (photos)
- Photo picker (`PickMultipleVisualMedia`), copy into app storage, 5 files/5 MB validation,
  downscale; pending URIs in `ListingPhotoEntity`.
- Contribute → local `PENDING_CREATE` with client `food_id`, outbox entry, sheet closes instantly.
- `POST /api/foods` multipart on flush; success replaces URIs with server URLs; `409` = synced.
- OutboxWorker: ordering per listing, backoff, `FAILED` + message on 4xx; idempotency per B5.
- Owner mutations offline: `PATCH /:id`, `PATCH /:id/status`, `DELETE /:id` (tombstone, `404` ok).
- LWW guard on `updated_at`; revert status on 400; delete local photo files after confirmed push.

**Done:** in flight mode, create-with-photo → syncs exactly once on reconnect; offline edit/status/
delete all land; a stale pull never overwrites newer local content.

### Phase 6 — Listing management UI (1.5 days) → P-15, P-17, P-18
- Donations from Room + `/api/me/listings` summary badges (filter-independent).
- Owner actions on cards: reserve/picked-up/cancelled, edit, delete, retry failed sync.
- Rejection reason panel; rejected listings visible to owner but hidden in Explore.
- Pull-to-refresh = pull sync + outbox flush.

**Done:** owner sees pending/failed badges, retries a failed item, counts match server after sync.

### Phase 7 — Profile, stats, edit (1.5 days with B2) → P-19, P-20, P-21, P-22
- Profile from `UserEntity`: `name`, `email`, `role`, `personal_info.display_name/avatar_url`,
  `stats.total_shared_submitted/approved`, active count from own-listings summary.
- Rating: show real value once B4; until then hide the stat (no fake `4.5`).
- Edit profile: `PATCH /api/me` + avatar upload (B2) with local preview, cached update, offline
  queueing; hide entry points while B2 is unavailable.
- Avatar: remote URL → Coil, fallback drawable; banner stays local but compressed.

**Done:** profile numbers match server, editable when B2 lands, renders offline, no fake values.

### Phase 8 — Nearby notifications (1–2 days) → P-23
- Detailed implementation plan: `docs/NOTIFICATION_FEATURE_PHASE_PLAN.md`.
- WorkManager poll `/api/foods/new` with `server_time` cursor; insert previews into Room; local
  notification policy (cooldown, quiet hours, daily cap), dedupe by `food_id`.
- `POST_NOTIFICATIONS` permission; deep-link to cached detail; respect logout (clear cursor).
- No push (FCM) in scope; polling is the documented mechanism.

**Done:** one notification per new nearby listing; reboot does not replay; permission denied path
handled without crashes.

### Phase 9 — Join / volunteer (1–1.5 days with B3) → P-24, P-25
- Wire `NgoFormBottomSheet` to `POST /api/volunteers` (multipart KTP), real file picker, validation,
  progress/error; show application status (`GET /api/volunteers/me`).
- Offline: queue in outbox (document upload deferred until online).
- Until B3 exists: hide the Join tab behind a feature flag instead of a dead form.

**Done:** a volunteer application with KTP submits and shows status; tab never opens a dead end.

### Phase 10 — Admin moderation (1 day) → P-26
- Admin-only entry (role from session) listing `pending` via `GET /api/foods?verification_status=pending`.
- Approve/reject with reason via `PATCH /:id/verify`; cached update + undo-less confirm dialog.
- Owner sees the resulting reason (Phase 4/6).

**Done:** admin approves/rejects from the app; contributor sees the decision and reason.

### Phase 11 — Hardening, refactor, release (2 days) → P-31 … P-36
- Tests: MockWebServer DTO/repo, in-memory Room DAO, sync scenarios (401 mid-flush, conflict,
  `409`, `404` delete, migration v1→v2), mapper edge cases.
- Refactors: shared `DraggableSheet` + `FormFieldInput`, remove `NGOFormBottomSheet` alias, single
  empty-state component, remove unused imports, fix preview ViewModels.
- Assets: WebP/downscaled avatar + banner.
- Release: `-PapiBaseUrl=https://…`, cleartext off, R8 rules (Gson/Room), Stethoscope-style debug
  sync inspector (debug only), demo defaults removed from `FoodItem`.

**Done:** CI-level `assembleDebug` + `testDebugUnitTest` green; release APK points at HTTPS; no
fake data paths remain.

---

## 5. Sequencing

```
Phase 0 ─▶ Phase 1 ─▶ Phase 2 ─▶ Phase 3 ─▶ Phase 5 ─▶ Phase 6
                        │        │            │
                        │        └─▶ Phase 4  └─▶ Phase 10
                        ├─▶ Phase 7 (needs B2)
                        └─▶ Phase 8
                                     Phase 9 (needs B3)
B1 ─────────────▶ Phase 3 delta pull
B2 ─────────────▶ Phase 7 edit/avatar
B3 ─────────────▶ Phase 9
B4 ─────────────▶ Phase 7 rating
B5 ─────────────▶ Phase 5 retries
Phase 11 after 6, 7, 8 (final gate)
```

| Phase | Scope | Effort | Depends on |
| --- | --- | --- | --- |
| 0 | Contract + DTOs | 0.5 d | — |
| 1 | Session, token, 401, logout | 1 d | 0 |
| 2 | Room foundation | 2 d | 1 |
| 3 | Feed parity + pull sync + FTS | 2 d | 2 (+B1 for delta) |
| 4 | Detail/contact + map UX | 1 d | 3 |
| 5 | Offline writes + outbox | 2.5–3 d | 3 (+B5) |
| 6 | Donations management | 1.5 d | 5 |
| 7 | Profile + edit + avatar | 1.5 d | 2 (+B2, +B4) |
| 8 | Notifications | 1–2 d | 2, 3 |
| 9 | Join/volunteer | 1–1.5 d | 1 (+B3) |
| 10 | Admin moderation | 1 d | 1, 3, 6 |
| 11 | Tests/refactor/release | 2 d | 6, 7, 8 |

**App total ≈ 17–19 days**, backend B1–B5 ≈ 5–7 days in parallel. Critical path: 0 → 1 → 2 → 3 →
5 → 6 → 11.

---

## 6. Definition of Done (all problems closed)

**Auth** — register/login work against the live API; session survives restart; protected calls
carry the JWT; expired token returns to Login; logout wipes token, cache, outbox and photos.

**Feed** — paged from the server into Room; offline reads; server-side search/category/radius;
instant local filter while typing; relative photos render.

**Detail** — real `contributor.phone`/map URL; verification + rejection reason; pins and list
coexist in Explore.

**Writes** — create (with up to 5 photos), edit, status transitions, delete all work online and
offline, exactly once, with visible sync state and retry.

**Donations** — real own listings with server summary badges and actions.

**Profile** — real identity/stats from `/api/me`; edit + avatar when B2 lands; no fake rating.

**Notifications** — nearby new-listing alerts with a server-time cursor, no duplicates.

**Join/Admin** — volunteer submission with KTP (B3) or feature-flagged off; admin moderation
usable end-to-end.

**Offline** — Room is the read source; outbox handles writes; pull/push conflict rules verified by
tests; migrations covered.

**Release** — unit tests for DTO/DAO/sync; HTTPS base URL; cleartext off; R8 rules; no demo
defaults; assets optimized; duplicated components removed.
