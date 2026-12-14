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
# BitChord's phone-specific menu capture and blur are in app/, outside sharedUi.
components = phone / 'java/com/music/bitchord/ui/components'
android_ui = android / 'kotlin/com/music/bitchord/ui'
shutil.copytree(components / 'backdrop', android_ui / 'components/backdrop', dirs_exist_ok=True)
menu = (components / 'IosMenu.kt').read_text()
frost = menu[menu.index('fun Modifier.menuBackdropFrost('):menu.index('private const val STILL_WAIT_MS')]
frost = frost[:frost.index('private const val MENU_BACKDROP_SCALE = 0.25f') + len('private const val MENU_BACKDROP_SCALE = 0.25f')]
bindings = (components.parent / 'player/AndroidPlayerHost.kt').read_text()
panel = bindings[bindings.index('private class BackdropPlayerFrost'):].split('\n}',1)[0] + '\n}'
(android_ui / 'player/PhoneFrost.kt').write_text('''// BitChord AndroidPlayerHost and IosMenu, adapted for the sharedUi Android target.
package com.music.bitchord.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.music.bitchord.ui.components.backdrop.Backdrop
import com.music.bitchord.ui.components.backdrop.drawBackdrop
import com.music.bitchord.ui.components.backdrop.effects.blur
import com.music.bitchord.ui.components.backdrop.effects.colorControls
import com.music.bitchord.ui.components.backdrop.backdrops.SnapshotBackdrop
import com.music.bitchord.ui.components.backdrop.backdrops.rememberSnapshotBackdrop
import com.music.bitchord.ui.components.backdrop.backdrops.snapshotBackdropSource

@Composable
fun rememberPhoneFrost(): PlayerFrost? {
    if (android.os.Build.VERSION.SDK_INT < 31) return null
    val backdrop = rememberSnapshotBackdrop()
    return remember(backdrop) { BackdropPlayerFrost(backdrop) }
}

''' + panel + '\n\n' + frost + '\n')

# Material3 1.5 removed the 1.3 experimental tooltip ABI. Keep the original
# icon, description and click handler, omitting only its long-press bubble.
queue = ui / 'player/PlayerQueue.kt'
code = queue.read_text()
start = code.index('    TooltipBox(', code.index('private fun QueueAddAllButton('))
end = code.index('        IconButton(onClick = onClick, enabled = !locked)', start)
queue.write_text(code[:start] + '    androidx.compose.foundation.layout.Box {\n' + code[end:])

# Prepare the current track's exact player assets during mini-player idle time.
# Use the original cache keys, resolution, crop and palette algorithm. Never
# arm the upstream AutoMix session or fetch an unplayed track.
mesh = ui / 'player/ArtworkMeshBackdrop.kt'
with mesh.open('a') as source:
    source.write("""
suspend fun warmMochyPlayer(context: PlatformContext, imageUrl: String) {
    val loader = SingletonImageLoader.get(context)
    if (meshCache[imageUrl] == null) {
        val result = loader.execute(artworkPixelsRequest(context, imageUrl, ART_PX, MESH_PX))
        (result as? SuccessResult)?.image?.toImageBitmap()?.let { cacheStillMesh(imageUrl, it) }
    }
    if (fullBlurCache[imageUrl] == null) loadFullArtworkBlur(context, imageUrl, ART_PX)
    loader.execute(playerCoverRequest(context, imageUrl.artworkAt(ART_PX))
        .scale(Scale.FILL).precision(Precision.INEXACT).build())
}
""")
