package net.borisshoes.trade;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;

/**
 * Bootstraps the vanilla registries for tests that create item stacks. {@link Bootstrap#bootStrap()} alone leaves item
 * components unbound (a server binds them while loading data packs), and an {@code ItemStack} cannot be built without
 * them. Tags stay unbound, so code that checks a tag cannot be tested here.
 * Copied from BorisLib's tests, which are not shared between projects.
 */
final class TestBootstrap {
   private static boolean componentsBound = false;

   private TestBootstrap(){
   }

   static synchronized void init(){
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
      if(componentsBound) return;
      componentsBound = true;
      BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup()).forEach(DataComponentInitializers.PendingComponents::apply);
   }
}
