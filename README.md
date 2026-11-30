# ZÜRÝAT CHICKEN'S — Godot 4 Android build

Bu taslama Godot 4.3 üçin taýýarlanyldy. Android APK-ni kompýuterde Godot gurnamazdan GitHub Actions arkaly gurup bolýar.

## Telefonda GitHub arkaly APK almak

1. ZIP faýlyny çykaryň.
2. Içindäki taslama faýllaryny GitHub-da täze repository-niň esasy (root) bölümine ýükläň. `project.godot` faýly repository-niň iň ýokarky derejesinde bolmaly.
3. Repository-niň `Actions` bölümine giriň. `Build ZURYAT CHICKEN'S Android APK` workflow awtomatik başlar. Isleseňiz `Run workflow` bilen el bilen hem başlap bilersiňiz.
4. Gurluşyk üstünlikli tamamlanandan soň şol workflow run-y açyň.
5. Aşakdaky `Artifacts` bölüminden `ZURYAT-CHICKENS-Android-APK` faýlyny ýükläň we ZIP-i açyp APK-ni alyň.

## Näme gurulýar?

- Godot 4.3 Android export template
- Android ARM64 üçin debug APK
- APK GitHub Actions artifact hökmünde 14 gün saklanýar
- Release keystore ýa-da kompýuter talap edilmeýär

## Üns beriň

Bu workflow **debug APK** döredýär. Ony Android telefona gurnap synap bolýar, emma Google Play üçin niýetlenen gol çekilen release APK däl. Google Play ýaýlymy üçin aýratyn release keystore we gizlin GitHub Secrets sazlamasy gerek.

Build diňe workflow-nyň üstünlikli gutarmagy bilen tassyk bolýar. Eger Godot skriptlerinde ýa-da export sazlamalarynda ýalňyşlyk ýüze çyksa, GitHub Actions loglarynda görkeziler.

## Taslama gurluşy

- `project.godot` — Godot taslamasy
- `scenes/` — sahnalar
- `scripts/` — oýun skriptleri
- `export_presets.cfg` — Android export sazlamasy
- `.github/workflows/android.yml` — awtomatik APK build
- `legacy_android_source/` — öňki Android/Kotlin çeşme faýllary
