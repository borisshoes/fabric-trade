package net.borisshoes.trade;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Lifecycle;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.borisshoes.borislib.BorisLib;
import net.borisshoes.borislib.config.ConfigManager;
import net.borisshoes.borislib.config.ConfigSetting;
import net.borisshoes.borislib.config.IConfigSetting;
import net.borisshoes.borislib.config.values.*;
import net.borisshoes.borislib.gui.GraphicalItem;
import net.borisshoes.borislib.timers.GenericTimer;
import net.borisshoes.borislib.utils.TextUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.item.Items;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.MappedRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.borisshoes.borislib.BorisLib.registerGraphicItem;
import static net.minecraft.commands.arguments.EntityArgument.getPlayer;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class Trade implements ModInitializer {
   private static final Logger logger = LogManager.getLogger("Trade");
   private static final String CONFIG_NAME = "Trade.properties";
   public static final String MOD_ID = "trade";
   public static final Registry<IConfigSetting<?>> CONFIG_SETTINGS = new MappedRegistry<>(ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(MOD_ID,"config_settings")), Lifecycle.stable());
   private static final ArrayList<TradeRequest> ACTIVE_TRADES = new ArrayList<>();
   private static final HashMap<UUID, Long> RECENT_REQUESTS = new HashMap<>();
   public static ConfigManager CONFIG;
   
   public static final IConfigSetting<?> TIMEOUT_CFG = registerConfigSetting(new ConfigSetting<>(
         new IntConfigValue("timeout", 60, new IntConfigValue.IntLimits(0))));
   
   public static final IConfigSetting<?> COOLDOWN_CFG = registerConfigSetting(new ConfigSetting<>(
         new IntConfigValue("cooldown", 60, new IntConfigValue.IntLimits(0))));
   
   public static final IConfigSetting<?> COOLDOWN_MODE_CFG = registerConfigSetting(new ConfigSetting<>(
         new EnumConfigValue<>("cooldown-mode", TradeCooldownMode.WHO_INITIATED, TradeCooldownMode.class)));
   
   public static final IConfigSetting<?> BLACKLIST_CFG = registerConfigSetting(new ConfigSetting<>(
         new ListConfigValue<>("blacklist", List.of("#travelersbackpack:custom_travelers_backpack"), new StringConfigValue("blacklist",""))));
   
   public static final IConfigSetting<?> LOG_COMMAND_USAGE = registerConfigSetting(new ConfigSetting<>(
         new BooleanConfigValue("logCommandUsage", false)));
   
   private static IConfigSetting<?> registerConfigSetting(IConfigSetting<?> setting){
      Registry.register(CONFIG_SETTINGS, Identifier.fromNamespaceAndPath(MOD_ID,setting.getId()),setting);
      return setting;
   }
   
   public static final GraphicalItem.GraphicElement GREEN_CONFIRM = registerGraphicItem(new GraphicalItem.GraphicElement(Identifier.fromNamespaceAndPath(MOD_ID, "trade_confirm_green"), Items.CONCRETE.green(), false));
   public static final GraphicalItem.GraphicElement YELLOW_CONFIRM = registerGraphicItem(new GraphicalItem.GraphicElement(Identifier.fromNamespaceAndPath(MOD_ID, "trade_confirm_yellow"), Items.CONCRETE.yellow(), false));
   public static final GraphicalItem.GraphicElement RED_CONFIRM = registerGraphicItem(new GraphicalItem.GraphicElement(Identifier.fromNamespaceAndPath(MOD_ID, "trade_confirm_red"), Items.CONCRETE.red(), false));
   
   @Nullable
   private static CompletableFuture<Suggestions> filterSuggestionsByInput(SuggestionsBuilder builder, List<String> values) {
      String start = builder.getRemaining().toLowerCase(Locale.ROOT);
      values.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(start)).forEach(builder::suggest);
      return builder.buildFuture();
   }
   
   private static CompletableFuture<Suggestions> getTradeInitSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
      SuggestionContext scs = context.getSource();
      // Suggestions run in a SuggestionContext, its entity is the typing player
      String name = scs.entity() != null ? scs.entity().getPlainTextName() : "";
      
      List<String> activeTargets = Stream.concat(
            ACTIVE_TRADES.stream().map(tradeRequest -> tradeRequest.tTo.getName().getString()),
            ACTIVE_TRADES.stream().map(tradeRequest -> tradeRequest.tFrom.getName().getString())
      ).toList();
      List<String> others = scs.onlinePlayerNames().stream()
            .filter(s -> !s.equals(name) && !activeTargets.contains(s))
            .collect(Collectors.toList());
      return filterSuggestionsByInput(builder, others);
   }
   
   private static CompletableFuture<Suggestions> getTradeTargetSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
      Entity typing = context.getSource().entity();
      List<String> activeTargets = ACTIVE_TRADES.stream().filter(tradeRequest -> typing != null && tradeRequest.isTo(typing)).map(tradeRequest -> tradeRequest.tFrom.getName().getString()).collect(Collectors.toList());
      return filterSuggestionsByInput(builder, activeTargets);
   }
   
   private static CompletableFuture<Suggestions> getTradeSenderSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
      Entity typing = context.getSource().entity();
      List<String> activeTargets = ACTIVE_TRADES.stream().filter(tradeRequest -> typing != null && tradeRequest.isFrom(typing)).map(tradeRequest -> tradeRequest.tTo.getName().getString()).collect(Collectors.toList());
      return filterSuggestionsByInput(builder, activeTargets);
   }
   
   @Override
   public void onInitialize(){
      logger.info("Initializing Trade...");
      CONFIG = new ConfigManager(MOD_ID,"Trade",CONFIG_NAME,CONFIG_SETTINGS);
      
      CommandRegistrationCallback.EVENT.register(Trade::registerCommands);
      ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
         ACTIVE_TRADES.clear();
         RECENT_REQUESTS.clear();
      });
      
      PolymerResourcePackUtils.addModAssets(MOD_ID);
   }
   
   public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection registrationEnvironment){
      dispatcher.register(literal("trade").requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(MOD_ID, "trade.gui"), PermissionLevel.ALL))
            .executes(Trade::openTradeSelector)
            .then(argument("target", EntityArgument.player())
                  .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(MOD_ID, "trade.others"), PermissionLevel.ALL))
                  .suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> getTradeInitSuggestions(ctx, builder)))
                  .executes(ctx -> tradeInit(ctx, getPlayer(ctx, "target")))));

      dispatcher.register(literal("tradeaccept")
            .then(argument("target", EntityArgument.player()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> getTradeTargetSuggestions(ctx, builder)))
                  .executes(ctx -> tradeAccept(ctx, getPlayer(ctx, "target"))))
            .executes(ctx -> tradeAccept(ctx, null)));

      dispatcher.register(literal("tradedeny")
            .then(argument("target", EntityArgument.player()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> getTradeTargetSuggestions(ctx, builder)))
                  .executes(ctx -> tradeDeny(ctx, getPlayer(ctx, "target"))))
            .executes(ctx -> tradeDeny(ctx, null)));

      dispatcher.register(literal("tradecancel")
            .then(argument("target", EntityArgument.player()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> getTradeSenderSuggestions(ctx, builder)))
                  .executes(ctx -> tradeCancel(ctx, getPlayer(ctx, "target"))))
            .executes(ctx -> tradeCancel(ctx, null)));

      dispatcher.register(CONFIG.generateCommand("tradeconfig",""));
   }
   
   private static void logCommandSuccess(CommandContext<CommandSourceStack> ctx){
      if(CONFIG.getBoolean(LOG_COMMAND_USAGE)){
         String executor = ctx.getSource().getTextName();
         String command = ctx.getInput();
         logger.info("[Command] {} executed: /{}", executor, command);
      }
   }
   
   private static int openTradeSelector(CommandContext<CommandSourceStack> ctx){
      final ServerPlayer trader = ctx.getSource().getPlayer();
      if(trader == null){
         ctx.getSource().sendSystemMessage(Component.translatable("text.trade.must_be_player").withStyle(ChatFormatting.RED));
         return -1;
      }
      TradeSelectionGui gui = new TradeSelectionGui(trader);
      logCommandSuccess(ctx);
      return 1;
   }
   
   public static int tradeInit(CommandContext<CommandSourceStack> ctx, ServerPlayer tTo) throws CommandSyntaxException {
      final ServerPlayer tFrom = ctx.getSource().getPlayer();
      if(tFrom == null){
         ctx.getSource().sendSystemMessage(Component.translatable("text.trade.must_be_player").withStyle(ChatFormatting.RED));
         return -1;
      }
      int result = tradeInit(tFrom,tTo);
      if(result == 1) logCommandSuccess(ctx);
      return result;
   }
   
   public static int tradeInit(ServerPlayer tFrom, ServerPlayer tTo){
      if(tFrom == null){
         return -1;
      }
      
      if (tFrom.equals(tTo)) {
         tFrom.sendSystemMessage(Component.translatable("text.trade.cannot_trade_self").withStyle(ChatFormatting.RED), false);
         return -1;
      }
      
      if (checkCooldown(tFrom)) return -1;
      
      TradeRequest tr = new TradeRequest(tFrom, tTo, (int) Math.min(Integer.MAX_VALUE, CONFIG.getInt(TIMEOUT_CFG) * 20L));
      if (ACTIVE_TRADES.stream().anyMatch(tpaRequest -> tpaRequest.equals(tr))) {
         tFrom.sendSystemMessage(Component.translatable("text.trade.already_requested").withStyle(ChatFormatting.RED), false);
         return -1;
      }
      tr.setTimeoutCallback(() -> {
         ACTIVE_TRADES.remove(tr);
         tr.refreshPlayers();
         tr.tFrom.sendSystemMessage(Component.translatable("text.trade.trade_to_timeout",tr.tTo.getName().getString()).withStyle(ChatFormatting.RED), false);
         tr.tTo.sendSystemMessage(Component.translatable("text.trade.trade_from_timeout",tr.tFrom.getName().getString()).withStyle(ChatFormatting.RED), false);
      });
      ACTIVE_TRADES.add(tr);
      
      tFrom.sendSystemMessage(Component.translatable("text.trade.you_requested",
                  Component.literal(tTo.getName().getString()).withStyle(ChatFormatting.AQUA),
                  Component.literal("/tradecancel [<player>]").withStyle(s ->
                        s.withClickEvent(new ClickEvent.RunCommand("/tradecancel " + tTo.getName().getString()))
                              .withHoverEvent(new HoverEvent.ShowText(Component.literal("/tradecancel " + tTo.getName().getString())))
                              .withColor(ChatFormatting.GOLD)),
                  Component.literal(TextUtils.readableInt(CONFIG.getInt(TIMEOUT_CFG)))
            ).withStyle(ChatFormatting.GREEN),
            false);
      
      tTo.sendSystemMessage(
            Component.translatable("text.trade.they_requested",
                  Component.literal(tFrom.getName().getString()).withStyle(ChatFormatting.AQUA),
                  Component.literal("/tradeaccept [<player>]").withStyle(s ->
                        s.withClickEvent(new ClickEvent.RunCommand("/tradeaccept " + tFrom.getName().getString()))
                              .withHoverEvent(new HoverEvent.ShowText(Component.literal("/tradeaccept " + tFrom.getName().getString())))
                              .withColor(ChatFormatting.GOLD)),
                  Component.literal("/tradedeny [<player>]").withStyle(s ->
                        s.withClickEvent(new ClickEvent.RunCommand("/tradedeny " + tFrom.getName().getString()))
                              .withHoverEvent(new HoverEvent.ShowText(Component.literal("/tradedeny " + tFrom.getName().getString())))
                              .withColor(ChatFormatting.GOLD)),
                  Component.literal(TextUtils.readableInt(CONFIG.getInt(TIMEOUT_CFG)))
            ).withStyle(ChatFormatting.GREEN),
            false);
      return 1;
   }
   
   public static int tradeAccept(CommandContext<CommandSourceStack> ctx, ServerPlayer tFrom){
      if(!ctx.getSource().checkPermission(Identifier.fromNamespaceAndPath(MOD_ID, "tradeaccept"), PermissionLevel.ALL)){
         ctx.getSource().sendFailure(Component.translatable("text.trade.no_permission").withStyle(ChatFormatting.RED));
         return -1;
      }
      final ServerPlayer tTo = ctx.getSource().getPlayer();
      if(tTo == null){
         ctx.getSource().sendSystemMessage(Component.translatable("text.trade.must_be_player").withStyle(ChatFormatting.RED));
         return -1;
      }
      
      if (tFrom == null) {
         TradeRequest[] candidates;
         candidates = ACTIVE_TRADES.stream().filter(tpaRequest -> tpaRequest.isTo(tTo)).toArray(TradeRequest[]::new);
         if (candidates.length > 1) {
            MutableComponent text = Component.translatable("text.trade.accept_specify").append(Component.literal("\n")).withStyle(ChatFormatting.GREEN);
            Arrays.stream(candidates).map(tpaRequest -> tpaRequest.tFrom.getName().getString()).forEach(name ->
                  text.append(Component.literal(name).withStyle(s ->
                        s.withClickEvent(new ClickEvent.RunCommand("/tradeaccept " + name))
                              .withHoverEvent(new HoverEvent.ShowText(Component.literal("/tradeaccept " + name)))
                              .withColor(ChatFormatting.GOLD))).append(" "));
            tTo.sendSystemMessage(text, false);
            return 1;
         }
         if (candidates.length < 1) {
            tTo.sendSystemMessage(Component.translatable("text.trade.no_requests").withStyle(ChatFormatting.RED), false);
            return 1;
         }
         tFrom = candidates[0].tFrom;
      }
   
      TradeRequest tr = getTradeRequest(tFrom, tTo, TradeAction.ACCEPT);
      if (tr == null) return 1;
      
      tr.cancelTimeout();
      ACTIVE_TRADES.remove(tr);
      if(!tr.refreshPlayers()){
         tTo.sendSystemMessage(Component.translatable("text.trade.player_offline", Component.literal(tr.tFrom.getName().getString()).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.RED), false);
         return -1;
      }
      
      // Do the trade thing
      new TradeSession(tr.tFrom,tr.tTo,tr);
      
      tr.tTo.sendSystemMessage(Component.translatable("text.trade.you_accept"), false);
      tr.tFrom.sendSystemMessage(Component.translatable("text.trade.they_accept", Component.literal(tr.tTo.getName().getString()).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GREEN), false);
      logCommandSuccess(ctx);
      return 1;
   }
   
   
   public static int tradeDeny(CommandContext<CommandSourceStack> ctx, ServerPlayer tFrom){
      if(!ctx.getSource().checkPermission(Identifier.fromNamespaceAndPath(MOD_ID, "tradedeny"), PermissionLevel.ALL)){
         ctx.getSource().sendFailure(Component.translatable("text.trade.no_permission").withStyle(ChatFormatting.RED));
         return -1;
      }
      final ServerPlayer tTo = ctx.getSource().getPlayer();
      if(tTo == null){
         ctx.getSource().sendSystemMessage(Component.translatable("text.trade.must_be_player").withStyle(ChatFormatting.RED));
         return -1;
      }
      
      if (tFrom == null) {
         TradeRequest[] candidates;
         candidates = ACTIVE_TRADES.stream().filter(tpaRequest -> tpaRequest.isTo(tTo)).toArray(TradeRequest[]::new);
         if (candidates.length > 1) {
            MutableComponent text = Component.translatable("text.trade.deny_specify").append(Component.literal("\n")).withStyle(ChatFormatting.GREEN);
            Arrays.stream(candidates).map(tpaRequest -> tpaRequest.tFrom.getName().getString()).forEach(name ->
                  text.append(Component.literal(name).withStyle(s ->
                        s.withClickEvent(new ClickEvent.RunCommand("/tradedeny " + name))
                              .withHoverEvent(new HoverEvent.ShowText(Component.literal("/tradedeny " + name)))
                              .withColor(ChatFormatting.GOLD))).append(" "));
            tTo.sendSystemMessage(text, false);
            return 1;
         }
         if (candidates.length < 1) {
            tTo.sendSystemMessage(Component.translatable("text.trade.no_requests").withStyle(ChatFormatting.RED), false);
            return 1;
         }
         tFrom = candidates[0].tFrom;
      }
   
      TradeRequest tr = getTradeRequest(tFrom, tTo, TradeAction.DENY);
      if (tr == null) return 1;
      tr.cancelTimeout();
      ACTIVE_TRADES.remove(tr);
      tr.refreshPlayers();
      tr.tTo.sendSystemMessage(Component.translatable("gui.trade.you_cancelled"), false);
      tr.tFrom.sendSystemMessage(Component.translatable("gui.trade.they_cancelled", Component.literal(tr.tTo.getName().getString()).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.RED), false);
      logCommandSuccess(ctx);
      return 1;
   }
   
   public static int tradeCancel(CommandContext<CommandSourceStack> ctx, ServerPlayer tTo){
      if(!ctx.getSource().checkPermission(Identifier.fromNamespaceAndPath(MOD_ID, "tradecancel"), PermissionLevel.ALL)){
         ctx.getSource().sendFailure(Component.translatable("text.trade.no_permission").withStyle(ChatFormatting.RED));
         return -1;
      }
      final ServerPlayer tFrom = ctx.getSource().getPlayer();
      if(tFrom == null){
         ctx.getSource().sendSystemMessage(Component.translatable("text.trade.must_be_player").withStyle(ChatFormatting.RED));
         return -1;
      }
      
      if (tTo == null) {
         TradeRequest[] candidates;
         candidates = ACTIVE_TRADES.stream().filter(tpaRequest -> tpaRequest.isFrom(tFrom)).toArray(TradeRequest[]::new);
         if (candidates.length > 1) {
            
            MutableComponent text = Component.translatable("text.trade.cancel_specify").append(Component.literal("\n")).withStyle(ChatFormatting.GREEN);
            Arrays.stream(candidates).map(tpaRequest -> tpaRequest.tTo.getName().getString()).forEach(name ->
                  text.append(Component.literal(name).withStyle(s ->
                        s.withClickEvent(new ClickEvent.RunCommand("/tradecancel " + name))
                              .withHoverEvent(new HoverEvent.ShowText(Component.literal("/tradecancel " + name)))
                              .withColor(ChatFormatting.GOLD))).append(" "));
            tFrom.sendSystemMessage(text, false);
            return 1;
         }
         if (candidates.length < 1) {
            tFrom.sendSystemMessage(Component.translatable("text.trade.no_requests").withStyle(ChatFormatting.RED), false);
            return 1;
         }
         tTo = candidates[0].tTo;
      }
      
      TradeRequest tr = getTradeRequest(tFrom, tTo, TradeAction.CANCEL);
      if (tr == null) return 1;
      tr.cancelTimeout();
      ACTIVE_TRADES.remove(tr);
      tr.refreshPlayers();
      tr.tFrom.sendSystemMessage(Component.translatable("gui.trade.you_cancelled").withStyle(ChatFormatting.RED), false);
      tr.tTo.sendSystemMessage(Component.translatable("gui.trade.they_cancelled", Component.literal(tr.tFrom.getName().getString()).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.RED), false);
      logCommandSuccess(ctx);
      return 1;
   }
   
   private static TradeRequest getTradeRequest(ServerPlayer tFrom, ServerPlayer tTo, TradeAction action) {
      Optional<TradeRequest> otr = ACTIVE_TRADES.stream()
            .filter(tpaRequest -> tpaRequest.isFrom(tFrom) && tpaRequest.isTo(tTo)).findFirst();
      
      if (otr.isEmpty()) {
         if (action == TradeAction.CANCEL) {
            tFrom.sendSystemMessage(Component.translatable("text.trade.no_request").withStyle(ChatFormatting.RED), false);
         } else {
            tTo.sendSystemMessage(Component.translatable("text.trade.no_request").withStyle(ChatFormatting.RED), false);
         }
         return null;
      }
      
      return otr.get();
   }
   
   
   private static boolean checkCooldown(ServerPlayer tFrom) {
      if (RECENT_REQUESTS.containsKey(tFrom.getUUID())) {
         long diff = Instant.now().getEpochSecond() - RECENT_REQUESTS.get(tFrom.getUUID());
         if (diff < CONFIG.getInt(COOLDOWN_CFG)) {
            tFrom.sendSystemMessage(Component.translatable("text.trade.on_cooldown", TextUtils.readableInt((int) (CONFIG.getInt(COOLDOWN_CFG) - diff))).withStyle(ChatFormatting.RED), false);
            return true;
         }
      }
      return false;
   }
   
   private enum TradeAction {
      ACCEPT, DENY, CANCEL
   }
   
   public static class TradeRequest {
      ServerPlayer tFrom;
      ServerPlayer tTo;
      
      int timeoutTicks;
      
      GenericTimer timer;
      
      public TradeRequest(ServerPlayer tFrom, ServerPlayer tTo, int timeoutTicks) {
         this.tFrom = tFrom;
         this.tTo = tTo;
         this.timeoutTicks = timeoutTicks;
      }
      
      void setTimeoutCallback(Timeout callback) {
         timer = new GenericTimer(timeoutTicks, callback::onTimeout);
         BorisLib.addTickTimerCallback(timer);
      }
      
      void cancelTimeout() {
         if(timer != null) BorisLib.SERVER_TIMER_CALLBACKS.remove(timer);
      }
      
      boolean isFrom(Entity player) {
         return tFrom.getUUID().equals(player.getUUID());
      }
      
      boolean isTo(Entity player) {
         return tTo.getUUID().equals(player.getUUID());
      }
      
      @Override
      public boolean equals(Object o) {
         if (this == o) return true;
         if (o == null || getClass() != o.getClass()) return false;
         TradeRequest that = (TradeRequest) o;
         return tFrom.getUUID().equals(that.tFrom.getUUID()) &&
               tTo.getUUID().equals(that.tTo.getUUID());
      }
      
      @Override
      public int hashCode() {
         return Objects.hash(tFrom.getUUID(), tTo.getUUID());
      }
      
      @Override
      public String toString() {
         return "TradeRequest{" + "tFrom=" + tFrom +
               ", tTo=" + tTo +
               '}';
      }
      
      public boolean refreshPlayers() {
         ServerPlayer from = tFrom.level().getServer().getPlayerList().getPlayer(tFrom.getUUID());
         ServerPlayer to = tTo.level().getServer().getPlayerList().getPlayer(tTo.getUUID());
         if(from != null) this.tFrom = from;
         if(to != null) this.tTo = to;
         return from != null && to != null;
      }
   }
   
   enum TradeCooldownMode implements StringRepresentable {
      WHO_INITIATED("WHO_INITIATED"), BOTH_USERS("BOTH_USERS");
      
      private final String name;
      
      TradeCooldownMode(String name){
         this.name = name;
      }
      
      @Override
      public String getSerializedName(){
         return name;
      }
   }
   
   interface Timeout {
      void onTimeout();
   }
   
   public static void completeSession(TradeRequest tr){
      switch ((TradeCooldownMode) CONFIG.getValue(COOLDOWN_MODE_CFG.getName())) {
         case BOTH_USERS -> {
            RECENT_REQUESTS.put(tr.tFrom.getUUID(), Instant.now().getEpochSecond());
            RECENT_REQUESTS.put(tr.tTo.getUUID(), Instant.now().getEpochSecond());
         }
         case WHO_INITIATED -> RECENT_REQUESTS.put(tr.tFrom.getUUID(), Instant.now().getEpochSecond());
      }
   }
}
