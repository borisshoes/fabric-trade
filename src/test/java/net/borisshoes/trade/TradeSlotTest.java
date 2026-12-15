package net.borisshoes.trade;

import net.borisshoes.borislib.config.ConfigManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tag entries need tags bound by a data pack load, so only item entries are checked here
class TradeSlotTest {
   @TempDir
   Path tempDir;

   @BeforeAll
   static void bootstrap(){
      TestBootstrap.init();
   }

   private void setBlacklist(String blacklist) throws IOException{
      Path file = tempDir.resolve("Trade.properties");
      Files.write(file, List.of("blacklist = " + blacklist));
      // An absolute file name resolves to itself, so the file lands in the temp dir instead of the config dir
      Trade.CONFIG = new ConfigManager(Trade.MOD_ID, "Trade", file.toAbsolutePath().toString(), Trade.CONFIG_SETTINGS);
   }

   private static TradeSlot slot(){
      return new TradeSlot(new SimpleContainer(24), 0, 0, 0);
   }

   @Test
   void blacklistedItemsCannotBePlaced() throws IOException{
      setBlacklist("minecraft:diamond, minecraft:sponge");
      TradeSlot slot = slot();
      assertFalse(slot.mayPlace(new ItemStack(Items.DIAMOND)));
      assertFalse(slot.mayPlace(new ItemStack(Items.SPONGE, 64)));
      assertTrue(slot.mayPlace(new ItemStack(Items.DIRT)));
   }

   @Test
   void renamingABlacklistedItemDoesNotGetItPast() throws IOException{
      setBlacklist("minecraft:diamond");
      ItemStack renamed = new ItemStack(Items.DIAMOND, 3);
      renamed.set(DataComponents.CUSTOM_NAME, Component.literal("Dirt"));
      assertFalse(slot().mayPlace(renamed));
   }

   @Test
   void unparseableEntriesAreSkipped() throws IOException{
      setBlacklist("not an item!, minecraft:not_a_real_item, minecraft:diamond");
      TradeSlot slot = slot();
      assertFalse(slot.mayPlace(new ItemStack(Items.DIAMOND)));
      assertTrue(slot.mayPlace(new ItemStack(Items.DIRT)));
   }

   @Test
   void emptyBlacklistAllowsEverything() throws IOException{
      setBlacklist("");
      assertTrue(slot().mayPlace(new ItemStack(Items.DIAMOND)));
   }

   @Test
   void clickingABlacklistedStackIntoTheSlotMovesNothing() throws IOException{
      setBlacklist("minecraft:diamond");
      SimpleContainer inv = new SimpleContainer(24);
      TradeSlot slot = new TradeSlot(inv, 3, 0, 0);
      // A left click with a carried stack places it through safeInsert
      ItemStack carried = new ItemStack(Items.DIAMOND, 10);
      ItemStack left = slot.safeInsert(carried);
      assertSame(carried, left);
      assertEquals(10, left.getCount());
      assertTrue(inv.isEmpty());

      ItemStack dirt = new ItemStack(Items.DIRT, 10);
      ItemStack dirtLeft = slot.safeInsert(dirt, 4);
      assertEquals(6, dirtLeft.getCount());
      assertEquals(4, inv.getItem(3).getCount());
   }
}
