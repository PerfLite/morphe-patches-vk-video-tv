package app.morphe.patches.vkvideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO

internal object TvSearchOnKeyDownFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/features/search/main/presentation/searchview/TvSearchView\$MainScene\$\$inlined\$onKeyDown\$1;",
    name = "a",
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Landroid/view/KeyEvent;")
)

@Suppress("unused")
val tvExternalKeyboardPatch = bytecodePatch(
    name = "Enable external keyboard in TV search",
    description = "Forwards hardware USB/Bluetooth keyboard characters, Backspace, and Enter to the search input in VK Video TV."
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        val match = TvSearchOnKeyDownFingerprint.match()
        val classDef = match.classDef
        val onActionField = classDef.fields.first { it.type == "Lkotlin/jvm/functions/Function1;" }

        match.method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual {p1}, Landroid/view/KeyEvent;->getAction()I
                move-result v0
                if-nez v0, :fallback

                invoke-virtual {p1}, Landroid/view/KeyEvent;->getKeyCode()I
                move-result v0

                # KEYCODE_DEL (67) -> Backspace
                const/16 v1, 0x43
                if-ne v0, v1, :check_enter
                iget-object v0, p0, ${classDef.type}->${onActionField.name}:Lkotlin/jvm/functions/Function1;
                sget-object v1, Lcom/vk/tv/features/search/main/presentation/h;->f61630a:Lcom/vk/tv/features/search/main/presentation/h;
                invoke-interface {v0, v1}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0

                :check_enter
                # KEYCODE_ENTER (66) or KEYCODE_NUMPAD_ENTER (160) -> Search
                const/16 v1, 0x42
                if-eq v0, v1, :do_enter
                const/16 v1, 0xa0
                if-ne v0, v1, :check_unicode

                :do_enter
                iget-object v0, p0, ${classDef.type}->${onActionField.name}:Lkotlin/jvm/functions/Function1;
                sget-object v1, Lcom/vk/tv/features/search/main/presentation/k;->f61640a:Lcom/vk/tv/features/search/main/presentation/k;
                invoke-interface {v0, v1}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0

                :check_unicode
                invoke-virtual {p1}, Landroid/view/KeyEvent;->getUnicodeChar()I
                move-result v0
                const/16 v1, 0x20
                if-lt v0, v1, :fallback
                int-to-char v0, v0
                invoke-static {v0}, Ljava/lang/String;->valueOf(C)Ljava/lang/String;
                move-result-object v0
                new-instance v1, Lcom/vk/tv/features/search/main/presentation/g;
                invoke-direct {v1, v0}, Lcom/vk/tv/features/search/main/presentation/g;-><init>(Ljava/lang/String;)V
                iget-object v0, p0, ${classDef.type}->${onActionField.name}:Lkotlin/jvm/functions/Function1;
                invoke-interface {v0, v1}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0

                :fallback
                nop
            """
        )
    }
}
