package net.borisshoes.trade;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import net.borisshoes.borislib.BorisLib;
import net.borisshoes.borislib.config.ConfigManager;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class TradeTest {
   @TempDir
   Path tempDir;

   @BeforeAll
   static void bootstrap(){
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
   }

   private ConfigManager loadConfig(String... lines) throws IOException{
      Path file = tempDir.resolve("Trade.properties");
      Files.write(file, List.of(lines));
      // An absolute file name resolves to itself, so the file lands in the temp dir instead of the config dir
      Trade.CONFIG = new ConfigManager(Trade.MOD_ID, "Trade", file.toAbsolutePath().toString(), Trade.CONFIG_SETTINGS);
      return Trade.CONFIG;
   }

   @Test
   void commandTreeConvertsLikeAServerStart() throws IOException{
      loadConfig();
      CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
      Trade.registerCommands(dispatcher, Commands.createValidationContext(), Commands.CommandSelection.DEDICATED);
      Set<String> roots = dispatcher.getRoot().getChildren().stream().map(CommandNode::getName).collect(Collectors.toSet());
      assertEquals(Set.of("trade", "tradeaccept", "tradedeny", "tradecancel", "tradeconfig"), roots);
      // The Commands constructor runs these conversions; a Brigadier argument type, a plain requires lambda or an
      // unwrapped suggestion provider anywhere in the tree makes them throw and crashes the server start
      assertDoesNotThrow(() -> SuggestionBox.fromFullTree(dispatcher));
      assertDoesNotThrow(() -> ParseBox.fromFullTree(dispatcher));
   }

   @Test
   void configWrittenByThePreviousVersionKeepsItsValues() throws IOException{
      ConfigManager config = loadConfig(
            "# Trade Configuration File | Wed Sep 16 16:43:23 EDT 2026",
            "",
            "# The duration a trade request lasts before timing out, in seconds.",
            "timeout = 30",
            "# The minimum duration between a completed trade and issuing a new request, in seconds.",
            "cooldown = 10",
            "# The mode for which player(s) get put on cooldown after completing a trade. Either WHO_INITIATED, or BOTH_USERS",
            "cooldown-mode = BOTH_USERS",
            "# Blacklisted items that cannot be traded. (Comma separated list of items or item tags)",
            "blacklist = minecraft:sponge, #minecraft:logs",
            "# command.trade.log_command_usage.comment",
            "logCommandUsage = true");
      assertEquals(30, config.getInt(Trade.TIMEOUT_CFG));
      assertEquals(10, config.getInt(Trade.COOLDOWN_CFG));
      // Looked up the way completeSession reads it
      assertEquals(Trade.TradeCooldownMode.BOTH_USERS, config.getValue(Trade.COOLDOWN_MODE_CFG.getName()));
      assertEquals(List.of("minecraft:sponge", "#minecraft:logs"), config.getStringList(Trade.BLACKLIST_CFG));
      assertTrue(config.getBoolean(Trade.LOG_COMMAND_USAGE));
   }

   @Test
   void negativeTimeoutAndCooldownAreClampedToZero() throws IOException{
      ConfigManager config = loadConfig("timeout = -5", "cooldown = -60");
      assertEquals(0, config.getInt(Trade.TIMEOUT_CFG));
      assertEquals(0, config.getInt(Trade.COOLDOWN_CFG));
   }

   @Test
   void unansweredRequestTimesOutOnTheServerTick(){
      // The callback never touches the players, so the request does not need any
      Trade.TradeRequest request = new Trade.TradeRequest(null, null, 40);
      int[] timedOut = {0};
      request.setTimeoutCallback(() -> timedOut[0]++);
      try{
         assertTrue(BorisLib.SERVER_TIMER_CALLBACKS.contains(request.timer), "scheduled as a BorisLib server tick timer, not a thread");
         // What BorisLib's server tick does with each timer: count it down, then fire it once
         int ticks = 0;
         while(request.timer.decreaseTimer() > 0){
            ticks++;
         }
         assertEquals(40, ticks);
         request.timer.onTimer();
         assertEquals(1, timedOut[0]);
      }finally{
         request.cancelTimeout();
      }
   }

   @Test
   void answeredRequestStopsItsTimeout(){
      Trade.TradeRequest request = new Trade.TradeRequest(null, null, 1200);
      request.setTimeoutCallback(() -> fail("a cancelled timeout must not fire"));
      // Accepting, denying and cancelling all call this
      request.cancelTimeout();
      assertFalse(BorisLib.SERVER_TIMER_CALLBACKS.contains(request.timer));
      // A request that never scheduled a timeout can be cancelled too
      assertDoesNotThrow(() -> new Trade.TradeRequest(null, null, 10).cancelTimeout());
   }

   private static ServerPlayer playerWithUuid(UUID uuid) throws Exception{
      Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
      Field unsafeField = unsafeClass.getDeclaredField("theUnsafe");
      unsafeField.setAccessible(true);
      Object unsafe = unsafeField.get(null);
      ServerPlayer player = (ServerPlayer) unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, ServerPlayer.class);
      Field uuidField = Entity.class.getDeclaredField("uuid");
      uuidField.setAccessible(true);
      uuidField.set(player, uuid);
      return player;
   }

   @Test
   void requestStillMatchesPlayersAfterARelog() throws Exception{
      UUID fromId = UUID.randomUUID();
      UUID toId = UUID.randomUUID();
      Trade.TradeRequest request = new Trade.TradeRequest(playerWithUuid(fromId), playerWithUuid(toId), 1200);
      // A relog gives each player a new ServerPlayer object with the same UUID
      ServerPlayer fromAgain = playerWithUuid(fromId);
      ServerPlayer toAgain = playerWithUuid(toId);
      assertTrue(request.isFrom(fromAgain));
      assertTrue(request.isTo(toAgain));
      assertFalse(request.isFrom(toAgain));
      assertFalse(request.isTo(fromAgain));
      Trade.TradeRequest same = new Trade.TradeRequest(fromAgain, toAgain, 1200);
      assertEquals(request, same, "a relogged player can't send a second request to the same player");
      assertEquals(request.hashCode(), same.hashCode());
      assertNotEquals(request, new Trade.TradeRequest(toAgain, fromAgain, 1200));
   }
}
