package net.borisshoes.trade;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import net.borisshoes.borislib.config.ConfigManager;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TimerTask;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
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
   void unansweredRequestTimesOut() throws InterruptedException{
      // The callback never touches the players, so the request does not need any
      Trade.TradeRequest request = new Trade.TradeRequest(null, null, 10);
      CountDownLatch timedOut = new CountDownLatch(1);
      request.setTimeoutCallback(timedOut::countDown);
      try{
         assertTrue(timedOut.await(10, TimeUnit.SECONDS));
      }finally{
         request.cancelTimeout();
      }
   }

   @Test
   void answeredRequestStopsItsTimeout(){
      Trade.TradeRequest request = new Trade.TradeRequest(null, null, 60000);
      request.setTimeoutCallback(() -> {
      });
      // Accepting, denying and cancelling all call this
      request.cancelTimeout();
      // A cancelled timer has dropped the pending timeout and takes no new tasks
      assertThrows(IllegalStateException.class, () -> request.timer.schedule(new TimerTask(){
         @Override
         public void run(){
         }
      }, 0));
   }
}
