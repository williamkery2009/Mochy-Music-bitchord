"""Select BitChord's original renderer and its data contracts, without its network or audio backend."""
from pathlib import Path
import shutil
import sys

src = Path(sys.argv[1]).resolve()
dst = Path('build/bitchord-ui').resolve()
dst.mkdir(parents=True, exist_ok=True)

def copy(name):
    original = src / name
    target = dst / name
    if original.is_dir():
        shutil.copytree(original, target, dirs_exist_ok=True)
    else:
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(original, target)

for name in ['gradle', 'gradlew', 'gradle.properties', 'build.gradle.kts', 'sharedUi']:
    copy(name)
settings = (src / 'settings.gradle.kts').read_text().split('// The Android module')[0]
(dst / 'settings.gradle.kts').write_text(settings)
shared = dst / 'shared'
shared.mkdir(exist_ok=True)
gradle = (src / 'shared/build.gradle.kts').read_text()
gradle = gradle[:gradle.index('                // Compile-only:')] + '''                api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
''' + gradle[gradle.index('            }\n        }\n        androidMain'):]
(shared / 'build.gradle.kts').write_text(gradle)
models = {'AutoMixVisualState', 'QueueSections', 'PartyModels', 'NerdStats', 'LocaleTags',
          'CanvasArtwork', 'LyricSections', 'TranslationLanguages', 'LyricsSource', 'LyricLine',
          'StreamFormat', 'SourceTrackKeys'}
for source in ('commonMain', 'jvmSharedMain'):
    for path in (src / 'shared/src' / source / 'kotlin').rglob('*.kt'):
        if path.parent.name in ('model', 'settings') or path.stem in models:
            copy(path.relative_to(src))
# The library browser uses only the shelf label from the repository.
ui = dst / 'sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui'
lib = ui / 'screens/LibraryScreen.kt'
lib.write_text(lib.read_text().replace('import com.music.bitchord.data.YtMusicRepository\n','')
               .replace('YtMusicRepository.PLAYLISTS_SHELF', '"Playlists"'))
# Preserve the phone theme, including all original weight mappings.
phone = src / 'app/src/main'
theme = (phone / 'java/com/music/bitchord/ui/theme/Theme.kt').read_text()
theme = theme[:theme.index('@Composable\nfun BitChordTheme')].replace('import com.music.bitchord.R',
    'import com.music.bitchord.sharedui.R').replace('import com.music.bitchord.data.settings.AppFont','')
theme += '''@Composable
fun PhoneTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, typography = BitChordTypography, content = content)
}
'''
android = dst / 'sharedUi/src/androidMain'
theme_file = android / 'kotlin/com/music/bitchord/ui/theme/PhoneTheme.kt'
theme_file.parent.mkdir(parents=True,exist_ok=True)
theme_file.write_text(theme)
shutil.copytree(phone / 'res/font', android / 'res/font', dirs_exist_ok=True)
