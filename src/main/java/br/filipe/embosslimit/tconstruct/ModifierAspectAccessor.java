package br.filipe.embosslimit.tconstruct;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import slimeknights.tconstruct.library.TinkerRegistry;
import slimeknights.tconstruct.library.modifiers.IModifier;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierAspect;
import slimeknights.tconstruct.tools.modifiers.ModExtraTrait;

public final class ModifierAspectAccessor {
    private static final String ORIGINAL = "slimeknights.tconstruct.tools.modifiers.ModExtraTrait$ExtraTraitAspect";
    private final Field aspectsField;

    public ModifierAspectAccessor() {
        try {
            aspectsField = Modifier.class.getDeclaredField("aspects");
            if (!List.class.isAssignableFrom(aspectsField.getType())) throw new NoSuchFieldException("aspects is not a List");
            aspectsField.setAccessible(true);
        } catch (ReflectiveOperationException | SecurityException e) {
            throw new IllegalStateException("EmbossLimit cannot access the audited Tinkers aspects field", e);
        }
    }

    @SuppressWarnings("unchecked")
    private List<ModifierAspect> aspects(Modifier modifier) {
        try {
            return (List<ModifierAspect>) aspectsField.get(modifier);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("EmbossLimit cannot read aspects for " + modifier.getIdentifier(), e);
        }
    }

    public int install() {
        List<ModExtraTrait> modifiers = targets();
        if (modifiers.isEmpty()) throw new IllegalStateException("EmbossLimit found no embossment modifiers");
        // Validate every target before changing any target.
        for (ModExtraTrait modifier : modifiers) validate(modifier, false);
        for (ModExtraTrait modifier : modifiers) {
            List<ModifierAspect> aspects = aspects(modifier);
            for (int i = 0; i < aspects.size(); i++) {
                ModifierAspect aspect = aspects.get(i);
                if (ORIGINAL.equals(aspect.getClass().getName())) {
                    aspects.set(i, new EmbossLimitAspect(aspect));
                }
            }
        }
        verify();
        return modifiers.size();
    }

    public void verify() {
        List<ModExtraTrait> modifiers = targets();
        if (modifiers.isEmpty()) throw new IllegalStateException("EmbossLimit lost its embossment modifiers");
        for (ModExtraTrait modifier : modifiers) validate(modifier, true);
    }

    private void validate(ModExtraTrait modifier, boolean installed) {
        int originals = 0;
        int replacements = 0;
        for (ModifierAspect aspect : aspects(modifier)) {
            if (ORIGINAL.equals(aspect.getClass().getName())) originals++;
            if (aspect instanceof EmbossLimitAspect) replacements++;
        }
        if (originals + replacements != 1 || (installed && originals != 0)) {
            throw new IllegalStateException("EmbossLimit incompatible aspects for " + modifier.getIdentifier()
                + ": original=" + originals + ", replacement=" + replacements
                + ". Use the audited Tinkers version and TMM globalUnlimitedEmboss=false.");
        }
    }

    private List<ModExtraTrait> targets() {
        List<ModExtraTrait> result = new ArrayList<>();
        for (IModifier modifier : TinkerRegistry.getAllModifiers()) {
            if (modifier instanceof ModExtraTrait) result.add((ModExtraTrait) modifier);
        }
        return result;
    }
}
