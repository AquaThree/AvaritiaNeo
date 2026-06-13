package net.byAqua3.avaritia.mixin.iris;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.neoforged.fml.loading.LoadingModList;

public class IrisConfigPlugin implements IMixinConfigPlugin {

	@Override
	public void onLoad(String mixinPackage) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		if (LoadingModList.get().getMods().stream().noneMatch(modInfo -> modInfo.getModId().equals("iris"))) {
			return false;
		}

		if (mixinClassName.endsWith(".MixinShaderInstance")) {
			return hasClass(targetClassName);
		}

		return true;
	}

	private static boolean hasClass(String className) {
		String resourceName = className.replace('.', '/') + ".class";
		ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();

		return (contextClassLoader != null && contextClassLoader.getResource(resourceName) != null) || IrisConfigPlugin.class.getClassLoader().getResource(resourceName) != null;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
}
