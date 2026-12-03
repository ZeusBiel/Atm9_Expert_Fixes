package local.atm9.expertfixes;

import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class JeiLayoutCompatibility implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean modern = mixinClassName.endsWith(".ModernBookmarkLayoutMixin");
        if (!modern && !mixinClassName.endsWith(".BookmarkLayoutMixin")) {
            return true;
        }
        var jei = LoadingModList.get().getModFileById("jei");
        if (jei == null) {
            return false;
        }
        var layout = jei.getFile().findResource("mezz/jei/gui/overlay/ingredients/IngredientGridLayout.class");
        return modern == Files.isRegularFile(layout);
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public List<String> getMixins() { return null; }
    @Override public void acceptTargets(Set<String> own, Set<String> other) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
