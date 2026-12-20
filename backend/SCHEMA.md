# Cloud catalog schema (design only, not wired into the app yet)
`themes/{id}`: same fields as app/src/main/assets/catalog.json themes[] (name, collection, style, palette[], type, layout, author, license, wallpaperUrl, thumbUrl, featured, createdAt).
`collections/{id}`: name, order, featured.
`downloads/{auto}`: themeId, uid, ts.
The app already reads themes through `Catalog.parse(json)`, so cloud data only needs to be serialized to the same JSON and cached in filesDir for offline use.

Added for premium/packs (see docs/ARCHITECTURE_P3.md): themes also carry `status`, `premium`, `productId`, `packId`, `wallpaperSha256`, `thumbSha256`, `sizeBytes`, `minAppVersion`. `entitlements/{uid}`: `{ productIds: [..], updatedAt }`, written only by the verification Cloud Function.
