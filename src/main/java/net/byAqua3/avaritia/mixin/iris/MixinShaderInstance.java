package net.byAqua3.avaritia.mixin.iris;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Method;

import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.VertexFormat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.byAqua3.avaritia.Avaritia;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

@Mixin(targets = "net.minecraft.client.renderer.ShaderInstance")
public abstract class MixinShaderInstance {

	@Unique
	private static final MethodHandle avaritia$skipNone = avaritia$resolveSkipNone();

	@Inject(method = { "<init>(Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/VertexFormat;)V" }, at = { @At("TAIL") }, order = 1001, require = 0)
	private void avaritia$initResourceLocation(ResourceProvider resourceProvider, ResourceLocation shaderLocation, VertexFormat vertexFormat, CallbackInfo callbackInfo) {
		if (shaderLocation != null && shaderLocation.getNamespace().equals(Avaritia.MODID)) {
			this.avaritia$setShouldNotSkip();
		}
	}

	@Inject(method = { "<init>(Lnet/minecraft/server/packs/resources/ResourceProvider;Ljava/lang/String;Lcom/mojang/blaze3d/vertex/VertexFormat;)V" }, at = { @At("TAIL") }, order = 1001, require = 0)
	private void avaritia$initString(ResourceProvider resourceProvider, String shaderName, VertexFormat vertexFormat, CallbackInfo callbackInfo) {
		ResourceLocation shaderLocation = ResourceLocation.tryParse(shaderName);

		if (shaderLocation != null && shaderLocation.getNamespace().equals(Avaritia.MODID)) {
			this.avaritia$setShouldNotSkip();
		}
	}

	@Unique
	private void avaritia$setShouldNotSkip() {
		if (avaritia$skipNone == null) {
			return;
		}

		try {
			Method setShouldSkip = ((Object) this).getClass().getMethod("setShouldSkip", MethodHandle.class);
			setShouldSkip.invoke(this, avaritia$skipNone);
		} catch (NoSuchMethodException ignored) {
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Failed to apply Iris shader skip compatibility", e);
		}
	}

	@Unique
	private static MethodHandle avaritia$resolveSkipNone() {
		Class<?> skipListClass;

		try {
			skipListClass = Class.forName("net.irisshaders.iris.compat.SkipList", false, MixinShaderInstance.class.getClassLoader());
		} catch (ClassNotFoundException ignored) {
			return null;
		}

		for (String fieldName : new String[] { "NONE_FORCE", "NONE" }) {
			try {
				Object value = skipListClass.getField(fieldName).get(null);

				if (value instanceof MethodHandle methodHandle) {
					return methodHandle;
				}
			} catch (NoSuchFieldException ignored) {
			} catch (IllegalAccessException | ClassCastException e) {
				throw new ExceptionInInitializerError(e);
			}
		}

		return null;
	}
}
