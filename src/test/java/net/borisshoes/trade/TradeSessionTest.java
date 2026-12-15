package net.borisshoes.trade;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

// Opening the trade menus needs two online players, so only the check that resets both confirmations is covered here.
// Slots 0-11 hold the requesting player's offer and 12-23 the other player's.
class TradeSessionTest {

   @BeforeAll
   static void bootstrap(){
      TestBootstrap.init();
   }

   /** Confirms the offers in the container, as {@link TradeSession#setReady} does. */
   private static ItemStack[] confirm(SimpleContainer inv){
      ItemStack[] readyState = new ItemStack[24];
      Arrays.fill(readyState, ItemStack.EMPTY);
      TradeSession.saveReadyState(readyState, inv);
      return readyState;
   }

   @Test
   void unchangedOffersAreNotAChange(){
      SimpleContainer inv = new SimpleContainer(24);
      inv.setItem(0, new ItemStack(Items.DIAMOND, 64));
      inv.setItem(12, new ItemStack(Items.EMERALD, 5));
      ItemStack[] readyState = confirm(inv);
      assertFalse(TradeSession.offerChanged(readyState, inv, 0, 12));
      assertFalse(TradeSession.offerChanged(readyState, inv, 12, 24));
   }

   @Test
   void takingPartOfAnOfferedStackIsAChange(){
      SimpleContainer inv = new SimpleContainer(24);
      inv.setItem(0, new ItemStack(Items.DIAMOND, 64));
      ItemStack[] readyState = confirm(inv);
      ItemStack offered = inv.getItem(0);
      // A right click pickup splits the stack in place, so the slot keeps the same ItemStack object
      ItemStack taken = inv.removeItem(0, 32);
      assertEquals(32, taken.getCount());
      assertSame(offered, inv.getItem(0));
      assertTrue(TradeSession.offerChanged(readyState, inv, 0, 12));
      assertFalse(TradeSession.offerChanged(readyState, inv, 12, 24));
   }

   @Test
   void addingToAnOfferedStackIsAChange(){
      SimpleContainer inv = new SimpleContainer(24);
      inv.setItem(14, new ItemStack(Items.EMERALD, 5));
      ItemStack[] readyState = confirm(inv);
      inv.getItem(14).grow(1);
      assertTrue(TradeSession.offerChanged(readyState, inv, 12, 24));
      assertFalse(TradeSession.offerChanged(readyState, inv, 0, 12));
   }

   @Test
   void swappingForTheSameItemInWorseConditionIsAChange(){
      SimpleContainer inv = new SimpleContainer(24);
      inv.setItem(5, new ItemStack(Items.DIAMOND_SWORD));
      ItemStack[] readyState = confirm(inv);
      ItemStack damaged = new ItemStack(Items.DIAMOND_SWORD);
      damaged.setDamageValue(1000);
      inv.setItem(5, damaged);
      assertTrue(TradeSession.offerChanged(readyState, inv, 0, 12));
   }

   @Test
   void addingAnItemToAnEmptySlotIsAChange(){
      SimpleContainer inv = new SimpleContainer(24);
      ItemStack[] readyState = confirm(inv);
      inv.setItem(23, new ItemStack(Items.DIRT));
      assertTrue(TradeSession.offerChanged(readyState, inv, 12, 24));
      assertFalse(TradeSession.offerChanged(readyState, inv, 0, 12));
   }

   @Test
   void removingAWholeStackIsAChange(){
      SimpleContainer inv = new SimpleContainer(24);
      inv.setItem(11, new ItemStack(Items.GOLD_INGOT, 3));
      ItemStack[] readyState = confirm(inv);
      inv.removeItemNoUpdate(11);
      assertTrue(TradeSession.offerChanged(readyState, inv, 0, 12));
   }
}
