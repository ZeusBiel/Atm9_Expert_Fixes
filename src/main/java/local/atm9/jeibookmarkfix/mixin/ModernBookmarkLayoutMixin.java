package local.atm9.jeibookmarkfix.mixin;

import java.util.BitSet;
import java.util.Set;

import mezz.jei.common.util.ImmutableRect2i;
import mezz.jei.gui.overlay.ingredients.IngredientGridLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "mezz.jei.gui.overlay.ingredients.IngredientGridButtonNavigationLayout", remap = false)
public abstract class ModernBookmarkLayoutMixin {
    @Redirect(
        method = "createRectangularLayout",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/gui/overlay/ingredients/IngredientGridLayout;calculateAvailableSlotCount(Lmezz/jei/common/util/ImmutableRect2i;Ljava/util/Set;)I",
            remap = false
        ),
        require = 1
    )
    private static int countRectangularSlots(
        ImmutableRect2i area,
        Set<ImmutableRect2i> exclusions
    ) {
        int cellWidth = IngredientGridLayout.INGREDIENT_WIDTH;
        int cellHeight = IngredientGridLayout.INGREDIENT_HEIGHT;
        if (area.width() % cellWidth != 0 || area.height() % cellHeight != 0) {
            return IngredientGridLayout.calculateAvailableSlotCount(area, exclusions);
        }

        int columns = area.width() / cellWidth;
        int rows = area.height() / cellHeight;
        int totalSlots = columns * rows;
        if (totalSlots == 0 || exclusions.isEmpty()) {
            return totalSlots;
        }

        int exclusionPadding = 2;
        BitSet blocked = new BitSet(totalSlots);
        for (ImmutableRect2i exclusion : exclusions) {
            if (exclusion.isEmpty()) {
                continue;
            }

            // Expanding the exclusion instead of each slot preserves JEI's collision margin.
            long left = (long) exclusion.x() - area.x() - exclusionPadding;
            long top = (long) exclusion.y() - area.y() - exclusionPadding;
            long right = left + exclusion.width() + 2 * exclusionPadding;
            long bottom = top + exclusion.height() + 2 * exclusionPadding;
            int firstColumn = (int) Math.max(0, Math.floorDiv(left, cellWidth));
            int firstRow = (int) Math.max(0, Math.floorDiv(top, cellHeight));
            int lastColumn = (int) Math.min(columns - 1, Math.floorDiv(right - 1, cellWidth));
            int lastRow = (int) Math.min(rows - 1, Math.floorDiv(bottom - 1, cellHeight));
            if (firstColumn > lastColumn) {
                continue;
            }

            for (int row = firstRow; row <= lastRow; row++) {
                int rowStart = row * columns;
                blocked.set(rowStart + firstColumn, rowStart + lastColumn + 1);
            }
        }
        return totalSlots - blocked.cardinality();
    }
}

